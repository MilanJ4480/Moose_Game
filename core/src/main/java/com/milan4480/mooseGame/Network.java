package com.milan4480.mooseGame;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.math.Vector3;
import com.esotericsoftware.kryo.Kryo;
import com.esotericsoftware.kryonet.*;

import java.io.IOException;
import java.util.concurrent.ConcurrentLinkedQueue;

public class Network {
    public static int TCP_PORT = 54555;
    public static int UDP_PORT = 54777;

    private boolean host;
    private String ip;
    private Server server;
    private Client client;

    private Network.PlayerData state;
    private float sendTimer;
    private Vector3 netV;

    private ConcurrentLinkedQueue<PlayerData> incoming = new ConcurrentLinkedQueue<>();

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

    public Network(boolean host, String ip) {
        this.ip = ip;
        this.host = host;
        if(host) {
            server = new Server();
            Network.register(server);
            server.start();
            try {
                server.bind(Network.TCP_PORT, Network.UDP_PORT);
            } catch (IOException exception) {
                Gdx.app.error("server", "bind failed", exception);
            }
            server.addListener(new Listener() {
                public void connected(Connection c) {
                    /*Gdx.app.log("server", "client connected" + c.getID());*/
                }
                public void received(Connection c, Object o) {
                    if (o instanceof Network.PlayerData) {
                        Network.PlayerData s = (Network.PlayerData) o;
                        s.id = c.getID();
                        server.sendToAllExceptUDP(c.getID(), s);
                        //Gdx.app.log("server", c.getID() + " at " + s.x + ", " + s.y + ", " + s.z);
                    }
                }
            });
        }

        client = new Client();
        Network.register(client);
        client.start();

        client.addListener(new Listener(){
            public void received(Connection c, Object o) {
                if (o instanceof Network.PlayerData) {
                    incoming.add((Network.PlayerData) o);
                }
            }
        });

        try{
            client.connect(5000, ip, Network.TCP_PORT, Network.UDP_PORT);
        }
        catch (IOException exception){
            Gdx.app.error("client", "connect failed", exception);
        }

        state = new Network.PlayerData();
        sendTimer = 0f;
    }

    public PlayerData getIncoming() {
        return incoming.poll();
    }

    public void update(float delta, Vector3 playerPos) {
        sendTimer += delta;
        if(sendTimer >= 0.05f){
            sendTimer = 0f;
            netV = playerPos;
            state.x = netV.x;
            state.y = netV.y;
            state.z = netV.z;
            state.f = 0f;
            if(client.isConnected()) client.sendUDP(state);
        }
    }

    public void dispose() {
        client.stop();
        if (server !=null) server.stop();
    }
}
