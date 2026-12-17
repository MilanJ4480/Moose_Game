package com.milan4480.mooseGame;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Camera;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Cubemap;
import com.badlogic.gdx.graphics.Texture;
import net.mgsx.gltf.scene3d.attributes.PBRCubemapAttribute;
import net.mgsx.gltf.scene3d.attributes.PBRTextureAttribute;
import net.mgsx.gltf.scene3d.lights.DirectionalLightEx;
import net.mgsx.gltf.scene3d.scene.Scene;
import net.mgsx.gltf.scene3d.scene.SceneManager;
import net.mgsx.gltf.scene3d.utils.IBLBuilder;

public class SceneRenderer {

    private SceneManager sceneManager;

    private Cubemap diffuseMap;
    private Cubemap specularMap;
    private Texture brdfLUT;

    public SceneRenderer(Camera camera) {
        sceneManager = new SceneManager();

        sceneManager.setCamera(camera);

        DirectionalLightEx lightSource = new DirectionalLightEx();
        lightSource.direction.set(-1f, -0.88f, -0.2f).nor();
        lightSource.color.set(Color.WHITE);
        sceneManager.environment.add(lightSource);

        IBLBuilder ibl = IBLBuilder.createOutdoor((lightSource));
        diffuseMap = ibl.buildIrradianceMap(256);
        specularMap = ibl.buildRadianceMap(10);
        ibl.dispose();

        brdfLUT = new Texture(Gdx.files.classpath("net/mgsx/gltf/shaders/brdfLUT.png"));

        sceneManager.setAmbientLight(1f);
        sceneManager.environment.set(new PBRTextureAttribute(PBRTextureAttribute.BRDFLUTTexture, brdfLUT));
        sceneManager.environment.set(PBRCubemapAttribute.createSpecularEnv(specularMap));
        sceneManager.environment.set(PBRCubemapAttribute.createDiffuseEnv(diffuseMap));
    }

    public void addScene(Scene scene) {
        sceneManager.addScene(scene);
    }

    public void render(float delta) {
        sceneManager.update(delta);
        sceneManager.render();
    }

    public void dispose() {
        sceneManager.dispose();
        diffuseMap.dispose();
        specularMap.dispose();
        brdfLUT.dispose();
    }
}
