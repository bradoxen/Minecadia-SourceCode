package org.infusedpvp.revives;

import co.aikar.commands.PaperCommandManager;
import java.text.SimpleDateFormat;
import java.util.Iterator;
import java.util.Locale;
import java.util.TimeZone;
import java.util.UUID;
import org.bukkit.plugin.java.JavaPlugin;
import org.infusedpvp.commons.utils.Logger;
import org.infusedpvp.commons.utils.StringUtil;
import org.infusedpvp.revives.commands.ReviveCommand;
import org.infusedpvp.revives.listeners.PlayerDeathListener;
import org.infusedpvp.revives.listeners.ProfileListener;

public class RevivePlugin extends JavaPlugin {
   private final SimpleDateFormat format;
   private ReviveManager reviveManager;

   public RevivePlugin() {
      this.format = new SimpleDateFormat("MM/dd/yy, h:mm aa", Locale.US);
   }

   public static RevivePlugin getInstance() {
      return (RevivePlugin)getPlugin(RevivePlugin.class);
   }

   public static String prefix(String str, Object... objects) {
      return StringUtil.color("&c&lRevive &8&l➼ &f" + StringUtil.colorFormat(str, objects));
   }

   public void onDisable() {
      int c = 0;

      for(Iterator var2 = this.reviveManager.getPlayerDeaths().keySet().iterator(); var2.hasNext(); ++c) {
         UUID uuid = (UUID)var2.next();
         this.reviveManager.savePlayerData(uuid);
      }

      Logger.log(this, "Saving " + c + " players revives.");
   }

   public void onEnable() {
      this.format.setTimeZone(TimeZone.getTimeZone("EST"));
      this.reviveManager = new ReviveManager(this);
      PaperCommandManager paperCommandManager = new PaperCommandManager(this);
      paperCommandManager.registerCommand(new ReviveCommand(this.reviveManager));
      this.getServer().getPluginManager().registerEvents(new PlayerDeathListener(), this);
      this.getServer().getPluginManager().registerEvents(new ProfileListener(this), this);
   }

   public SimpleDateFormat getFormat() {
      return this.format;
   }

   public ReviveManager getReviveManager() {
      return this.reviveManager;
   }
}
