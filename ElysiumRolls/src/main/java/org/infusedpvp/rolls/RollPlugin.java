package org.infusedpvp.rolls;

import co.aikar.commands.InvalidCommandArgument;
import co.aikar.commands.PaperCommandManager;
import lombok.Getter;
import org.bukkit.Material;
import org.bukkit.plugin.java.JavaPlugin;
import org.infusedpvp.commons.utils.Logger;
import org.infusedpvp.commons.utils.StringUtil;
import org.infusedpvp.commons.utils.inventory.InventoryManager;
import org.infusedpvp.lootmanager.LootManagerPlugin;
import org.infusedpvp.lootmanager.manager.LootManager;
import org.infusedpvp.rolls.commands.RollCommand;
import org.infusedpvp.rolls.listeners.RollHotFixListener;
import org.infusedpvp.rolls.struct.RewardManager;
import org.infusedpvp.rolls.struct.RollType;

@Getter
public class RollPlugin extends JavaPlugin {
   private PaperCommandManager paperCommandManager;
   private RewardManager rewardManager;
   private LootManager lootManager;
   private InventoryManager inventoryManager;

   public static RollPlugin getInstance() {
      return (RollPlugin) getPlugin(RollPlugin.class);
   }

   public static String prefix(String string, Object... arguments) {
      return StringUtil.color("&6&lRoll Casino &8➼ &7" + StringUtil.colorFormat(string, arguments));
   }

   public void onEnable() {
      this.saveDefaultConfig();
      Logger.log(this, "Roll Tickets are now enabled!");
      this.paperCommandManager = new PaperCommandManager(this);
      this.registerRewards();
      this.registerCommands();
      this.getServer().getPluginManager().registerEvents(new RollHotFixListener(), this);
   }

   private void registerRewards() {
      this.inventoryManager = new InventoryManager(this);
      this.inventoryManager.init();
      this.lootManager = LootManagerPlugin.getInstance().getLootTableManager();
      RollType[] var1 = RollType.values();
      int var2 = var1.length;

      for(int var3 = 0; var3 < var2; ++var3) {
         RollType value = var1[var3];
         this.lootManager.addTable(value.getInternalName() + "_SLOT", Material.DOUBLE_PLANT);
      }

      this.rewardManager = new RewardManager(this);
   }

   public void onDisable() {
      this.saveConfig();
   }

   private void registerCommands() {
      this.getPaperCommandManager().getCommandContexts().registerContext(RollType.class, (c) -> {
         String arg = c.popFirstArg();
         if (arg == null) {
            throw new InvalidCommandArgument(prefix("&cYou must specify a RollType."));
         } else {
            RollType type = this.tryToParse(arg);
            if (type != null) {
               return type;
            } else {
               throw new InvalidCommandArgument(prefix("&cThe RollType '{0}' does not exist.", arg));
            }
         }
      });
      this.getPaperCommandManager().registerCommand(new RollCommand(this));
   }

   private RollType tryToParse(String string) {
      try {
         RollType type = RollType.valueOf(string.toUpperCase());
         return type;
      } catch (Exception var4) {
         return null;
      }
   }

}
