package org.infusedpvp.enchants.command;

import co.aikar.commands.BaseCommand;
import co.aikar.commands.annotation.CommandAlias;
import co.aikar.commands.annotation.CommandPermission;
import co.aikar.commands.annotation.Subcommand;
import org.bukkit.entity.Player;
import org.infusedpvp.enchants.Enchants;

@CommandAlias("enchantdebug")
@CommandPermission("enforced.admin")
public class EnchantDebugCommand extends BaseCommand {
  @Subcommand("damage")
  public void onDamage(Player player, int damage) {
    player.sendMessage(Enchants.prefix("damaging self with {0} damage.", damage));
    player.damage(damage);
  }
}


/*
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.2.26
 */