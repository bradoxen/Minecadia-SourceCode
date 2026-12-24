package org.infusedpvp.modules.modules.types;

import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.infusedpvp.commons.utils.Logger;
import org.infusedpvp.commons.utils.PlayerUtils;
import org.infusedpvp.commons.utils.StringUtil;
import org.infusedpvp.modules.modules.Module;
import org.infusedpvp.modules.modules.ModuleInfo;
import org.infusedpvp.modules.ModulesPlugin;

@ModuleInfo(getInternalName = "DamageCap")
public class DamageCapModule extends Module implements Listener {
  @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
  public void onEntityDamageByEntity(EntityDamageByEntityEvent event) {
    if (event.getDamager() instanceof Player && event.getEntity() instanceof Player) {
      Player attacker = (Player)event.getDamager();
      double dmg = event.getFinalDamage();
      double cap = ModulesPlugin.getInstance().getConfig().getDouble("dmg-cap");
      if (dmg >= cap) {
        event.setDamage(cap);
        Logger.log("&2[DMG CAP] &fSet &9" + attacker.getName() + "'s&f damage from &c" + dmg + "dmg &f to &a" + cap + "dmg ");
        PlayerUtils.messageStaff(StringUtil.color("&5[DMG CAP] &fSet &d" + attacker.getName() + "'s&f damage from &c" + dmg + "dmg &f to &d" + cap + "dmg "));
      } 
    } 
  }
}


/*
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.2.26
 */