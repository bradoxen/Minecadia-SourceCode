package org.infusedpvp.rolls.menus.OLD;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.InventoryCloseEvent;
import org.bukkit.inventory.ItemStack;
import org.infusedpvp.commons.item.ItemBuilder;
import org.infusedpvp.commons.runnable.RunnableBuilder;
import org.infusedpvp.commons.utils.StringUtil;
import org.infusedpvp.commons.utils.inventory.ClickableItem;
import org.infusedpvp.lootmanager.struct.Reward;
import org.infusedpvp.rolls.RollPlugin;
import org.infusedpvp.rolls.menus.PaginatedMenu;
import org.infusedpvp.rolls.menus.RollMenu;
import org.infusedpvp.rolls.struct.RollType;

public class RollPreviewMenu extends PaginatedMenu {
   public RollPreviewMenu(RollType type) {
      super(StringUtil.color("&5&lElysium &7Rewards"), 100, new ArrayList());
      List<Reward> rewards = RollPlugin.getInstance().getRewardManager().getRewardPool(type);
      Iterator var3 = rewards.iterator();

      while(var3.hasNext()) {
         Reward reward = (Reward)var3.next();
         this.getButtons().add(this.getItem(reward));
      }

   }

   private ClickableItem getItem(Reward reward) {
      ItemBuilder builder = (new ItemBuilder(reward.getItemStack().clone())).lore(new String[]{"", "&fChance: &b??.??%", "&fAmount: &b" + (reward.getMax() == reward.getMin() ? reward.getMin() : reward.getMin() + "&f - &b" + reward.getMax()), ""});
      return ClickableItem.of(builder, (event) -> {
         if (event.getWhoClicked().isOp()) {
            event.getWhoClicked().getInventory().addItem(new ItemStack[]{reward.getItemStack()});
         }

      });
   }

   public void onClose(Player player, InventoryCloseEvent event) {
      RunnableBuilder.bind(() -> {
         (new RollMenu(player, RollPlugin.getInstance().getInventoryManager())).getInventory().open(player);
      }).runSyncLater(2L);
   }
}
