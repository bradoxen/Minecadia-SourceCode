package org.infusedpvp.modules.commands;

import co.aikar.commands.BaseCommand;
import co.aikar.commands.annotation.CommandAlias;
import co.aikar.commands.annotation.CommandPermission;
import co.aikar.commands.annotation.Default;
import java.util.LinkedList;
import java.util.List;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.infusedpvp.commons.runnable.RunnableBuilder;
import org.infusedpvp.commons.utils.StringUtil;

@CommandAlias("lore")
@CommandPermission("command.lore")
public class LoreCommand extends BaseCommand {
  @Default
  public void onLore(Player player, String[] args) {
    LoreAction action;
    int index;
    ItemStack item = player.getItemInHand();
    ItemMeta meta = item.getItemMeta();
    if (meta == null && (meta = Bukkit.getItemFactory().getItemMeta(item.getType())) == null) {
      player.sendMessage(StringUtil.color("&cYou must be holding a valid item."));
      return;
    } 
    if (args.length < 1) {
      player.sendMessage(StringUtil.color("&cUsage: /lore <add;set;delete;clear> (line;text) (text)"));
      return;
    } 
    List<String> lore = meta.getLore();
    if (lore == null)
      lore = new LinkedList<>(); 
    try {
      action = LoreAction.valueOf(args[0].toUpperCase());
    } catch (IllegalArgumentException notEnum) {
      player.sendMessage(StringUtil.color("&cUsage: /lore <add;set;delete;clear> (line;text) (text)"));
      return;
    } 
    switch (action) {
      case ADD:
        if (args.length < 2) {
          player.sendMessage(StringUtil.color("&cUsage: /lore <add;set;delete;clear> (line;text) (text)"));
          return;
        } 
        lore.add(joinArgs(1, args));
        break;
      case DELETE:
        switch (args.length) {
          case 1:
            if (lore.size() < 1) {
              player.sendMessage(StringUtil.color("&cNothing to delete. :("));
              return;
            } 
            lore.remove(lore.size() - 1);
            break;
          case 2:
            try {
              index = Integer.parseInt(args[1]) - 1;
            } catch (Exception e) {
              player.sendMessage(StringUtil.color("&cUsage: /lore <add;set;delete;clear> (line;text) (text)"));
              return;
            } 
            if (lore.size() <= index || index < 0) {
              player.sendMessage(StringUtil.color("&cInvalid line number."));
              return;
            } 
            lore.remove(index);
            break;
        } 
        return;
      case SET:
        if (args.length < 3) {
          player.sendMessage(StringUtil.color("&cUsage: /lore <add;set;delete;clear> (line;text) (text)"));
          return;
        } 
        try {
          index = Integer.parseInt(args[1]) - 1;
        } catch (Exception e) {
          player.sendMessage(StringUtil.color("&cUsage: /lore <add;set;delete;clear> (line;text) (text)"));
          return;
        } 
        if (lore.size() <= index || index < 0) {
          player.sendMessage(StringUtil.color("&cInvalid line number."));
          return;
        } 
        lore.set(index, joinArgs(2, args));
        break;
      case INSERT:
        if (args.length < 3) {
          player.sendMessage(StringUtil.color("&cUsage: /lore <add;set;delete;clear> (line;text) (text)"));
          return;
        } 
        try {
          index = Integer.parseInt(args[1]) - 1;
        } catch (Exception e2) {
          player.sendMessage(StringUtil.color("&cUsage: /lore <add;set;delete;clear> (line;text) (text)"));
          return;
        } 
        if (lore.size() <= index || index < 0) {
          player.sendMessage(StringUtil.color("&cInvalid line number."));
          return;
        } 
        lore.add(index, joinArgs(2, args));
        break;
      case CLEAR:
        if (args.length != 1) {
          player.sendMessage(StringUtil.color("&cUsage: /lore <add;set;delete;clear> (line;text) (text)"));
          return;
        } 
        lore.clear();
        break;
    } 
    meta.setLore(lore);
    item.setItemMeta(meta);
    RunnableBuilder.bind(() -> {
          player.updateInventory();
          player.sendMessage(StringUtil.color("&aSuccessfully edit the lore of your current item."));
        }).runSync();
  }
  
  private static String joinArgs(int first, String... args) {
    if (first > args.length)
      return ""; 
    StringBuilder sb = new StringBuilder();
    for (int i = first; i <= args.length - 1; i++)
      sb.append(" ").append(StringUtil.color(args[i])); 
    return sb.substring(1);
  }
  
  private enum LoreAction {
    ADD, DELETE, SET, INSERT, CLEAR
  }
}


/*
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.2.26
 */