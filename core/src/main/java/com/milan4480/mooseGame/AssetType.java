package com.milan4480.mooseGame;

    public enum AssetType {
        DUMMY("Dummy.glb"),
        RIFLE("rifelv19_animatedv8exported.glb");

        public final String path;

        AssetType(String path) {
            this.path=path;
        }

    }
