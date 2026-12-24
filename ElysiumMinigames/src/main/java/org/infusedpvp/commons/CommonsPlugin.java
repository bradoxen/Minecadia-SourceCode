package org.infusedpvp.commons;

import net.milkbowl.vault.economy.Economy;
import org.bukkit.plugin.RegisteredServiceProvider;
import org.bukkit.plugin.java.JavaPlugin;
import org.infusedpvp.commons.commands.CommandManager;
import org.infusedpvp.commons.menu.MenuManager;
import org.infusedpvp.commons.utils.StringUtil;
import org.infusedpvp.commons.utils.inventory.InventoryManager;

public class CommonsPlugin extends JavaPlugin {
   public CommandManager commandManager;
   private Economy economy;
   private InventoryManager inventoryManager;
   private MenuManager menuManager;

   public static CommonsPlugin getInstance() {
      return (CommonsPlugin)getPlugin(CommonsPlugin.class);
   }

   public static String prefix(String message, Object... arguments) {
      return getPrefix() + StringUtil.colorFormat(message, arguments);
   }

   public static String getPrefix() {
      return StringUtil.color("&a&lCommons &8» &f");
   }

   public void onEnable() {
      this.commandManager = new CommandManager(this);
      this.inventoryManager = new InventoryManager(this);
      this.menuManager = new MenuManager(this);
      this.menuManager.loadAll();
      this.inventoryManager.init();
      this.commandManager.loadAll();
   }

   public void onDisable() {
      this.commandManager.unloadAll();
   }

   private void setupEconomy() {
      RegisteredServiceProvider<Economy> rsp = this.getServer().getServicesManager().getRegistration(Economy.class);
      if (rsp != null) {
         this.economy = (Economy)rsp.getProvider();
      }

   }

   public CommandManager getCommandManager() {
      return this.commandManager;
   }

   public Economy getEconomy() {
      return this.economy;
   }

   public InventoryManager getInventoryManager() {
      return this.inventoryManager;
   }

   public MenuManager getMenuManager() {
      return this.menuManager;
   }
}
