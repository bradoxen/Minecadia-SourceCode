package org.infusedpvp.modules.modules.types;

import com.lunarclient.bukkitapi.LunarClientAPI;
import com.lunarclient.bukkitapi.nethandler.client.LCPacketNotification;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;
import org.infusedpvp.commons.runnable.RunnableBuilder;
import org.infusedpvp.commons.utils.StringUtil;
import org.infusedpvp.modules.modules.Module;
import org.infusedpvp.modules.modules.ModuleInfo;

@ModuleInfo(getInternalName = "Lunar")
public class LunarModule extends Module implements Listener {
  @EventHandler(priority = EventPriority.MONITOR)
  public void onLunarJoin(PlayerJoinEvent event) {
    Player player = event.getPlayer();
    RunnableBuilder.bind(() -> {
          if (!LunarClientAPI.getInstance().isRunningLunarClient(player))
            return; 
          LunarClientAPI.getInstance().sendPacket(player, new LCPacketNotification(StringUtil.color("&5&lInfused&d&lPvP &7| &fWelcome to Galactic"), 6000L, "HIGH"));
          if (player.hasPermission("infused.admin"))
            LunarClientAPI.getInstance().giveAllStaffModules(player); 
        }).runAsyncLater(20L);
  }
}


/*
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.2.26
 */