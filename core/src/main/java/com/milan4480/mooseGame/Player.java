package com.milan4480.mooseGame;

import com.badlogic.gdx.Input;
import com.badlogic.gdx.graphics.g3d.*;
import com.badlogic.gdx.math.Vector3;
import com.badlogic.gdx.math.collision.BoundingBox;
import com.badlogic.gdx.physics.bullet.collision.ClosestRayResultCallback;
import com.badlogic.gdx.physics.bullet.collision.Collision;
import com.badlogic.gdx.physics.bullet.collision.btBoxShape;
import com.badlogic.gdx.physics.bullet.collision.btCollisionShape;
import com.badlogic.gdx.physics.bullet.dynamics.btDynamicsWorld;
import com.badlogic.gdx.physics.bullet.dynamics.btRigidBody;

import static com.badlogic.gdx.Gdx.input;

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
    private Vector3 rf;;

    //Variables
    private float s;
    private float w;
    private float h;


    public Player(Model model, btDynamicsWorld world) {

        p = new Vector3();
        v = new Vector3();
        s = 3;
        cameraPos = new Vector3();
        ri = new Vector3();
        rf = new Vector3();

        instance = new ModelInstance(model);
        instance.transform.setToTranslation(0, 5, 10);

        BoundingBox box = new BoundingBox();
        w = instance.calculateBoundingBox(box).getWidth();
        h = instance.calculateBoundingBox(box).getHeight();

        hitbox = new btBoxShape(new Vector3(w/2, h/2, w/2));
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
        if (input.isKeyPressed(Input.Keys.S)) {
            p.x -= direction.x;
            p.z -= direction.z;
        }
        if (input.isKeyPressed(Input.Keys.D)) {
            p.x -= direction.z;
            p.z += direction.x;
        }

            p.nor().scl(s);

            v.set(body.getLinearVelocity());
            if (input.isKeyJustPressed(Input.Keys.SPACE)) jump();
            v.set(p.x, v.y, p.z);
            body.setLinearVelocity(v);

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
                v.y = 6;
                return true;
            }
            return false;
        }

        public void jump() {
            body.getWorldTransform().getTranslation(ri);
            rf.set(ri);

            ri.y -= h/2-0.25f;
            rf.y -= h/2+0.1f;

            rayTest();
            if(!rcbCheck()) {
                ri.x += 0.45f;
                ri.z += 0.45f;
                rf.x += 0.45f;
                rf.z += 0.45f;
                rayTest();
                if(!rcbCheck()) {
                    ri.x -= 0.9f;
                    rf.x -= 0.9f;
                    rayTest();
                    if(!rcbCheck()) {
                        ri.z -= 0.9f;
                        rf.z -= 0.9f;
                        rayTest();
                        if(!rcbCheck()) {
                            ri.x += 0.9f;
                            rf.x += 0.9f;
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
