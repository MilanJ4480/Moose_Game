package com.milan4480.mooseGame;

    public enum AssetType {
        DUMMY("Dummy.glb"),
        RIFLE("rifelv16_animatedv2.glb");

        public final String path;

        AssetType(String path) {
            this.path=path;
        }

    }
