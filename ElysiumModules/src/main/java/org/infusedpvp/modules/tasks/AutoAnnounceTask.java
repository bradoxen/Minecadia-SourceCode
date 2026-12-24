package org.infusedpvp.modules.tasks;

import com.google.common.collect.Lists;
import java.util.List;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitRunnable;
import org.infusedpvp.commons.utils.StringUtil;
import org.infusedpvp.modules.ModulesPlugin;

public class AutoAnnounceTask extends BukkitRunnable {
  private final List<List<String>> announces = Lists.newArrayList();
  
  private int rotate = 0;
  
  public AutoAnnounceTask(ModulesPlugin plugin) {
    for (String string : plugin.getConfig().getConfigurationSection("announcer.messages").getKeys(false))
      this.announces.add(plugin.getConfig().getStringList("announcer.messages." + string)); 
  }
  
  public void run() {
    if (this.announces.isEmpty())
      return; 
    if (this.rotate >= this.announces.size())
      this.rotate = 0; 
    for (Player player : Bukkit.getOnlinePlayers()) {
      player.sendMessage("");
      this.announces.get(this.rotate).forEach(announces -> player.sendMessage(StringUtil.color(announces.replace("%player%", player.getName()))));
      player.sendMessage("");
    } 
    this.rotate++;
  }
}


/*
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.2.26
 */