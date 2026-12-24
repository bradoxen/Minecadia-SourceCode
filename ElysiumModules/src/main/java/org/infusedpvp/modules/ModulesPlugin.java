package org.infusedpvp.modules;

import co.aikar.commands.InvalidCommandArgument;
import co.aikar.commands.PaperCommandManager;
import com.github.sirblobman.combatlogx.api.ICombatLogX;
import com.github.sirblobman.combatlogx.api.manager.ICombatManager;
import lombok.Getter;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.command.Command;
import org.bukkit.command.CommandMap;
import org.bukkit.command.SimpleCommandMap;
import org.bukkit.plugin.Plugin;
import org.bukkit.plugin.java.JavaPlugin;
import org.infusedpvp.commons.scoreboard.AssembleStyle;
import org.infusedpvp.commons.scoreboard.custom.ScoreboardManager;
import org.infusedpvp.commons.utils.Logger;
import org.infusedpvp.commons.utils.StringUtil;
import org.infusedpvp.modules.commands.*;
import org.infusedpvp.modules.database.mongo.MongoManager;
import org.infusedpvp.modules.menus.ChatColorMenu;
import org.infusedpvp.modules.modules.ModuleManager;
import org.infusedpvp.modules.modules.types.*;
import org.infusedpvp.modules.modules.types.carnage.CarnageModule;
import org.infusedpvp.modules.modules.types.end.EndModule;
import org.infusedpvp.modules.modules.types.patches.*;
import org.infusedpvp.modules.profiles.ProfileHandler;
import org.infusedpvp.modules.struct.GiveawayManager;
import org.infusedpvp.modules.struct.PlaceholderAPIHook;
import org.infusedpvp.modules.tasks.GiveawayTask;
import org.infusedpvp.modules.utils.FlightUtils;
import org.infusedpvp.modules.utils.LuckPermsUtils;

import java.lang.reflect.Field;
import java.util.Arrays;
import java.util.Map;

@Getter
public class ModulesPlugin extends JavaPlugin {
  private ModuleManager moduleManager;
  private ProfileHandler profileManager;
  private GiveawayManager giveawayManager;
  public ICombatManager combatManager;
  private ScoreboardManager scoreboardManager;
  private PaperCommandManager paperCommandManager;

  public static ModulesPlugin getInstance() {
    return getPlugin(ModulesPlugin.class);
  }

  public static String prefix(String string, Object... arguments) {
    return StringUtil.color("&b&lModules &8➼ &7") + StringUtil.colorFormat(string, arguments);
  }

  @Override
  public void onEnable() {
    this.paperCommandManager = new PaperCommandManager(this);
    saveDefaultConfig();

    // Unregister FAWE /mask and /masks
    unregisterFAWECommands("mask", "masks");

    // === Mongo connection control ===
    boolean useMongo = getConfig().getBoolean("mongo.enabled", false);
    MongoManager.setEnabled(useMongo);

    if (useMongo) {
      try {
        String host = getConfig().getString("mongo.host", "127.0.0.1");
        int port = getConfig().getInt("mongo.port", 27017);
        boolean auth = getConfig().getBoolean("mongo.authenticate", false);
        String username = getConfig().getString("mongo.username", "");
        String password = getConfig().getString("mongo.password", "");
        String authDb = getConfig().getString("mongo.authDb", "admin");

        MongoManager.connect(host, port, auth, username, password, authDb);
        Logger.log("MongoManager: connected to " + host + ":" + port);
      } catch (Exception e) {
        Logger.log("&c[ModulesPlugin] Failed to connect to MongoDB: " + e.getMessage());
        e.printStackTrace();
        MongoManager.setEnabled(false);
      }
    } else {
      Logger.log("MongoDB disabled in config (mongo.enabled=false). Running in offline profile mode.");
    }

    Logger.log("InfusedModules Pre-Log");

    try {
      LuckPermsUtils.init();
    } catch (Exception e) {
      Logger.log("LuckPermsUtils.init() failed: " + e.getMessage());
      e.printStackTrace();
    }

    if (getConfig().getBoolean("factions")) {
      loadModules();
      loadCommands();
      registerManagers(useMongo);
      init();
    }

    Logger.printBox(ChatColor.GREEN, "InfusedModules has successfully loaded!");

    try {
      new PlaceholderAPIHook().register();
    } catch (Exception e) {
      Logger.log("PlaceholderAPI hook failed: " + e.getMessage());
      e.printStackTrace();
    }

    try {
      Plugin combatPlugin = Bukkit.getPluginManager().getPlugin("CombatLogX");
      if (combatPlugin instanceof ICombatLogX) {
        this.combatManager = ((ICombatLogX) combatPlugin).getCombatManager();
      } else {
        Logger.log("CombatLogX not found or incompatible. combatManager disabled.");
        this.combatManager = null;
      }
    } catch (Exception e) {
      Logger.log("Failed to obtain CombatLogX combat manager: " + e.getMessage());
      e.printStackTrace();
      this.combatManager = null;
    }

    try {
      registerScoreBoard();
    } catch (Exception e) {
      Logger.log("Failed to initialize scoreboard: " + e.getMessage());
      e.printStackTrace();
      this.scoreboardManager = null;
    }

    try {
      Bukkit.getPluginManager().registerEvents(new ChatColorMenu(), this);
    } catch (Exception e) {
      Logger.log("Failed to register ChatColorMenu events: " + e.getMessage());
      e.printStackTrace();
    }
  }

