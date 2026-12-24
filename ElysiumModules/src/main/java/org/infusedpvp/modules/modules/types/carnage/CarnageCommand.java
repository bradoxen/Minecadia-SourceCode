package org.infusedpvp.modules.modules.types.carnage;

import co.aikar.commands.BaseCommand;
import co.aikar.commands.annotation.CommandAlias;
import co.aikar.commands.annotation.Default;
import co.aikar.commands.annotation.Subcommand;
import java.util.HashMap;
import java.util.UUID;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.infusedpvp.modules.ModulesPlugin;
import org.infusedpvp.commons.cooldown.Cooldown;
import org.infusedpvp.lootbags.LootBagPlugin;
import org.infusedpvp.lootbags.utils.DropUtils;
import org.infusedpvp.lootmanager.utils.RetroUtils;

@CommandAlias("carnage")
public class CarnageCommand extends BaseCommand {
  private final HashMap<UUID, Cooldown> cooldowns;
  
  private final CarnageModule carnageModule;
  
  public CarnageCommand(CarnageModule carnageModule) {
    this.carnageModule = carnageModule;
    this.cooldowns = new HashMap<>();
  }
  
  @Default
  public void onDefault(Player player) {
    if (!this.carnageModule.carnage) {
      player.sendMessage(this.carnageModule.prefix("&cCarnage Mode is currently disabled!"));
      return;
    } 
    Cooldown cooldown = this.cooldowns.get(player.getUniqueId());
    if (cooldown != null && !cooldown.isOver()) {
      player.sendMessage(this.carnageModule.prefix("&cYou are still on cooldown for {0}&c!", cooldown.getFormattedTime()));
      return;
    } 
    ItemStack carnage = LootBagPlugin.getInstance().getManager().findLootBag("CARNAGE").getLootBag();
    player.sendMessage(this.carnageModule.prefix("&7You have received your &c&lCarnage&7 Bundle!"));
    DropUtils.giveOrDropProtectedItem(player, carnage);
    if (player.hasPermission("unleashed.carnage")) {
      ItemStack unleashedCarnage = LootBagPlugin.getInstance().getManager().findLootBag("UNLEASHED_CARNAGE").getLootBag();
      player.sendMessage(this.carnageModule.prefix("&7You have received your &2&lUNLEASHED &c&lCarnage&7 Bundle!"));
      DropUtils.giveOrDropProtectedItem(player, unleashedCarnage);
    } 
    this.cooldowns.put(player.getUniqueId(), new Cooldown(300L));
  }
  
  @Subcommand("toggle")
  public void onToggle(Player player) {
    this.carnageModule.carnage = !this.carnageModule.carnage;
    ModulesPlugin.getInstance().getConfig().set("carnage", this.carnageModule.carnage);
    ModulesPlugin.getInstance().saveConfig();
    player.sendMessage(this.carnageModule.prefix("&7You have {0} &7Carnage Mode!", RetroUtils.formatBoolean(this.carnageModule.carnage)));
  }
}


/*
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.2.26
 */