package com.milan4480.mooseGame;

import com.badlogic.gdx.Input;
import com.badlogic.gdx.graphics.g3d.Environment;
import com.badlogic.gdx.graphics.g3d.Model;
import com.badlogic.gdx.graphics.g3d.ModelBatch;
import com.badlogic.gdx.graphics.g3d.ModelInstance;
import com.badlogic.gdx.graphics.g3d.model.Node;
import com.badlogic.gdx.graphics.g3d.utils.AnimationController;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Matrix4;
import com.badlogic.gdx.math.Quaternion;
import com.badlogic.gdx.math.Vector3;
import com.badlogic.gdx.physics.bullet.collision.ClosestRayResultCallback;
import com.badlogic.gdx.physics.bullet.dynamics.btDynamicsWorld;
import net.mgsx.gltf.scene3d.scene.Scene;
import net.mgsx.gltf.scene3d.scene.SceneAsset;

import java.util.ArrayList;

import static com.badlogic.gdx.Gdx.input;

public class Firearm {

    private Scene rifleScene;
    private Model model;
    private Node muzzle;

    private btDynamicsWorld world;

    private ClosestRayResultCallback rcb;

    private Vector3 direction;
    private Vector3 hipPos;
    private Vector3 adsPos;
    private Vector3 offsetPos;

    private Matrix4 combined;

    private Quaternion hipRotation;
    private Quaternion adsRotation;
    private Quaternion offsetRotation;


    private float initialSpeed;
    private float k;
    private float g;

    private float distanceMultiplier;

    private float t;
    private float inADSSpeed;
    private float outADSSpeed;
    private float cyclePoint;

    private boolean loaded;
    private boolean cycling;

    private ArrayList<Projectile> projectiles;

    public static class Projectile {
        public Vector3 start;
        public Vector3 end;
        public Vector3 velocity;
        public ModelInstance instance;
    }


    public Firearm(Model model, SceneAsset rifleSceneAsset, btDynamicsWorld world, SceneRenderer sceneRenderer) {
        this.world = world;

        projectiles = new ArrayList<>();

        this.model = model;

        rifleScene = new Scene(rifleSceneAsset.scene);
        sceneRenderer.addScene(rifleScene);
        muzzle = rifleScene.modelInstance.getNode("Muzzle");

        rcb = new ClosestRayResultCallback(Vector3.Zero, Vector3.Zero);

        direction = new Vector3();
        hipPos = new Vector3().set(0.25f, -0.05f, 0f);
        adsPos = new Vector3().set(0f, -0.027f, -0.25f);
        offsetPos = new Vector3();

        combined = new Matrix4();

        hipRotation = new Quaternion().setFromAxis(Vector3.Y, 5f);
        adsRotation = new Quaternion().setFromAxis(Vector3.Y, 0f);
        offsetRotation = new Quaternion();

        initialSpeed = 850f;
        k = 0.00076f;
        g = -10;

        t = 0f;
        inADSSpeed = 1.25f;
        outADSSpeed = 2f;

        cyclePoint = 0.75f;

        distanceMultiplier = 0.25f;

        loaded = false;
        cycling = false;
    }

    public float getT() {
        return t;
    }

    public void rayTest(Vector3 start, Vector3 end) {
        rcb.setCollisionObject(null);
        rcb.setClosestHitFraction(1f);
        rcb.setRayFromWorld(start);
        rcb.setRayToWorld(end);
        world.rayTest(start, end, rcb);
    }

    public void addProjectile(Vector3 newDirection) {
        rifleScene.modelInstance.calculateTransforms();
        combined.set(rifleScene.modelInstance.transform).mul(muzzle.globalTransform);

        Projectile b = new Projectile();

        b.instance = new ModelInstance(model);

        b.end = new Vector3();
        b.start = new Vector3();
        b.velocity = new Vector3();

        b.velocity.set(newDirection).nor().scl(initialSpeed);

        combined.getTranslation(b.end);
        b.instance.transform.setToTranslation(b.end);
        b.start.set(b.end);

        projectiles.add(b);
    }

