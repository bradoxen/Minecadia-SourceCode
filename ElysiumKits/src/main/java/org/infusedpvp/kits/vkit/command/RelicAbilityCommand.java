package org.infusedpvp.kits.vkit.command;

import co.aikar.commands.BaseCommand;
import co.aikar.commands.annotation.CommandAlias;
import co.aikar.commands.annotation.CommandCompletion;
import co.aikar.commands.annotation.CommandPermission;
import co.aikar.commands.annotation.Subcommand;
import org.bukkit.entity.Player;
import org.infusedpvp.kits.KitsPlugin;
import org.infusedpvp.kits.vkit.VKitAbility;

@CommandAlias("relicability|relic")
@CommandPermission("infused.admin")
public class RelicAbilityCommand extends BaseCommand {
  @Subcommand("setability")
  @CommandCompletion("@abilities")
  public void onGive(Player player, VKitAbility ability) {
    player.setItemInHand(ability.applyToItem(player.getItemInHand()));
    player.sendMessage(KitsPlugin.prefixVKit("You have set this to a relic ability!"));
  }
}


/*
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.2.26
 */