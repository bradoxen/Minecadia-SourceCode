package org.infusedpvp.enchants.util;

import java.util.Collection;
import net.minecraft.server.v1_8_R3.IChatBaseComponent;
import net.minecraft.server.v1_8_R3.Packet;
import net.minecraft.server.v1_8_R3.PacketListenerPlayOut;
import net.minecraft.server.v1_8_R3.PacketPlayOutChat;
import net.minecraft.server.v1_8_R3.PlayerConnection;
import org.bukkit.Bukkit;
import org.bukkit.craftbukkit.v1_8_R3.entity.CraftPlayer;
import org.bukkit.entity.Player;
import org.infusedpvp.commons.utils.StringUtil;

public class ActionBar {
  private final Packet<PacketListenerPlayOut> chatPacket;
  
  public ActionBar(String message) {
    this.chatPacket = new PacketPlayOutChat(IChatBaseComponent.ChatSerializer.a("{\"text\": \"" + StringUtil.color(message) + "\"}"), (byte)2);
  }
  
  public void send(Player player) {
    PlayerConnection playerConnection = (((CraftPlayer)player).getHandle()).playerConnection;
    playerConnection.sendPacket(this.chatPacket);
  }
  
  public void send(Collection<? extends Player> players) {
    players.forEach(this::send);
  }
  
  public void sendAll() {
    send(Bukkit.getOnlinePlayers());
  }
  
  public Packet<PacketListenerPlayOut> getChatPacket() {
    return this.chatPacket;
  }
}


/*
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.2.26
 */