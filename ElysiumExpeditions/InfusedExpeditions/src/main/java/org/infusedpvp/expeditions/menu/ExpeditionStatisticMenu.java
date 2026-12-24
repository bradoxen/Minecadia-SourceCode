package org.infusedpvp.expeditions.menu;

import org.bukkit.ChatColor;
import org.bukkit.DyeColor;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.infusedpvp.commons.item.ItemBuilder;
import org.infusedpvp.commons.menu.button.Button;
import org.infusedpvp.commons.menu.button.ClickInformation;
import org.infusedpvp.commons.menu.type.paginated.PaginatedMenu;
import org.infusedpvp.expeditions.utils.ProgressBarUtils;
import org.infusedpvp.modules.ModulesPlugin;
import org.infusedpvp.modules.profiles.Profile;

public class ExpeditionStatisticMenu {
  public void show(Player player) {
    Profile profile = ModulesPlugin.getInstance().getProfileManager().getProfile(player.getUniqueId());
    PaginatedMenu subLevels = new PaginatedMenu("All Available Levels", 5, 21);

    subLevels.fillSides(Button.PLACEHOLDER);

    for (int i = 1; i < 101; i++) {
      boolean toColor = (profile.getExpeditionLevels() > i);
      int formatterForXP = i * 125;
      subLevels.addButton(new ItemBuilder(Material.STAINED_GLASS_PANE).durability(toColor ? DyeColor.GREEN.getWoolData() : DyeColor.RED.getWoolData()).name("&b&lLevel " + i).lore("", "&f&lXP: &7" + (toColor ? formatterForXP : profile.getExpeditionXP()) + "&f/&7" + (i * 125), "&f&lProgress: &7[" + ProgressBarUtils.getProgressBar(toColor ? (i * 125) : profile.getExpeditionXP(), i * 125, 10, '|', ChatColor.GREEN, ChatColor.RED) + "&7]", "", "&f&lRewards", "&f • &cNone", "", toColor ? "&a&lUNLOCKED" : "&c&lLOCKED"));
    }

    subLevels.setButton(40, new Button(new ItemBuilder(Material.ARROW).name("&bGo Back").lore("&7Go back to select", "&7a different expedition."), (player2, clickInformation1) -> new ExpeditionMainMenu().show(player2)));
    subLevels.buildInventory();
    subLevels.show(player);
  }
}


/*
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.2.26
 */