package org.infusedpvp.modules.modules.types;

import java.util.Arrays;
import java.util.HashMap;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerCommandPreprocessEvent;
import org.infusedpvp.modules.modules.Module;
import org.infusedpvp.modules.modules.ModuleInfo;
import org.infusedpvp.modules.ModulesPlugin;

@ModuleInfo(getInternalName = "SHORTCUTS")
public class ShortcutModule extends Module implements Listener {
  private final HashMap<String, String> commands = new HashMap<>();
  
  public void onStart() {
    for (String alias : ModulesPlugin.getInstance().getConfig().getConfigurationSection("aliases").getKeys(false))
      this.commands.put(alias.toLowerCase(), ModulesPlugin.getInstance().getConfig().getString("aliases." + alias).toLowerCase()); 
  }
  
  @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
  public void onCommand(PlayerCommandPreprocessEvent event) {
    Player player = event.getPlayer();
    String cmd = event.getMessage().toLowerCase();
    String[] args = cmd.split(" ");
    String label = args[0].substring(1);
    if (this.commands.containsKey(label)) {
      String command = this.commands.get(label);
      if (args.length > 1) {
        if (label.contains("warp"))
          return; 
        command = command + " " + String.join(" ", Arrays.<CharSequence>copyOfRange(args, 1, args.length));
      } 
      player.performCommand(command);
      event.setCancelled(true);
    } 
  }
}


/*
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.2.26
 */