package org.infusedpvp.features.types.staritems.listener;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.craftbukkit.v1_8_R3.entity.CraftEntity;
import org.bukkit.craftbukkit.v1_8_R3.entity.CraftPlayer;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.block.BlockPlaceEvent;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.event.player.PlayerItemHeldEvent;
import org.bukkit.inventory.ItemStack;
import org.infusedpvp.armorsets.events.PlayerArmorEquipEvent;
import org.infusedpvp.armorsets.events.PlayerArmorUnEquipEvent;
import org.infusedpvp.commons.item.ItemNames;
import org.infusedpvp.commons.utils.FactionUtil;
import org.infusedpvp.commons.utils.LocUtil;
import org.infusedpvp.commons.utils.MaterialList;
import org.infusedpvp.features.types.staritems.StarItemFeature;
import org.infusedpvp.features.types.staritems.data.StarItem;
import org.infusedpvp.features.utils.Targeter;

public class StarItemListener implements Listener {
    private final StarItemFeature feature;

    public StarItemListener(StarItemFeature feature) {
        this.feature = feature;
    }

    @EventHandler
    public void StarItemApplyEvent(InventoryClickEvent event) {
        Player player = (Player) event.getWhoClicked();
        ItemStack item = event.getCursor();
        ItemStack attemptingToApplyTo = event.getCurrentItem();

        if (!this.feature.getManager().isStarItem(item))
            return;

        StarItem starItem = this.feature.getManager().getByItem(item);
        if (attemptingToApplyTo == null || attemptingToApplyTo.getType() == Material.AIR)
            return;

        if (this.feature.getManager().canNotApplyToItem(attemptingToApplyTo)) {
            player.sendMessage(this.feature.prefix("&cYou may not apply this star item on this item."));
            return;
        }

        if (!starItem.getApplyable().hasMaterial(attemptingToApplyTo.getType())) {
            player.sendMessage(this.feature.prefix("&cYou may not apply this star item to this item."));
            return;
        }

        event.setCancelled(true);

        if (item.getAmount() > 1) {
            item.setAmount(item.getAmount() - 1);
        } else {
            player.setItemOnCursor(null);
        }

        ItemStack newItem = starItem.applyToItem(attemptingToApplyTo);
        event.setCurrentItem(newItem);

        player.sendMessage(this.feature.prefix("&7You have applied a {0} &7Star Item on your {1}", starItem.getDisplayName(), ItemNames.lookup(attemptingToApplyTo)));
        player.playSound(player.getLocation(), Sound.NOTE_PLING, 0.7F, 1.0F);
        player.updateInventory();
    }

    @EventHandler(ignoreCancelled = true, priority = EventPriority.HIGH)
    public void onPlace(BlockPlaceEvent event) {
        Player player = event.getPlayer();
        ItemStack itemStack = player.getItemInHand();

        if (!this.feature.getManager().isStarItem(itemStack))
            return;

        event.setCancelled(true);
        player.sendMessage(this.feature.prefix("&cYou can't place star items on the ground."));
    }

    @EventHandler
    public void onStarItemEquip(PlayerArmorEquipEvent event) {
        Player player = event.getPlayer();
        ItemStack item = event.getItemStack();

        if (item == null || item.getType() == Material.AIR)
            return;

        StarItem starItem = this.feature.getManager().getStarItemEquippedToItemStack(item);

        if (starItem == null)
            return;

        if (player.hasMetadata("anti_star_item") || player.getWorld().getName().equals("world_the_end"))
            return;

        player.sendMessage(this.feature.prefix("&7You have equipped a {0} &7Star Item!", starItem.getDisplayName()));
        starItem.applyEquipEffect(player);

        this.feature.getManager().getAppliedStarItemsByUUID().computeIfAbsent(player.getUniqueId(), k -> new ArrayList()).add(starItem);
    }

    @EventHandler
    public void onUnEquip(PlayerArmorUnEquipEvent event) {
        Player player = event.getPlayer();
        ItemStack item = event.getItemStack();

        if (item == null || item.getType() == Material.AIR)
            return;

        StarItem starItem = this.feature.getManager().getStarItemEquippedToItemStack(item);
        if (starItem == null)
            return;

        player.sendMessage(this.feature.prefix("&7You have un-equipped a {0} &7Star Item!", starItem.getDisplayName()));
        starItem.applyUnequipEffect(player);

        List<StarItem> items = this.feature.getManager().getAppliedStarItemsByUUID().get(player.getUniqueId());
        if (items == null || items.isEmpty())
            return;

        items.remove(starItem);
        this.feature.getManager().getAppliedStarItemsByUUID().computeIfPresent(player.getUniqueId(), (k, v) -> v.isEmpty() ? null : v);
    }

