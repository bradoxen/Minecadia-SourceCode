package org.infusedpvp.enchants.util;

import com.lunarclient.bukkitapi.LunarClientAPI;
import com.lunarclient.bukkitapi.nethandler.LCPacket;
import com.lunarclient.bukkitapi.nethandler.client.LCPacketTitle;
import com.lunarclient.bukkitapi.title.LCTitleBuilder;
import com.lunarclient.bukkitapi.title.TitleType;
import java.time.Duration;
import java.util.Collection;
import net.minecraft.server.v1_8_R3.IChatBaseComponent;
import net.minecraft.server.v1_8_R3.Packet;
import net.minecraft.server.v1_8_R3.PacketPlayOutTitle;
import net.minecraft.server.v1_8_R3.PlayerConnection;
import org.bukkit.Bukkit;
import org.bukkit.craftbukkit.v1_8_R3.entity.CraftPlayer;
import org.bukkit.entity.Player;
import org.infusedpvp.commons.utils.StringUtil;

public class Title {
  private final String title;
  
  private final String subtitle;
  
  private PacketPlayOutTitle titlePacket;
  
  private PacketPlayOutTitle subtitlePacket;
  
  private LCPacketTitle lcTitlePacket;
  
  private LCPacketTitle lcSubtitlePacket;
  
  private int fadeInTime;
  
  private int showTime;
  
  private int fadeOutTime;
  
  public Title(String title, String subtitle) {
    this.title = title;
    this.subtitle = subtitle;
    this.fadeInTime = 10;
    this.showTime = 60;
    this.fadeOutTime = 10;
  }
  
  public Title build() {
    if (this.title != null) {
      this.titlePacket = new PacketPlayOutTitle(PacketPlayOutTitle.EnumTitleAction.TITLE, IChatBaseComponent.ChatSerializer.a("{\"text\": \"" + StringUtil.color(this.title) + "\"}"), this.fadeInTime, this.showTime, this.fadeOutTime);
      this.lcTitlePacket = LCTitleBuilder.of(StringUtil.color(this.title), TitleType.TITLE).displayFor(Duration.ofSeconds((this.showTime / 20))).fadeInFor(Duration.ofSeconds((this.fadeInTime / 20))).displayFor(Duration.ofSeconds((this.fadeOutTime / 20))).build();
    } 
    if (this.subtitle != null) {
      this.subtitlePacket = new PacketPlayOutTitle(PacketPlayOutTitle.EnumTitleAction.SUBTITLE, IChatBaseComponent.ChatSerializer.a("{\"text\": \"" + StringUtil.color(this.subtitle) + "\"}"), this.fadeInTime, this.showTime, this.fadeOutTime);
      this.lcSubtitlePacket = LCTitleBuilder.of(StringUtil.color(this.subtitle), TitleType.SUBTITLE).displayFor(Duration.ofSeconds((this.showTime / 20))).fadeInFor(Duration.ofSeconds((this.fadeInTime / 20))).displayFor(Duration.ofSeconds((this.fadeOutTime / 20))).build();
    } 
    return this;
  }
  
  public void send(Player player) {
    LunarClientAPI lunarClientAPI = LunarClientAPI.getInstance();
    if (lunarClientAPI.isRunningLunarClient(player)) {
      if (this.lcTitlePacket != null)
        lunarClientAPI.sendPacket(player, this.lcTitlePacket);
      if (this.lcSubtitlePacket != null)
        lunarClientAPI.sendPacket(player, this.lcSubtitlePacket);
    } else {
      PlayerConnection playerConnection = (((CraftPlayer)player).getHandle()).playerConnection;
      if (this.titlePacket != null)
        playerConnection.sendPacket(this.titlePacket);
      if (this.subtitlePacket != null)
        playerConnection.sendPacket(this.subtitlePacket);
    } 
  }
  
  public void send(Collection<? extends Player> players) {
    players.forEach(this::send);
  }
  
  public void sendAll() {
    send(Bukkit.getOnlinePlayers());
  }
  
  public void clear(Player player) {
    PlayerConnection playerConnection = (((CraftPlayer)player).getHandle()).playerConnection;
    playerConnection.sendPacket(new PacketPlayOutTitle(PacketPlayOutTitle.EnumTitleAction.CLEAR, null));
  }
  
  public void reset(Player player) {
    PlayerConnection playerConnection = (((CraftPlayer)player).getHandle()).playerConnection;
    playerConnection.sendPacket(new PacketPlayOutTitle(PacketPlayOutTitle.EnumTitleAction.RESET, null));
  }
  
  public LCPacketTitle getLcTitlePacket() {
    return this.lcTitlePacket;
  }
  
  public void setLcTitlePacket(LCPacketTitle lcTitlePacket) {
    this.lcTitlePacket = lcTitlePacket;
  }
  
  public String getTitle() {
    return this.title;
  }
  
  public int getFadeInTime() {
    return this.fadeInTime;
  }
  
  public void setFadeInTime(int fadeInTime) {
    this.fadeInTime = fadeInTime;
  }
  
  public int getFadeOutTime() {
    return this.fadeOutTime;
  }
  
  public void setFadeOutTime(int fadeOutTime) {
    this.fadeOutTime = fadeOutTime;
  }
  
  public PacketPlayOutTitle getSubtitlePacket() {
    return this.subtitlePacket;
  }
  
  public void setSubtitlePacket(PacketPlayOutTitle subtitlePacket) {
    this.subtitlePacket = subtitlePacket;
  }
  
  public int getShowTime() {
    return this.showTime;
  }
  
  public void setShowTime(int showTime) {
    this.showTime = showTime;
  }
  
  public LCPacketTitle getLcSubtitlePacket() {
    return this.lcSubtitlePacket;
  }
  
  public void setLcSubtitlePacket(LCPacketTitle lcSubtitlePacket) {
    this.lcSubtitlePacket = lcSubtitlePacket;
  }
  
  public PacketPlayOutTitle getTitlePacket() {
    return this.titlePacket;
  }
  
  public void setTitlePacket(PacketPlayOutTitle titlePacket) {
    this.titlePacket = titlePacket;
  }
  
  public String getSubtitle() {
    return this.subtitle;
  }
}


/*
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.2.26
 */