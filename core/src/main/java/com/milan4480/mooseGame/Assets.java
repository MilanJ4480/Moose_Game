package com.milan4480.mooseGame;

import com.badlogic.gdx.assets.AssetManager;
import com.badlogic.gdx.graphics.g3d.Model;
import net.mgsx.gltf.loaders.glb.GLBAssetLoader;
import net.mgsx.gltf.scene3d.scene.SceneAsset;

import static com.milan4480.mooseGame.AssetType.DUMMY;
import static com.milan4480.mooseGame.AssetType.RIFLE;

public class Assets {

    private AssetManager assets;

    public Assets() {
        assets = new AssetManager();

        assets.setLoader(SceneAsset.class, ".glb", new GLBAssetLoader());

        load();

        assets.finishLoading();
    }

    private void load() {
        assets.load(DUMMY.path, SceneAsset.class);
        assets.load(RIFLE.path, SceneAsset.class);
    }

    public SceneAsset getSceneAsset(AssetType type) {
        return assets.get(type.path, SceneAsset.class);
    }

    public Model getModel(AssetType type) {
        return assets.get(type.path, SceneAsset.class).scene.model;
    }

    public void dispose() {
        assets.dispose();
    }

}
