package org.infusedpvp.modules.utils;

import java.lang.reflect.Method;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.TimeUnit;
import java.util.logging.Level;
import net.jodah.expiringmap.ExpiringMap;
import net.md_5.bungee.api.ChatColor;
import net.md_5.bungee.api.chat.BaseComponent;
import net.md_5.bungee.api.chat.ClickEvent;
import net.md_5.bungee.api.chat.ComponentBuilder;
import net.md_5.bungee.api.chat.HoverEvent;
import net.md_5.bungee.api.chat.TextComponent;
import org.apache.commons.lang.StringUtils;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.infusedpvp.commons.utils.StringUtil;
import org.infusedpvp.modules.menus.InvseeMenu;

public class BragUtils {
  public static Map<UUID, InvseeMenu> getBragInventories() {
    return bragInventories;
  }
  
  private static final Map<UUID, InvseeMenu> bragInventories = ExpiringMap.builder().expiration(60L, TimeUnit.SECONDS).build();
  
  public static BaseComponent[] formatMessage(ComponentBuilder builder, Player player, String message) {
    return formatMessage(builder, player, message, null, null);
  }
  
  public static BaseComponent[] formatMessage(ComponentBuilder builder, Player player, String message, ClickEvent runCommand, HoverEvent suggestCommand) {
    if (builder == null)
      builder = new ComponentBuilder(""); 
    ChatColor chatColor = ChatColor.RESET;
    if (message.length() >= 2 && message.startsWith("§") && ChatColor.getByChar(message.charAt(1)) != null)
      chatColor = ChatColor.getByChar(message.charAt(1)); 
    if (StringUtils.containsIgnoreCase(message, "[item]") || StringUtils.containsIgnoreCase(message, "[inventory]") || StringUtils.containsIgnoreCase(message, "[brag]") || StringUtils.containsIgnoreCase(message, "[inv]") || StringUtils.containsIgnoreCase(message, "[trophy]")) {
      boolean didItem = false;
      boolean didBrag = false;
      String[] split2 = message.split("\\s+");
      for (String string : split2) {
        String toCheck = StringUtil.strip(string);
        if (toCheck.equalsIgnoreCase("[item]") && !didItem) {
          formatItem(builder, player.getItemInHand());
          didItem = true;
        } else if ((toCheck.equalsIgnoreCase("[inventory]") || toCheck.equalsIgnoreCase("[brag]") || toCheck.equalsIgnoreCase("[inv]")) && !didBrag) {
          formatBrag(builder, player);
          didBrag = true;
        } else {
          builder.append(string).color(chatColor);
          if (runCommand != null)
            builder.event(runCommand); 
          if (suggestCommand != null)
            builder.event(suggestCommand); 
          builder.append(" ", ComponentBuilder.FormatRetention.NONE);
        } 
      } 
    } else {
      if (player.hasPermission("group.staff"))
        message = StringUtil.color(message); 
      builder.append(message.trim(), ComponentBuilder.FormatRetention.ALL).color(chatColor);
      if (runCommand != null)
        builder.event(runCommand); 
      if (suggestCommand != null)
        builder.event(suggestCommand); 
    } 
    return builder.create();
  }
  
  public static void formatItem(ComponentBuilder builder, ItemStack itemStack) {
    String itemName, itemFormat;
    if (itemStack.hasItemMeta() && itemStack.getItemMeta().hasDisplayName()) {
      itemName = itemStack.getItemMeta().getDisplayName();
    } else {
      itemName = ItemUtil.getDisplayName(itemStack);
    } 
    if (itemStack.getAmount() == 1) {
      itemFormat = StringUtil.format(StringUtil.color("&8&l»&r {0} &8&l«"), itemName);
    } else {
      itemFormat = StringUtil.format(StringUtil.color("&8&l»&r {0} &7&l&o(x{1}) &8&l«"), itemName, itemStack.getAmount());
    } 
    BaseComponent[] hoverItem = { new TextComponent(convertItemStackToJson(itemStack)) };
    builder.append(itemFormat);
    builder.event(new HoverEvent(HoverEvent.Action.SHOW_ITEM, hoverItem));
    builder.append(" ", ComponentBuilder.FormatRetention.NONE);
  }
  
  public static void formatBrag(ComponentBuilder builder, Player player) {
    builder.append(StringUtil.format(StringUtil.color("&8&l» &d&l{0}'s Inventory &8&l«"), player.getName()));
    builder.event(new HoverEvent(HoverEvent.Action.SHOW_TEXT, new ComponentBuilder("Click to view " + player.getName() + "'s inventory.").color(ChatColor.YELLOW).create()));
    builder.event(new ClickEvent(ClickEvent.Action.RUN_COMMAND, "/brag " + player.getName()));
    builder.append(" ", ComponentBuilder.FormatRetention.NONE);
    bragInventories.putIfAbsent(player.getUniqueId(), new InvseeMenu(player));
  }
  
  public static String convertItemStackToJson(ItemStack itemStack) {
    Object itemAsJsonObject;
    Class<?> craftItemStackClazz = ReflectionUtil.getOBCClass("inventory.CraftItemStack");
    Method asNMSCopyMethod = ReflectionUtil.getMethod(craftItemStackClazz, "asNMSCopy", ItemStack.class);
    Class<?> nmsItemStackClazz = ReflectionUtil.getNMSClass("ItemStack");
    Class<?> nbtTagCompoundClazz = ReflectionUtil.getNMSClass("NBTTagCompound");
    Method saveNmsItemStackMethod = ReflectionUtil.getMethod(nmsItemStackClazz, "save", nbtTagCompoundClazz);
    try {
      Object nmsNbtTagCompoundObj = nbtTagCompoundClazz.newInstance();
      Object nmsItemStackObj = asNMSCopyMethod.invoke(null, itemStack);
      itemAsJsonObject = saveNmsItemStackMethod.invoke(nmsItemStackObj, nmsNbtTagCompoundObj);
    } catch (Throwable t) {
      Bukkit.getLogger().log(Level.SEVERE, "failed to serialize itemstack to nms item", t);
      return null;
    } 
    return itemAsJsonObject.toString();
  }
}


/*
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.2.26
 */