package com.milan4480.mooseGame;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.graphics.g3d.Environment;
import com.badlogic.gdx.graphics.g3d.ModelBatch;
import com.badlogic.gdx.graphics.g3d.ModelInstance;
import com.badlogic.gdx.graphics.g3d.model.Node;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Matrix4;
import com.badlogic.gdx.math.Quaternion;
import com.badlogic.gdx.math.Vector3;
import com.badlogic.gdx.math.collision.BoundingBox;
import com.badlogic.gdx.physics.bullet.Bullet;
import com.badlogic.gdx.physics.bullet.collision.*;
import com.badlogic.gdx.physics.bullet.dynamics.btDynamicsWorld;
import com.badlogic.gdx.physics.bullet.dynamics.btPoint2PointConstraint;
import com.badlogic.gdx.physics.bullet.dynamics.btRigidBody;
import net.mgsx.gltf.loaders.glb.GLBLoader;
import net.mgsx.gltf.scene3d.scene.SceneAsset;

import java.util.ArrayList;

public class Dummy {

    private SceneAsset dumdum;

    private btDynamicsWorld world;

    private ModelInstance instance;

    private Quaternion armQ;
    private Quaternion armQNormal;

    private float time;

    private ArrayList<Node> nodes;
    private ArrayList<btCollisionShape> shapes;
    private ArrayList<btRigidBody.btRigidBodyConstructionInfo> infos;
    private ArrayList<btRigidBody> bodies;
    private ArrayList<Vector3> centres;
    private ArrayList<btPoint2PointConstraint> constraints;
    private ArrayList<Vector3> normPosition;
    private ArrayList<Quaternion> normRotation;

    private Vector3 worldPos;
    private Vector3 half;
    private Vector3 scale;
    private Vector3 limbScale;
    private Vector3 vector;
    private Vector3 velocity;

    private Matrix4 combined;
    private Quaternion worldRotation;
    private Matrix4 bodyTransform;
    private Matrix4 worldToModel;
    private Quaternion modelRotation;

    private btRigidBody torsoBody;
    private Node torsoNode;

    private boolean ragdoll;

    private btCollisionShape normShape;
    private btRigidBody.btRigidBodyConstructionInfo normInfo;
    private btRigidBody normBody;



    public Dummy(btDynamicsWorld world) {
        ragdoll = false;

        nodes = new ArrayList();
        shapes = new ArrayList<>();
        infos = new ArrayList<>();
        bodies = new ArrayList<>();
        centres = new ArrayList<>();
        constraints = new ArrayList<>();
        normPosition = new ArrayList<>();
        normRotation = new ArrayList<>();

        half = new Vector3();
        scale = new Vector3();
        vector = new Vector3();
        combined = new Matrix4();
        worldPos = new Vector3();
        worldRotation = new Quaternion();
        bodyTransform = new Matrix4();
        worldToModel = new Matrix4();
        modelRotation = new Quaternion();
        limbScale = new Vector3();
        velocity = new Vector3();


        this.world = world;

        dumdum = new GLBLoader().load(Gdx.files.internal("Dummy.glb"));

        instance = new ModelInstance(dumdum.scene.model);
        instance.transform.setToTranslation(0, 20, 0);

        nodes.add(instance.getNode("head"));
        nodes.add(instance.getNode("arm.1"));
        nodes.add(instance.getNode("arm.2"));
        nodes.add(instance.getNode("leg.1"));
        nodes.add(instance.getNode("leg.2"));
        nodes.add(instance.getNode("Body"));
        instance.calculateTransforms();
        for(Node n : nodes) {
            addBulletPhysics(1f,1f,n,instance);
        }
        addNormBulletPhysics(1f,1f,instance);

        addJoints();
        pose();

        for(int i=0; i<nodes.size()-1; i++) {
            normPosition.add(new Vector3(nodes.get(i).translation));
            normRotation.add(new Quaternion(nodes.get(i).rotation));
        }

        /*nodes.add(instance.getNode("Body"));
        instance.calculateTransforms();
        addBulletPhysics(1f,1f,nodes.get(nodes.size()-1), instance);*/

        //addBulletPhysics(1f,1f,instance);



        //armQNormal = new Quaternion(nodes.get(1).rotation);
        //armQ = new Quaternion();
        //instance.calculateTransforms();

        printNodes(instance.nodes, "");



    }

