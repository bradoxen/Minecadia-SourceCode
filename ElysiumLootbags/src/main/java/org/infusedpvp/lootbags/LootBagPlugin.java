package org.infusedpvp.lootbags;

import co.aikar.commands.BukkitCommandCompletionContext;
import co.aikar.commands.BukkitCommandExecutionContext;
import co.aikar.commands.InvalidCommandArgument;
import co.aikar.commands.PaperCommandManager;
import com.github.sirblobman.combatlogx.api.manager.ICombatManager;
import java.util.Collection;
import java.util.List;
import java.util.stream.Collectors;
import org.bukkit.plugin.Plugin;
import org.bukkit.plugin.PluginManager;
import org.bukkit.plugin.java.JavaPlugin;
import org.infusedpvp.commons.utils.StringUtil;
import org.infusedpvp.lootbags.battle.BattleManager;
import org.infusedpvp.lootbags.commands.HypeBoxCommand;
import org.infusedpvp.lootbags.commands.HypeViewCommand;
import org.infusedpvp.lootbags.commands.LootBagCommand;
import org.infusedpvp.lootbags.commands.LootBagsCommand;
import org.infusedpvp.lootbags.listeners.HyperBoxListener;
import org.infusedpvp.lootbags.listeners.LootBagListener;
import org.infusedpvp.lootbags.manager.AnimationManager;
import org.infusedpvp.lootbags.manager.HypeManager;
import org.infusedpvp.lootbags.manager.LootBagManager;
import org.infusedpvp.lootbags.struct.CrateAnimation;
import org.infusedpvp.lootbags.struct.LootBag;
import org.infusedpvp.lootbags.tasks.LootBagSaleTask;

public class LootBagPlugin extends JavaPlugin {
  private LootBagManager manager;
  
  private PaperCommandManager paperCommandManager;
  
  private HypeManager hypeManager;
  
  private AnimationManager animationManager;
  
  private ICombatManager combatManager;
  
  private BattleManager battleManager;
  
  public LootBagManager getManager() {
    return this.manager;
  }
  
  public PaperCommandManager getPaperCommandManager() {
    return this.paperCommandManager;
  }
  
  public HypeManager getHypeManager() {
    return this.hypeManager;
  }
  
  public AnimationManager getAnimationManager() {
    return this.animationManager;
  }
  
  public ICombatManager getCombatManager() {
    return this.combatManager;
  }
  
  public BattleManager getBattleManager() {
    return this.battleManager;
  }
  
  public static LootBagPlugin getInstance() {
    return getPlugin(LootBagPlugin.class);
  }
  
  public static String prefix(String string, Object... arguments) {
    return StringUtil.color("&a&lLootbags &8➼ &7" + StringUtil.colorFormat(string, arguments));
  }
  
  public static String hypePrefix(String str, Object... objects) {
    return StringUtil.color("&c&lH&E&LY&A&LP&B&LE&D&LB&C&LO&E&LX &8➼ &f" + StringUtil.colorFormat(str, objects));
  }
  
  public void onEnable() {
    saveDefaultConfig();
    init();
    registerListeners();
    registerCommands();
    this.hypeManager = new HypeManager();
    this.animationManager = new AnimationManager();
    this.battleManager = new BattleManager();
  }
  
  private void init() {
    this.manager = new LootBagManager(this, getDataFolder().getPath(), "lootbags.json");
    this.manager.initialize();
    this.manager.loadFromDisk();
    new LootBagSaleTask().runTaskTimer(this, 500L, 8400L);
  }
  
  private void registerCommands() {
    this.paperCommandManager = new PaperCommandManager(this);
    this.paperCommandManager.getCommandContexts().registerContext(LootBag.class, c -> {
          String arg = c.popFirstArg();
          LootBag bag = LootBagManager.getInstance().getByName(arg);
          if (bag != null)
            return bag; 
          throw new InvalidCommandArgument(prefix("&cThe loot bag '{0}' does not exist.", arg));
        });
    this.paperCommandManager.getCommandCompletions().registerCompletion("lootBags", c -> LootBagManager.getInstance().getLootBags().stream().map(LootBag::getInternalName).collect(Collectors.toList()));
    this.paperCommandManager.registerCommand(new LootBagCommand());
    this.paperCommandManager.registerCommand(new HypeBoxCommand());
    this.paperCommandManager.registerCommand(new HypeViewCommand(this));
    this.paperCommandManager.registerCommand(new LootBagsCommand());
  }
  
  private void registerListeners() {
    PluginManager manager = getServer().getPluginManager();
    manager.registerEvents(new LootBagListener(this), this);
    manager.registerEvents(new HyperBoxListener(this), this);
  }
  
  public void onDisable() {
    this.manager.saveToDisk();
    this.animationManager.getAnimationHashMap().values().forEach(CrateAnimation::killAnimation);
  }
}


/*
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.2.26
 */