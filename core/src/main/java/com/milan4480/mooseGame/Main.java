package com.milan4480.mooseGame;

import com.badlogic.gdx.ApplicationAdapter;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.InputAdapter;
import com.badlogic.gdx.graphics.*;
import com.badlogic.gdx.graphics.g3d.*;
import com.badlogic.gdx.graphics.g3d.attributes.ColorAttribute;
import com.badlogic.gdx.graphics.g3d.environment.DirectionalLight;
import com.badlogic.gdx.graphics.g3d.environment.PointLight;
import com.badlogic.gdx.graphics.g3d.utils.FirstPersonCameraController;
import com.badlogic.gdx.graphics.g3d.utils.ModelBuilder;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Vector3;
import com.badlogic.gdx.physics.bullet.Bullet;
import com.badlogic.gdx.physics.bullet.DebugDrawer;
import com.badlogic.gdx.physics.bullet.collision.btCollisionDispatcher;
import com.badlogic.gdx.physics.bullet.collision.btDbvtBroadphase;
import com.badlogic.gdx.physics.bullet.collision.btDefaultCollisionConfiguration;
import com.badlogic.gdx.physics.bullet.dynamics.btDiscreteDynamicsWorld;
import com.badlogic.gdx.physics.bullet.dynamics.btSequentialImpulseConstraintSolver;
import com.badlogic.gdx.physics.bullet.linearmath.btIDebugDraw;
import com.esotericsoftware.kryonet.Client;
import com.esotericsoftware.kryonet.Connection;
import com.esotericsoftware.kryonet.Listener;
import com.esotericsoftware.kryonet.Server;

import java.io.IOException;
import java.util.HashMap;
import java.util.concurrent.ConcurrentLinkedQueue;

import static com.badlogic.gdx.Gdx.*;

/** {@link com.badlogic.gdx.ApplicationListener} implementation shared by all platforms. */
public class Main extends ApplicationAdapter {

    private ModelBatch batch;



    private PerspectiveCamera camera;
    private boolean thirdPerson;

    private Environment environment;

    float yaw;
    float pitch;
    float sensitivity;
    float zoom;

    //Bullet
    private btDefaultCollisionConfiguration collisionConfig;
    private btCollisionDispatcher dispatcher;
    private btDbvtBroadphase broadphase;
    private btSequentialImpulseConstraintSolver solver;

    private btDiscreteDynamicsWorld world;

    //Classes
    private Floor floor;
    private Player player;
    private Prism[] prisms;
    private Crosshair crosshair;
    private Dummy dummy;
    private Firearm firearm;

    private Network network;

    //Player
    private ModelBuilder modelBuilder;
    private Model playerModel;
    private Material material;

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

    //

    private DebugDrawer debugDrawer;

    private float normFOV;
    private float scopeFOV;
    private float speedFOV;


    public Main(boolean host, String ip) {
        this.host = host;
        this.ip = ip;
    }


