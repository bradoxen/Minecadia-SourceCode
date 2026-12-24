package org.infusedpvp.features.types.partneritems.items;

import java.util.UUID;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.Player;
import org.bukkit.entity.Snowball;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.ItemFlag;
import org.bukkit.inventory.ItemStack;
import org.bukkit.metadata.FixedMetadataValue;
import org.bukkit.plugin.Plugin;
import org.bukkit.projectiles.ProjectileSource;
import org.infusedpvp.commons.item.ItemBuilder;
import org.infusedpvp.commons.utils.StringUtil;
import org.infusedpvp.commons.utils.inventory.InvUtil;
import org.infusedpvp.features.FeatureManager;
import org.infusedpvp.features.FeaturesPlugin;
import org.infusedpvp.features.types.partneritems.PartnerItemFeature;
import org.infusedpvp.features.types.partneritems.data.PartnerItem;

public class SwitcherSnowballItem extends PartnerItem implements Listener {
    private final String itemDisplay;

    public SwitcherSnowballItem() {
        super("Switcher_Snowball", ChatColor.AQUA);
        this.itemDisplay = StringUtil.color("&8» &b&lSwitcher Snowball &8«");
    }

    public int getCooldown() {
        return 30;
    }

    public ItemStack createItem() {
        return new ItemBuilder(Material.SNOW_BALL).enchantment(Enchantment.DURABILITY, 3).name(this.itemDisplay).lore("", "&fHit a player to switch places", "&fwith them.", "").flag(ItemFlag.HIDE_ATTRIBUTES).flag(ItemFlag.HIDE_ENCHANTS);
    }

    public boolean isItem(ItemStack itemStack) {
        return (itemStack.getType() == Material.SNOW_BALL && itemStack.getItemMeta().getDisplayName().equals(this.itemDisplay) && itemStack.getItemMeta().getLore().size() > 1 && itemStack.getItemMeta().getLore().get(2).endsWith("with them."));
    }

    public boolean removeItem() {
        return true;
    }

    public String getDescription() {
        return "";
    }

    public boolean performAbility(Player player, PlayerInteractEvent event) {
        this.fullDescription = "dont_send";
        Snowball snowball = player.launchProjectile(Snowball.class);
        snowball.setShooter(player);
        snowball.setMetadata("switcher", new FixedMetadataValue(FeaturesPlugin.getInstance(), player.getUniqueId()));
        return true;
    }

    @EventHandler(ignoreCancelled = true, priority = EventPriority.HIGHEST)
    public void onHit(EntityDamageByEntityEvent event) {
        if (!(event.getDamager() instanceof Snowball))
            return;
        if (!event.getDamager().hasMetadata("switcher"))
            return;
        if (!(event.getEntity() instanceof Player))
            return;
        Snowball snowball = (Snowball) event.getDamager();
        Player shooter = Bukkit.getPlayer((UUID) snowball.getMetadata("switcher").get(0).value());
        if (shooter == null || !shooter.isOnline())
            return;
        PartnerItemFeature partnerItemFeature = FeatureManager.getInstance().getByClass(PartnerItemFeature.class);
        Player player = (Player) event.getEntity();
        Location playerLocation = player.getLocation();
        Location shooterLocation = shooter.getLocation();
        if (playerLocation.getWorld() != shooterLocation.getWorld() || shooterLocation.distance(playerLocation) > 40.0D) {
            event.setCancelled(true);
            getCooldowns().remove(shooter.getUniqueId());
            InvUtil.addItems(shooter, getItem());
            shooter.sendMessage(partnerItemFeature.prefix("&cYou must be within &c&l40 &cblocks to switch places with another player. You've been refunded your {0}&c.", getDisplayName()));
            return;
        }
        shooter.teleport(playerLocation);
        player.teleport(shooterLocation);
        shooter.sendMessage("");
        shooter.sendMessage(ChatColor.GRAY + "You have hit a player with the " + getDisplayName() + ChatColor.GRAY + ".");
        shooter.sendMessage("");
        player.sendMessage("");
        player.sendMessage(ChatColor.GRAY + "You have been hit with the " + getDisplayName() + ChatColor.GRAY + ".");
        player.sendMessage("");
    }
}


