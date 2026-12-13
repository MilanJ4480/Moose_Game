package com.milan4480.mooseGame;

import com.badlogic.gdx.Input;
import com.badlogic.gdx.graphics.g3d.Environment;
import com.badlogic.gdx.graphics.g3d.Model;
import com.badlogic.gdx.graphics.g3d.ModelBatch;
import com.badlogic.gdx.graphics.g3d.ModelInstance;
import com.badlogic.gdx.math.Vector3;
import com.badlogic.gdx.physics.bullet.collision.ClosestRayResultCallback;
import com.badlogic.gdx.physics.bullet.collision.btCollisionShape;
import com.badlogic.gdx.physics.bullet.dynamics.btDynamicsWorld;
import com.badlogic.gdx.physics.bullet.dynamics.btRigidBody;

import static com.badlogic.gdx.Gdx.input;

public class Firearm {

    private ModelInstance instance;
    private ModelInstance rifle;
    btDynamicsWorld world;

    private ClosestRayResultCallback rcb;

    private Vector3 direction;
    private Vector3 start;
    private Vector3 end;

    private float speed;
    private float initialSpeed;
    private float a;

    private boolean flying;

    private float distanceMultiplier;
    private float level;


    public Firearm(Model model, Model rifleModel, btDynamicsWorld world) {

        this.world = world;

        instance = new ModelInstance(model);

        rifle = new ModelInstance(rifleModel);
        rifle.transform.setToTranslation(0, 0, 0);

        direction = new Vector3();
        start = new Vector3();
        end = new Vector3();

        rcb = new ClosestRayResultCallback(start, end);

        initialSpeed = 850;
        speed = 0;
        a = -550;

        distanceMultiplier = 1;
        level = -0.15f;
    }

    public void rayTest() {
        rcb.setCollisionObject(null);
        rcb.setClosestHitFraction(1f);
        rcb.setRayFromWorld(start);
        rcb.setRayToWorld(end);
        world.rayTest(start, end, rcb);
    }

    public void update(float delta, float pitch, float yaw, Vector3 playerPos, Vector3 newDirection) {
        rifle.transform.setToTranslation(playerPos.x + newDirection.x * distanceMultiplier, playerPos.y + newDirection.y * distanceMultiplier + level, playerPos.z + newDirection.z * distanceMultiplier);
        rifle.transform.rotate(Vector3.Y, yaw);
        rifle.transform.rotate(Vector3.X, pitch);

        if(input.isButtonJustPressed(Input.Buttons.LEFT)) {
            speed = initialSpeed;
            rifle.transform.getTranslation(end);
            instance.transform.setToTranslation(end);
            direction.set(newDirection);
            start.set(end);
            flying = true;
        }
        if(flying) {
            speed -= a*delta;
            start.set(end);
            end.add(speed * direction.x * delta, speed * direction.y * delta, speed * direction.z * delta);
            instance.transform.setToTranslation(end);
            hit(delta);
            instance.transform.scale(0.1f, 0.1f, 0.1f);
            if(speed<=0) flying = false;
        }

    }

    public void hit(float delta) {
        rayTest();
        if(rcb.hasHit()) {
            Object target = rcb.getCollisionObject().userData;
            if(target instanceof Hittable) {
                ((Hittable) target).hit(direction, 4);
                flying = false;
            }
        }
    }

    public void render(ModelBatch batch, Environment environment) {
        batch.render(instance);
        batch.render(rifle, environment);
    }

    public void dispose() {
        rcb.dispose();
    }
}
