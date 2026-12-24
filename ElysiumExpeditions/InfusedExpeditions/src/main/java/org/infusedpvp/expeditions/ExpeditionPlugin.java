package org.infusedpvp.expeditions;

import co.aikar.commands.InvalidCommandArgument;
import co.aikar.commands.PaperCommandManager;
import com.earth2me.essentials.Essentials;
import java.io.File;
import java.util.Arrays;
import java.util.stream.Collectors;
import lombok.Getter;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.entity.Entity;
import org.bukkit.plugin.PluginManager;
import org.bukkit.plugin.java.JavaPlugin;
import org.infusedpvp.commons.utils.StringUtil;
import org.infusedpvp.expeditions.commands.ExpeditionCommand;
import org.infusedpvp.expeditions.commands.ExpeditionsCommand;
import org.infusedpvp.expeditions.data.file.BonusFileStorage;
import org.infusedpvp.expeditions.data.file.ChestLocations;
import org.infusedpvp.expeditions.data.file.DisallowedCommands;
import org.infusedpvp.expeditions.data.file.SpawnLocations;
import org.infusedpvp.expeditions.listeners.ExpeditionItemListener;
import org.infusedpvp.expeditions.listeners.ExpeditionLogicListener;
import org.infusedpvp.expeditions.listeners.MobLogicListener;
import org.infusedpvp.expeditions.manager.ExpeditionManager;
import org.infusedpvp.expeditions.manager.ExpeditionMobManager;
import org.infusedpvp.expeditions.sb.ExpeditionScoreboard;
import org.infusedpvp.expeditions.struct.ExpeditionTier;
import org.infusedpvp.expeditions.struct.ExpeditionType;
import org.infusedpvp.expeditions.struct.bonus.ExpeditionBonus;
import org.infusedpvp.expeditions.struct.item.ExpeditionItems;
import org.infusedpvp.expeditions.tasks.BoosterExpirationTask;
import org.infusedpvp.expeditions.tasks.ChestWaveTask;
import org.infusedpvp.expeditions.tasks.MobDistanceTask;
import org.infusedpvp.lootmanager.LootManagerPlugin;
import org.infusedpvp.modules.ModulesPlugin;

@Getter
public class ExpeditionPlugin extends JavaPlugin {
  private ExpeditionManager expeditionManager;
  private ExpeditionMobManager expeditionMobManager;
  private BonusFileStorage bonusFilestorage;
  private ChestLocations chestLocationsFile;
  private SpawnLocations spawnLocationsFile;
  private DisallowedCommands disallowedCommands;
  private PaperCommandManager paperCommandManager;
  private File rewardsFile;

  private Essentials essentials;

  public static String prefix(String message, Object... arguments) {
    return StringUtil.color("&6&lExpeditions &8➼ &7") + StringUtil.colorFormat(message, arguments);
  }

  public static ExpeditionPlugin getInstance() {
    return getPlugin(ExpeditionPlugin.class);
  }

  @Override
  public void onEnable() {
    this.essentials = (Essentials) Bukkit.getPluginManager().getPlugin("Essentials");
    this.rewardsFile = new File(getDataFolder(), "toggled_rewards.json");

    this.expeditionManager = new ExpeditionManager();
    this.expeditionMobManager = new ExpeditionMobManager(this);

    setupFiles();
    setupLocations();
    registerListeners();
    registerCommands();
    makeLootTables();

    new ChestWaveTask(this.expeditionManager).runTaskTimer(this, 0L, 20L);
    new MobDistanceTask(this.expeditionManager).runTaskTimer(this, 0L, 100L);
    new BoosterExpirationTask().runTaskTimerAsynchronously(this, 0L, 600L);

    this.chestLocationsFile.setup();
    this.bonusFilestorage.getFromConfig();
    this.bonusFilestorage.clear();
    this.disallowedCommands = new DisallowedCommands();

    this.expeditionManager.loadToggledRewards(this.rewardsFile);

    new ExpeditionItems().setup();

    // Delay scoreboard hook one tick and guard against null scoreboard manager.
    Bukkit.getScheduler().runTask(this, () -> {
      if (ModulesPlugin.getInstance() != null && ModulesPlugin.getInstance().getScoreboardManager() != null) {
        try {
          ModulesPlugin.getInstance()
                  .getScoreboardManager()
                  .addBoard(new ExpeditionScoreboard(ModulesPlugin.getInstance().getScoreboardManager()));
          getLogger().info("Expedition scoreboard successfully hooked into ModulesPlugin.");
        } catch (Exception e) {
          getLogger().warning("Failed to add ExpeditionScoreboard: " + e.getMessage());
          e.printStackTrace();
        }
      } else {
        getLogger().warning("ScoreboardManager is null - Expedition scoreboard not loaded!");
      }
    });
  }

  private void makeLootTables() {
    for (ExpeditionTier tier : ExpeditionTier.values()) {
      LootManagerPlugin.getInstance().getLootTableManager().addTable(tier.name(), Material.EMERALD);
    }
  }

  private void registerListeners() {
    PluginManager manager = getServer().getPluginManager();
    manager.registerEvents(new ExpeditionLogicListener(this), this);
    manager.registerEvents(new MobLogicListener(this), this);
    manager.registerEvents(new ExpeditionItemListener(), this);
  }

  private void registerCommands() {
    this.paperCommandManager = new PaperCommandManager(this);

    this.paperCommandManager.getCommandContexts().registerContext(ExpeditionTier.class, c -> {
      String context = c.popFirstArg();
      ExpeditionTier tier = ExpeditionTier.fromName(context);
      if (tier != null) return tier;
      throw new InvalidCommandArgument(prefix("&cThe tier '{0}' does not exist.", context));
    });

    this.paperCommandManager.getCommandCompletions().registerCompletion(
            "expeditionTiers",
            context -> Arrays.stream(ExpeditionTier.values()).map(Enum::name).collect(Collectors.toList())
    );

    this.paperCommandManager.registerCommand(new ExpeditionCommand(this));
    this.paperCommandManager.registerCommand(new ExpeditionsCommand(this));
  }

  private void setupFiles() {
    this.bonusFilestorage = new BonusFileStorage();
    this.chestLocationsFile = new ChestLocations();
    this.spawnLocationsFile = new SpawnLocations();
  }

  private void setupLocations() {
    Location hub = this.spawnLocationsFile.loadHubFromConfig();
    if (hub != null) ExpeditionType.UNCHARTED_ISLES.setHub(hub);

    for (ExpeditionTier tier : ExpeditionTier.values()) {
      Location l = this.spawnLocationsFile.getForTier(tier);
      if (l != null) tier.setToGo(l);
    }
  }

  @Override
  public void onDisable() {
    if (getExpeditionManager() != null) {
      getExpeditionManager().getTasks().forEach(task -> {
        if (task.getHologram() != null) task.getHologram().delete();
      });
    }

    if (this.expeditionManager != null && this.expeditionManager.getLocations() != null) {
      this.expeditionManager.getLocations().forEach(location -> location.getActiveMobs().forEach(Entity::remove));
    }

    if (this.expeditionManager != null) {
      for (ExpeditionBonus bonus : this.expeditionManager.getCurrentBonuses()) {
        if (!bonus.isValid()) {
          bonus.expire();
          continue;
        }
        this.expeditionManager.saveToggledRewards(this.rewardsFile);
        if (this.bonusFilestorage != null) this.bonusFilestorage.writeBonusToFile(bonus);
      }
    }
  }
}
