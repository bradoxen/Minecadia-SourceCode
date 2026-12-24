package org.infusedpvp.bins;

import co.aikar.commands.BukkitCommandCompletionContext;
import co.aikar.commands.BukkitCommandExecutionContext;
import co.aikar.commands.InvalidCommandArgument;
import co.aikar.commands.PaperCommandManager;
import java.util.Arrays;
import java.util.Collection;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;
import org.bukkit.plugin.Plugin;
import org.bukkit.plugin.java.JavaPlugin;
import org.infusedpvp.bins.commands.ClaimCommand;
import org.infusedpvp.bins.listeners.CollectionProfileListener;
import org.infusedpvp.bins.struct.BinManager;
import org.infusedpvp.bins.struct.CollectionType;
import org.infusedpvp.commons.utils.StringUtil;

public class BinPlugin extends JavaPlugin {
  private BinManager binManager;
  
  private PaperCommandManager paperCommandManager;
  
  public PaperCommandManager getPaperCommandManager() {
    return this.paperCommandManager;
  }
  
  public static BinPlugin getInstance() {
    return getPlugin(BinPlugin.class);
  }
  
  public static String prefix(String string, Object... arguments) {
    return StringUtil.color("&a&lCollect &8➼ &7" + StringUtil.colorFormat(string, arguments));
  }
  
  public void onDisable() {
    this.binManager.getUuidListMap().forEach((uuid, collectionItems) -> this.binManager.savePlayerData(uuid));
  }
  
  public void onEnable() {
    this.paperCommandManager = new PaperCommandManager(this);
    this.binManager = new BinManager(this);
    getServer().getPluginManager().registerEvents(new CollectionProfileListener(this), this);
    this.paperCommandManager.getCommandContexts().registerContext(CollectionType.class, c -> {
          String arg = c.popFirstArg();
          CollectionType type = getByName(arg);
          if (type != null)
            return type; 
          throw new InvalidCommandArgument(prefix("&cThe claim type '{0}' does not exist.", arg));
        });
    this.paperCommandManager.getCommandCompletions().registerCompletion("@bins", q -> Arrays.stream(CollectionType.values()).map(CollectionType::getInternalName).collect(Collectors.toList()));
    this.paperCommandManager.registerCommand(new ClaimCommand(this));
  }
  
  private CollectionType getByName(String name) {
    return Arrays.stream(CollectionType.values()).filter(type -> type.getInternalName().equalsIgnoreCase(name)).findFirst().orElse(null);
  }
  
  public BinManager getBinManager() {
    return this.binManager;
  }
}


/*
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.2.26
 */