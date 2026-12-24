package org.infusedpvp.armorsets;

import co.aikar.commands.InvalidCommandArgument;
import co.aikar.commands.PaperCommandManager;
import java.util.Arrays;
import java.util.stream.Collectors;

import lombok.Getter;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.entity.Entity;
import org.bukkit.entity.EntityType;
import org.bukkit.plugin.PluginManager;
import org.bukkit.plugin.java.JavaPlugin;
import org.infusedpvp.armorsets.abilities.AbilityManager;
import org.infusedpvp.armorsets.abilities.loversability.LoversListener;
import org.infusedpvp.armorsets.commands.ArmorSetCommand;
import org.infusedpvp.armorsets.commands.ArmorSetsCommand;
import org.infusedpvp.armorsets.commands.CrystalCommand;
import org.infusedpvp.armorsets.commands.FixKothCommand;
import org.infusedpvp.armorsets.commands.HeroicArmorCommand;
import org.infusedpvp.armorsets.configuration.DefaultConfig;
import org.infusedpvp.armorsets.configuration.PlayerData;
import org.infusedpvp.armorsets.events.ArmorEventAnalyzer;
import org.infusedpvp.armorsets.items.ItemsFeature;
import org.infusedpvp.armorsets.listeners.ArmorSetListener;
import org.infusedpvp.armorsets.listeners.CrystalListener;
import org.infusedpvp.armorsets.listeners.WorldBorderPatchListener;
import org.infusedpvp.armorsets.sets.ArmorSet;
import org.infusedpvp.armorsets.sets.ArmorSetRegistry;
import org.infusedpvp.armorsets.sets.FounderShard;
import org.infusedpvp.armorsets.sets.types.*;
import org.infusedpvp.armorsets.sets.types.expedition.*;
import org.infusedpvp.armorsets.sets.types.nextmap.DemonicSet;
import org.infusedpvp.armorsets.tasks.ParticleTask;
import org.infusedpvp.armorsets.util.CageUtil;
import org.infusedpvp.commons.utils.StringUtil;
import org.infusedpvp.features.commands.FounderItemsCommand;

public class ArmorSetPlugin extends JavaPlugin {
  private ArmorSetRegistry armorSetRegistry;
  
  private HeroicArmorAPI api;
  
  private PaperCommandManager paperCommandManager;
  
  public ArmorSetRegistry getArmorSetRegistry() {
    return this.armorSetRegistry;
  }
  
  public HeroicArmorAPI getApi() {
    return this.api;
  }
  
  public PaperCommandManager getPaperCommandManager() {
    return this.paperCommandManager;
  }
  
  public static ArmorSetPlugin getInstance() {
    return getPlugin(ArmorSetPlugin.class);
  }

  private DefaultConfig defaultConfig;

  @Getter
  private PlayerData playerData;

  @Getter
  private AbilityManager abilityManager;
  
  public static String getPrefix(String s, boolean heroic) {
    if (heroic)
      return StringUtil.color("&5&lHeroic Armor &8➼ " + s); 
    return StringUtil.color("&2&lArmor Sets &8➼ " + s);
  }
  
  public void onEnable() {
    saveDefaultConfig();
    defaultConfig = new DefaultConfig(this);
    playerData = new PlayerData(this);

    abilityManager = new AbilityManager(this);

    Bukkit.getPluginManager().registerEvents(new LoversListener(this), this);

    this.paperCommandManager = new PaperCommandManager(this);
    this.api = new HeroicArmorAPI(this);
    new ParticleTask().runTaskTimerAsynchronously(this, 0L, 30L);
    registerArmor();
    registerListeners();
    registerCommands();
    new ItemsFeature().setup();
    FounderItemsCommand.getFounders().add(FounderShard.buildItem());
  }
  
  private void registerCommands() {
    this.paperCommandManager.getCommandContexts().registerContext(ArmorSet.class, c -> {
          String arg = c.popFirstArg();
          ArmorSet armorSet = getInstance().getArmorSetRegistry().getByName(arg.toLowerCase());
          if (armorSet != null)
            return armorSet; 
          throw new InvalidCommandArgument(getPrefix(StringUtil.format("&cThe armor set '{0}' does not exist.", arg), false));
        });
    this.paperCommandManager.getCommandCompletions().registerCompletion("armorsets", c -> getInstance().getArmorSetRegistry().getRegisteredSets().stream().map(ArmorSet::getInternalName).collect(Collectors.toList()));
    this.paperCommandManager.registerCommand(new ArmorSetsCommand());
    this.paperCommandManager.registerCommand(new HeroicArmorCommand());
    this.paperCommandManager.registerCommand(new ArmorSetCommand());
    this.paperCommandManager.registerCommand(new FixKothCommand());
    this.paperCommandManager.registerCommand(new CrystalCommand(this));
  }

  /**
   * This is what registers armorsets and allows them to be given through the command.
   * Registered armorsets through this command are also shown in /armorsets!
   */
  private void registerArmor() {
    this.armorSetRegistry = new ArmorSetRegistry(this);
    Arrays.asList(new FortuneSet(getDefaultConfig()), new OrcSet(getDefaultConfig()), new PirateSet(getDefaultConfig()), new RoverSet(getDefaultConfig()), new LeviathanSet(getDefaultConfig()), new ColossalSet(getDefaultConfig()), new KothSet(getDefaultConfig()), new InfernoSet(getDefaultConfig()), new MagmaSet(getDefaultConfig()), new WraithSet(getDefaultConfig()), new DiabloSet(getDefaultConfig()), new AnticSet(), new SerpentSet(), new MermaidSet(), new RelicSet(), new BlizzardSet(getDefaultConfig()), new LuckySet(getDefaultConfig()), new NovaSet(getDefaultConfig()), new WardenSet(getDefaultConfig()))
      
      .forEach(armorSet -> this.armorSetRegistry.registerArmorSet(armorSet));
  }
  
  private void registerListeners() {
    PluginManager manager = getServer().getPluginManager();
    manager.registerEvents(new ArmorEventAnalyzer(), this);
    manager.registerEvents(new ArmorSetListener(), this);
    manager.registerEvents(new CrystalListener(this.armorSetRegistry), this);
    manager.registerEvents(new FounderShard(), this);
    manager.registerEvents(new WorldBorderPatchListener(), this);
    //manager.registerEvents(new ExpeditionSetRestrictListener(), this);
  }
  
  public void onDisable() {
    DiabloSet.getTasks().forEach(diabloAbilityTask -> diabloAbilityTask.getSwords().forEach(Entity::remove));
    InfernoSet.getWebs().forEach(location -> location.getBlock().setType(Material.AIR));
    CageUtil.cages.values().forEach(CageUtil::removeCage);
  }
  
  public void removePrimedTNT(String worldName) {
    World world = Bukkit.getWorld(worldName);
    if (world == null) {
      getLogger().warning("World " + worldName + " does not exist!");
      return;
    } 
    int removedCount = 0;
    for (Entity entity : world.getEntities()) {
      if (entity.getType() == EntityType.PRIMED_TNT) {
        entity.remove();
        removedCount++;
      } 
    } 
    getLogger().info("Removed " + removedCount + " primed TNT entities from world " + worldName + ".");
  }

  public DefaultConfig getDefaultConfig() {
    return defaultConfig;
  }
}


/*
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.2.26
 */