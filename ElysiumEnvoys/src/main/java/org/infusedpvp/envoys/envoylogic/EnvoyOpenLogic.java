package org.infusedpvp.envoys.envoylogic;

import com.gmail.filoghost.holographicdisplays.api.Hologram;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map.Entry;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Collectors;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.metadata.MetadataValue;
import org.infusedpvp.commons.utils.FireworkUtil;
import org.infusedpvp.commons.utils.LocUtil;
import org.infusedpvp.commons.utils.RandomUtil;
import org.infusedpvp.commons.utils.inventory.InvUtil;
import org.infusedpvp.envoys.EnvoyPlugin;
import org.infusedpvp.envoys.config.api.Envoy;
import org.infusedpvp.envoys.event.EnvoyOpenEvent;
import org.infusedpvp.lootmanager.struct.Reward;

public class EnvoyOpenLogic implements Listener {
   public static List<Reward> getRewards(Envoy envoy) {
      ArrayList<Reward> rewardList = new ArrayList();
      int rewardCount;
      ArrayList rewardsToChooseFrom;
      int i;
      int safety;
      Reward reward;
      if (envoy.type_name.equalsIgnoreCase("default")) {
         rewardCount = RandomUtil.getRandInt(envoy.min_rewards_per_chest, envoy.max_rewards_per_chest);
         rewardsToChooseFrom = new ArrayList(EnvoyPlugin.getInstance().getDefaultEnvoyTable().getActiveTable().getRewards());
         Collections.shuffle(rewardsToChooseFrom);
         i = 0;

         for(safety = 1000; rewardList.size() < rewardCount; i = (i + 1) % rewardsToChooseFrom.size()) {
            --safety;
            if (safety <= 0) {
               break;
            }

            reward = (Reward)rewardsToChooseFrom.get(i);
            System.out.println("Reward -> " + reward.getItemStack().getItemMeta().getDisplayName() + " chance " + reward.getChance());
            if (RandomUtil.getChance(reward.getChance())) {
               rewardList.add(reward);
            }
         }
      } else if (envoy.type_name.equalsIgnoreCase("heroic")) {
         rewardCount = RandomUtil.getRandInt(envoy.min_rewards_per_chest, envoy.max_rewards_per_chest);
         rewardsToChooseFrom = new ArrayList(EnvoyPlugin.getInstance().getHeroicEnvoyTable().getActiveTable().getRewards());
         Collections.shuffle(rewardsToChooseFrom);
         i = 0;

         for(safety = 1000; rewardList.size() < rewardCount; i = (i + 1) % rewardsToChooseFrom.size()) {
            --safety;
            if (safety <= 0) {
               break;
            }

            reward = (Reward)rewardsToChooseFrom.get(i);
            System.out.println("Reward -> " + reward.getItemStack().getItemMeta().getDisplayName() + " chance " + reward.getChance());
            if (RandomUtil.getChance(reward.getChance())) {
               rewardList.add(reward);
            }
         }
      }

      return rewardList;
   }

   @EventHandler(
      priority = EventPriority.HIGHEST,
      ignoreCancelled = true
   )
   public void onInteract(PlayerInteractEvent event) {
      Player player = event.getPlayer();
      Block block = event.getClickedBlock();
      if (block.hasMetadata("envoyType")) {
         try {
            String envoyTypeStr = ((MetadataValue)block.getMetadata("envoyType").get(0)).asString();
            Envoy envoy = (Envoy)EnvoyPlugin.getInstance().getConfigService().getConfig().envoys.stream().filter((envoy1) -> {
               return envoy1.type_name.equals(envoyTypeStr);
            }).findFirst().orElseThrow(() -> {
               return new Exception("invalid envoyType in clicked block");
            });
            EnvoyOpenEvent openEvent = new EnvoyOpenEvent(envoy.type_name, player, block);
            openEvent.call();
            if (!openEvent.isCancelled()) {
               block.removeMetadata("envoyType", EnvoyPlugin.getInstance());
               block.setType(Material.AIR);
               if (block.hasMetadata("envoyHolo")) {
                  Hologram asyncHolo = (Hologram)((MetadataValue)block.getMetadata("envoyHolo").get(0)).value();
                  asyncHolo.delete();
               }

               FireworkUtil.randomFirework(block.getLocation().clone().add(0.5D, 0.5D, 0.5D));
               HashMap<Reward, AtomicInteger> rewardCounts = new HashMap();
               Iterator var8 = getRewards(envoy).iterator();

               while(var8.hasNext()) {
                  Reward reward = (Reward)var8.next();
                  InvUtil.addItems(player, reward.getItemStack());
                  ((AtomicInteger)rewardCounts.computeIfAbsent(reward, (name) -> {
                     return new AtomicInteger();
                  })).getAndIncrement();
               }

               var8 = rewardCounts.entrySet().iterator();

               while(var8.hasNext()) {
                  Entry<Reward, AtomicInteger> entry = (Entry)var8.next();
                  player.sendMessage(EnvoyPlugin.prefix(EnvoyPlugin.getInstance().getConfigService().getConfig().reward_message_format.replace("{reward}", ((Reward)entry.getKey()).getItemStack().getItemMeta().getDisplayName() + " &8(&fx" + entry.getValue() + "&8)")));
               }

               int chests = 0;
               Iterator var15 = ((List)envoy.chest_locations.stream().map(LocUtil::deserializeLocation).collect(Collectors.toList())).iterator();

               while(var15.hasNext()) {
                  Location location = (Location)var15.next();
                  if (location.getBlock().getType() != Material.AIR) {
                     ++chests;
                  }
               }

               if (chests == 0) {
                  EnvoySpawnLogic.stop(envoy.type_name);
               }
            }
         } catch (Throwable var11) {
            EnvoyPlugin.panic(var11);
         }
      }

   }
}
