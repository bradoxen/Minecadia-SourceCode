package org.infusedpvp.bins.commands;

import co.aikar.commands.BaseCommand;
import co.aikar.commands.annotation.CommandAlias;
import co.aikar.commands.annotation.CommandCompletion;
import co.aikar.commands.annotation.CommandPermission;
import co.aikar.commands.annotation.Default;
import co.aikar.commands.annotation.Subcommand;
import co.aikar.commands.bukkit.contexts.OnlinePlayer;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.infusedpvp.bins.BinPlugin;
import org.infusedpvp.bins.menus.CollectionListMenu;
import org.infusedpvp.bins.menus.CollectionSearchMenu;
import org.infusedpvp.bins.struct.CollectionItem;
import org.infusedpvp.bins.struct.CollectionType;
import org.infusedpvp.commons.utils.Cooldown;
import org.infusedpvp.commons.utils.SerializedItemStack;

@CommandAlias("claim|collection|collect|collectionbin|claimbin")
public class ClaimCommand extends BaseCommand {
  private final BinPlugin plugin;
  
  private final Map<UUID, Cooldown> cooldownMap = new HashMap<>();
  
  public ClaimCommand(BinPlugin plugin) {
    this.plugin = plugin;
  }
  
  @Default
  public void onClaim(Player player) {
    new CollectionListMenu(this.plugin).getInventory().open(player);
  }
  
  @CommandCompletion("@players @bins")
  @Subcommand("add")
  @CommandPermission("infused.admin")
  public void onAdd(Player player, OnlinePlayer targetPlayer, @Default("GIFT") CollectionType type) {
    ItemStack is = player.getItemInHand();
    if (is == null || is.getType().equals(Material.AIR)) {
      player.sendMessage(BinPlugin.prefix("&cInvalid Item!"));
      return;
    } 
    this.plugin.getBinManager().addItem(targetPlayer.getPlayer(), new CollectionItem(type, System.currentTimeMillis(), new SerializedItemStack(is).get()));
    player.sendMessage(BinPlugin.prefix("You have added an item to &f{0}'s {1}&7 Bin!"));
  }
  
  @Subcommand("search")
  public void onSearch(Player player, String name) {
    Cooldown cooldown = this.cooldownMap.get(player.getUniqueId());
    if (cooldown != null && !cooldown.isOver()) {
      player.sendMessage(BinPlugin.prefix("&cYou are on cooldown for this command!"));
      return;
    } 
    this.cooldownMap.put(player.getUniqueId(), new Cooldown(30L));
    String lowerCaseName = name.toLowerCase();
    List<CollectionItem> playerItems = BinPlugin.getInstance().getBinManager().getUuidListMap().get(player.getUniqueId());
    List<CollectionItem> collectionItemList = playerItems.stream()
      .filter(item -> {
          if (item == null || item.getItem() == null || item.getItem().getItemMeta() == null)
            return false; 
          String displayName = item.getItem().getItemMeta().getDisplayName();
          return (displayName != null && displayName.toLowerCase().contains(lowerCaseName));
        }).collect(Collectors.toList());
    if (collectionItemList.isEmpty()) {
      player.sendMessage(BinPlugin.prefix("&cThere were no items found under that query!"));
      return;
    } 
    new CollectionSearchMenu(player, collectionItemList).getInventory().open(player);
  }
}


/*
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.2.26
 */