    public void addJoints() {
        torsoBody = bodies.get(bodies.size()-1);
        torsoNode = nodes.get(bodies.size()-1);

        torsoNode.globalTransform.getScale(scale);

        Vector3 torsoCentre = new Vector3(centres.get(centres.size()-1));
        Vector3 torsoOrigin = torsoNode.globalTransform.getTranslation(new Vector3());
        torsoCentre.add(torsoOrigin);

        for (int i=0; i < nodes.size()-1; i++) {
            Node limb = nodes.get(i);

            limb.globalTransform.getScale(scale);
            Vector3 limbPivot = new Vector3(centres.get(i)).scl(scale).scl(-1);

            Vector3 torsoPivot = limb.globalTransform.getTranslation(new Vector3()).sub(torsoCentre);

            btPoint2PointConstraint c = new btPoint2PointConstraint(bodies.get(i), torsoBody, limbPivot, torsoPivot);
            //world.addConstraint(c, true);
            constraints.add(c);
        }
    }

    public void addNormBulletPhysics(float mass, float friction, ModelInstance inst) {
        BoundingBox box = new BoundingBox();
        float w = inst.calculateBoundingBox(box).getWidth();
        float h = inst.calculateBoundingBox(box).getHeight();
        normShape = new btCapsuleShape(w/2, h-w);
        normInfo = new btRigidBody.btRigidBodyConstructionInfo(mass, null, normShape, Vector3.Zero);
        normBody = new btRigidBody(normInfo);
        normBody.setActivationState(Collision.DISABLE_DEACTIVATION);
        normBody.setAngularVelocity(Vector3.Zero);
        normBody.setFriction(friction);
        normBody.setWorldTransform(inst.transform);

        world.addRigidBody(normBody);
    }

    public void addBulletPhysics(float mass, float friction, Node inst, ModelInstance instance) {

        BoundingBox box = new BoundingBox();
        inst.calculateBoundingBox(box, false);

        centres.add(new Vector3());
        box.getCenter(centres.get(centres.size()-1));

        box.getDimensions(half);
        half.scl(0.5f);

        inst.globalTransform.getScale(scale);
        half.scl(scale);

        btBoxShape shape = new btBoxShape(half);
        shapes.add(shape);

        if(mass>0) {
            Vector3 inertia = new Vector3();
            shape.calculateLocalInertia(mass, inertia);
            infos.add(new btRigidBody.btRigidBodyConstructionInfo(mass, null, shape, inertia));
        }
        else {
            infos.add(new btRigidBody.btRigidBodyConstructionInfo(mass, null, shape, Vector3.Zero));
        }
        btRigidBody body = new btRigidBody(infos.get(infos.size()-1));
        if(mass==0) {
            body.setCollisionFlags(body.getCollisionFlags() | btCollisionObject.CollisionFlags.CF_KINEMATIC_OBJECT);
        }
        body.setActivationState(Collision.DISABLE_DEACTIVATION);
        body.setAngularVelocity(Vector3.Zero);
        body.setFriction(friction);


        bodies.add(body);
        /*if(mass==0) {
            world.addRigidBody(body,2,0);
        }
        else {
            world.addRigidBody(body);
        }*/
    }

    public void disposeBulletPhysics() {
        for(btPoint2PointConstraint c : constraints) {
            world.removeConstraint(c);
            c.dispose();
        }
        while(!bodies.isEmpty()) {
            if(ragdoll) world.removeRigidBody(bodies.get(0));
            bodies.remove(0).dispose();
            infos.remove(0).dispose();
            shapes.remove(0).dispose();
        }
    }

    public void disposeNormBulletPhysics() {
        if(!ragdoll) world.removeRigidBody(normBody);
        normBody.dispose();
        normInfo.dispose();
        normShape.dispose();
    }