    @EventHandler
    public void onDeathEvent(PlayerDeathEvent event) {
        Player player = event.getEntity();
        List<StarItem> items = this.feature.getManager().getStarItemsOnPlayer(player);

        if (items == null || items.isEmpty())
            return;

        items.forEach(item -> item.applyUnequipEffect(player));
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onStarItemAttack(EntityDamageByEntityEvent event) {
        if (!(event.getDamager() instanceof Player) || !(event.getEntity() instanceof Player))
            return;

        Player player = (Player) event.getDamager();
        LivingEntity entity = (LivingEntity) event.getEntity();
        ItemStack itemStack = player.getItemInHand();

        if (itemStack != null && itemStack.getType() != Material.AIR) {
            StarItem item = this.feature.getManager().getStarItemEquippedToItemStack(itemStack);
            if (item != null)
                item.applyAttackEffect(player, entity, event);
        }

        List<StarItem> items = this.feature.getManager().getStarItemsOnPlayer(player);

        if (items == null)
            return;

        if (!LocUtil.canPvp(player, player.getLocation()))
            return;

        if (!LocUtil.canPvp((Player) entity, entity.getLocation()))
            return;

        if (FactionUtil.isAlly(player, (Player) entity))
            return;

        if (player.hasMetadata("anti_star_item") || player.getWorld().getName().equals("world_the_end"))
            return;

        items.forEach(item -> item.applyAttackEffect(player, entity, event));
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onStarItemDefense(EntityDamageByEntityEvent event) {
        if (!(event.getEntity() instanceof Player) || !(event.getDamager() instanceof Player))
            return;

        Player attacked = (Player) event.getEntity();
        LivingEntity attacker = (LivingEntity) event.getDamager();

        ItemStack itemStack = attacked.getItemInHand();

        if (!LocUtil.canPvp(attacked, attacked.getLocation()))
            return;

        if (!LocUtil.canPvp((Player) attacker, attacker.getLocation()))
            return;

        if (attacked.hasMetadata("anti_star_item") || attacked.getWorld().getName().equals("world_the_end"))
            return;

        if (itemStack != null && itemStack.getType() != Material.AIR) {
            StarItem item = this.feature.getManager().getStarItemEquippedToItemStack(itemStack);

            if (item != null)
                item.applyDefenseEffect(attacked, attacker, event);
        }

        List<StarItem> items = this.feature.getManager().getStarItemsOnPlayer(attacked);

        if (items == null)
            return;

        items.forEach(item -> item.applyDefenseEffect(attacked, attacker, event));
    }

    @EventHandler
    public void onReachAttack(PlayerInteractEvent e) {
        if (e.getAction() != Action.LEFT_CLICK_AIR)
            return;

        Player p = e.getPlayer();

        if (!p.hasMetadata("reach"))
            return;

        double reach = p.getMetadata("reach").get(0).asInt();

        if (reach != 0.0D) {
            List<LivingEntity> entity = p.getEyeLocation().getWorld().getLivingEntities();
            if (entity == null)
                return;

            Entity entity1 = Targeter.getTarget(p, entity);
            if (entity1 == null)
                return;

            if (inReach(p, entity1, reach)) {
                ((CraftPlayer) p).getHandle().attack(((CraftEntity) entity1).getHandle());
            } else {
                e.setCancelled(true);
            }
        }
    }

    public static boolean inReach(Player p, Entity inReach, double reach) {
        double distance = inReach.getLocation().distance(p.getLocation());
        return (reach >= distance);
    }

    @EventHandler
    public void onItemHeldChange(PlayerItemHeldEvent event) {
        Player player = event.getPlayer();
        ItemStack newItem = player.getInventory().getItem(event.getNewSlot());
        UUID uuid = player.getUniqueId();

        List<StarItem> equippedItems = this.feature.getManager().getAppliedStarItemsByUUID().get(uuid);
        boolean hasWeaponEquipped = (equippedItems != null && equippedItems.stream().anyMatch(starItem -> (starItem.getApplyable() == MaterialList.WEAPONS)));
        if (newItem != null && this.feature.getManager().getStarItemEquippedToItemStack(newItem) != null) {
            StarItem starItem = this.feature.getManager().getStarItemEquippedToItemStack(newItem);
            if (starItem != null && isEquipable(starItem) && !player.getWorld().getName().equals("world_the_end") &&
                    !hasWeaponEquipped)
                equipStarItem(player, starItem);
        }
    }

    private void equipStarItem(Player player, StarItem starItem) {
        UUID playerUUID = player.getUniqueId();
        starItem.applyEquipEffect(player);
        this.feature.getManager().getAppliedStarItemsByUUID().computeIfAbsent(player.getUniqueId(), k -> new ArrayList()).add(starItem);
        player.sendMessage(this.feature.prefix("You have equipped a " + starItem.getDisplayName() + " &7star item!"));
    }

    private boolean isEquipable(StarItem starItem) {
        return (starItem.getApplyable() == MaterialList.AXE ||
                starItem.getApplyable() == MaterialList.SWORD ||
                starItem.getApplyable() == MaterialList.WEAPONS);
    }
}


 