package org.infusedpvp.kits;

import co.aikar.commands.BukkitCommandCompletionContext;
import co.aikar.commands.BukkitCommandExecutionContext;
import co.aikar.commands.InvalidCommandArgument;
import co.aikar.commands.PaperCommandManager;
import java.util.Collection;
import java.util.List;
import java.util.stream.Collectors;
import org.bukkit.Bukkit;
import org.bukkit.plugin.Plugin;
import org.bukkit.plugin.java.JavaPlugin;
import org.infusedpvp.commons.utils.StringUtil;
import org.infusedpvp.kits.commands.AdminKitCommand;
import org.infusedpvp.kits.commands.GKitCommand;
import org.infusedpvp.kits.commands.KitCommand;
import org.infusedpvp.kits.commands.VKitCommand;
import org.infusedpvp.kits.items.ItemManager;
import org.infusedpvp.kits.items.custom.GemListener;
import org.infusedpvp.kits.manager.KitManager;
import org.infusedpvp.kits.struct.KitData;
import org.infusedpvp.kits.vkit.VKitAbility;
import org.infusedpvp.kits.vkit.command.RelicAbilityCommand;
import org.infusedpvp.kits.vkit.impl.DraculaAbility;
import org.infusedpvp.kits.vkit.impl.PyromancerAbility;
import org.infusedpvp.kits.vkit.impl.SantaAbility;
import org.infusedpvp.kits.vkit.impl.ShadeWalkerAbility;
import org.infusedpvp.kits.vkit.listener.VKitListener;
import org.infusedpvp.kits.vkit.manager.AbilityManager;

public class KitsPlugin extends JavaPlugin {
  public PaperCommandManager paperCommandManager;
  
  private KitManager kitManager;
  
  private AbilityManager abilityManager;
  
  public PaperCommandManager getPaperCommandManager() {
    return this.paperCommandManager;
  }
  
  public AbilityManager getAbilityManager() {
    return this.abilityManager;
  }
  
  public static KitsPlugin getInstance() {
    return getPlugin(KitsPlugin.class);
  }
  
  public static String prefix(String string, Object... arguments) {
    return StringUtil.color("&c&lKits &8➼ &7") + StringUtil.colorFormat(string, arguments);
  }
  
  public static String prefixVKit(String string, Object... arguments) {
    return StringUtil.color("&b&lVKit &8➼ &7") + StringUtil.colorFormat(string, arguments);
  }
  
  public void onEnable() {
    this.kitManager = new KitManager(getDataFolder().getPath(), "kits.json");
    this.kitManager.loadFromDisk();
    this.abilityManager = new AbilityManager(this);
    registerAbilities();
    Bukkit.getPluginManager().registerEvents(new VKitListener(this.abilityManager), this);
    Bukkit.getPluginManager().registerEvents(new GemListener(), this);
    registerCommands();
    new ItemManager();
    Bukkit.getConsoleSender().sendMessage(StringUtil.color("&a&lLOADING INFUSED KITS"));
  }
  
  public void registerAbilities() {
    this.abilityManager.registerAbility(new SantaAbility());
    this.abilityManager.registerAbility(new DraculaAbility());
    this.abilityManager.registerAbility(new PyromancerAbility());
    this.abilityManager.registerAbility(new ShadeWalkerAbility());
  }
  
  private void registerCommands() {
    this.paperCommandManager = new PaperCommandManager(this);
    this.paperCommandManager.getCommandContexts().registerContext(VKitAbility.class, c -> {
          String arg = c.popFirstArg();
          VKitAbility item = this.abilityManager.getByName(arg);
          if (item != null)
            return item; 
          throw new InvalidCommandArgument(prefixVKit("&cThe ability '{0}' does not exist.", arg));
        });
    this.paperCommandManager.getCommandCompletions().registerCompletion("abilities", context -> this.abilityManager.getVKitAbilities().stream().map(VKitAbility::getName).collect(Collectors.toList()));
    this.paperCommandManager.getCommandContexts().registerContext(KitData.class, c -> {
          String arg = c.popFirstArg();
          KitData data = KitManager.getInstance().findKit(arg);
          if (data != null)
            return data; 
          throw new InvalidCommandArgument(prefix("&cThe kit '{0}' does not exist.", arg));
        });
    this.paperCommandManager.getCommandCompletions().registerCompletion("gkits", c -> KitManager.getInstance().getRegisteredKits().stream().map(KitData::getInternalName).collect(Collectors.toList()));
    this.paperCommandManager.registerCommand(new AdminKitCommand());
    this.paperCommandManager.registerCommand(new KitCommand());
    this.paperCommandManager.registerCommand(new GKitCommand());
    this.paperCommandManager.registerCommand(new VKitCommand());
    this.paperCommandManager.registerCommand(new RelicAbilityCommand());
  }
  
  public void onDisable() {
    this.kitManager.saveToDisk();
  }
  
  public KitManager getKitManager() {
    return this.kitManager;
  }
}


/*
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.2.26
 */