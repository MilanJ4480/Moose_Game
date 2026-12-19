package com.milan4480.mooseGame;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.math.Vector3;

public class HUD {

    private SpriteBatch batch;
    private ShapeRenderer shapeRenderer;

    private OrthographicCamera camera;

    private float staminaX;
    private float staminaY;
    private float staminaWidth;
    private float staminaHeight;
    private float staminaBarX;
    private float staminaBarY;
    private float staminaBarWidth;
    private float staminaBarHeight;

    private float maxStamina;

    public HUD(float width, float height, float maxStamina) {
        camera = new OrthographicCamera();
        batch = new SpriteBatch();
        shapeRenderer = new ShapeRenderer();

        camera.setToOrtho(false, width, height);

        float s = 16;

        staminaX = s;
        staminaY = s;
        staminaWidth = staminaX*8;
        staminaHeight = staminaWidth/2;

        staminaBarX = staminaX+staminaX/2; //24
        staminaBarY = staminaY+staminaY/2; //24
        staminaBarWidth = staminaWidth-staminaX/2;
        staminaBarHeight = staminaHeight-staminaY/2;

        this.maxStamina = maxStamina;

        resize(camera.viewportWidth, camera.viewportHeight);

    }

    public void resize(float width, float height) {
        camera.setToOrtho(false, width, height);
        camera.update();
        shapeRenderer.setProjectionMatrix(camera.combined);
        batch.setProjectionMatrix(camera.combined);
        staminaX = 20;
        staminaY = 20;
    }

    public void render(float stamina) {
        shapeRenderer.setProjectionMatrix(camera.combined);


        shapeRenderer.begin(ShapeRenderer.ShapeType.Filled);
        shapeRenderer.setColor(Color.GRAY);
        shapeRenderer.rect(staminaX, staminaY, staminaWidth, staminaHeight);
        shapeRenderer.setColor(Color.ORANGE);
        shapeRenderer.rect(staminaBarX, staminaBarY, staminaBarWidth * (stamina/maxStamina), staminaBarHeight);
        shapeRenderer.end();


    }

    public void dispose() {
        batch.dispose();
        shapeRenderer.dispose();
    }


}
