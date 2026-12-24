package org.infusedpvp.features.types.partneritems.items;

import com.lunarclient.bukkitapi.LunarClientAPI;
import com.lunarclient.bukkitapi.nethandler.client.LCPacketWorldBorderCreateNew;
import com.lunarclient.bukkitapi.nethandler.client.LCPacketWorldBorderRemove;

import java.beans.ConstructorProperties;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicInteger;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Color;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.block.BlockPlaceEvent;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.event.player.PlayerMoveEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.event.player.PlayerTeleportEvent;
import org.bukkit.inventory.ItemFlag;
import org.bukkit.inventory.ItemStack;
import org.bukkit.metadata.FixedMetadataValue;
import org.bukkit.plugin.Plugin;
import org.infusedpvp.commons.item.ItemBuilder;
import org.infusedpvp.commons.runnable.RunnableBuilder;
import org.infusedpvp.commons.utils.LocUtil;
import org.infusedpvp.commons.utils.StringUtil;
import org.infusedpvp.features.FeatureManager;
import org.infusedpvp.features.FeaturesPlugin;
import org.infusedpvp.features.types.masks.MasksFeature;
import org.infusedpvp.features.types.partneritems.PartnerItemFeature;
import org.infusedpvp.features.types.partneritems.data.PartnerItem;

public class ExoticBoneItem extends PartnerItem implements Listener {
    private final String itemDisplay;

    private final Map<UUID, HitInfo> hitInfo;

    public ExoticBoneItem() {
        super("Exotic_Bone", ChatColor.WHITE);
        this.itemDisplay = StringUtil.color("&8» &f&lExotic Bone &8«");
        this.hitInfo = new HashMap<>();
    }

    public int getCooldown() {
        return 30;
    }

    public ItemStack createItem() {
        return new ItemBuilder(Material.BONE).enchantment(Enchantment.DURABILITY, 3).name(this.itemDisplay).lore("", "&fWhen you hit a player 2 times", "&fthey will be unable to:", "&f * Interact with blocks", "&f * Open doors & fence gates", "&f * Enter a safe zone", "&ffor an entirety of 15 seconds.", "").flag(ItemFlag.HIDE_ATTRIBUTES).flag(ItemFlag.HIDE_ENCHANTS);
    }

    public boolean isItem(ItemStack itemStack) {
        return (itemStack.getType() == Material.BONE && itemStack.getItemMeta().getDisplayName().equals(this.itemDisplay) && itemStack.getItemMeta().getLore().size() > 1 && itemStack.getItemMeta().getLore().get(6).endsWith("15 seconds."));
    }

    public boolean removeItem() {
        return false;
    }

    public String getDescription() {
        return "";
    }

    public List<Action> getValidActions() {
        return Collections.emptyList();
    }

    public boolean performAbility(Player player, PlayerInteractEvent event) {
        return false;
    }

    @EventHandler(ignoreCancelled = true, priority = EventPriority.HIGHEST)
    public void onPlace(BlockPlaceEvent event) {
        Player player = event.getPlayer();
        if (!player.hasMetadata("boned"))
            return;
        event.setCancelled(true);
        PartnerItemFeature partnerItemFeature = FeatureManager.getInstance().getByClass(PartnerItemFeature.class);
        player.sendMessage(partnerItemFeature.prefix("You are currently refrained from placing blocks from an {0}&f.", getDisplayName()));
    }

    @EventHandler(ignoreCancelled = true, priority = EventPriority.HIGHEST)
    public void onBreak(BlockBreakEvent event) {
        Player player = event.getPlayer();
        if (!player.hasMetadata("boned"))
            return;
        event.setCancelled(true);
        PartnerItemFeature partnerItemFeature = FeatureManager.getInstance().getByClass(PartnerItemFeature.class);
        player.sendMessage(partnerItemFeature.prefix("You are currently refrained from breaking blocks from an {0}&f.", getDisplayName()));
    }

    @EventHandler(priority = EventPriority.HIGH)
    public void onInteract(PlayerInteractEvent event) {
        if (event.getAction() != Action.RIGHT_CLICK_BLOCK && event.getAction() != Action.PHYSICAL)
            return;
        Player player = event.getPlayer();
        if (!player.hasMetadata("boned"))
            return;
        Block block = event.getClickedBlock();
        Material material = block.getType();
        if (!material.name().contains("DOOR") && !material.name().contains("FENCE_GATE"))
            return;
        event.setCancelled(true);
        PartnerItemFeature partnerItemFeature = FeatureManager.getInstance().getByClass(PartnerItemFeature.class);
        player.sendMessage(partnerItemFeature.prefix("You are currently refrained from opening doors and fence games from an {0}&f.", getDisplayName()));
    }

    @EventHandler(ignoreCancelled = true, priority = EventPriority.HIGHEST)
    public void onMove(PlayerMoveEvent event) {
        Location to = event.getTo();
        Location from = event.getFrom();
        if (to.getBlockX() == from.getBlockX() && to.getBlockY() == from.getBlockY() && to.getBlockZ() == from.getBlockZ())
            return;
        Player player = event.getPlayer();
        if (!player.hasMetadata("boned"))
            return;
        if (LocUtil.canPvp(player, from) && !LocUtil.canPvp(player, to)) {
            event.setTo(from);
            PartnerItemFeature partnerItemFeature = FeatureManager.getInstance().getByClass(PartnerItemFeature.class);
            player.sendMessage(partnerItemFeature.prefix("You are currently refrained from entering safezones from an {0}&f.", getDisplayName()));
        }
    }

