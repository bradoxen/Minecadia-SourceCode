package org.infusedpvp.expeditions.data.file;

import java.util.List;
import org.bukkit.plugin.java.JavaPlugin;
import org.infusedpvp.commons.configuration.Configuration;
import org.infusedpvp.expeditions.ExpeditionPlugin;

public class DisallowedCommands extends Configuration {
  private List<String> commandsBlocked;
  
  public DisallowedCommands() {
    super("disallowed-commands", ExpeditionPlugin.getInstance());
  }
  
  public void setup() {
    if (this.config.getConfigurationSection("commands") == null) {
      this.config.createSection("commands");
      return;
    } 
    this.commandsBlocked.addAll(this.config.getStringList("commands"));
  }
  
  public void refresh() {
    this.commandsBlocked.clear();
    this.commandsBlocked.addAll(this.config.getStringList("commands"));
  }
}


/*
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.2.26
 */