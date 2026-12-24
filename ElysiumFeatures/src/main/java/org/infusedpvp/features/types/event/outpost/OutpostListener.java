package org.infusedpvp.features.types.event.outpost;

import com.massivecraft.factions.FPlayer;
import com.massivecraft.factions.FPlayers;
import com.massivecraft.factions.Faction;
import com.massivecraft.factions.event.FPlayerLeaveEvent;
import com.massivecraft.factions.event.FactionDisbandEvent;
import com.rit.sucy.CustomEnchantment;
import com.rit.sucy.EnchantmentAPI;
import com.rit.sucy.events.EnchantmentProcEvent;
import com.rit.sucy.service.ENameParser;

import java.beans.ConstructorProperties;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

import net.brcdev.shopgui.event.ShopPreTransactionEvent;
import net.brcdev.shopgui.shop.ShopItem;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.event.player.PlayerExpChangeEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerKickEvent;
import org.bukkit.event.player.PlayerMoveEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.event.player.PlayerTeleportEvent;
import org.bukkit.event.player.PlayerToggleFlightEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.infusedpvp.commons.runnable.RunnableBuilder;
import org.infusedpvp.commons.utils.Cooldown;
import org.infusedpvp.commons.utils.MaterialUtil;
import org.infusedpvp.commons.utils.inventory.InvUtil;
import org.infusedpvp.enchants.enchant.EnchantType;
import org.infusedpvp.enchants.struct.Rarity;
import org.infusedpvp.features.FeatureManager;
import org.infusedpvp.features.types.event.outpost.data.Outpost;

public class OutpostListener implements Listener {
    private final OutpostFeature outpostFeature;

    @ConstructorProperties({"outpostFeature"})
    public OutpostListener(OutpostFeature outpostFeature) {
        this.outpostFeature = outpostFeature;
    }

    @EventHandler(ignoreCancelled = true, priority = EventPriority.MONITOR)
    public void onMove(PlayerMoveEvent event) {
        Location to = event.getTo(), from = event.getFrom();
        if (to.getBlockX() == from.getBlockX() && to.getBlockY() == from.getBlockY() && to.getBlockZ() == from.getBlockZ())
            return;

        Player player = event.getPlayer();
        FPlayer fPlayer = FPlayers.getInstance().getByPlayer(player);

        if (!fPlayer.hasFaction())
            return;

        Outpost outpostTo = this.outpostFeature.getOutpostZone(to), outpostFrom = this.outpostFeature.getOutpostZone(from);

        if (outpostFrom != null && outpostFrom != outpostTo && outpostFrom.removePlayer(fPlayer)) {
            outpostFrom.updateAttackers();
            return;
        }

        Faction faction = fPlayer.getFaction();

        if (this.outpostFeature.getControllingOutpost(faction) != null)
            return;

        if (outpostTo == null || !outpostTo.addPlayer(fPlayer))
            return;

        outpostTo.updateAttackers();
    }

    @EventHandler(ignoreCancelled = true, priority = EventPriority.MONITOR)
    public void onTeleport(PlayerTeleportEvent event) {
        Outpost outpostTo = this.outpostFeature.getOutpostZone(event.getTo()), outpostFrom = this.outpostFeature.getOutpostZone(event.getFrom());
        if (outpostFrom == null || outpostFrom == outpostTo)
            return;

        Player player = event.getPlayer();
        FPlayer fPlayer = FPlayers.getInstance().getByPlayer(player);

        if (outpostFrom.removePlayer(fPlayer))
            outpostFrom.updateAttackers();
    }

    @EventHandler(priority = EventPriority.LOW)
    public void onQuit(PlayerQuitEvent event) {
        Player player = event.getPlayer();
        Outpost outpost = this.outpostFeature.getOutpostZone(player.getLocation());

        if (outpost == null)
            return;

        FPlayer fPlayer = FPlayers.getInstance().getByPlayer(player);
        if (outpost.removePlayer(fPlayer))
            outpost.updateAttackers();
    }

    @EventHandler(priority = EventPriority.LOW)
    public void onKick(PlayerKickEvent event) {
        Player player = event.getPlayer();
        Outpost outpost = this.outpostFeature.getOutpostZone(player.getLocation());

        if (outpost == null)
            return;

        FPlayer fPlayer = FPlayers.getInstance().getByPlayer(player);
        if (outpost.removePlayer(fPlayer))
            outpost.updateAttackers();

    }

