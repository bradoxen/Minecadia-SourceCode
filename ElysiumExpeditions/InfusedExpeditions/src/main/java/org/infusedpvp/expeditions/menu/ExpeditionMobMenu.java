package org.infusedpvp.expeditions.menu;

import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.infusedpvp.commons.item.ItemBuilder;
import org.infusedpvp.commons.menu.button.Button;
import org.infusedpvp.commons.menu.button.ClickInformation;
import org.infusedpvp.commons.menu.type.chest.ChestMenu;
import org.infusedpvp.expeditions.ExpeditionPlugin;
import org.infusedpvp.expeditions.struct.ExpeditionTier;
import org.infusedpvp.expeditions.struct.mobs.ExpeditionMob;

public class ExpeditionMobMenu {
  private final ExpeditionTier tier;
  
  public ExpeditionMobMenu(ExpeditionTier tier) {
    this.tier = tier;
  }
  
  public void show(Player player) {
    ChestMenu menu = new ChestMenu("All Available Creatures", 3);
    menu.fillSides(Button.PLACEHOLDER);

    menu.setButton(4, new ItemBuilder(Material.STAINED_GLASS_PANE).durability(this.tier.getColor().getWoolData()).name(this.tier.getChatColor() + this.tier.getFriendlyName()).lore("").lore("&7Expedition: &a&lUncharted Isles", ""));
    for (ExpeditionMob mob : ExpeditionPlugin.getInstance().getExpeditionMobManager().filterMobsForTier(this.tier))
      menu.setButton(mob.getSlot(), new Button(mob.getSecondBuilder(), (player1, clickInformation) -> new ExpeditionRewardMenu(this.tier).show(player1))); 
    menu.setButton(22, new Button(new ItemBuilder(Material.ARROW).name("&bGo Back").lore("&7Go back to select", "&7a different island tier."), (player2, clickInformation1) -> new ExpeditionIslandMenu().show(player)));
    menu.buildInventory();
    menu.show(player);
  }
}


/*
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.2.26
 */