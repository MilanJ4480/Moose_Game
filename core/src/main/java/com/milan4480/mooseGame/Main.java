package com.milan4480.mooseGame;

import com.badlogic.gdx.ApplicationAdapter;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Net;
import com.badlogic.gdx.graphics.*;
import com.badlogic.gdx.graphics.g3d.*;
import com.badlogic.gdx.graphics.g3d.attributes.ColorAttribute;
import com.badlogic.gdx.graphics.g3d.attributes.TextureAttribute;
import com.badlogic.gdx.graphics.g3d.environment.DirectionalLight;
import com.badlogic.gdx.graphics.g3d.environment.PointLight;
import com.badlogic.gdx.graphics.g3d.utils.FirstPersonCameraController;
import com.badlogic.gdx.graphics.g3d.utils.ModelBuilder;
import com.badlogic.gdx.math.Vector3;
import com.badlogic.gdx.physics.bullet.Bullet;
import com.badlogic.gdx.physics.bullet.collision.btCollisionDispatcher;
import com.badlogic.gdx.physics.bullet.collision.btDbvtBroadphase;
import com.badlogic.gdx.physics.bullet.collision.btDefaultCollisionConfiguration;
import com.badlogic.gdx.physics.bullet.dynamics.btDiscreteDynamicsWorld;
import com.badlogic.gdx.physics.bullet.dynamics.btSequentialImpulseConstraintSolver;
import com.esotericsoftware.kryonet.Client;
import com.esotericsoftware.kryonet.Connection;
import com.esotericsoftware.kryonet.Listener;
import com.esotericsoftware.kryonet.Server;

import java.io.IOException;
import java.util.HashMap;
import java.util.concurrent.ConcurrentLinkedDeque;
import java.util.concurrent.ConcurrentLinkedQueue;

import static com.badlogic.gdx.Gdx.gl;

/** {@link com.badlogic.gdx.ApplicationListener} implementation shared by all platforms. */
public class Main extends ApplicationAdapter {

    private ModelBatch batch;

    private PerspectiveCamera camera;
    private FirstPersonCameraController controller;

    private Environment environment;

    //Bullet
    private btDefaultCollisionConfiguration collisionConfig;
    private btCollisionDispatcher dispatcher;
    private btDbvtBroadphase broadphase;
    private btSequentialImpulseConstraintSolver solver;

    btDiscreteDynamicsWorld world;

    //Classes
    private Floor floor;
    private Player player;
    private Prism[] prisms;

    private Network network;

    //Network
    private boolean host;
    private String ip;
    private Server server;
    private Client client;

    private Network.PlayerData state;
    private float sendTimer;
    private Vector3 netV;

    private ConcurrentLinkedQueue<Network.PlayerData> incoming = new ConcurrentLinkedQueue<>();
    private HashMap<Integer, Peer> peers = new HashMap<>();


    public Main(boolean host, String ip) {
        this.host = host;
        this.ip = ip;
    }

