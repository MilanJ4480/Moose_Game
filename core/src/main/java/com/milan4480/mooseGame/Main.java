package com.milan4480.mooseGame;

import com.badlogic.gdx.ApplicationAdapter;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.InputAdapter;
import com.badlogic.gdx.assets.AssetManager;
import com.badlogic.gdx.graphics.*;
import com.badlogic.gdx.graphics.g3d.*;
import com.badlogic.gdx.graphics.g3d.attributes.ColorAttribute;
import com.badlogic.gdx.graphics.g3d.environment.DirectionalLight;
import com.badlogic.gdx.graphics.g3d.environment.PointLight;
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
import net.mgsx.gltf.scene3d.scene.SceneAsset;

import java.util.HashMap;

import static com.badlogic.gdx.Gdx.*;
import static com.milan4480.mooseGame.AssetType.DUMMY;
import static com.milan4480.mooseGame.AssetType.RIFLE;

/** {@link com.badlogic.gdx.ApplicationListener} implementation shared by all platforms. */
public class Main extends ApplicationAdapter {

    private ModelBatch batch;

    private CameraManager camera;

    private Environment environment;

    private Assets assets;

    private SceneRenderer sceneRenderer;

    private HUD hud;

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

    private HashMap<Integer, Peer> peers = new HashMap<>();

    //Misc

    private DebugDrawer debugDrawer;

    public Main(boolean host, String ip) {
        this.host = host;
        this.ip = ip;
    }

    @Override
    public void create() {

        assets = new Assets();
        camera = new CameraManager();
        sceneRenderer = new SceneRenderer(camera.getCamera());

        //Bullet----------

        Bullet.init();

        collisionConfig = new btDefaultCollisionConfiguration();
        dispatcher = new btCollisionDispatcher(collisionConfig);
        broadphase = new btDbvtBroadphase();
        solver = new btSequentialImpulseConstraintSolver();

        world = new btDiscreteDynamicsWorld(dispatcher, broadphase, solver, collisionConfig);
        world.setGravity(new Vector3(0, -10f, 0));

        //----------------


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
        firearm = new Firearm(playerModel, assets.getSceneAsset(RIFLE),world, sceneRenderer);

        prisms = new Prism[5];
        prisms[0] = new Prism(10, 0, 5, 2, 1, 2, Color.RED, world);
        prisms[1] = new Prism(10, 0, 10, 2, 2, 2, Color.GREEN, world);
        prisms[2] = new Prism(14, 0, 10, 2, 3, 2, Color.YELLOW, world);
        prisms[3] = new Prism(20, 2, 10, 2, 0.5f, 2, Color.BLUE, world);
        prisms[4] = new Prism(25, 0, 10, 5, 3, 5, Color.ORANGE, world);

        dummy = new Dummy(assets.getModel(DUMMY) ,world);

        //---Networking---

        network = new Network(host, ip);

        //---Networking---

        debugDrawer = new DebugDrawer();
        //debugDrawer.setDebugMode(btIDebugDraw.DebugDrawModes.DBG_DrawWireframe);
        world.setDebugDrawer(debugDrawer);

        hud = new HUD(graphics.getWidth(), graphics.getHeight(), player.getMaxStamina());
    }


    @Override
    public void resize(int width, int height) {
        camera.resize(width, height);
        crosshair.resizeCrosshair(width, height);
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
        while((data = network.getIncoming()) != null) {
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

        network.update(delta, player.getPos());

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

        player.update(delta, camera.getDirection());
        updatePeers();
        world.stepSimulation(delta, 5, 1f / 60f);
        dummy.update(delta);
        camera.move(delta, firearm.getT(), player.getSpeed(), player.getPos());

        firearm.update(delta, camera.getPitch(), camera.getYaw(),player.getPos(), camera.getDirection());

        player.updateRotation(camera.getYaw());

        camera.update();
        sceneRenderer.render(delta);

        batch.begin(camera.getCamera());

        floor.render(batch, environment);
        player.render(batch, environment);
        renderPrisms();
        renderPeers();
        dummy.render(batch, environment);
        firearm.render(batch, environment);

        batch.end();

        debugDrawer.begin(camera.getCamera());
        world.debugDrawWorld();
        debugDrawer.end();
        hud.render(player.getStamina());

        //crosshair.render();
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

        assets.dispose();
        sceneRenderer.dispose();
        hud.dispose();

        network.dispose();
    }
}
