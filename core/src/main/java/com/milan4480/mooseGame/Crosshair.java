package com.milan4480.mooseGame;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;

public class Crosshair {
    private ShapeRenderer shape;

    public Crosshair() {
        shape = new ShapeRenderer();
    }

    public void resizeCrosshair(float width, float height) {
        shape.getProjectionMatrix().setToOrtho2D(0, 0, width, height);
        shape.updateMatrices();
    }

    public void render() {
        int x = Gdx.graphics.getWidth()/2;
        int y = Gdx.graphics.getHeight()/2;

        Gdx.gl.glDisable(GL20.GL_DEPTH_TEST);
        shape.begin(ShapeRenderer.ShapeType.Filled);
        shape.setColor(Color.WHITE);
        shape.rect(x-10, y-1, 20, 2);
        shape.rect(x-1, y-10, 2, 20);
        shape.end();
        Gdx.gl.glEnable(GL20.GL_DEPTH_TEST);

    }

    public void dispose() {
        shape.dispose();
    }
}
