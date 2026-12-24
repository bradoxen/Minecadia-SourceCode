package org.infusedpvp.kits.menu;

import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.infusedpvp.commons.item.ItemBuilder;
import org.infusedpvp.commons.menu.Menu;
import org.infusedpvp.commons.menu.button.Button;
import org.infusedpvp.commons.menu.button.ClickInformation;
import org.infusedpvp.commons.menu.type.chest.ChestMenu;
import org.infusedpvp.kits.struct.KitData;
import org.infusedpvp.kits.struct.KitReward;

public class KitLootDeletionUI {
  private final KitData kitData;
  
  private final KitReward reward;
  
  private final Menu inventory;
  
  public KitLootDeletionUI(KitData kitData, KitReward reward) {
    this.kitData = kitData;
    this.reward = reward;
    this.inventory = new ChestMenu("Confirm Item Deletion: ", 3);
  }
  
  public void init(Player player) {
    ItemBuilder confirm = new ItemBuilder(Material.STAINED_GLASS);
    ItemBuilder deny = new ItemBuilder(Material.STAINED_GLASS);
    confirm.durability(5);
    confirm.name("&a&lConfirm Item Deletion");
    confirm.lore("");
    confirm.lore("&7Click here to &aconfirm &7the process.");
    deny.durability(14);
    deny.name("&c&lCancel Item Deletion");
    deny.lore("");
    deny.lore("&7Click here to &ccancel &7the process.");
    this.inventory.fillSides(Button.PLACEHOLDER);
    KitEditorUI menu = new KitEditorUI(this.kitData);
    this.inventory.setButton(11, new Button(confirm, (player1, clickInformation) -> {
            this.kitData.getInventory().remove(this.reward);
            menu.getInv().open(player);
          }));
    this.inventory.setButton(13, new ItemBuilder(this.reward.getItemStack()));
    this.inventory.setButton(15, new Button(deny, (player1, clickInformation) -> menu.getInv().open(player)));
    this.inventory.buildInventory();
    this.inventory.show(player);
  }
  
  public KitData getKitData() {
    return this.kitData;
  }
  
  public KitReward getReward() {
    return this.reward;
  }
  
  public Menu getInventory() {
    return this.inventory;
  }
}


/*
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.2.26
 */