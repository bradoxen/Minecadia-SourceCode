package org.infusedpvp.rolls.menus;

import java.util.*;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;

import lombok.Getter;
import org.bukkit.*;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryCloseEvent;
import org.bukkit.inventory.*;
import org.infusedpvp.commons.item.ItemBuilder;
import org.infusedpvp.commons.utils.PlayerUtils;
import org.infusedpvp.commons.utils.StringUtil;
import org.infusedpvp.commons.utils.inventory.*;
import org.infusedpvp.commons.utils.inventory.content.*;
import org.infusedpvp.lootmanager.LootManagerPlugin;
import org.infusedpvp.lootmanager.struct.Reward;
import org.infusedpvp.lootmanager.utils.RewardUtils;
import org.infusedpvp.rolls.RollPlugin;
import org.infusedpvp.rolls.struct.RollType;
import org.infusedpvp.rolls.utils.Constants;
import org.infusedpvp.rolls.utils.DropUtils;

public class RollMenu implements InventoryProvider, Listener {

   @Getter
   private final SmartInventory inventory;
   private final Player player;
   private final InventoryManager inventoryManager;

   private InventoryContents contents;
   private Optional<Integer> newRollValue = Optional.empty();
   private boolean isHeroic = false;
   private boolean isTransitioning = false;

   public RollMenu(Player player, InventoryManager inventoryManager) {
      this.player = player;
      this.inventoryManager = inventoryManager;

      this.inventory = SmartInventory.builder()
              .id(UUID.randomUUID().toString())
              .provider(this)
              .manager(inventoryManager)
              .title(StringUtil.color("&5Elysium Roll"))
              .size(3, 9)
              .listener(new InventoryListener<>(InventoryCloseEvent.class, event -> {
                 int tickets = getTicketsInserted(event.getInventory());
                 if (!isTransitioning && tickets > 0) {
                    player.getInventory().addItem(isHeroic
                            ? RollType.HEROIC.build(false, tickets)
                            : RollType.NORMAL.build(false, tickets));
                 }
              }))
              .build();

      Bukkit.getPluginManager().registerEvents(this, RollPlugin.getInstance());
      PlayerUtils.playSound(player, Sound.BAT_TAKEOFF, 1.25F);
   }

   @Override
   public void init(Player player, InventoryContents contents) {
      this.contents = contents;

      ItemStack grayPane = new ItemBuilder(Material.STAINED_GLASS_PANE)
              .name(" ")
              .data(DyeColor.GRAY.getWoolData());

      ItemStack whitePane = new ItemBuilder(Material.STAINED_GLASS_PANE)
              .name(" ");

      contents.fill(ClickableItem.empty(grayPane));

      // Pool preview button
      contents.set(0, ClickableItem.of(Constants.POOL, event -> {
         if (event.isRightClick()) {
            //new RollPreviewMenu().buildMenu(player, RollType.HEROIC);
         } else {
            new RollPreviewMenu().buildMenu(player, RollType.NORMAL);
         }
      }));

      contents.set(10, ClickableItem.empty(Constants.REWARD));
      contents.set(18, ClickableItem.empty(Constants.HOWTOPLAY));

      // Roll all button
      contents.set(16, ClickableItem.of(Constants.ROLLALL, event -> handleRollAll(event.isRightClick())));

      // Decorative white panes
      for (int row = 0; row < 3; ++row) {
         for (int col = 3; col < 6; ++col) {
            if (row != 1) contents.set(row, col, ClickableItem.empty(whitePane));
         }
      }

      int ticketsInserted = newRollValue.orElseGet(() -> getTicketsInserted(contents));
      newRollValue = Optional.empty();

      if (ticketsInserted <= 0) {
         for (int i = 0; i < 3; ++i)
            contents.set(12 + i, ClickableItem.empty(Constants.redGlass));
         contents.set(17, ClickableItem.empty(Constants.ROLL));
      } else {
         if (isHeroic) {
            ItemStack purplePane = new ItemBuilder(Material.STAINED_GLASS_PANE)
                    .name(" ")
                    .data(DyeColor.PURPLE.getWoolData())
                    .glow();

            for (int slot : Arrays.asList(2, 6, 11, 15, 20, 24))
               contents.set(slot, ClickableItem.empty(purplePane));
         }

         for (int i = 0; i < ticketsInserted; ++i) {
            final int remaining = ticketsInserted - 1;
            contents.set(12 + i, ClickableItem.of(
                    isHeroic ? RollType.HEROIC.build(false, 1) : RollType.NORMAL.build(false, 1),
                    event -> {
                       PlayerUtils.giveOrDropProtectedItem(player,
                               isHeroic ? RollType.HEROIC.build(false) : RollType.NORMAL.build(false), 30);
                       newRollValue = Optional.of(remaining);
                       if (remaining <= 0) isHeroic = false;
                       init(player, contents);
                    }
            ));
         }

         final int total = ticketsInserted;
         contents.set(17, ClickableItem.of(
                 new ItemBuilder(Constants.ROLL.clone())
                         .name("&c&lSpin (&7" + ticketsInserted + " Tickets&c&l)")
                         .lore("&7Insert a Roll Ticket to begin a spin."),
                 event -> {
                    isTransitioning = true;
                    new RollAnimationMenu(player, isHeroic ? RollType.HEROIC : RollType.NORMAL, total)
                            .getInventory()
                            .open(player);
                 }
         ));
      }

      for (int i = ticketsInserted; i < 3; ++i)
         contents.set(12 + i, ClickableItem.empty(Constants.redGlass));
   }