    public void printNodes(Iterable<Node> nodes, String indent) {
        for (Node node : nodes) {
            Gdx.app.log("node", indent + node.id);
            printNodes(node.getChildren(), indent + "  ");
        }
    }

    public void ragdoll() {
        torsoBody.getWorldTransform(instance.transform);
        instance.transform.translate(-torsoNode.translation.x,-torsoNode.translation.y, -torsoNode.translation.z);

        worldToModel.set(instance.transform).inv();
        instance.transform.getRotation(modelRotation, true);
        torsoNode.globalTransform.getScale(scale);

        for(int i=0; i<nodes.size()-1; i++) {
            Node limb = nodes.get(i);
            bodies.get(i).getWorldTransform(bodyTransform);
            bodyTransform.getTranslation(worldPos);
            bodyTransform.getRotation(worldRotation, true);

            limb.globalTransform.getScale(limbScale);
            vector.set(centres.get(i)).scl(limbScale.scl(-1));
            worldRotation.transform(vector);
            vector.add(worldPos);

            vector.mul(worldToModel);
            vector.sub(torsoNode.translation);
            vector.scl(1f / scale.x, 1f / scale.y, 1f / scale.z);
            limb.translation.set(vector);

            limb.rotation.set(modelRotation).conjugate().mul(worldRotation);
        }
    }

    public void pose() {
        for(int i=0; i<nodes.size(); i++) {
            combined.set(instance.transform).mul(nodes.get(i).globalTransform);
            worldPos.set(centres.get(i)).mul(combined);
            combined.getRotation(worldRotation, true);
            bodyTransform.set(worldPos, worldRotation);
            bodies.get(i).setWorldTransform(bodyTransform);
        }
    }

    public void setRagdoll() {
        velocity.set(normBody.getLinearVelocity());
        world.removeRigidBody(normBody);
        pose();
        for(int i=0; i<nodes.size(); i++) {
            bodies.get(i).setLinearVelocity(velocity);
            world.addRigidBody(bodies.get(i));
        }
        for(int i=0; i<nodes.size()-1; i++) {
            world.addConstraint(constraints.get(i), true);
        }
    }

    public void setNorm() {
        velocity.set(torsoBody.getLinearVelocity());
        torsoBody.getWorldTransform(bodyTransform);
        bodyTransform.getTranslation(worldPos);
        worldPos.y += 0.25f;
        bodyTransform.idt().setTranslation(worldPos);
        normBody.setWorldTransform(bodyTransform);
        instance.transform.getTranslation(worldPos);

        for(int i=0; i<nodes.size()-1; i++) {
            world.removeConstraint(constraints.get(i));
        }
        world.removeRigidBody(torsoBody);
        for(int i=0; i<nodes.size(); i++) {
            world.removeRigidBody(bodies.get(i));
        }
        for(int i=0; i<nodes.size()-1; i++) {
            nodes.get(i).translation.set(normPosition.get(i));
            nodes.get(i).rotation.set(normRotation.get(i));
        }
        normBody.setLinearVelocity(Vector3.Zero);
        normBody.setLinearVelocity(velocity);
        world.addRigidBody(normBody);
    }

    public void update(float delta) {
        time+=delta;

        if(Gdx.input.isKeyJustPressed(Input.Keys.R)) {
            ragdoll = !ragdoll;
            if(ragdoll) setRagdoll();
            else setNorm();
        }

        if(ragdoll) ragdoll();
        instance.calculateTransforms();

        //armQ.setFromAxis(1,0,0, MathUtils.sin(time * 3f) * 45f);
        //nodes.get(1).rotation.set(armQNormal).mul(armQ);
        //instance.calculateTransforms();
    }

    public void render(ModelBatch batch, Environment environment) {
        if(!ragdoll) {
            normBody.getWorldTransform(instance.transform);
            //Vector3 v = nodes.get(nodes.size() - 1).translation;
            //instance.transform.translate(-v.x, -v.y, -v.z);
        }
        batch.render(instance, environment);
    }

    public void dispose(){
        disposeBulletPhysics();
        disposeNormBulletPhysics();
        dumdum.dispose();
    }
}
