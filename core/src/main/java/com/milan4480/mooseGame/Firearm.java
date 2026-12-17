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

import java.util.ArrayList;

import static com.badlogic.gdx.Gdx.input;

public class Firearm {

    //private ModelInstance instance;
    private ModelInstance rifle;
    private Model model;
    btDynamicsWorld world;

    private ClosestRayResultCallback rcb;

    //private Vector3 direction;
    //private Vector3 start;
    //private Vector3 end;

    //private float speed;
    private float initialSpeed;
    private float a;

    //private boolean flying;

    private float distanceMultiplier;
    private float level;

    private ArrayList<Projectile> projectiles;

    public static class Projectile {
        public Vector3 direction;
        public Vector3 start;
        public Vector3 end;
        public float speed;
        public ModelInstance instance;
    }


    public Firearm(Model model, Model rifleModel, btDynamicsWorld world) {

        this.world = world;

        projectiles = new ArrayList<>();


        this.model = model;
        //instance = new ModelInstance(model);

        rifle = new ModelInstance(rifleModel);
        rifle.transform.setToTranslation(0, 0, 0);

        //direction = new Vector3();
        //start = new Vector3();
        //end = new Vector3();

        rcb = new ClosestRayResultCallback(Vector3.Zero, Vector3.Zero);

        initialSpeed = 850f;
        //speed = 0;
        a = -250f;

        distanceMultiplier = 1;
        level = -0.15f;
    }

    public void rayTest(Vector3 start, Vector3 end) {
        rcb.setCollisionObject(null);
        rcb.setClosestHitFraction(1f);
        rcb.setRayFromWorld(start);
        rcb.setRayToWorld(end);
        world.rayTest(start, end, rcb);
    }

    public void addProjectile(Vector3 newDirection) {
        Projectile b = new Projectile();

        b.instance = new ModelInstance(model);

        b.end = new Vector3();
        b.start = new Vector3();
        b.direction = new Vector3();

        b.speed = initialSpeed;
        rifle.transform.getTranslation(b.end);
        b.instance.transform.setToTranslation(b.end);
        b.direction.set(newDirection);
        b.start.set(b.end);

        projectiles.add(b);
    }

    public void update(float delta, float pitch, float yaw, Vector3 playerPos, Vector3 newDirection) {
        rifle.transform.setToTranslation(playerPos.x + newDirection.x * distanceMultiplier, playerPos.y + newDirection.y * distanceMultiplier + level, playerPos.z + newDirection.z * distanceMultiplier);
        rifle.transform.rotate(Vector3.Y, yaw);
        rifle.transform.rotate(Vector3.X, pitch);

        if(input.isButtonJustPressed(Input.Buttons.LEFT)) {
            addProjectile(newDirection);

            /*speed = initialSpeed;
            rifle.transform.getTranslation(end);
            instance.transform.setToTranslation(end);
            direction.set(newDirection);
            start.set(end);
            flying = true;*/
        }
        /*if(flying) {
            speed -= a*delta;
            start.set(end);
            end.add(speed * direction.x * delta, speed * direction.y * delta, speed * direction.z * delta);
            instance.transform.setToTranslation(end);
            hit(delta);
            instance.transform.scale(0.1f, 0.1f, 0.1f);
            if(speed<=0) flying = false;
        }*/

        for(int i=projectiles.size()-1; i>-1; i--) {
            updateProjectile(projectiles.get(i), delta);
        }
    }

    public void updateProjectile(Projectile b, float delta) {
            Vector3 direction = b.direction;
            Vector3 start = b.start;
            Vector3 end = b.end;

            b.speed += a*delta;
            start.set(end);
            end.add(b.speed * direction.x * delta, b.speed * direction.y * delta, b.speed * direction.z * delta);
            b.instance.transform.setToTranslation(end);
            b.instance.transform.scale(0.1f, 0.1f, 0.1f);
            if(b.speed<=0) {
                projectiles.remove(b);
            }
            else hit(b);
    }

    public void hit(Projectile b) {
        rayTest(b.start, b.end);
        if(rcb.hasHit()) {
            Object target = rcb.getCollisionObject().userData;
            if(target instanceof Hittable) {
                ((Hittable) target).hit(b.direction, 4);
            }
            projectiles.remove(b);
        }
    }

    public void render(ModelBatch batch, Environment environment) {
        for(int i=0; i<projectiles.size(); i++) {
            batch.render(projectiles.get(i).instance);
        }
        batch.render(rifle, environment);
    }

    public void dispose() {
        rcb.dispose();
    }
}
