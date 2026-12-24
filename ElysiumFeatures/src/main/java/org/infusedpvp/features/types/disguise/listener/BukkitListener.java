package org.infusedpvp.features.types.disguise.listener;

import com.massivecraft.factions.zcore.nbtapi.NBTItem;
import org.bukkit.Material;
import org.bukkit.craftbukkit.v1_8_R3.CraftWorld;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockPlaceEvent;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.player.PlayerItemConsumeEvent;
import org.bukkit.event.player.PlayerKickEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.inventory.ItemStack;
import org.infusedpvp.features.types.disguise.DisguisesFeature;
import org.infusedpvp.features.types.disguise.data.DisguisePotionType;
import org.infusedpvp.features.types.disguise.data.Timer;
import org.infusedpvp.features.types.disguise.service.DisguiseService;
import org.infusedpvp.modules.utils.FlightUtils;

public class BukkitListener implements Listener {
    private final DisguisesFeature feature;

    public BukkitListener(DisguisesFeature feature) {
        this.feature = feature;
    }

    @EventHandler
    public void onQuit(PlayerQuitEvent event) {
        this.feature.getDisguiseService().undisguisePlayer(event.getPlayer(), false);
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onKick(PlayerKickEvent event) {
        this.feature.getDisguiseService().undisguisePlayer(event.getPlayer(), false);
    }

    @EventHandler
    public void onItemConsume(PlayerItemConsumeEvent event) {
        ItemStack handItem = event.getPlayer().getInventory().getItemInHand();
        if (handItem == null)
            return;
        if (!handItem.hasItemMeta())
            return;
        String disguisePotionName = new NBTItem(handItem).getString("disguise_potion");
        if (disguisePotionName != null) {
            event.setCancelled(true);
            DisguisePotionType disguisePotionType = DisguisePotionType.valueOf(disguisePotionName);
            Player player = event.getPlayer();
            DisguiseService disguiseService = this.feature.getDisguiseService();
            if (!FlightUtils.isInWhitelistedWorld(player))
                return;
            if (disguiseService.isDisguised(player)) {
                player.sendMessage(this.feature.prefix("&cYou are already disguised!"));
                return;
            }
            if (handItem.getAmount() > 1) {
                handItem.setAmount(handItem.getAmount() - 1);
            } else {
                event.getPlayer().getInventory().setItemInHand(new ItemStack(Material.AIR));
            }
            event.getPlayer().updateInventory();
            disguiseService.disguisePlayer(event.getPlayer(), true, disguisePotionType.getEntityTypeFunc().apply(((CraftWorld) player.getWorld()).getHandle()));
            player.sendMessage(this.feature.prefix("You have been disguised as a {0} &7for {1}", disguisePotionType.getDisplayName(), "&b" + disguisePotionType.getTimeFormatted()));
            Timer timer = new Timer();
            timer.onUpdate(remaining -> {
                if (disguiseService.isDisguised(player) && player.isOnline()) {
                    if (remaining == 15 || remaining == 10 || remaining <= 5)
                        player.sendMessage(this.feature.prefix("Your disguise will expire in &b{0} &7seconds!", remaining));
                    return false;
                }
                return true;
            });
            timer.onEnd(() -> {
                if (disguiseService.isDisguised(player) && player.isOnline()) {
                    disguiseService.undisguisePlayer(player);
                    player.sendMessage(this.feature.prefix("Your disguise has expired!"));
                }
            });
            timer.start(disguisePotionType.getTimeSeconds());
        }
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onEntityDamageByEntity(EntityDamageByEntityEvent event) {
        if (!(event.getEntity() instanceof Player) || !(event.getDamager() instanceof Player))
            return;
        Player player = (Player) event.getEntity();
        DisguiseService disguiseService = this.feature.getDisguiseService();
        if (disguiseService.isDisguised(player)) {
            disguiseService.undisguisePlayer(player);
            player.sendMessage(this.feature.prefix("&cYou have been undisguised because you were attacked!"));
        }
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onDamage(EntityDamageByEntityEvent event) {
        if (!(event.getDamager() instanceof Player))
            return;
        Player player = (Player) event.getDamager();
        DisguiseService disguiseService = this.feature.getDisguiseService();
        if (disguiseService.isDisguised(player)) {
            disguiseService.undisguisePlayer(player);
            player.sendMessage(this.feature.prefix("&cYou have been undisguised because you attacked!"));
        }
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onBlockPlaceEvent(BlockPlaceEvent event) {
        Player player = event.getPlayer();
        if (event.isCancelled())
            return;
        DisguiseService disguiseService = this.feature.getDisguiseService();
        if (disguiseService.isDisguised(player)) {
            disguiseService.undisguisePlayer(player);
            player.sendMessage(this.feature.prefix("&cYou have been undisguised because you placed a block!"));
        }
    }
}


