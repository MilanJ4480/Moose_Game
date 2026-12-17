package com.milan4480.mooseGame;

    public enum AssetType {
        DUMMY("Dummy.glb"),
        RIFLE("Wincherstermodel70v2.glb");

        public final String path;

        AssetType(String path) {
            this.path=path;
        }

    }
