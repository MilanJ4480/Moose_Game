package com.milan4480.mooseGame;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.InputAdapter;
import com.badlogic.gdx.graphics.Camera;
import com.badlogic.gdx.graphics.PerspectiveCamera;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Vector3;

public class CameraManager {

    private PerspectiveCamera camera;
    private boolean thirdPerson;

    private float normFOV;
    private float scopeFOV;
    private float speedFOV;

    private float yaw;
    private float pitch;
    private float normSensitivity;
    private float scopeSensitivity;
    private float sensitivity;
    private float zoom;

    public CameraManager() {

        zoom = 2;
        thirdPerson = false;
        Gdx.input.setInputProcessor(new InputAdapter() {
            @Override
            public boolean scrolled(float amountX, float amountY) {
                if(thirdPerson) {
                    zoom += amountY*0.4f;
                    if(zoom>7) zoom = 6.9f;
                    else if(zoom<1) zoom =1.1f;
                }
                return true;
            }
        });

        camera = new PerspectiveCamera(70, Gdx.graphics.getWidth(), Gdx.graphics.getHeight());
        camera.position.set(0,0,30);
        camera.near = 0.1f;
        camera.far = 1000;
        camera.update();

        yaw = 0f;
        pitch = 0f;
        normSensitivity = 0.1f;
        scopeSensitivity = 0.025f;
        sensitivity = normSensitivity;

        normFOV = 70f;
        scopeFOV = 25f;
        speedFOV = 3.75f;
    }

    public void resize(int width, int height) {
        camera.viewportWidth = width;
        camera.viewportHeight = height;
        camera.update();
    }

    public Vector3 getDirection() {
        return camera.direction;
    }

    public Camera getCamera() {
        return camera;
    }

    public float getYaw() {
        return yaw;
    }
    public float getPitch() {
        return pitch;
    }

    public void FOV(float delta, float t, float speed) {
        camera.fieldOfView = MathUtils.lerp(normFOV, scopeFOV, t) + speed;
    }

    public void updateSensitivity(float t) {
        sensitivity = MathUtils.lerp(normSensitivity, scopeSensitivity, t);
    }

    public void move(float delta, float t, float speed, Vector3 playerPos) {
        if(Gdx.input.isKeyJustPressed(Input.Keys.F5)) thirdPerson = !thirdPerson;

        updateSensitivity(t);

        yaw -= Gdx.input.getDeltaX() * sensitivity;
        pitch -= Gdx.input.getDeltaY() * sensitivity;
        pitch = MathUtils.clamp(pitch, -89f, 89f);

        Vector3 pos = playerPos;
        camera.direction.set(0f, 0f, -1f).rotate(Vector3.X, pitch).rotate(Vector3.Y, yaw);

        if(thirdPerson) {
            pos.z -= zoom*camera.direction.z;
            pos.x -= zoom*camera.direction.x;
            pos.y -= zoom*camera.direction.y;
        }

        FOV(delta, t, speed);

        camera.position.set(pos.x, pos.y, pos.z);

        camera.up.set(Vector3.Y);
    }

    public void update() {
        camera.update();
    }

}
