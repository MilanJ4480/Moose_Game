package com.milan4480.mooseGame;
import com.esotericsoftware.kryo.Kryo;
import com.esotericsoftware.kryonet.EndPoint;

public class Network {
    public static int TCP_PORT = 54555;
    public static int UDP_PORT = 54777;

    public static class PlayerData {
        public int id;
        public float x;
        public float y;
        public float z;
        public float f;
    }

    public static void register(EndPoint endPoint) {
        Kryo kryo = endPoint.getKryo();
        kryo.register(PlayerData.class);
    }
}