    @Override
    public void create() {

        //Bullet----------

        Bullet.init();

        collisionConfig = new btDefaultCollisionConfiguration();
        dispatcher = new btCollisionDispatcher(collisionConfig);
        broadphase = new btDbvtBroadphase();
        solver = new btSequentialImpulseConstraintSolver();

        world = new btDiscreteDynamicsWorld(dispatcher, broadphase, solver, collisionConfig);
        world.setGravity(new Vector3(0, -10f, 0));

        //----------------


        camera = new PerspectiveCamera(70, Gdx.graphics.getWidth(), Gdx.graphics.getHeight());
        camera.position.set(0,0,30);
        camera.near = 0.1f;
        camera.far = 1000;
        camera.update();

        controller = new FirstPersonCameraController(camera);
        Gdx.input.setInputProcessor(controller);
        controller.update();

        environment = new Environment();
        environment.set(new ColorAttribute(ColorAttribute.AmbientLight, 0.4f, 0.4f, 0.4f, 1f));
        environment.add(new DirectionalLight().set(0.8f,0.8f,0.8f,-1f,-0.8f,-0.2f));
        environment.add(new PointLight().set(0f, 1f, 0f, 2f, 3f, 2f, 5f));

        batch = new ModelBatch();

        floor = new Floor(100,0,100, world);
        player = new Player(world);

        prisms = new Prism[4];
        prisms[0] = new Prism(10, 0, 5, 2, 1, 2, Color.RED, world);
        prisms[1] = new Prism(10, 0, 10, 2, 2, 2, Color.GREEN, world);
        prisms[2] = new Prism(14, 0, 10, 2, 3, 2, Color.YELLOW, world);
        prisms[3] = new Prism(20, 2, 10, 2, 0.5f, 2, Color.BLUE, world);

        if(host) {
            server = new Server();
            Network.register(server);
            server.start();
            try {
                server.bind(Network.TCP_PORT, Network.UDP_PORT);
            } catch (IOException exception) {
                Gdx.app.error("server", "bind failed", exception);
            }
            server.addListener(new Listener() {
                public void connected(Connection c) {
                    Gdx.app.log("server", "client connected" + c.getID());
                }
                public void received(Connection c, Object o) {
                    if (o instanceof Network.PlayerData) {
                        Network.PlayerData s = (Network.PlayerData) o;
                        s.id = c.getID();
                        server.sendToAllExceptUDP(c.getID(), s);
                        Gdx.app.log("server", c.getID() + " at " + s.x + ", " + s.y + ", " + s.z);
                    }
                }
            });
        }

        client = new Client();
        Network.register(client);
        client.start();

        client.addListener(new Listener(){
            public void received(Connection c, Object o) {
                if (o instanceof Network.PlayerData) {
                    incoming.add((Network.PlayerData) o);
                }
            }
        });

        try{
            client.connect(5000, ip, Network.TCP_PORT, Network.UDP_PORT);
        }
        catch (IOException exception){
            Gdx.app.error("client", "connect failed", exception);
        }

        state = new Network.PlayerData();
        sendTimer = 0f;
    }

    @Override
    public void resize(int width, int height) {
        camera.viewportWidth = width;
        camera.viewportHeight = height;
        camera.update();
        controller.update();
    }

    public void moveCamera() {
        Vector3 pos = player.getPos();
        camera.position.set(pos.x, pos.y, pos.z);
    }

    public void renderPrisms() {
        for(int i=0; i < prisms.length; i+=1){
                prisms[i].render(batch, environment);
        }
    }

    public void disposePrisms() {
        for(int i=0; i < prisms.length; i+=1){
            prisms[i].dispose();
        }
    }

    public void updatePeers() {
        Network.PlayerData data;
        while((data = incoming.poll()) != null) {
            Peer peer = peers.get(data.id);
            if(peer == null){
                peer = new Peer(0.5f, 1f, 0.5f, world);
                peers.put(data.id, peer);
            }
            peer.update(data.x, data.y, data.z);
        }
    }

    public void renderPeers() {
        for(Peer peer : peers.values()) {
            peer.render(batch, environment);
        }
    }
    public void disposePeers() {
        for(Peer peer : peers.values()) {
            peer.dispose();
        }
    }

    @Override
    public void render() {
        float delta = Gdx.graphics.getDeltaTime();

        gl.glClear(GL20.GL_COLOR_BUFFER_BIT | GL20.GL_DEPTH_BUFFER_BIT);
        gl.glClearColor(0.1f,0.1f,0.1f,1.0f);

        player.update(delta, camera.direction);
        moveCamera();
        updatePeers();

        controller.update();
        camera.update();

        world.stepSimulation(delta, 5, 1f / 60f);

        sendTimer += delta;
        if(sendTimer >= 0.05f){
            sendTimer = 0f;
            netV = player.getPos();
            state.x = netV.x;
            state.y = netV.y;
            state.z = netV.z;
            state.f = 0f;
        }
        if(client.isConnected()) client.sendUDP(state);

        batch.begin(camera);
        floor.render(batch, environment);
        player.render(batch, environment);
        renderPrisms();
        renderPeers();
        batch.end();
    }

    @Override
    public void dispose() {
        floor.dispose();
        disposePrisms();
        disposePeers();

        world.dispose();
        solver.dispose();
        broadphase.dispose();
        dispatcher.dispose();
        collisionConfig.dispose();
        batch.dispose();

        client.stop();
        if (server !=null) server.stop();
    }
}
