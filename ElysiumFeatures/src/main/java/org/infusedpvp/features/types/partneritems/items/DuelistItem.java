package org.infusedpvp.features.types.partneritems.items;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.event.player.PlayerKickEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.inventory.ItemFlag;
import org.bukkit.inventory.ItemStack;
import org.bukkit.metadata.FixedMetadataValue;
import org.bukkit.plugin.Plugin;
import org.infusedpvp.commons.item.ItemBuilder;
import org.infusedpvp.commons.runnable.RunnableBuilder;
import org.infusedpvp.commons.utils.Cooldown;
import org.infusedpvp.commons.utils.StringUtil;
import org.infusedpvp.features.FeatureManager;
import org.infusedpvp.features.FeaturesPlugin;
import org.infusedpvp.features.types.partneritems.PartnerItemFeature;
import org.infusedpvp.features.types.partneritems.data.PartnerItem;

public class DuelistItem extends PartnerItem implements Listener {
    public DuelistItem() {
        super("Duelist_Mode", ChatColor.RED);
    }

    private final String itemDisplay = StringUtil.color("&8» &c&lDuelist Mode &8«");

    private final Map<UUID, UUID> lastHit = new HashMap<>();

    private final Map<UUID, UUID> duelers = new HashMap<>();

    public Cooldown getCooldown(Player player) {
        return new Cooldown(60L);
    }

    public String getDescription() {
        return "";
    }

    public ItemStack createItem() {
        return new ItemBuilder(Material.COMPASS)
                .enchantment(Enchantment.DURABILITY, 3)
                .name(this.itemDisplay)
                .lore(" ", "&fWhen activated, only you and", "&fthe last person you hit can", "&fhit each other for &f&n15&r seconds.", " ")

                .flag(ItemFlag.HIDE_ATTRIBUTES).flag(ItemFlag.HIDE_ENCHANTS);
    }

    public boolean isItem(ItemStack itemStack) {
        return (itemStack.getType() == Material.COMPASS &&
                itemStack.getItemMeta().getDisplayName().equals(this.itemDisplay) &&
                itemStack.getItemMeta().getLore().size() > 1 && itemStack.getItemMeta().getLore().get(1).endsWith("and"));
    }

    public boolean removeItem() {
        return true;
    }

    public boolean performAbility(Player player, PlayerInteractEvent event) {
        PartnerItemFeature partnerItemFeature = FeatureManager.getInstance().getByClass(PartnerItemFeature.class);
        UUID lastHitId = this.lastHit.get(player.getUniqueId());
        if (lastHitId == null) {
            player.sendMessage(partnerItemFeature.prefix("&cYou have not hit a player recently."));
            return false;
        }
        Player lastHit = Bukkit.getPlayer(lastHitId);
        if (lastHit == null || !lastHit.isOnline() || lastHit.isDead()) {
            player.sendMessage(partnerItemFeature.prefix("&cThe last player you hit is no longer online."));
            return false;
        }
        if (lastHit.hasMetadata("hatefooMask")) {
            player.sendMessage(partnerItemFeature.prefix("&cThis player is immune from the &c&lHateFoo Mask&c."));
            return false;
        }
        if (lastHit.hasMetadata("duelistMode")) {
            player.sendMessage(partnerItemFeature.prefix("&cThis player is already in &c&lDuelist Mode&c."));
            return false;
        }
        this.duelers.put(player.getUniqueId(), lastHitId);
        this.duelers.put(lastHitId, player.getUniqueId());
        player.sendMessage(partnerItemFeature.prefix("You are now in &c&lDuelist Mode&7 with &c{0}&7 for &c15 &7seconds. You may only hit &c{0}&7.", lastHit.getName()));
        lastHit.sendMessage(partnerItemFeature.prefix("You are now in &c&lDuelist Mode&7 with &c{0}&7 for &c15 &7seconds. You may only hit &c{0}&7.", player.getName()));
        player.setMetadata("duelistMode", new FixedMetadataValue(FeaturesPlugin.getInstance(), true));
        lastHit.setMetadata("duelistMode", new FixedMetadataValue(FeaturesPlugin.getInstance(), true));
        RunnableBuilder.bind(() -> {
            this.duelers.remove(player.getUniqueId());
            this.duelers.remove(lastHitId);
            if (player.isOnline()) {
                player.sendMessage(partnerItemFeature.prefix("Your &c&lDuelist Mode &7has worn off!"));
                player.removeMetadata("duelistMode", FeaturesPlugin.getInstance());
            }
            if (lastHit.isOnline()) {
                lastHit.sendMessage(partnerItemFeature.prefix("Your &c&lDuelist Mode &7has worn off!"));
                lastHit.removeMetadata("duelistMode", FeaturesPlugin.getInstance());
            }
        }).runSyncLater(300L);
        return true;
    }

    @EventHandler(ignoreCancelled = true, priority = EventPriority.HIGH)
    public void onEntityDamageByEntityHigh(EntityDamageByEntityEvent event) {
        if (!event.getDamager().hasMetadata("duelistMode"))
            return;
        if (!(event.getDamager() instanceof Player) || !(event.getEntity() instanceof Player))
            return;
        UUID duelerId = this.duelers.get(event.getDamager().getUniqueId());
        if (duelerId != null && !duelerId.equals(event.getEntity().getUniqueId())) {
            event.setCancelled(true);
            PartnerItemFeature partnerItemFeature = FeatureManager.getInstance().getByClass(PartnerItemFeature.class);
            event.getDamager().sendMessage(partnerItemFeature.prefix("&cYou cannot hit this player as you are still in &c&lDuelist Mode&c!"));
        }
    }

    @EventHandler(ignoreCancelled = true, priority = EventPriority.MONITOR)
    public void onEntityDamageByEntityMonitor(EntityDamageByEntityEvent event) {
        if (!(event.getDamager() instanceof Player) || !(event.getEntity() instanceof Player))
            return;
        this.lastHit.put(event.getDamager().getUniqueId(), event.getEntity().getUniqueId());
    }

    @EventHandler(priority = EventPriority.NORMAL)
    public void onQuit(PlayerQuitEvent event) {
        this.lastHit.remove(event.getPlayer().getUniqueId());
    }

    @EventHandler(priority = EventPriority.NORMAL)
    public void onKick(PlayerKickEvent event) {
        this.lastHit.remove(event.getPlayer().getUniqueId());
    }
}


