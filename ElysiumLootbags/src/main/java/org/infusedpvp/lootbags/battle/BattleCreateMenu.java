package org.infusedpvp.lootbags.battle;

import org.bukkit.Sound;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.inventory.ItemStack;
import org.infusedpvp.commons.item.ItemBuilder;
import org.infusedpvp.commons.utils.LocUtil;
import org.infusedpvp.commons.utils.PlayerUtils;
import org.infusedpvp.commons.utils.inventory.ClickableItem;
import org.infusedpvp.commons.utils.inventory.SmartInventory;
import org.infusedpvp.commons.utils.inventory.content.InventoryContents;
import org.infusedpvp.commons.utils.inventory.content.InventoryProvider;
import org.infusedpvp.inventorypets.utils.SkullUtils;
import org.infusedpvp.lootbags.LootBagPlugin;
import org.infusedpvp.lootbags.struct.CrateType;
import org.infusedpvp.lootbags.struct.LootBag;
import org.infusedpvp.lootbags.utils.LootBagUtils;

public class BattleCreateMenu implements InventoryProvider {
  private final LootBag lootBag;
  
  private final int count;
  
  private final SmartInventory inventory;
  
  public SmartInventory getInventory() {
    return this.inventory;
  }
  
  public BattleCreateMenu(LootBag lootBag, int count) {
    this.lootBag = lootBag;
    this.count = count;
    this.inventory = SmartInventory.builder().title("Hype Box Battle Creation").size(1, 9).provider(this).build();
  }
  
  public void init(Player player, InventoryContents contents) {
    ItemBuilder itemBuilder1 = new ItemBuilder(SkullUtils.fromName(SkullUtils.Type.ITEM, player.getName())).name("&a&lBattle Player").lore("&fClick here to battle a player.");
    ItemBuilder itemBuilder2 = new ItemBuilder(BattleManager.getInstance().getBotHead()).name("&5&lBattle Bot").lore("&fClick here to battle the bot.");
    contents.set(2, ClickableItem.of(itemBuilder1, event -> {
            if (LocUtil.canPvp(player, player.getLocation())) {
              player.sendMessage(LootBagPlugin.hypePrefix("&CYou must be in a Safe-Zone inorder to create this battle."));
              PlayerUtils.playSound(player, Sound.ITEM_BREAK, 0.5F);
              player.closeInventory();
              return;
            } 
            ItemStack hand = player.getItemInHand();
            LootBag lootBag = LootBagUtils.getLootBag(hand);
            if (lootBag == null || lootBag.getType() != CrateType.HYPE_BOX) {
              player.sendMessage(LootBagPlugin.hypePrefix("&CYou must be holding a valid Hype Box."));
              PlayerUtils.playSound(player, Sound.ITEM_BREAK, 0.5F);
              player.closeInventory();
              return;
            } 
            if (hand.getAmount() < 3 || hand.getAmount() > 8) {
              player.sendMessage(LootBagPlugin.hypePrefix("&CYou need 3 or less then 8 Hype boxes to create a battle."));
              PlayerUtils.playSound(player, Sound.ITEM_BREAK, 0.5F);
              player.closeInventory();
              return;
            } 
            player.updateInventory();
            if (hand.getAmount() > this.count) {
              hand.setAmount(hand.getAmount() - this.count);
            } else {
              player.setItemInHand(null);
            } 
            player.closeInventory();
            new BattleInfo(new PlayerBattle(player, false), null, lootBag, this.count);
            player.sendMessage(LootBagPlugin.hypePrefix("&aYour battle has been created!"));
            PlayerUtils.playSound(player, Sound.ANVIL_USE, 1.25F);
          }));
    ItemStack lb = this.lootBag.getLootBag();
    lb.setAmount(this.count);
    contents.set(4, ClickableItem.empty(lb));
    contents.set(6, ClickableItem.of(itemBuilder2, event -> {
            if (LocUtil.canPvp(player, player.getLocation())) {
              player.sendMessage(LootBagPlugin.hypePrefix("&CYou must be in a SafeZone inorder to create this battle."));
              PlayerUtils.playSound(player, Sound.ITEM_BREAK, 0.5F);
              player.closeInventory();
              return;
            } 
            ItemStack hand = player.getItemInHand();
            LootBag lootBag = LootBagUtils.getLootBag(hand);
            if (lootBag == null || lootBag.getType() != CrateType.HYPE_BOX) {
              player.sendMessage(LootBagPlugin.hypePrefix("&CYou must be holding a valid Hype Box."));
              PlayerUtils.playSound(player, Sound.ITEM_BREAK, 0.5F);
              player.closeInventory();
              return;
            } 
            if (hand.getAmount() < 3 || hand.getAmount() > 8) {
              player.sendMessage(LootBagPlugin.hypePrefix("&CYou need 3 or less then 8 Hype boxes to create a battle."));
              PlayerUtils.playSound(player, Sound.ITEM_BREAK, 0.5F);
              player.closeInventory();
              return;
            } 
            player.updateInventory();
            if (hand.getAmount() > this.count) {
              hand.setAmount(hand.getAmount() - this.count);
            } else {
              player.setItemInHand(null);
            } 
            player.sendMessage(LootBagPlugin.hypePrefix("&aYour battle has been created!"));
            BattleInfo battle = new BattleInfo(new PlayerBattle(player, false), new PlayerBattle(player, true), lootBag, this.count);
            battle.start();
          }));
  }
}


/*
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.2.26
 */