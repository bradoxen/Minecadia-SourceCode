package org.infusedpvp.expeditions.menu;

import java.util.Map;
import java.util.UUID;

import com.massivecraft.factions.util.CC;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.DyeColor;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.infusedpvp.commons.item.ItemBuilder;
import org.infusedpvp.commons.menu.button.Button;
import org.infusedpvp.commons.menu.button.ClickInformation;
import org.infusedpvp.commons.menu.type.chest.ChestMenu;
import org.infusedpvp.commons.utils.StringUtil;
import org.infusedpvp.expeditions.ExpeditionPlugin;
import org.infusedpvp.expeditions.struct.ExpeditionTier;
import org.infusedpvp.expeditions.struct.ExpeditionType;
import org.infusedpvp.expeditions.utils.ProgressBarUtils;
import org.infusedpvp.modules.ModulesPlugin;
import org.infusedpvp.modules.profiles.Profile;

public class ExpeditionBoatMenu {
  public void show(Player player) {
    Profile profile = ModulesPlugin.getInstance().getProfileManager().getProfile(player.getUniqueId());
    ChestMenu islandMenu = new ChestMenu("All Available Islands", 3);

    islandMenu.fillSides(Button.PLACEHOLDER);
    islandMenu.setButton(4, new ItemBuilder(Material.STAINED_GLASS_PANE).durability(DyeColor.WHITE.getWoolData()).name(ExpeditionType.UNCHARTED_ISLES.getDisplayName()).lore("").lore(StringUtil.formatLore(ExpeditionType.UNCHARTED_ISLES.getLore())).lore(""));

    int index = 10;

    ItemBuilder builder2 = new ItemBuilder(Material.DIAMOND).name(CC.translate("&f&k!&c&lE&6&lX&e&lO&a&lD&b&lU&d&lS&f&k!&r &7Private Island")).lore("&7", "&7&oA &f&oprivate &7&ogrinding spot unlocked by", "&7&opurchasing the &c&oexodus &7&orank on our store.", "", "&c&lBuffs:", " &c• &fImproved rare drop chances", " &c• &fIsland 6 loot table", " &c• &fNo combat zone", "", "&7There are &f0 &7adventurers here!");
    islandMenu.setButton(13, new Button(builder2, (player1, clickInformation) -> {
      if(!player.hasPermission("expeditions.exodus")) {
        player.sendMessage(ExpeditionPlugin.prefix("&cYou do not meet the rank requirement to warp here."));
        return;
      }

      player1.teleport(new Location(Bukkit.getWorld("exp_uncharted_isles_exodus"), 0.5, 102, 0.5));
      player.sendMessage(ExpeditionPlugin.prefix("&7You have entered the exodus world."));
    }));

    for (ExpeditionTier tier : ExpeditionTier.values()) {
      if (index == 13) {
        index = 14;
      }

      ItemBuilder builder = new ItemBuilder(Material.STAINED_GLASS_PANE).durability(tier.getColor().getWoolData()).name(tier.getChatColor() + tier.getFriendlyName()).lore("", "&7Level: &f" + Math.min(profile.getExpeditionLevels(), tier.getRequirementLevel()) + "&7/&f" + tier.getRequirementLevel(), "&7Progress: [" + ProgressBarUtils.getProgressBar(Math.min(profile.getExpeditionLevels(), tier.getRequirementLevel()), tier.getRequirementLevel(), 20, '|', ChatColor.GREEN, ChatColor.RED) + "&7]", "");

      if (tier.getChatColor() == ChatColor.LIGHT_PURPLE)
        builder.lore("&c&lWARNING", "&7PvP is enabled here!", "");

      builder.lore((profile.getExpeditionLevels() >= tier.getRequirementLevel()) ? "&a&lUNLOCKED" : "&c&lLOCKED");
      builder.lore("");
      builder.lore(StringUtil.format("&7There are &f{0} adventurers &7here!", getInExpeditionTier(tier)));

      islandMenu.setButton(index, new Button(builder, (player1, clickInformation) -> {
          if (profile.getExpeditionLevels() < tier.getRequirementLevel()) {
            player.sendMessage(ExpeditionPlugin.prefix("&cYou do not meet the level requirement to warp here."));
            return;
          }

          if(tier.getFriendlyName().endsWith("1") || tier.getFriendlyName().endsWith("2") || tier.getFriendlyName().endsWith("3") || tier.getFriendlyName().endsWith("4")) {
            player.sendMessage(ExpeditionPlugin.prefix("&cThese expedition levels are currently disabled."));
            return;
          }

          Location toTp = tier.getToGo();
          toTp.setWorld(Bukkit.getWorld(ExpeditionPlugin.getInstance().getExpeditionManager().getInExpeditions().get(player1.getUniqueId()).keySet().stream().findFirst().orElse(null)));

          ExpeditionPlugin.getInstance().getExpeditionManager().queueTeleport(player1, toTp);
          ExpeditionPlugin.getInstance().getExpeditionManager().setPlayerTier(player1, tier);
      }));

      index++;
    }

    islandMenu.setButton(22, new Button(new ItemBuilder(Material.ARROW).name("&bGo Back").lore("&7Go back to select", "&7a different expedition."), (player2, clickInformation1) -> new ExpeditionMainMenu().show(player2)));
    islandMenu.buildInventory();
    islandMenu.show(player);
  }
  
  public int getInExpeditionTier(ExpeditionTier tier) {
    int count = 0;

    for (Map.Entry<UUID, Map<String, String>> entry : ExpeditionPlugin.getInstance().getExpeditionManager().getInExpeditions().entrySet()) {
      for (String s : entry.getValue().values()) {
        if (ExpeditionTier.fromName(s) != tier)
          continue;

        count++;
      } 
    }

    return count;
  }
}