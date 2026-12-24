package org.infusedpvp.rolls.menus;

import java.util.Iterator;
import java.util.List;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.infusedpvp.commons.item.ItemBuilder;
import org.infusedpvp.commons.menu.button.Button;
import org.infusedpvp.commons.runnable.RunnableBuilder;
import org.infusedpvp.lootmanager.struct.Reward;
import org.infusedpvp.rolls.RollPlugin;
import org.infusedpvp.rolls.struct.RollType;

public class RollPreviewMenu {
   public void buildMenu(Player player, RollType type) {
      org.infusedpvp.commons.menu.type.paginated.PaginatedMenu paginatedMenu = new org.infusedpvp.commons.menu.type.paginated.PaginatedMenu("&5&lElysium &7Roll&7", 6, 28);
      paginatedMenu.fillSides(Button.PLACEHOLDER);
      List<Reward> rewards = type.getLootTable().getActiveTable().getRewards();
      Iterator var5 = rewards.iterator();

      while(var5.hasNext()) {
         Reward reward = (Reward)var5.next();
         paginatedMenu.addButton(this.getItem(reward));
      }

      paginatedMenu.setCloseCallback((menu, player1) -> this.onClose(player1));
      paginatedMenu.setRefresh(true);
      paginatedMenu.buildInventory();
      paginatedMenu.show(player);
   }

   private Button getItem(Reward reward) {
      ItemBuilder builder = (new ItemBuilder(reward.getItemStack().clone())).lore(new String[]{"", "&fChance: &b??.??%", "&fAmount: &b" + (reward.getMax() == reward.getMin() ? reward.getMin() : reward.getMin() + "&f - &b" + reward.getMax()), ""});
      return new Button(builder, (player, information) -> {
         if (player.isOp()) {
            player.getInventory().addItem(new ItemStack[]{reward.getItemStack()});
         }

      });
   }

   public void onClose(Player player) {
      RunnableBuilder.bind(() -> (new RollMenu(player, RollPlugin.getInstance().getInventoryManager())).getInventory().open(player)).runSyncLater(2L);
   }
}
