package org.infusedpvp.kits.commands;

import co.aikar.commands.BaseCommand;
import co.aikar.commands.annotation.CommandAlias;
import co.aikar.commands.annotation.CommandCompletion;
import co.aikar.commands.annotation.Default;
import co.aikar.commands.annotation.Optional;
import com.earth2me.essentials.I18n;
import org.bukkit.entity.Player;
import org.infusedpvp.features.FeaturesPlugin;
import org.infusedpvp.kits.menu.KitListUI;
import org.infusedpvp.kits.struct.KitData;
import org.infusedpvp.kits.struct.KitType;

@CommandAlias("gkit|gkits")
public class GKitCommand extends BaseCommand {
  @Default
  @CommandCompletion("@gkits")
  public void onCommand(Player player, @Optional KitData data) {
    if (data == null) {
      new KitListUI(KitType.GKIT).show(player);
      return;
    } 
    if (!player.hasPermission(data.getPermission())) {
      player.sendMessage(I18n.tl("noKitPermission", data.getInternalName()));
      return;
    } 
    if (data.hasDelay(FeaturesPlugin.getInstance().getEssentials().getUser(player), true))
      return; 
    data.setTime(FeaturesPlugin.getInstance().getEssentials().getUser(player));
    data.executeKit(player);
  }
}


/*
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.2.26
 */