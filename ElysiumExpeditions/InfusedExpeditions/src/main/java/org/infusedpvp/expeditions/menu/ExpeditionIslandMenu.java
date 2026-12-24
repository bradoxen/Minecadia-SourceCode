package org.infusedpvp.expeditions.menu;

import org.bukkit.DyeColor;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.infusedpvp.commons.item.ItemBuilder;
import org.infusedpvp.commons.menu.button.Button;
import org.infusedpvp.commons.menu.button.ClickInformation;
import org.infusedpvp.commons.menu.type.chest.ChestMenu;
import org.infusedpvp.commons.utils.StringUtil;
import org.infusedpvp.expeditions.struct.ExpeditionTier;
import org.infusedpvp.expeditions.struct.ExpeditionType;

public class ExpeditionIslandMenu {
  public void show(Player player) {
    ChestMenu islandMenu = new ChestMenu("All Available Islands", 3);

    islandMenu.fillSides(Button.PLACEHOLDER);
    islandMenu.setButton(4, new ItemBuilder(Material.STAINED_GLASS_PANE).durability(DyeColor.WHITE.getWoolData()).name(ExpeditionType.UNCHARTED_ISLES.getDisplayName()).lore("").lore(StringUtil.formatLore(ExpeditionType.UNCHARTED_ISLES.getLore())).lore(""));
    
    int index = 10;

    for (ExpeditionTier tier : ExpeditionTier.values()) {
      if (index == 13)
        index = 14;

      ItemBuilder builder = new ItemBuilder(Material.STAINED_GLASS_PANE).durability(tier.getColor().getWoolData()).name(tier.getChatColor() + tier.getFriendlyName());

      builder.lore("");
      builder.lore("&f&o&nLeft click&7&o this glass pane to");
      builder.lore("&7&oshow information for all of");
      builder.lore("&7&othe creatures for this island tier.");
      builder.lore("");
      builder.lore("&f&o&nRight click&7&o this glass pane to");
      builder.lore("&7&oshow all the possible rewards you can get");
      builder.lore("&7&ofor defeating the mythical creatures.");
      builder.lore("");

      islandMenu.setButton(index, new Button(builder, (player1, clickInformation) -> {
              if (clickInformation.getClickType().isLeftClick()) {
                new ExpeditionMobMenu(tier).show(player1);
              } else {
                new ExpeditionRewardMenu(tier).show(player1);
              } 
            }));
      index++;
    }

    islandMenu.setButton(22, new Button(new ItemBuilder(Material.ARROW).name("&bGo Back").lore("&7Go back to select", "&7a different expedition."), (player2, clickInformation1) -> new ExpeditionMainMenu().show(player2)));
    islandMenu.buildInventory();
    islandMenu.show(player);
  }
}


/*
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.2.26
 */