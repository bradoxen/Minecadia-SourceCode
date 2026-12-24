package org.infusedpvp.lootbags.battle;

import lombok.Getter;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.inventory.ItemStack;
import org.infusedpvp.commons.item.ItemBuilder;
import org.infusedpvp.commons.utils.LocUtil;
import org.infusedpvp.commons.utils.PlayerUtils;
import org.infusedpvp.commons.utils.StringUtil;
import org.infusedpvp.commons.utils.inventory.ClickableItem;
import org.infusedpvp.commons.utils.inventory.SmartInventory;
import org.infusedpvp.commons.utils.inventory.content.InventoryContents;
import org.infusedpvp.commons.utils.inventory.content.InventoryProvider;
import org.infusedpvp.inventorypets.utils.SkullUtils;
import org.infusedpvp.lootbags.LootBagPlugin;
import org.infusedpvp.lootbags.struct.CrateType;
import org.infusedpvp.lootbags.struct.LootBag;
import org.infusedpvp.lootbags.utils.LootBagUtils;

public class BattleQueueMenu implements InventoryProvider {

    @Getter
    private static final SmartInventory inventory = SmartInventory.builder().title("Hype Box Battles").provider(new BattleQueueMenu()).size(1, 9).build();
  
  public void init(Player player, InventoryContents contents) {
    int slot = 0;
    for (BattleInfo info : BattleManager.getInstance().getActiveBattles()) {
      if (info.isActive())
        continue;

      Player battler = info.getPlayerOne().getPlayer();
      ItemBuilder itemBuilder1 = new ItemBuilder(SkullUtils.fromName(SkullUtils.Type.ITEM, battler.getName())).name(StringUtil.color(battler.getDisplayName() + "&f's Hype Battle")).lore("", "&f&l • &fType: " + info.getLootBag().getDisplayName(), " &F&l• &fAmount: &b" + info.getCount(), "", "&7Click here to join the battle.");

      contents.set(slot++, ClickableItem.of(itemBuilder1, event -> {
              ItemStack hand = player.getItemInHand();
              LootBag lootBag = LootBagUtils.getLootBag(hand);

              if (lootBag == null || lootBag.getType() != CrateType.HYPE_BOX) {
                player.sendMessage(LootBagPlugin.hypePrefix("&CYou must be holding a valid Hype Box."));
                PlayerUtils.playSound(player, Sound.ITEM_BREAK, 0.5F);
                return;
              }

              if(!lootBag.getInternalName().equals(info.getLootBag().getInternalName())) {
                  player.sendMessage(LootBagPlugin.hypePrefix("&cYou must have the same type of hypebox."));
                  PlayerUtils.playSound(player, Sound.ITEM_BREAK, 0.5F);
                  return;
              }

              if (battler == player) {
                player.sendMessage(LootBagPlugin.hypePrefix("&CYou can not battle yourself."));
                return;
              } 
              if (hand.getAmount() < info.getCount()) {
                player.sendMessage(LootBagPlugin.hypePrefix("&CYou must be holding {0} of these Hype Box.", info.getCount()));
                PlayerUtils.playSound(player, Sound.ITEM_BREAK, 0.5F);
                return;
              } 
              if (!battler.isOnline()) {
                player.sendMessage(LootBagPlugin.hypePrefix("&CThis player has logged out."));
                PlayerUtils.playSound(player, Sound.ITEM_BREAK, 0.5F);
                return;
              } 
              if (LocUtil.canPvp(player, player.getLocation())) {
                player.sendMessage(LootBagPlugin.hypePrefix("&CYou must be in a Safe-Zone inorder to join this battle."));
                PlayerUtils.playSound(player, Sound.ITEM_BREAK, 0.5F);
                return;
              } 
              if (LocUtil.canPvp(battler, battler.getLocation())) {
                player.sendMessage(LootBagPlugin.hypePrefix("&CThis player is currently in the War-Zone."));
                battler.sendMessage(LootBagPlugin.hypePrefix("&cA Player tried to join your battle. &f(Must be in &aSafe-Zone&f)"));
                PlayerUtils.playSound(player, Sound.ITEM_BREAK, 0.5F);
                return;
              } 
              if (LootBagPlugin.getInstance().getBattleManager().getActiveBattles().size() > 3) {
                player.sendMessage(LootBagPlugin.hypePrefix("&CThere is currently 4 Hype Box Battles running, please wait."));
                battler.sendMessage(LootBagPlugin.hypePrefix("&cA player tried to join your Hype Box Battle but there was already 3 running! &7(/hypebox removebattle)"));
                return;
              } 
              if (info.isActive()) {
                player.sendMessage(LootBagPlugin.hypePrefix("&CThis battle is already on-going."));
                PlayerUtils.playSound(player, Sound.ITEM_BREAK, 0.5F);
                return;
              }

              if(!BattleManager.getInstance().getActiveBattles().contains(info)) {
                  player.sendMessage(LootBagPlugin.hypePrefix("&cThis hypebox battle no longer exists."));
                  PlayerUtils.playSound(player, Sound.ITEM_BREAK, 0.5F);
                  return;
              }

              player.updateInventory();
              if (hand.getAmount() > info.getCount()) {
                hand.setAmount(hand.getAmount() - info.getCount());
              } else {
                player.setItemInHand(null);
              } 
              info.setPlayerTwo(new PlayerBattle(player, false));
              player.closeInventory();
              info.start();
            }));
    } 
    ItemBuilder itemBuilder = new ItemBuilder(Material.STAINED_GLASS_PANE).durability(14).name("&a&lEnter Hype Box Battle Queue").lore("", "&fClick to create a Hype Box Battle", "&fwhilst holding your Hype Boxes.", "", "&c&lH&6&ly&e&lp&a&le &9&lB&5&lo&c&lx &e&lB&a&la&3&lt&9&lt&5&ll&c&le&6&ls&e&l?", "&fHype Box Battles are battles between either", "&fanother player or the Infused Bot. You will", "&feach open a certain amount of Hype Boxes, and", "&fwhoever has reached a \"higher\" total value of", "&fthe rewards won, will win all the rewards. If",
            "&fthe battle ends in a tie, a 50 / 50 will decide", "&fwho wins it all!", "");
    contents.set(8, ClickableItem.of(itemBuilder, event -> {
            ItemStack hand = player.getItemInHand();
            LootBag lootBag = LootBagUtils.getLootBag(hand);
            if (lootBag == null || lootBag.getType() != CrateType.HYPE_BOX) {
              player.sendMessage(LootBagPlugin.hypePrefix("&CYou must be holding a Hype Box."));
              PlayerUtils.playSound(player, Sound.ITEM_BREAK, 0.5F);
              return;
            } 
            if (hand.getAmount() < 3 || hand.getAmount() > 8) {
              player.sendMessage(LootBagPlugin.hypePrefix("&CYou need 3 or less then 8 Hype boxes to create a battle."));
              PlayerUtils.playSound(player, Sound.ITEM_BREAK, 0.5F);
              return;
            } 
            if (LocUtil.canPvp(player, player.getLocation())) {
              player.sendMessage(LootBagPlugin.hypePrefix("&CYou must be in a pvp disabled zone inorder to create this battle."));
              PlayerUtils.playSound(player, Sound.ITEM_BREAK, 0.5F);
              return;
            } 
            PlayerUtils.playSound(player, Sound.ANVIL_USE, 1.25F);
            new BattleCreateMenu(lootBag, hand.getAmount()).getInventory().open(player);
          }));
  }
}


/*
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.2.26
 */