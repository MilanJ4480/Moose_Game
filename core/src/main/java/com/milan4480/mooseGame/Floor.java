package com.milan4480.mooseGame;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.VertexAttributes;
import com.badlogic.gdx.graphics.g3d.*;
import com.badlogic.gdx.graphics.g3d.attributes.ColorAttribute;
import com.badlogic.gdx.graphics.g3d.attributes.TextureAttribute;
import com.badlogic.gdx.graphics.g3d.loader.ObjLoader;
import com.badlogic.gdx.graphics.g3d.utils.ModelBuilder;
import com.badlogic.gdx.math.Vector3;
import com.badlogic.gdx.physics.bullet.Bullet;
import com.badlogic.gdx.physics.bullet.collision.btBoxShape;
import com.badlogic.gdx.physics.bullet.collision.btCollisionShape;
import com.badlogic.gdx.physics.bullet.dynamics.btDynamicsWorld;
import com.badlogic.gdx.physics.bullet.dynamics.btRigidBody;
import com.badlogic.gdx.physics.bullet.linearmath.btIDebugDraw;

public class Floor {

    private Model floor;
    private ModelBuilder modelBuilder;
    private ModelInstance instance;

    private btCollisionShape hitbox;
    private btRigidBody.btRigidBodyConstructionInfo info;
    private btDynamicsWorld world;
    private btRigidBody body;

    private ObjLoader objLoader;
    private Model model;
    private ModelInstance terrainInstance;
    private btCollisionShape terrainHitbox;
    private btRigidBody.btRigidBodyConstructionInfo terrainInfo;
    private btRigidBody terrainBody;

    private Texture img;

    public Floor(float w, float h, float l, btDynamicsWorld world){

        img = new Texture("dirt.png");

        modelBuilder = new ModelBuilder();
        Material material = new Material(new ColorAttribute(ColorAttribute.createDiffuse(Color.DARK_GRAY)));
        //Material material = new Material(new TextureAttribute(TextureAttribute.createDiffuse(img)));
        long bitmaskAttributes = VertexAttributes.Usage.Position | VertexAttributes.Usage.TextureCoordinates;
        floor = modelBuilder.createBox(w,h,l, material, bitmaskAttributes);

        objLoader = new ObjLoader();
        model = objLoader.loadModel(Gdx.files.internal("map_test_3.obj"));
        //model = objLoader.loadModel(Gdx.files.internal(("OBJTerrainetestv1.obj")));

        instance = new ModelInstance(floor);
        terrainInstance = new ModelInstance(model);

        //Bullet----------

        hitbox = new btBoxShape(new Vector3(w/2, h/2, l/2));
        info = new btRigidBody.btRigidBodyConstructionInfo(0f, null, hitbox, Vector3.Zero);
        body = new btRigidBody(info);
        body.setUserValue(1);
        body.setWorldTransform(instance.transform);

        terrainHitbox = Bullet.obtainStaticNodeShape(model.nodes);
        terrainInfo = new btRigidBody.btRigidBodyConstructionInfo(0f, null, terrainHitbox, Vector3.Zero);
        terrainBody = new btRigidBody(terrainInfo);
        terrainInstance.transform.setToTranslation(0, -5, 250);
        terrainBody.setWorldTransform(terrainInstance.transform);

        world.addRigidBody(terrainBody);


        this.world = world;
        world.addRigidBody(body);
        //----------------

        Gdx.app.log("terrain", "vertices=" + model.meshes.first().getNumVertices()
            + " indices=" + model.meshes.first().getNumIndices());
    }

    public void render(ModelBatch batch, Environment environment){
        batch.render(instance, environment);
        batch.render(terrainInstance, environment);
    }

    public void dispose(){
        world.removeRigidBody(body);
        body.dispose();
        info.dispose();
        hitbox.dispose();
        floor.dispose();

        world.removeRigidBody(terrainBody);
        terrainBody.dispose();
        terrainInfo.dispose();
        terrainHitbox.dispose();
        model.dispose();

        img.dispose();
    }
}
