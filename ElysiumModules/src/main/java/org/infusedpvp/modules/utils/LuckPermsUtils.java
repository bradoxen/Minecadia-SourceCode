package org.infusedpvp.modules.utils;

import java.util.Objects;
import net.luckperms.api.LuckPerms;
import net.luckperms.api.model.group.Group;
import net.luckperms.api.model.user.User;
import org.bukkit.Bukkit;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.plugin.RegisteredServiceProvider;

public class LuckPermsUtils {
  public static LuckPerms api;
  
  public static void init() {
    RegisteredServiceProvider<LuckPerms> provider = Bukkit.getServicesManager().getRegistration(LuckPerms.class);
    if (provider != null) {
      api = provider.getProvider();
    } else {
      Bukkit.getLogger().info("Could not hook into LuckPerms!");
    } 
  }
  
  public static String getGroupOfUser(Player player) {
    return Objects.requireNonNull(api.getUserManager().getUser(player.getUniqueId())).getPrimaryGroup();
  }
  
  public static void addPermission(Player player, String permission) {
    Bukkit.dispatchCommand(Bukkit.getConsoleSender(), "lp user " + player.getName() + " permission set " + permission);
  }
  
  public static void addRank(Player player, String rank) {
    Bukkit.dispatchCommand(Bukkit.getConsoleSender(), "lp user " + player.getName() + " group add " + rank);
  }
  
  public static int getWeight(String string) {
    return Objects.requireNonNull(api.getGroupManager().getGroup(string)).getWeight().getAsInt();
  }
  
  public static int getPlayerWeight(Player player) {
    return Objects.requireNonNull(api.getGroupManager().getGroup(getGroupOfUser(player))).getWeight().getAsInt();
  }
  
  public static LuckPerms getAPI() {
    return api;
  }
}


/*
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.2.26
 */