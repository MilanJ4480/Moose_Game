package com.milan4480.mooseGame;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;

public class HUD {

    SpriteBatch batch;
    ShapeRenderer shapeRenderer;

    OrthographicCamera camera;

    float staminaX;
    float staminaY;
    float staminaWidth;
    float staminaHeight;

    public HUD() {
        camera = new OrthographicCamera();
        batch = new SpriteBatch();
        shapeRenderer = new ShapeRenderer();

        staminaX = 0;
        staminaY = 0;
        staminaWidth=200;
        staminaHeight=staminaWidth/10;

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

    public void render() {
        shapeRenderer.setProjectionMatrix(camera.combined);
        shapeRenderer.begin(ShapeRenderer.ShapeType.Filled);
        shapeRenderer.setColor(Color.DARK_GRAY);
        shapeRenderer.rect(0, 0, 1, 1);                  // (x, y) is the bottom-left corner
        shapeRenderer.setColor(Color.ORANGE);
        shapeRenderer.rect(1, 1, 1 * 1, 1);       // fill portion
        shapeRenderer.end();
    }

    public void dispose() {
        batch.dispose();
        shapeRenderer.dispose();
    }


}
