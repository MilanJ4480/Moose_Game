package com.milan4480.mooseGame;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.graphics.g3d.*;
import com.badlogic.gdx.math.Vector3;
import com.badlogic.gdx.math.collision.BoundingBox;
import com.badlogic.gdx.physics.bullet.collision.*;
import com.badlogic.gdx.physics.bullet.dynamics.btDynamicsWorld;
import com.badlogic.gdx.physics.bullet.dynamics.btRigidBody;

import static com.badlogic.gdx.Gdx.graphics;
import static com.badlogic.gdx.Gdx.input;
import static java.lang.Math.max;
import static java.lang.Math.min;

public class Player {
    private btCollisionShape hitbox;
    private btRigidBody.btRigidBodyConstructionInfo info;
    private btDynamicsWorld world;
    private btRigidBody body;
    private ModelInstance instance;

    private ClosestRayResultCallback rcb;

    //Vectors
    private Vector3 p;
    private Vector3 v;
    private Vector3 cameraPos;
    private Vector3 ri;
    private Vector3 rf;

    //Variables
    private float s;
    private float sp;
    private float sw;
    private float sb;
    private float w;
    private float h;
    private float yaw;
    private float stamina;
    private float maxStamina;
    private float staminaRegen;
    private float staminaDrain;
    private float exhaustedStamina;
    private float a;
    private boolean jumping;
    private boolean exhausted;


    public Player(Model model, btDynamicsWorld world) {

        p = new Vector3();
        v = new Vector3();
        sp = 5f;
        sw = 3f;
        s = sw;
        sb = sw * 0.6f;
        a = 10f;
        cameraPos = new Vector3();
        ri = new Vector3();
        rf = new Vector3();

        maxStamina = 100;
        stamina = maxStamina;
        staminaDrain = 10;
        staminaRegen = staminaDrain/2;
        exhaustedStamina = -20;
        exhausted = false;

        instance = new ModelInstance(model);
        instance.transform.setToTranslation(0, 5, 10);

        BoundingBox box = new BoundingBox();
        w = instance.calculateBoundingBox(box).getWidth();
        h = instance.calculateBoundingBox(box).getHeight();

        hitbox = new btCapsuleShape(w/2, h-w);
        info = new btRigidBody.btRigidBodyConstructionInfo(1f, null, hitbox, Vector3.Zero);

        body = new btRigidBody(info);
        body.setWorldTransform(instance.transform);
        body.setActivationState(Collision.DISABLE_DEACTIVATION);
        body.setAngularVelocity(Vector3.Zero);
        body.setUserValue(0);
        body.setFriction(0);

        this.world = world;
        world.addRigidBody(body);

        rcb = new ClosestRayResultCallback(ri, rf);

    }

    public Vector3 getPos() {
        body.getWorldTransform().getTranslation(cameraPos);
        return cameraPos;
    }

    public float getSpeed() {
        return s*6;
    }

    public void updateRotation(float yaw) {
        this.yaw = yaw;
    }

    public float getStamina() {
        return stamina;
    }

    public float getMaxStamina() {
        return maxStamina;
    }


    public void move(Vector3 direction) {

        p.set(0, 0, 0);

        if (input.isKeyPressed(Input.Keys.W)) {
            p.x += direction.x;
            p.z += direction.z;
        }
        if (input.isKeyPressed(Input.Keys.A)) {
            p.x += direction.z;
            p.z -= direction.x;
        }
        if (input.isKeyPressed(Input.Keys.S) && !input.isKeyPressed(Input.Keys.W)) {
            p.x -= direction.x;
            p.z -= direction.z;
        }
        if (input.isKeyPressed(Input.Keys.D)) {
            p.x -= direction.z;
            p.z += direction.x;
        }
        if(input.isKeyPressed(Input.Keys.S) && !jumping && !input.isKeyPressed(Input.Keys.W)) {
            s = sw;
        }
        else if(s==sb) s=sw;
        p.nor().scl(s);

        v.set(body.getLinearVelocity());
        jump();
        if(!jumping) speed(graphics.getDeltaTime());
        v.set(p.x, v.y, p.z);
        body.setLinearVelocity(v);
        }

        public void speed(float delta) {
            if(Gdx.input.isKeyPressed(Input.Keys.SHIFT_LEFT) && stamina>0 && input.isKeyPressed(Input.Keys.W) && !exhausted) {
                s = min(s + a*delta, sp);
                if(s == sp) {
                    stamina = max(stamina - staminaDrain*delta, 0);
                    if (stamina <= 0) {
                        exhausted = true;
                    }
                }
            }
            else if(s>sw) s = max(s - a * delta, sw);
            else if(s<sp-(sp-sw)/2) stamina = min(stamina + staminaRegen*delta, maxStamina);

            if(exhausted && stamina >= 20) exhausted=false;
            if (stamina <= 0) {
                stamina = 0;
            }
        }

        public void rayTest() {
            rcb.setCollisionObject(null);
            rcb.setClosestHitFraction(1f);
            rcb.setRayFromWorld(ri);
            rcb.setRayToWorld(rf);
            world.rayTest(ri, rf, rcb);
        }

        public boolean rcbCheck() {
            if(rcb.hasHit()){
                if(Gdx.input.isKeyJustPressed(Input.Keys.SPACE)) {
                    v.y = 5;
                    stamina = max(stamina-staminaDrain, exhaustedStamina);
                }
                jumping = false;
                return true;
            }
            jumping = true;
            return false;
        }

        public void jump() {
            body.getWorldTransform().getTranslation(ri);
            rf.set(ri);

            ri.y -= h/2 - 0.25f;
            rf.y -= h/2 + 0.1f;

            rayTest();
            if(!rcbCheck()) {
                ri.x += w/2f;
                ri.z += w/2f;
                rf.x += w/2f;
                rf.z += w/2f;
                rayTest();
                if(!rcbCheck()) {
                    ri.x -= w;
                    rf.x -= w;
                    rayTest();
                    if(!rcbCheck()) {
                        ri.z -= w;
                        rf.z -= w;
                        rayTest();
                        if(!rcbCheck()) {
                            ri.x += w;
                            rf.x += w;
                            rayTest();
                            rcbCheck();
                        }
                    }
                }
            }
        }

        public void update (float delta, Vector3 direction){
            move(direction);
        }

        public void render (ModelBatch batch, Environment environment){
            body.getWorldTransform(instance.transform);
            instance.transform.rotate(Vector3.Y, yaw);
            batch.render(instance, environment);
        }

        public void dispose () {
            world.removeRigidBody(body);
            body.dispose();
            info.dispose();
            hitbox.dispose();
            rcb.dispose();
        }
    }