    @EventHandler(ignoreCancelled = true, priority = EventPriority.HIGHEST)
    public void onTeleport(PlayerTeleportEvent event) {
        onMove(event);
    }

    @EventHandler(ignoreCancelled = true, priority = EventPriority.MONITOR)
    public void onEntityDamageByEntity(EntityDamageByEntityEvent event) {
        if (!(event.getDamager() instanceof Player) || !(event.getEntity() instanceof Player))
            return;
        Player damager = (Player) event.getDamager();
        ItemStack itemStack = damager.getItemInHand();
        if (!isItem(itemStack))
            return;
        if (event.getEntity().hasMetadata("zoidMask")) {
            damager.sendMessage(FeatureManager.getInstance().getByClass(MasksFeature.class).prefix("&cYou may not bone this player due to their Zoid Mask."));
            return;
        }
        if (event.getEntity().hasMetadata("boned")) {
            damager.sendMessage(FeatureManager.getInstance().getByClass(PartnerItemFeature.class).prefix("&cThis player is already boned."));
            return;
        }
        Player damaged = (Player) event.getEntity();
        HitInfo hitInfo = this.hitInfo.computeIfAbsent(damager.getUniqueId(), id -> new HitInfo(damaged));
        if (hitInfo.getPlayer() != damaged || System.currentTimeMillis() - hitInfo.getLastHit() > 2000L)
            hitInfo.count.set(0);
        hitInfo.setLastHit(System.currentTimeMillis());
        if (hitInfo.count.incrementAndGet() < 2)
            return;
        this.hitInfo.remove(damager.getUniqueId());
        if (tryCooldown(damager)) {
            PartnerItemFeature partnerItemFeature = FeatureManager.getInstance().getByClass(PartnerItemFeature.class);
            this.fullDescription = damaged.getName() + " may not place blocks for 15 seconds!";
            applyCooldown(damager);
            if (itemStack.getAmount() > 1) {
                itemStack.setAmount(itemStack.getAmount() - 1);
                damager.setItemInHand(itemStack);
            } else {
                damager.setItemInHand(null);
            }
            damager.updateInventory();
            damaged.setMetadata("boned", new FixedMetadataValue(FeaturesPlugin.getInstance(), damager.getUniqueId()));
            damaged.sendMessage(partnerItemFeature.prefix("You have been affected by &c{0}&7's {1}&7. You will not be able to place blocks, open doors or fence gates and enter safezone areas for &c15 &7seconds.", damager.getName(), getDisplayName()));
            damager.sendMessage(partnerItemFeature.prefix("You have affected &c{0} &7with your {1}&7.", damaged.getName(), getDisplayName()));
            if (LunarClientAPI.getInstance().isRunningLunarClient(damaged))
                LunarClientAPI.getInstance().sendPacket(damaged, new LCPacketWorldBorderCreateNew("exotic_bone", LunarClientAPI.getInstance().getWorldIdentifier(Bukkit.getWorld("world_nether")), true, true, false, Color.RED.asRGB(), 29.0D, 28.0D, -28.0D, -29.0D));
            RunnableBuilder.bind(() -> {
                if (damaged.hasMetadata("boned")) {
                    damaged.removeMetadata("boned", FeaturesPlugin.getInstance());
                    damaged.sendMessage(partnerItemFeature.prefix("You are no longer affected by &c{0}&7's {1}&7.", damager.getName(), getDisplayName()));
                }
                if (LunarClientAPI.getInstance().isRunningLunarClient(damaged))
                    LunarClientAPI.getInstance().sendPacket(damaged, new LCPacketWorldBorderRemove("exotic_bone"));
            }).runSyncLater(300L);
        }
    }

    @EventHandler(priority = EventPriority.MONITOR)
    public void onQuit(PlayerQuitEvent event) {
        this.hitInfo.remove(event.getPlayer().getUniqueId());
        event.getPlayer().removeMetadata("boned", FeaturesPlugin.getInstance());
    }

    @EventHandler(priority = EventPriority.MONITOR)
    public void onKick(PlayerQuitEvent event) {
        this.hitInfo.remove(event.getPlayer().getUniqueId());
        event.getPlayer().removeMetadata("boned", FeaturesPlugin.getInstance());
    }

    @EventHandler(priority = EventPriority.MONITOR)
    public void onDeath(PlayerDeathEvent event) {
        Player player = event.getEntity();
        this.hitInfo.remove(player.getUniqueId());
        if (player.hasMetadata("boned"))
            player.removeMetadata("boned", FeaturesPlugin.getInstance());
    }

    private static class HitInfo {
        private final Player player;

        private long lastHit;

        private AtomicInteger count;

        public Player getPlayer() {
            return this.player;
        }

        public long getLastHit() {
            return this.lastHit;
        }

        public AtomicInteger getCount() {
            return this.count;
        }

        @ConstructorProperties({"player"})
        public HitInfo(Player player) {
            this.count = new AtomicInteger();
            this.player = player;
        }

        public void setLastHit(long lastHit) {
            this.lastHit = lastHit;
        }

        public void setCount(AtomicInteger count) {
            this.count = count;
        }
    }
}


 