    public void update(float delta, float pitch, float yaw, Vector3 playerPos, Vector3 newDirection) {
        rifleScene.modelInstance.transform.setToTranslation(playerPos.x + newDirection.x * distanceMultiplier, playerPos.y + newDirection.y * distanceMultiplier, playerPos.z + newDirection.z * distanceMultiplier);
        rifleScene.modelInstance.transform.rotate(Vector3.Y, yaw);
        rifleScene.modelInstance.transform.rotate(Vector3.X, pitch);

        adsAnimation(delta);

        System.out.println(projectiles.size());

        if(input.isButtonJustPressed(Input.Buttons.LEFT) && loaded) {
            addProjectile(newDirection);
            rifleScene.animationController.animate("Fire_Recoil", 1, 1f, new AnimationController.AnimationListener() {
                @Override
                public void onEnd(AnimationController.AnimationDesc animation) {
                    loaded = false;
                    rifleScene.animationController.animate("Idle", 1, 1f, null, 0.2f);
                }
                @Override
                public void onLoop(AnimationController.AnimationDesc animation) {
                }
            }, 0.2f);
        }

        if(input.isKeyJustPressed(Input.Keys.R) && !loaded && !cycling) {
            cycling = true;
            rifleScene.animationController.animate("Bolt_Cycle", 1, 1f, new AnimationController.AnimationListener() {
                @Override
                public void onEnd(AnimationController.AnimationDesc animation) {
                    loaded = true;
                    cycling = false;
                    rifleScene.animationController.animate("Idle", 1, 1f, null, 0.2f);
                }
                @Override
                public void onLoop(AnimationController.AnimationDesc animation) {
                }
            }, 0.2f);
        }

        for(int i=projectiles.size()-1; i>-1; i--) {
            updateProjectile(projectiles.get(i), delta);
        }
    }

    public void updateProjectile(Projectile b, float delta) {
            Vector3 start = b.start;
            Vector3 end = b.end;

            b.velocity.scl(1 - k * b.velocity.len() * delta);
            b.velocity.y += g * delta;


            start.set(end);
            end.mulAdd(b.velocity, delta);
            b.instance.transform.setToTranslation(end);
            b.instance.transform.scale(0.1f, 0.1f, 0.1f);
            if(b.velocity.len()<=100) {
                projectiles.remove(b);
            }
            else hit(b);
    }

    public void hit(Projectile b) {
        rayTest(b.start, b.end);
        if(rcb.hasHit()) {
            Object target = rcb.getCollisionObject().userData;
            if(target instanceof Hittable) {
                direction.set(b.velocity.nor());
                ((Hittable) target).hit(direction, 4);
            }
            projectiles.remove(b);
        }
    }

    public void adsAnimation(float delta) {
        if (cycling && t>=cyclePoint && input.isButtonPressed(Input.Buttons.RIGHT)) {
                t -= delta * inADSSpeed;
                t = MathUtils.clamp(t, cyclePoint, 1f);
        }
        else {
            if (input.isButtonPressed(Input.Buttons.RIGHT)) {
                t += delta * inADSSpeed;
            } else {
                t -= delta * outADSSpeed;
            }
            t = MathUtils.clamp(t, 0f, 1f);
        }

        offsetRotation.set(hipRotation).slerp(adsRotation, t);
        rifleScene.modelInstance.transform.rotate(offsetRotation);

        offsetPos.set(hipPos).lerp(adsPos, t);
        rifleScene.modelInstance.transform.translate(offsetPos);

    }

    public void render(ModelBatch batch, Environment environment) {
        for(int i=0; i<projectiles.size(); i++) {
            batch.render(projectiles.get(i).instance);
        }
    }

    public void dispose() {
        rcb.dispose();
    }
}
