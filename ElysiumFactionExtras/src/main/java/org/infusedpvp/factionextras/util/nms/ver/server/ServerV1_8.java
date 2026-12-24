package org.infusedpvp.factionextras.util.nms.ver.server;

import net.minecraft.server.v1_8_R3.MinecraftServer;
import org.infusedpvp.factionextras.util.nms.server.NMSServer;

public class ServerV1_8 implements NMSServer {
    public Object getHandle() {
        return MinecraftServer.getServer();
    }

    public Object getSessionService() {
        return MinecraftServer.getServer().aD();
    }
}