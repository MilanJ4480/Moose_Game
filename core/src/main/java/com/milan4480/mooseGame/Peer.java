package com.milan4480.mooseGame;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.VertexAttributes;
import com.badlogic.gdx.graphics.g3d.*;
import com.badlogic.gdx.graphics.g3d.attributes.ColorAttribute;
import com.badlogic.gdx.graphics.g3d.utils.ModelBuilder;
import com.badlogic.gdx.math.Vector3;
import com.badlogic.gdx.physics.bullet.collision.Collision;
import com.badlogic.gdx.physics.bullet.collision.btBoxShape;
import com.badlogic.gdx.physics.bullet.collision.btCollisionObject;
import com.badlogic.gdx.physics.bullet.collision.btCollisionShape;
import com.badlogic.gdx.physics.bullet.dynamics.btDynamicsWorld;
import com.badlogic.gdx.physics.bullet.dynamics.btRigidBody;

public class Peer {
    private Model model;
    private ModelBuilder modelBuilder;
    private ModelInstance instance;

    private btCollisionShape hitbox;
    private btRigidBody.btRigidBodyConstructionInfo info;
    private btDynamicsWorld world;
    private btRigidBody body;

    public Peer(float w, float h, float l, btDynamicsWorld world){

        modelBuilder = new ModelBuilder();
        Material material = new Material(new ColorAttribute(ColorAttribute.createDiffuse(Color.RED)));
        //Material material = new Material(new TextureAttribute(TextureAttribute.createDiffuse(img)));
        long bitmaskAttributes = VertexAttributes.Usage.Position | VertexAttributes.Usage.TextureCoordinates;
        model = modelBuilder.createBox(w,h,l, material, bitmaskAttributes);


        instance = new ModelInstance(model);

        //Bullet----------

        hitbox = new btBoxShape(new Vector3(w/2, h/2, l/2));
        info = new btRigidBody.btRigidBodyConstructionInfo(0f, null, hitbox, Vector3.Zero);
        body = new btRigidBody(info);
        body.setCollisionFlags(body.getCollisionFlags() | btCollisionObject.CollisionFlags.CF_KINEMATIC_OBJECT);
        body.setActivationState(Collision.DISABLE_DEACTIVATION);

        //body.setUserValue(1);
        body.setWorldTransform(instance.transform);
        this.world = world;
        world.addRigidBody(body);

        //----------------
    }

    public void update(float x, float y, float z){
        instance.transform.setToTranslation(x,y,z);
        body.setWorldTransform(instance.transform);
        //System.out.println("Updated Peers");
    }

    public void render(ModelBatch batch, Environment environment) {
        batch.render(instance, environment);
    }

    public void dispose(){
        world.removeRigidBody(body);
        body.dispose();
        info.dispose();
        hitbox.dispose();

        model.dispose();
    }


}
