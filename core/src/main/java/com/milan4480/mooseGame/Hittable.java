package com.milan4480.mooseGame;

import com.badlogic.gdx.math.Vector3;

public interface Hittable {
    void hit(Vector3 direction, float force);
}