   @EventHandler(priority = EventPriority.HIGH)
   public void onClick(InventoryClickEvent event) {
      if (!(event.getWhoClicked() instanceof Player)) return;
      if (!event.getView().getTitle().equalsIgnoreCase(StringUtil.color(" Roll"))) return;

      if (!inventoryManager.getOpenedPlayers(inventory).contains(event.getWhoClicked())) return;
      event.setCancelled(true);

      ItemStack clicked = event.getCurrentItem();
      if (!RollType.isRollTicket(clicked)) return;

      if (!(event.getClickedInventory() instanceof PlayerInventory)) return;
      Player clicker = (Player) event.getWhoClicked();

      int inserted = getTicketsInserted(event.getView().getTopInventory());
      if (inserted >= 3) {
         clicker.sendMessage(RollPlugin.prefix("&cYou have already inserted the maximum number of tickets."));
         return;
      }

      RollType type = RollType.getRollType(clicked);
      if (type == RollType.HEROIC && inserted <= 0) isHeroic = true;

      if (type != RollType.HEROIC && isHeroic && inserted > 0) {
         clicker.sendMessage(RollPlugin.prefix("&cYou can only insert heroic tickets in this machine."));
         return;
      }

      if (type != RollType.NORMAL && !isHeroic) {
         clicker.sendMessage(RollPlugin.prefix("&cYou can only insert normal tickets in this machine."));
         return;
      }

      clicked.setAmount(clicked.getAmount() - 1);
      if (clicked.getAmount() <= 0) event.setCurrentItem(null);

      newRollValue = Optional.of(inserted + 1);
      init(player, contents);
   }

   private void handleRollAll(boolean heroicClick) {
      Inventory inv = player.getInventory();

      Bukkit.getScheduler().runTaskAsynchronously(LootManagerPlugin.getInstance(), () -> {
         AtomicInteger count = new AtomicInteger(0);
         AtomicBoolean heroic = new AtomicBoolean(false);

         for (int i = 0; i < inv.getSize(); i++) {
            ItemStack item = inv.getItem(i);
            if (item == null) continue;

            if (RollType.isRollTicket(item)) {
               RollType type = RollType.getRollType(item);
               if ((!heroicClick && type == RollType.NORMAL) || (heroicClick && type == RollType.HEROIC)) {
                  count.addAndGet(item.getAmount());
                  inv.setItem(i, null);
                  heroic.set(heroicClick);
               }
            }
         }

         if (count.get() <= 0) return;

         List<Reward> rewards = new ArrayList<>();
         for (int i = 0; i < count.get(); i++) {
            Reward reward = heroic.get()
                    ? RewardUtils.getRandomReward(LootManagerPlugin.getInstance().getLootTableManager().findLootTable("HEROIC_SLOT").getActiveTable().getRewards())
                    : RewardUtils.getRandomReward(LootManagerPlugin.getInstance().getLootTableManager().findLootTable("NORMAL_SLOT").getActiveTable().getRewards());
            rewards.add(reward);
         }

         Bukkit.getScheduler().runTask(LootManagerPlugin.getInstance(), () -> {
            rewards.forEach(reward -> DropUtils.giveOrDropProtectedItem(player, reward.getItemStack()));
            player.sendMessage(RollPlugin.prefix("&7You have rolled &f" + count.get() + " &7Roll Tickets!"));
            player.updateInventory();
         });
      });
   }

   private int getTicketsInserted(Inventory inventory) {
      for (int i = 0; i < 3; i++) {
         ItemStack item = inventory.getItem(12 + i);
         if (item == null || item.getType() != Material.DOUBLE_PLANT) return i;
      }
      return 3;
   }

   private int getTicketsInserted(InventoryContents contents) {
      for (int i = 0; i < 3; i++) {
         Optional<ClickableItem> slot = contents.get(SlotPos.of(1, 3 + i));
         if (!slot.isPresent() || slot.get().getItem().getType() != Material.DOUBLE_PLANT) return i;
      }
      return 3;
   }

}
