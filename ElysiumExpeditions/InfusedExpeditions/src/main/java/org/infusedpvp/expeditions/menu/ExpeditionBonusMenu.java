package org.infusedpvp.expeditions.menu;

import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.infusedpvp.commons.item.ItemBuilder;
import org.infusedpvp.commons.menu.button.Button;
import org.infusedpvp.commons.menu.button.ClickInformation;
import org.infusedpvp.commons.menu.type.chest.ChestMenu;
import org.infusedpvp.expeditions.ExpeditionPlugin;
import org.infusedpvp.expeditions.struct.bonus.BonusType;
import org.infusedpvp.expeditions.struct.bonus.ExpeditionBonus;

public class ExpeditionBonusMenu {
  public void show(Player player) {
    ChestMenu bonusMenu = new ChestMenu("All Available Bonuses", 3);
    bonusMenu.fillSides(Button.PLACEHOLDER);
    for (ExpeditionBonus bonus : ExpeditionPlugin.getInstance().getExpeditionManager().getCurrentBonuses()) {
      Material i = (bonus.getType() == BonusType.EXTRA_REWARDS) ? Material.PAPER : Material.EXP_BOTTLE;
      bonusMenu.addButton(new ItemBuilder(i).name(bonus.getType().getDisplayName()).lore((bonus.isValid() ? ("  &7&o" + bonus.getType().getLore()) : ("  &7&o&m" + bonus.getType().getLore())).replace("{0}", Double.toString(bonus.getMulti()))));
    } 
    bonusMenu.setButton(22, new Button(new ItemBuilder(Material.ARROW).name("&bGo Back").lore("&7Go back to select", "&7an expedition."), (player2, clickInformation1) -> new ExpeditionMainMenu().show(player2)));
    bonusMenu.setRefresh(true);
    bonusMenu.buildInventory();
    bonusMenu.show(player);
  }
}


/*
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.2.26
 */