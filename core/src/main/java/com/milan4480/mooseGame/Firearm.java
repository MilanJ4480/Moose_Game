package com.milan4480.mooseGame;

import com.badlogic.gdx.Input;
import com.badlogic.gdx.graphics.g3d.Model;
import com.badlogic.gdx.graphics.g3d.ModelBatch;
import com.badlogic.gdx.graphics.g3d.ModelInstance;
import com.badlogic.gdx.math.Vector3;
import com.badlogic.gdx.math.collision.BoundingBox;
import com.badlogic.gdx.physics.bullet.collision.Collision;
import com.badlogic.gdx.physics.bullet.collision.btCapsuleShape;
import com.badlogic.gdx.physics.bullet.collision.btCollisionShape;
import com.badlogic.gdx.physics.bullet.dynamics.btDynamicsWorld;
import com.badlogic.gdx.physics.bullet.dynamics.btRigidBody;

import static com.badlogic.gdx.Gdx.input;

public class Firearm {

    private btCollisionShape hitbox;
    private btRigidBody.btRigidBodyConstructionInfo info;
    private btDynamicsWorld world;
    private btRigidBody body;
    private ModelInstance instance;

    public Firearm(Model model) {

        instance = new ModelInstance(model);
        instance.transform.setToTranslation(0, 5, 10);
        //BoundingBox box = new BoundingBox();
        //float w = instance.calculateBoundingBox(box).getWidth();
        //float h = instance.calculateBoundingBox(box).getHeight();

        //hitbox = new btCapsuleShape(w/2, h-w);
        //info = new btRigidBody.btRigidBodyConstructionInfo(1f, null, hitbox, Vector3.Zero);

        //body = new btRigidBody(info);
        //body.setWorldTransform(instance.transform);
        //body.setActivationState(Collision.DISABLE_DEACTIVATION);
        //body.setAngularVelocity(Vector3.Zero);
        //body.setFriction(0);
    }

    public void shoot() {
        instance.transform.setToTranslation(0, 1, 0);
    }

    public void update() {
        instance.transform.translate(1, 0, 0);
        if(input.isButtonJustPressed(Input.Buttons.LEFT)) shoot();
    }

    public void render(ModelBatch batch) {
        batch.render(instance);
    }

    public void dispose() {
        //world.removeRigidBody(body);
        //body.dispose();
        //info.dispose();
        //hitbox.dispose();
    }
}
