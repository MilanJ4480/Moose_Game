package com.milan4480.mooseGame;

import com.badlogic.gdx.assets.AssetManager;
import com.badlogic.gdx.graphics.g3d.Model;
import net.mgsx.gltf.loaders.glb.GLBAssetLoader;
import net.mgsx.gltf.scene3d.scene.SceneAsset;

public class Assets {

    private AssetManager assets;

    public Assets() {
        assets = new AssetManager();

        assets.setLoader(SceneAsset.class, ".glb", new GLBAssetLoader());

        load();

        assets.finishLoading();
    }

    public void load() {
        assets.load("Dummy.glb", SceneAsset.class);
    }

    public Model getModel(AssetType type) {
        return assets.get(type.path, SceneAsset.class).scene.model;
    }

    public void dispose() {
        assets.dispose();
    }

}
