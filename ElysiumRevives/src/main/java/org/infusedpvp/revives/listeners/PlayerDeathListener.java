package org.infusedpvp.revives.listeners;

import com.google.common.collect.Lists;
import java.util.List;
import java.util.stream.Collectors;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.inventory.ItemStack;
import org.infusedpvp.commons.runnable.RunnableBuilder;
import org.infusedpvp.commons.utils.PlayerUtils;
import org.infusedpvp.commons.utils.SerializedItemStack;
import org.infusedpvp.revives.struct.EnchantInfo;
import org.infusedpvp.revives.struct.PlayerDeath;

public class PlayerDeathListener implements Listener {
   private final List<String> BL = Lists.newArrayList(new String[]{"voyage_rooms_1", "tournament_world", "world_crew", "event_hub"});

   @EventHandler(
      priority = EventPriority.MONITOR,
      ignoreCancelled = true
   )
   public void onDeath(PlayerDeathEvent event) {
      Player player = event.getEntity();
      if (!this.BL.contains(player.getWorld().getName())) {
         List<ItemStack> inv = PlayerUtils.getPlayerInventory(player);
         List<ItemStack> armor = PlayerUtils.getArmorContents(player);
         if (!inv.isEmpty() || !armor.isEmpty()) {
            PlayerDeath death = new PlayerDeath();
            death.setArmor(armor);
            death.setInventory(inv);
            death.setTimeOfDeath(System.currentTimeMillis());
            RunnableBuilder.bind(() -> {
               death.setSerializedArmor((List)armor.stream().map((itemStack) -> {
                  return (new SerializedItemStack(itemStack)).get();
               }).collect(Collectors.toList()));
               death.setSerializedInventory((List)inv.stream().map((itemStack) -> {
                  return (new SerializedItemStack(itemStack)).get();
               }).collect(Collectors.toList()));
            }).runAsync();
            if (player.getKiller() != null) {
               death.setKillerUUID(player.getKiller().getUniqueId());
               death.setKillerName(player.getKiller().getName());
            }

            EnchantInfo info = new EnchantInfo();
            info.setSilenced(player.hasMetadata("silence"));
            info.setCursedMarked(player.hasMetadata("cursedMark"));
            death.setInfo(info);
            death.save(player.getUniqueId());
         }
      }
   }
}
