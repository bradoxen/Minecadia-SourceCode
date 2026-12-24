package org.infusedpvp.lootbags.menus;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.infusedpvp.commons.item.ItemBuilder;
import org.infusedpvp.commons.menu.button.Button;
import org.infusedpvp.commons.menu.button.ClickInformation;
import org.infusedpvp.commons.menu.type.paginated.PaginatedMenu;
import org.infusedpvp.lootbags.struct.LootBag;
import org.infusedpvp.lootmanager.struct.Reward;

public class LootBagPreviewMenu {
  private final LootBag lootBag;
  
  private final PaginatedMenu inventory;
  
  public LootBagPreviewMenu(LootBag lootBag) {
    this.lootBag = lootBag;
    this.inventory = new PaginatedMenu(lootBag.getDisplayName() + " &7Rewards (" + lootBag.getRewards().size() + "&7)", 6, 28);
  }
  
  public void show(Player player) {
    this.inventory.fillSides(Button.PLACEHOLDER);
    List<Reward> rewards = (List<Reward>)new ArrayList(this.lootBag.getRewards()).stream().sorted(Comparator.comparing(Reward::getChance)).collect(Collectors.toList());
    for (Reward reward : rewards) {
      ItemBuilder builder = new ItemBuilder(reward.getItemStack());
      this.inventory.addButton(new Button(builder, (player1, clickInformation) -> {
              if (!player.hasPermission("infused.admin"))
                return; 
              player.getInventory().addItem(reward.getItemStack());
            }));
    } 
    this.inventory.buildInventory();
    this.inventory.show(player);
  }
  
  public PaginatedMenu getInventory() {
    return this.inventory;
  }
}


/*
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.2.26
 */