  private void unregisterFAWECommands(String... names) {
    try {
      Field commandMapField = Bukkit.getServer().getClass().getDeclaredField("commandMap");
      commandMapField.setAccessible(true);
      CommandMap commandMap = (CommandMap) commandMapField.get(Bukkit.getServer());

      if (commandMap instanceof SimpleCommandMap) {
        Field knownCommandsField = SimpleCommandMap.class.getDeclaredField("knownCommands");
        knownCommandsField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, Command> knownCommands = (Map<String, Command>) knownCommandsField.get(commandMap);

        for (String name : names) {
          Command removed = knownCommands.remove(name.toLowerCase());
          if (removed != null) {
            getLogger().info("Unregistered FAWE command: /" + name);
          }
        }
      }
    } catch (Exception e) {
      getLogger().warning("Failed to unregister FAWE commands: " + e.getMessage());
    }
  }

  private void loadModules() {
    this.moduleManager = new ModuleManager(this);
    Arrays.asList(
            new ProfileModule(),
            new PlayerPatchesModule(),
            new WorldPatchesModule(),
            new RedStonePatchesModule(),
            new WarzonePatchesModule(),
            new FlightModule(),
            new AntiLagModule(),
            new ItemProtectionModule(),
            new PlayerDeathModule(),
            new ShortcutModule(),
            new CreeperModule(),
            new FoodIncreaseModule(),
            new AutoAnnouncerModule(),
            new AntiCrashModule(),
            new StackedPotsModule(),
            new JoinModule(),
            new PlayerCountModule(),
            new DamageCapModule(),
            new LunarModule(),
            new DonatorModule(),
            new ElevatorModule(),
            new ArmorSwapModule(),
            new ChatModule(),
            new BetterEssentialsModule(),
            new CarnageModule(),
            new GraceModule(),
            new WebHookModule(),
            new EndModule()
    ).forEach(module -> this.moduleManager.registerModule(module));
  }

  private void registerScoreBoard() {
    this.scoreboardManager = new ScoreboardManager(this, 20, AssembleStyle.MODERN);
    this.scoreboardManager.register();
    this.scoreboardManager.addBoard(new ElysiumScoreboard());
    Logger.log("ScoreboardManager registered.");
  }

  private void registerManagers(boolean useMongo) {
    this.profileManager = new ProfileHandler(useMongo);
    this.giveawayManager = new GiveawayManager();
  }

  private void loadCommands() {
    this.paperCommandManager.getCommandContexts().registerContext(GiveawayTask.class, c -> {
      String arg = c.popFirstArg();
      GiveawayTask giveawayTask = this.giveawayManager.getByName(arg);

      if (giveawayTask != null) return giveawayTask;

      throw new InvalidCommandArgument(prefix("&cThe giveaway '{0}' does not exist.", arg));
    });

    Arrays.asList(
            new BuyCommand(),
            new ChatColorCommand(),
            new CopyInvCommand(),
            new GiveallCommand(),
            new LoreCommand(),
            new ModuleCommand(),
            new PerformanceCommand(),
            new ProfileCommand(),
            new RenameCommand(),
            new PotsCommand(),
            new InvseeCommand(),
            new HelpCommand(),
            new PlayerCountCommand(),
            new GiveawayCommand(this),
            new SetCapCommand(),
            new LootCommand(),
            new PlaytimeCommand(),
            new SetItemCommand(),
            new GraceCommand()
    ).forEach(baseCommand -> this.paperCommandManager.registerCommand(baseCommand));
  }

  private void init() {
    FlightUtils.init();
  }

  @Override
  public void onDisable() {
    if (this.moduleManager != null) this.moduleManager.saveModuleState();
    if (this.profileManager != null) this.profileManager.save();

    if (this.scoreboardManager != null && this.scoreboardManager.getAssemble() != null) {
      try {
        this.scoreboardManager.getAssemble().cleanup();
      } catch (Exception e) {
        Logger.log("Error during scoreboard cleanup: " + e.getMessage());
        e.printStackTrace();
      }
    }

    MongoManager.close();
  }
}
