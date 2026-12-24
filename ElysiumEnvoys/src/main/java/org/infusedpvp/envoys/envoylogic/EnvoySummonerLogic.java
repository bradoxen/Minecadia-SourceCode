package org.infusedpvp.envoys.envoylogic;

import java.util.Arrays;
import java.util.Iterator;
import java.util.List;
import java.util.stream.Collectors;
import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.ItemFlag;
import org.bukkit.inventory.ItemStack;
import org.infusedpvp.commons.item.ItemBuilder;
import org.infusedpvp.commons.nbt.NBTEditor;
import org.infusedpvp.commons.utils.LocUtil;
import org.infusedpvp.commons.utils.Pair;
import org.infusedpvp.envoys.EnvoyPlugin;
import org.infusedpvp.envoys.config.api.Envoy;

public class EnvoySummonerLogic implements Listener {
   public static Pair<ItemStack, Envoy> makeEnvoySummoner(String envoyType) {
      try {
         Envoy envoy2 = (Envoy)EnvoyPlugin.getInstance().getConfigService().getConfig().envoys.stream().filter((envoy1) -> {
            return envoy1.type_name.equals(envoyType);
         }).findFirst().orElse((Object)null);
         if (envoy2 == null) {
            return null;
         } else {
            ItemStack typeStack = EnvoyPlugin.getInstance().getEssentials().getItemDb().get(envoy2.summoner_item_material, 1);
            return typeStack == null ? null : Pair.of(NBTEditor.set((new ItemBuilder(typeStack.getType())).amount(1).name(envoy2.summoner_item_name_format.replace("{display_name}", envoy2.display_name)).lore(Arrays.asList(" ", "&fThis mystical summoner starts an", "&fEnvoy event in the &4&lWarZone&f.", " ", "&7&oRight click me to use it.", " ")).flag(ItemFlag.HIDE_ENCHANTS).flag(ItemFlag.HIDE_POTION_EFFECTS).flag(ItemFlag.HIDE_UNBREAKABLE), envoyType, "envoyType"), envoy2);
         }
      } catch (Throwable var3) {
         EnvoyPlugin.panic(var3);
         return null;
      }
   }

   @EventHandler(
      priority = EventPriority.HIGHEST
   )
   public void onInteract(PlayerInteractEvent event) throws Exception {
      Player player = event.getPlayer();
      ItemStack itemStack = event.getItem();
      if (event.getAction() == Action.RIGHT_CLICK_AIR || event.getAction() == Action.RIGHT_CLICK_BLOCK) {
         if (itemStack != null && itemStack.hasItemMeta() && NBTEditor.contains(itemStack, "envoyType")) {
            String envoyTypeStr = NBTEditor.getString(itemStack, "envoyType");
            Envoy envoy = (Envoy)EnvoyPlugin.getInstance().getConfigService().getConfig().envoys.stream().filter((envoy1) -> {
               return envoy1.type_name.equals(envoyTypeStr);
            }).findFirst().orElse((Object)null);
            if (envoy != null) {
               Iterator var6 = ((List)envoy.chest_locations.stream().map(LocUtil::deserializeLocation).collect(Collectors.toList())).iterator();

               while(var6.hasNext()) {
                  Location location = (Location)var6.next();
                  ItemStack blockStack = EnvoyPlugin.getInstance().getEssentials().getItemDb().get(envoy.block_material);
                  if (location.getBlock().hasMetadata("envoyType") && location.getBlock().getType() == blockStack.getType()) {
                     player.sendMessage(EnvoyPlugin.prefix("&cThis envoy is already running!"));
                     return;
                  }
               }

               if (EnvoySpawnLogic.start(envoy.type_name)) {
                  if (itemStack.getAmount() <= 1) {
                     player.getInventory().remove(itemStack);
                  } else {
                     itemStack.setAmount(itemStack.getAmount() - 1);
                  }

                  player.updateInventory();
               } else {
                  player.sendMessage(EnvoyPlugin.prefix("&cUnable to start this envoy right now, it may already be running."));
               }
            } else {
               player.sendMessage(EnvoyPlugin.prefix("&cThis envoy summoner appears to be invalid!"));
            }
         }

      }
   }
}
