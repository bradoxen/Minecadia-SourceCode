package org.infusedpvp.rolls.menus;

import com.google.common.collect.Lists;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.UUID;

import lombok.Getter;
import lombok.Setter;
import org.bukkit.Bukkit;
import org.bukkit.DyeColor;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.InventoryCloseEvent;
import org.bukkit.event.inventory.InventoryType;
import org.bukkit.inventory.ItemStack;
import org.infusedpvp.commons.item.ItemBuilder;
import org.infusedpvp.commons.utils.PlayerUtils;
import org.infusedpvp.commons.utils.StringUtil;
import org.infusedpvp.commons.utils.inventory.ClickableItem;
import org.infusedpvp.commons.utils.inventory.InventoryListener;
import org.infusedpvp.commons.utils.inventory.SmartInventory;
import org.infusedpvp.commons.utils.inventory.content.InventoryContents;
import org.infusedpvp.commons.utils.inventory.content.InventoryProvider;
import org.infusedpvp.commons.utils.inventory.content.SlotPos;
import org.infusedpvp.lootmanager.struct.Reward;
import org.infusedpvp.lootmanager.utils.RewardUtils;
import org.infusedpvp.rolls.RollPlugin;
import org.infusedpvp.rolls.struct.RollType;
import org.infusedpvp.rolls.utils.Constants;

public class RollAnimationMenu implements InventoryProvider {

   @Getter
   private final Player player;
   private final int tickets;
   @Getter
   private final SmartInventory inventory;
   private final List<Reward> rewards;
   private final List<Reward> predetermined;
   private final HashMap<Integer, List<Reward>> displayingItems = new HashMap<>();
   @Setter
   @Getter
   private boolean finishedAnimation = true;
   private int ticks = 0;
   private float soundTick = 0.5F;

   private static final int TICK_ENDING_POINT = 75;

   public RollAnimationMenu(Player player, RollType type, int tickets) {
      this.player = player;
      this.tickets = tickets;
      this.predetermined = new ArrayList<>();
      this.rewards = RollPlugin.getInstance().getRewardManager().getRewardPool(type);

      // Pre-generate rewards
      for (int i = 0; i < tickets; ++i) {
         Reward finalReward = RewardUtils.getRandomReward(this.rewards);
         this.predetermined.add(finalReward);
         List<Reward> rewardRolls = new ArrayList<>();

         for (int x = 0; x < TICK_ENDING_POINT; ++x) {
            rewardRolls.add(RewardUtils.getRandomReward(this.rewards));
         }
         rewardRolls.add(finalReward);
         this.displayingItems.put(i, rewardRolls);
      }

      this.inventory = SmartInventory.builder()
              .provider(this)
              .id(UUID.randomUUID().toString())
              .type(InventoryType.CHEST)
              .title(StringUtil.color("&5Elysium Roll"))
              .size(3, 9)
              .listener(new InventoryListener<>(InventoryCloseEvent.class, event -> {
                 this.finishedAnimation = true;
                 this.predetermined.forEach(r -> r.handleGive(player));

                 List<String> announcements = RollPlugin.getInstance().getConfig().getStringList("announcement");
                 for (String msg : announcements) {
                    if (msg.contains("%rewards%")) {
                       List<String> rewardStrings = Lists.newArrayList();
                       for (Reward reward : this.predetermined) {
                          ItemStack stack = reward.getItemStack();
                          String name = stack.getItemMeta().hasDisplayName()
                                  ? stack.getItemMeta().getDisplayName()
                                  : stack.getType().name();
                          rewardStrings.add(stack.getAmount() == 1
                                  ? "&f* " + name
                                  : "&f* &f" + stack.getAmount() + "x " + name);
                       }

                       for (String rewardMsg : rewardStrings) {
                          Bukkit.getOnlinePlayers().forEach(target ->
                                  PlayerUtils.sendMessage(target, rewardMsg));
                       }
                    } else {
                       String formatted = msg
                               .replace("%player%", player.getName())
                               .replace("%tickets%", String.valueOf(this.tickets))
                               .replace("%type%", type == RollType.HEROIC ? "&5&lHEROIC " : "");
                       Bukkit.getOnlinePlayers().forEach(target ->
                               target.sendMessage(StringUtil.color(formatted)));
                    }
                 }
              }))
              .build();
   }

   @Override
   public void init(Player player, InventoryContents contents) {
      ItemBuilder gray = new ItemBuilder(Material.STAINED_GLASS_PANE).name(" ").durability(DyeColor.GRAY.getWoolData());
      contents.fill(ClickableItem.empty(gray));

      contents.set(0, ClickableItem.empty(Constants.POOL));
      contents.set(10, ClickableItem.empty(Constants.REWARD));
      contents.set(18, ClickableItem.empty(Constants.HOWTOPLAY));
      contents.set(17, ClickableItem.empty(new ItemBuilder(Constants.ROLL.clone())
              .name("&c&lSpin (&7" + this.tickets + " Tickets&c&l)")
              .lore("&7Insert a Roll Ticket to", "&7begin a spin.")));

      if (ticks >= TICK_ENDING_POINT) {
         PlayerUtils.playSound(player, Sound.ANVIL_LAND, 1.5F);
         new RollMenu(player, RollPlugin.getInstance().getInventoryManager()).getInventory().open(player);
         return;
      }

      for (int i = tickets; i < 3; ++i) {
         contents.set(SlotPos.of(1, 3 + i), ClickableItem.empty(Constants.redGlass));
      }

      for (int i = 0; i < tickets; ++i) {
         for (int colPos = 0; colPos < 3; ++colPos) {
            int itemIndex = (ticks + colPos) % displayingItems.get(i).size();
            ItemStack display = displayingItems.get(i).get(itemIndex).getItemStack();
            contents.set(SlotPos.of(colPos, 3 + i), ClickableItem.empty(display));
         }
      }
   }

   @Override
   public void update(Player player, InventoryContents contents) {
      if (ticks >= TICK_ENDING_POINT) return;

      int state = contents.property("state", 0);
      contents.setProperty("state", state + 1);

      if (state % (ticks / 14 + 1) == 0) {
         soundTick = Math.min(2.0F, soundTick + 0.02F);
         player.playSound(player.getLocation(), Sound.CHICKEN_EGG_POP, 1.0F, soundTick);
         ++ticks;
         init(player, contents);
      }
   }

}
