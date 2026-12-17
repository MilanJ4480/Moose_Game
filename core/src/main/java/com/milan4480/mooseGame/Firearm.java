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
import net.mgsx.gltf.scene3d.scene.Scene;
import net.mgsx.gltf.scene3d.scene.SceneAsset;

import java.util.ArrayList;

import static com.badlogic.gdx.Gdx.input;

public class Firearm {

    //private ModelInstance rifle;
    private Scene rifleScene;
    private Model model;
    private btDynamicsWorld world;

    private ClosestRayResultCallback rcb;

    private float initialSpeed;
    private float a;
    private float k;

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


    public Firearm(Model model, SceneAsset rifleSceneAsset, btDynamicsWorld world, SceneRenderer sceneRenderer) {
        this.world = world;

        projectiles = new ArrayList<>();

        this.model = model;

        //rifle = new ModelInstance(rifleModel);
        //rifle.transform.setToTranslation(0, 0, 0);

        rifleScene = new Scene(rifleSceneAsset.scene);
        sceneRenderer.addScene(rifleScene);

        rcb = new ClosestRayResultCallback(Vector3.Zero, Vector3.Zero);

        initialSpeed = 850f;
        a = -250f;
        k = 0.00076f;

        distanceMultiplier = 0.25f;
        level = -0.05f;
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
        rifleScene.modelInstance.transform.getTranslation(b.end);
        b.instance.transform.setToTranslation(b.end);
        b.direction.set(newDirection);
        b.start.set(b.end);

        projectiles.add(b);
    }

    public void update(float delta, float pitch, float yaw, Vector3 playerPos, Vector3 newDirection) {
        rifleScene.modelInstance.transform.setToTranslation(playerPos.x + newDirection.x * distanceMultiplier, playerPos.y + newDirection.y * distanceMultiplier + level, playerPos.z + newDirection.z * distanceMultiplier);
        rifleScene.modelInstance.transform.rotate(Vector3.Y, yaw);
        rifleScene.modelInstance.transform.rotate(Vector3.X, pitch);

        System.out.println(projectiles.size());

        if(input.isButtonJustPressed(Input.Buttons.LEFT)) {
            addProjectile(newDirection);
        }

        for(int i=projectiles.size()-1; i>-1; i--) {
            updateProjectile(projectiles.get(i), delta);
        }
    }

    public void updateProjectile(Projectile b, float delta) {
            Vector3 direction = b.direction;
            Vector3 start = b.start;
            Vector3 end = b.end;

            b.speed -= k * b.speed * b.speed * delta;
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
        //batch.render(rifle, environment);
    }

    public void dispose() {
        rcb.dispose();
    }
}