    @Override
    public void create() {

        zoom = 2;
        thirdPerson = false;

        Gdx.input.setInputProcessor(new InputAdapter() {
            @Override
            public boolean scrolled(float amountX, float amountY) {
                if(thirdPerson) {
                    zoom += amountY*0.4f;
                    if(zoom>7) zoom = 6.9f;
                    else if(zoom<1) zoom =1.1f;
                }
                return true;
            }
        });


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

        environment = new Environment();
        environment.set(new ColorAttribute(ColorAttribute.AmbientLight, 0.4f, 0.4f, 0.4f, 1f));
        environment.add(new DirectionalLight().set(0.8f,0.8f,0.8f,-1f,-0.8f,-0.2f));
        environment.add(new PointLight().set(0f, 1f, 0f, 2f, 3f, 2f, 5f));

        batch = new ModelBatch();

        modelBuilder = new ModelBuilder();
        material = new Material(new ColorAttribute(ColorAttribute.createDiffuse(Color.RED)));
        long btA = VertexAttributes.Usage.Position | VertexAttributes.Usage.TextureCoordinates | VertexAttributes.Usage.Normal;
        float pw = 0.75f;
        float ph = 2.75f;
        playerModel = modelBuilder.createCapsule(pw/2, ph-pw, 16, material, btA);

        crosshair = new Crosshair();
        floor = new Floor(100,0,100, world);
        player = new Player(playerModel, world);
        firearm = new Firearm(playerModel);

        prisms = new Prism[5];
        prisms[0] = new Prism(10, 0, 5, 2, 1, 2, Color.RED, world);
        prisms[1] = new Prism(10, 0, 10, 2, 2, 2, Color.GREEN, world);
        prisms[2] = new Prism(14, 0, 10, 2, 3, 2, Color.YELLOW, world);
        prisms[3] = new Prism(20, 2, 10, 2, 0.5f, 2, Color.BLUE, world);
        prisms[4] = new Prism(25, 0, 10, 5, 3, 5, Color.ORANGE, world);

        dummy = new Dummy(world);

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
                    /*Gdx.app.log("server", "client connected" + c.getID());*/
                }
                public void received(Connection c, Object o) {
                    if (o instanceof Network.PlayerData) {
                        Network.PlayerData s = (Network.PlayerData) o;
                        s.id = c.getID();
                        server.sendToAllExceptUDP(c.getID(), s);
                        //Gdx.app.log("server", c.getID() + " at " + s.x + ", " + s.y + ", " + s.z);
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

        yaw = 0f;
        pitch = 0f;
        sensitivity = 0.15f;

        state = new Network.PlayerData();
        sendTimer = 0f;

        debugDrawer = new DebugDrawer();
        //debugDrawer.setDebugMode(btIDebugDraw.DebugDrawModes.DBG_DrawWireframe);
        world.setDebugDrawer(debugDrawer);

        normFOV = 70f;
        scopeFOV = 25f;
        speedFOV = 10f;
    }


    @Override
    public void resize(int width, int height) {
        camera.viewportWidth = width;
        camera.viewportHeight = height;
        camera.update();
        crosshair.resizeCrosshair(width, height);
    }

    public void FOV(float delta) {
        if(Gdx.input.isButtonPressed(Input.Buttons.RIGHT)) {
            camera.fieldOfView = MathUtils.lerp(camera.fieldOfView, scopeFOV+player.getSpeed(), speedFOV*delta);
        }

        else {
            camera.fieldOfView = MathUtils.lerp(camera.fieldOfView, normFOV+player.getSpeed(), speedFOV*delta);
        }
    }

    public void moveCamera(float delta) {
        if(Gdx.input.isKeyJustPressed(Input.Keys.F5)) thirdPerson = !thirdPerson;

        yaw -= Gdx.input.getDeltaX() * sensitivity;
        pitch -= Gdx.input.getDeltaY() * sensitivity;
        pitch = MathUtils.clamp(pitch, -89f, 89f);
        player.updateRotation(yaw);

        Vector3 pos = player.getPos();
        camera.direction.set(0f, 0f, -1f).rotate(Vector3.X, pitch).rotate(Vector3.Y, yaw);

        if(thirdPerson) {
            pos.z -= zoom*camera.direction.z;
            pos.x -= zoom*camera.direction.x;
            pos.y -= zoom*camera.direction.y;
        }
        FOV(delta);

        camera.position.set(pos.x, pos.y, pos.z);

        camera.up.set(Vector3.Y);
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
                peer = new Peer(playerModel, world);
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

        if(Gdx.input.isKeyJustPressed(Input.Keys.F11)) {
            if(Gdx.graphics.isFullscreen()) {
                Gdx.graphics.setWindowedMode(1280, 720);
                Gdx.input.setCursorCatched(false);
            }
            else {
                Gdx.graphics.setFullscreenMode(Gdx.graphics.getDisplayMode());
                Gdx.input.setCursorCatched(true);
            }
        }


        gl.glClear(GL20.GL_COLOR_BUFFER_BIT | GL20.GL_DEPTH_BUFFER_BIT);
        gl.glClearColor(0.1f,0.1f,0.1f,1.0f);

        player.update(delta, camera.direction);
        updatePeers();
        world.stepSimulation(delta, 5, 1f / 60f);
        dummy.update(delta);
        firearm.update();


        moveCamera(delta);
        camera.update();

        sendTimer += delta;
        if(sendTimer >= 0.05f){
            sendTimer = 0f;
            netV = player.getPos();
            state.x = netV.x;
            state.y = netV.y;
            state.z = netV.z;
            state.f = 0f;
            if(client.isConnected()) client.sendUDP(state);
        }

        batch.begin(camera);

        floor.render(batch, environment);
        player.render(batch, environment);
        renderPrisms();
        renderPeers();
        dummy.render(batch, environment);
        firearm.render(batch);

        batch.end();

        debugDrawer.begin(camera);
        world.debugDrawWorld();
        debugDrawer.end();

        crosshair.render();
    }

    @Override
    public void dispose() {
        crosshair.dispose();
        floor.dispose();
        disposePrisms();
        disposePeers();
        dummy.dispose();
        player.dispose();
        playerModel.dispose();
        firearm.dispose();

        world.dispose();
        solver.dispose();
        broadphase.dispose();
        dispatcher.dispose();
        collisionConfig.dispose();
        batch.dispose();
        debugDrawer.dispose();

        client.stop();
        if (server !=null) server.stop();
    }
}
