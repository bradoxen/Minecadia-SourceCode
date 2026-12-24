package org.infusedpvp.envoys;

import co.aikar.commands.BaseCommand;
import co.aikar.commands.PaperCommandManager;
import com.earth2me.essentials.Essentials;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.plugin.java.JavaPlugin;
import org.infusedpvp.commons.utils.StringUtil;
import org.infusedpvp.envoys.autostart.AutoStart;
import org.infusedpvp.envoys.command.DropGiveCommand;
import org.infusedpvp.envoys.command.EnvoyCommand;
import org.infusedpvp.envoys.config.impl.ConfigService;
import org.infusedpvp.envoys.envoylogic.EnvoyOpenLogic;
import org.infusedpvp.envoys.envoylogic.EnvoySpawnLogic;
import org.infusedpvp.envoys.envoylogic.EnvoySummonerLogic;
import org.infusedpvp.envoys.placemode.PlaceMode;
import org.infusedpvp.lootmanager.LootManagerPlugin;
import org.infusedpvp.lootmanager.struct.LootTable;

public class EnvoyPlugin extends JavaPlugin {
   private static EnvoyPlugin instance;
   private static String prefix;
   private final List<BaseCommand> commandList = new ArrayList();
   private ConfigService configService;
   private LootTable defaultEnvoyTable;
   private LootTable heroicEnvoyTable;
   private PaperCommandManager commandManager;
   public Essentials essentials;

   public static void panic(Throwable t) {
      t.printStackTrace();
      System.err.println(instance.getName() + " has encountered a panic, disabling...");
      Bukkit.getPluginManager().disablePlugin(instance);
   }

   public static String prefix(String message, Object... arguments) {
      return getPrefix() + StringUtil.colorFormat(message, arguments);
   }

   public void onEnable() {
      instance = this;
      this.essentials = (Essentials)Bukkit.getPluginManager().getPlugin("Essentials");
      this.commandManager = new PaperCommandManager(this);
      this.configService = new ConfigService();
      prefix = StringUtil.color("&a&lEnvoys &8➼ &7");
      LootManagerPlugin.getInstance().getLootTableManager().addTable("EnvoyLoot", Material.CHEST);
      this.defaultEnvoyTable = LootManagerPlugin.getInstance().getLootTableManager().findLootTable("EnvoyLoot");
      LootManagerPlugin.getInstance().getLootTableManager().addTable("HeroicEnvoyLoot", Material.CHEST);
      this.heroicEnvoyTable = LootManagerPlugin.getInstance().getLootTableManager().findLootTable("HeroicEnvoyLoot");
      AutoStart.init();
      this.getServer().getPluginManager().registerEvents(new PlaceMode(), this);
      this.getServer().getPluginManager().registerEvents(new EnvoySpawnLogic(), this);
      this.getServer().getPluginManager().registerEvents(new EnvoyOpenLogic(), this);
      this.getServer().getPluginManager().registerEvents(new EnvoySummonerLogic(), this);
      this.registerCommands();
   }

   public void onDisable() {
      this.unregisterCommands();
      this.getConfigService().getConfig().envoys.stream().map((envoy) -> {
         return envoy.type_name;
      }).forEach(EnvoySpawnLogic::stop);
   }

   private void registerCommands() {
      Arrays.asList(new EnvoyCommand(), new DropGiveCommand()).forEach((command) -> {
         this.commandManager.registerCommand(command, true);
         this.commandList.add(command);
      });
      this.commandManager.getCommandCompletions().registerCompletion("envoys", (c) -> {
         return (List)this.configService.getConfig().envoys.stream().map((envoy) -> {
            return envoy.type_name;
         }).collect(Collectors.toList());
      });
   }

   private void unregisterCommands() {
      PaperCommandManager var10001 = this.commandManager;
      this.commandList.forEach(var10001::unregisterCommand);
   }

   public static EnvoyPlugin getInstance() {
      return instance;
   }

   public static String getPrefix() {
      return prefix;
   }

   public List<BaseCommand> getCommandList() {
      return this.commandList;
   }

   public ConfigService getConfigService() {
      return this.configService;
   }

   public LootTable getDefaultEnvoyTable() {
      return this.defaultEnvoyTable;
   }

   public LootTable getHeroicEnvoyTable() {
      return this.heroicEnvoyTable;
   }

   public Essentials getEssentials() {
      return this.essentials;
   }
}