    @EventHandler(priority = EventPriority.LOWEST)
    public void onDeath(PlayerDeathEvent event) {
        Player player = event.getEntity();
        Outpost outpostZone = this.outpostFeature.getOutpostZone(player.getLocation());

        if (outpostZone != null) {
            FPlayer fPlayer = FPlayers.getInstance().getByPlayer(player);

            if (outpostZone.removePlayer(fPlayer))
                outpostZone.updateAttackers();
        }

        Outpost outpost = this.outpostFeature.getOutpostSafezone(player.getLocation());

        if (outpost != null)
            this.outpostFeature.getDeathbanned().put(player.getUniqueId(), new Cooldown(TimeUnit.MINUTES.toSeconds(10L)));
    }

    @EventHandler(ignoreCancelled = true, priority = EventPriority.HIGH)
    public void onReduction(EntityDamageByEntityEvent event) {
        if (event.getDamage() <= 0.0D)
            return;

        if (!(event.getEntity() instanceof Player))
            return;

        Player player = (Player) event.getEntity();
        FPlayer fPlayer = FPlayers.getInstance().getByPlayer(player);
        Faction faction = fPlayer.getFaction();

        Outpost outpost = this.outpostFeature.getControllingOutpost(faction);

        if (outpost == null || outpost.getDamageMultiplier() <= 0.0D)
            return;

        double originalDamage = event.getDamage();
        double reduction = outpost.getDamageMultiplier() / 100.0D;

        double reducedDamage = originalDamage - originalDamage * reduction;
        reducedDamage = Math.max(reducedDamage, 0.0D);

        event.setDamage(reducedDamage);
    }

    @EventHandler(ignoreCancelled = true, priority = EventPriority.HIGH)
    public void onFPlayerLeave(FPlayerLeaveEvent event) {
        FPlayer fPlayer = event.getfPlayer();
        if (fPlayer == null)
            return;
        Player player = Bukkit.getPlayer(UUID.fromString(fPlayer.getId()));
        if (player == null || !player.isOnline())
            return;
        Outpost outpost = this.outpostFeature.getOutpostZone(player.getLocation());
        if (outpost == null)
            return;
        if (outpost.removePlayer(fPlayer))
            outpost.updateAttackers();
    }

    @EventHandler(ignoreCancelled = true, priority = EventPriority.HIGH)
    public void onDisband(FactionDisbandEvent event) {
        Faction faction = event.getFaction();
        if (this.outpostFeature.getControllingOutpost(faction) == null)
            return;
        event.setCancelled(true);
        if (event.getPlayer() != null)
            event.getPlayer().sendMessage(this.outpostFeature.prefix("&cYou cannot disband your faction while you are in control of an Outpost."));
    }

    @EventHandler(ignoreCancelled = true, priority = EventPriority.HIGHEST)
    public void onShopSell(ShopPreTransactionEvent event) {
        if (!event.getShopAction().name().contains("SELL"))
            return;
        Player player = event.getPlayer();
        FPlayer fPlayer = FPlayers.getInstance().getByPlayer(player);
        Faction faction = fPlayer.getFaction();
        Outpost outpost = this.outpostFeature.getControllingOutpost(faction);
        if (outpost == null || outpost.getSellMultiplier() < 0.0D)
            return;
        ShopItem item = event.getShopItem();
        int itemAmount = InvUtil.getAmount(event.getPlayer(), item.getItem());
        if (itemAmount <= 0)
            return;
        double multiplier = outpost.getSellMultiplier();
        event.setPrice(event.getPrice() * multiplier);
    }

    @EventHandler(ignoreCancelled = true, priority = EventPriority.HIGH)
    public void onDamage(EntityDamageByEntityEvent event) {
        if (event.getDamage() <= 0.0D)
            return;
        if (!(event.getDamager() instanceof Player))
            return;
        Player player = (Player) event.getDamager();
        FPlayer fPlayer = FPlayers.getInstance().getByPlayer(player);
        Faction faction = fPlayer.getFaction();
        Outpost outpost = this.outpostFeature.getControllingOutpost(faction);
        if (outpost == null || outpost.getDamageMultiplier() < 0.0D)
            return;
        event.setDamage(event.getDamage() + event.getDamage() * outpost.getDamageMultiplier() / 100.0D);
    }

    @EventHandler(priority = EventPriority.MONITOR)
    public void onJoinOutpost(PlayerJoinEvent event) {
        Player player = event.getPlayer();
        Location location = player.getLocation();
        if (!this.outpostFeature.inWorld(location))
            return;
        Outpost outpost = this.outpostFeature.getOutpost(location);
        if (outpost == null)
            return;
        player.teleport(Bukkit.getWorld("world").getSpawnLocation());
        player.sendMessage(this.outpostFeature.prefix("&cYou were teleported back to the main world because you cannot respawn back into an Outpost."));
    }

