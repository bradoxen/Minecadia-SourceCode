package org.infusedpvp.modules.modules.types.carnage;

import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;
import org.infusedpvp.modules.modules.Module;
import org.infusedpvp.modules.modules.ModuleInfo;
import org.infusedpvp.modules.ModulesPlugin;
import org.github.paperspigot.Title;
import org.infusedpvp.commons.runnable.RunnableBuilder;
import org.infusedpvp.commons.utils.StringUtil;

@ModuleInfo(getInternalName = "CARNAGE")
public class CarnageModule extends Module implements Listener {
  public boolean carnage = ModulesPlugin.getInstance().getConfig().getBoolean("carnage");
  
  public String prefix(String string, Object... arguments) {
    return StringUtil.color("&4&lCarnage &8➼ &7") + StringUtil.colorFormat(string, arguments);
  }
  
  public void onStart() {
    registerCommand(new CarnageCommand(this));
  }
  
  @EventHandler
  public void onPlayerJoin(PlayerJoinEvent event) {
    Player player = event.getPlayer();
    if (!this.carnage)
      return; 
    RunnableBuilder.bind(() -> {
          player.sendTitle(new Title(StringUtil.color("&f&k!&C&L☣&f&k!&r &4&lCARNAGE MODE &f&k!&C&L☣&f&k!&r"), StringUtil.color("&7&NCarnage&7 is enabled, /carnage for gear!"), 10, 60, 10));
          player.sendMessage("");
          player.sendMessage(StringUtil.center("&f&k!&C&L☣&f&k!&r &4&lCARNAGE MODE &f&k!&C&L☣&f&k!&r"));
          player.sendMessage(StringUtil.center(""));
          player.sendMessage(StringUtil.center("&7Carnage mode is &a&lENABLED&7 you will now be able to"));
          player.sendMessage(StringUtil.center("&7execute /carnage to get &cOP GEAR&7 If you want more OP"));
          player.sendMessage(StringUtil.center("&7gear you can head to &cstore.elysiumnetwork.com&7 and purchase"));
          player.sendMessage(StringUtil.center("&7the &2&lUNLEASHED&7 Carnage bundle for better gear and items!"));
          player.sendMessage(StringUtil.center(""));
        }).runSyncLater(40L);
  }
}


/*
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.2.26
 */