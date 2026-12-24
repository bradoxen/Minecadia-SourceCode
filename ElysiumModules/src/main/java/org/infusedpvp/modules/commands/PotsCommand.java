package org.infusedpvp.modules.commands;

import co.aikar.commands.BaseCommand;
import co.aikar.commands.annotation.CommandAlias;
import co.aikar.commands.annotation.CommandPermission;
import co.aikar.commands.annotation.Default;
import java.util.ArrayList;
import java.util.List;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemFlag;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.PlayerInventory;
import org.bukkit.potion.Potion;
import org.infusedpvp.commons.CommonsPlugin;
import org.infusedpvp.commons.item.ItemBuilder;
import org.infusedpvp.commons.menu.Menu;
import org.infusedpvp.commons.menu.button.Button;
import org.infusedpvp.commons.menu.type.chest.ChestMenu;
import org.infusedpvp.commons.utils.StringUtil;
import org.infusedpvp.commons.utils.inventory.InvUtil;
import org.infusedpvp.modules.ModulesPlugin;

@CommandAlias("pots|potions")
@CommandPermission("command.pots")
public class PotsCommand extends BaseCommand {
  private Menu mainMenu;
  
  @Default
  public void onPots(Player player) {
    if (this.mainMenu == null)
      loadMenu(); 
    this.mainMenu.show(player);
  }


    private void loadMenu() {
        this.mainMenu = new ChestMenu("Lazy Pot Shop", 3);
        this.mainMenu.fillSides(Button.PLACEHOLDER);
        this.mainMenu.setButton(4, new ItemBuilder(Material.STAINED_GLASS_PANE).name("&c&lLazy Pot Shop").lore(" ", "&fGet out of here with your head ass.", "&fYou lazy piece of sh**.", "&fThis shop is for lazy people, like", "&fyou, to buy pots easily. Since people", "&fwere complaining like the little bit****", "&fthey truly are.", " ", "&7\"I'm not lazy, I'm on", "&7power saving mode.\"", " &7&o - said a lazy person", " ").flag(ItemFlag.HIDE_ATTRIBUTES));
        this.addStackButton(this.mainMenu, 12, 1);
        this.mainMenu.setButton(14, new Button(new ItemBuilder(Potion.fromDamage(16421).toItemStack(1)).name("&aFill Your Inventory").lore(" ", "&fFills your inventory with", "&fInstant Health II potions.", " ", "&b&lCOST &f" + StringUtil.formatMoney(150.0) + " &7(per potion)", " ").flag(ItemFlag.HIDE_ATTRIBUTES), (player, information) -> {
            int pots = 0;
            double cost = 0.0;
            boolean foundSpace = false;
            PlayerInventory inventory = player.getInventory();
            while (inventory.firstEmpty() != -1) {
                if (CommonsPlugin.getInstance().getEconomy().has(player, 150.0)) {
                    inventory.addItem(Potion.fromDamage(16421).toItemStack(1));
                    ++pots;
                    cost += 150.0;
                    foundSpace = true;
                    CommonsPlugin.getInstance().getEconomy().withdrawPlayer(player, 150.0);
                    continue;
                }
                player.sendMessage(ModulesPlugin.prefix("&cYou have run out of money and can no longer afford any more pots."));
                break;
            }
            player.updateInventory();
            if (!foundSpace) {
                player.sendMessage(ModulesPlugin.prefix("&cYou had no free space left in your inventory to receive pots."));
            } else {
                player.sendMessage(ModulesPlugin.prefix("Successfully bought {0}x Instant Health II potion{1} for {2}.", pots, pots == 1 ? "" : "s", StringUtil.formatMoney(cost)));
            }
        }));
        this.mainMenu.buildInventory();
    }
  
  private void addStackButton(Menu menu, int slot, int amount) {
    ItemBuilder itemBuilder = new ItemBuilder(Potion.fromDamage(16421).toItemStack(amount));
    itemBuilder.name("&cBuy " + amount + "x Healing Potion");
    double cost = getCost(amount);
    List<String> lore = new ArrayList<>();
    lore.add(" ");
    lore.add("&fProvides you with &f&n" + amount);
    lore.add("&fInstant Health II potion.");
    lore.add(" ");
    lore.add("&a&lCOST &f" + StringUtil.formatMoney(cost));
    lore.add(" ");
    menu.setButton(slot, new Button(
          itemBuilder.lore(lore).flag(ItemFlag.HIDE_ATTRIBUTES), (player, information) -> {
            if (player.getInventory().firstEmpty() == -1) {
              player.sendMessage(ModulesPlugin.prefix("&cYou had no free space left in your inventory to receive pots."));
              return;
            } 
            if (!CommonsPlugin.getInstance().getEconomy().has(player, cost)) {
              player.sendMessage(ModulesPlugin.prefix(StringUtil.insufficientBalanceMessage(player, cost, "to buy these pots")));
              return;
            } 
            CommonsPlugin.getInstance().getEconomy().withdrawPlayer(player, cost);
            InvUtil.addItems(player, new ItemStack(Potion.fromDamage(16421).toItemStack(amount)));
            player.updateInventory();
            player.playSound(player.getLocation(), Sound.LEVEL_UP, 1.0F, 1.0F);
          }));
  }
  
  private double getCost(int amount) {
    switch (amount) {
      case 1:
        return 100.0D;
      case 4:
        return 15000.0D;
      case 8:
        return 25000.0D;
    } 
    return amount * 150.0D;
  }
}


/*
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.2.26
 */