    @EventHandler(ignoreCancelled = true, priority = EventPriority.HIGH)
    public void onEnchantmentProc(EnchantmentProcEvent event) {
        Location location = event.getLocation();
        if (!this.outpostFeature.inWorld(location))
            return;
        Outpost outpost = this.outpostFeature.getOutpost(location);
        if (outpost == null && (outpost = this.outpostFeature.getOutpostSafezone(location)) == null)
            return;
        Rarity highestRarity = outpost.getHighestRarity();
        EnchantType enchantType = EnchantType.fromName(event.getEnchantment().name());
        if (enchantType == null)
            return;
        Rarity rarity = enchantType.getRarity();
        if (highestRarity == null || rarity.ordinal() > highestRarity.ordinal())
            event.setCancelled(true);
    }

    @EventHandler(priority = EventPriority.HIGHEST)
    public void onTeleortOutpost(PlayerTeleportEvent event) {
        Player player = event.getPlayer();
        Outpost outpost = this.outpostFeature.getOutpostSafezone(event.getTo());
        if (outpost == null)
            return;
        Cooldown cooldown = this.outpostFeature.getDeathbanned().get(player.getUniqueId());
        if (!event.isCancelled() && !player.isOp() && cooldown != null && !cooldown.isOver()) {
            event.setCancelled(true);
            event.setTo(event.getFrom());
            player.sendMessage(this.outpostFeature.prefix("&cYou cannot teleport back to the outpost while deathbanned."));
            return;
        }
        this.outpostFeature.getDeathbanned().remove(player.getUniqueId());
        RunnableBuilder.bind(() -> {
            if (event.isCancelled())
                return;
            Rarity highestRarity = outpost.getHighestRarity();
            for (ItemStack itemStack : player.getInventory().getArmorContents()) {
                if (itemStack != null && MaterialUtil.isArmor(itemStack)) {
                    ItemMeta meta = itemStack.getItemMeta();
                    if (meta != null &&
                            meta.hasLore())
                        for (String lore : meta.getLore()) {
                            String name = ENameParser.parseName(lore);
                            int level = ENameParser.parseLevel(lore);
                            if (name != null &&
                                    level != 0 &&
                                    EnchantmentAPI.isRegistered(name)) {
                                CustomEnchantment enchantment = EnchantmentAPI.getEnchantment(name);
                                EnchantType enchantType = EnchantType.fromName(enchantment.name());
                                if (enchantType == null)
                                    continue;
                                Rarity rarity = enchantType.getRarity();
                                if (highestRarity == null || rarity.ordinal() > highestRarity.ordinal())
                                    enchantment.applyUnequipEffect(player, level);
                            }
                        }
                }
            }
        }).runSyncLater(5L);
    }

    @EventHandler(ignoreCancelled = true, priority = EventPriority.HIGHEST)
    public void onExpChange(PlayerExpChangeEvent event) {
        FPlayer fPlayer = FPlayers.getInstance().getByPlayer(event.getPlayer());
        OutpostFeature outpostFeature = FeatureManager.getInstance().getByClass(OutpostFeature.class);
        if (fPlayer.hasFaction() && outpostFeature.getControllingOutpost(fPlayer.getFaction()) instanceof org.infusedpvp.features.types.event.outpost.outposts.EquinoxOutpost)
            event.setAmount(event.getAmount() * 2);
    }

    @EventHandler(ignoreCancelled = true, priority = EventPriority.HIGHEST)
    public void onToggleFlight(PlayerToggleFlightEvent event) {
        Player player = event.getPlayer();
        if (player.isOp())
            return;
        Location location = player.getLocation();
        if (!this.outpostFeature.inWorld(location))
            return;
        Outpost outpost = this.outpostFeature.getOutpost(location);
        if (outpost == null)
            return;
        event.setCancelled(true);
        player.sendMessage(this.outpostFeature.prefix("&cYou cannot fly in this outpost."));
        player.setAllowFlight(false);
    }

    @EventHandler(ignoreCancelled = true, priority = EventPriority.HIGHEST)
    public void onPlayerMove(PlayerMoveEvent event) {
        Location to = event.getTo(), from = event.getFrom();
        if (to.getBlockX() == from.getBlockX() && to.getBlockY() == from.getBlockY() && to.getBlockZ() == from.getBlockZ())
            return;
        Player player = event.getPlayer();
        if (!player.isFlying())
            return;
        if (player.isOp())
            return;
        Outpost outpost = this.outpostFeature.getOutpost(to);
        if (outpost == null)
            return;
        player.setFlying(false);
        player.setAllowFlight(false);
    }
}


