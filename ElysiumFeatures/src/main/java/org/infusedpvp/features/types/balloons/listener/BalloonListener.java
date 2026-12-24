package org.infusedpvp.features.types.balloons.listener;

import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.World;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.block.BlockPlaceEvent;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.event.inventory.ClickType;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.player.PlayerChangedWorldEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.event.player.PlayerItemHeldEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.event.player.PlayerTeleportEvent;
import org.bukkit.inventory.ItemStack;
import org.infusedpvp.commons.item.ItemNames;
import org.infusedpvp.commons.runnable.RunnableBuilder;
import org.infusedpvp.commons.utils.LocUtil;
import org.infusedpvp.commons.utils.MaterialList;
import org.infusedpvp.features.FeatureManager;
import org.infusedpvp.features.types.arcade.ArcadeFeature;
import org.infusedpvp.features.types.arcade.manager.ArcadeManager;
import org.infusedpvp.features.types.balloons.BalloonFeature;
import org.infusedpvp.features.types.balloons.data.Balloon;
import org.infusedpvp.features.types.balloons.data.NMSBalloon;
import org.infusedpvp.features.types.balloons.data.impl.FounderBalloon;
import org.infusedpvp.features.types.balloons.data.menu.FounderBalloonSelectMenu;
import org.infusedpvp.features.types.staritems.data.impl.weapon.NeedleStarItem;

public class BalloonListener implements Listener {
    private final BalloonFeature feature;

    public BalloonListener(BalloonFeature feature) {
        this.feature = feature;
    }

    @EventHandler
    public void BalloonApplyEvent(InventoryClickEvent event) {
        Player player = (Player) event.getWhoClicked();
        ItemStack item = event.getCursor();
        ItemStack attemptingToApplyTo = event.getCurrentItem();
        if (!this.feature.getManager().isBalloonItem(item))
            return;

        Balloon balloon = this.feature.getManager().getByItem(item);

        if (attemptingToApplyTo == null || attemptingToApplyTo.getType() == Material.AIR)
            return;

        if (this.feature.getManager().canNotApplyToItem(attemptingToApplyTo)) {
            player.sendMessage(this.feature.prefix("&cYou may not apply this balloon to this item."));
            return;
        }

        if (!MaterialList.WEAPONS.hasMaterial(attemptingToApplyTo.getType())) {
            player.sendMessage(this.feature.prefix("&cYou may not apply this balloon to this item."));
            return;
        }

        event.setCancelled(true);

        if (item.getAmount() > 1) {
            item.setAmount(item.getAmount() - 1);
        } else {
            player.setItemOnCursor(null);
        }

        event.setCurrentItem(balloon.applyToItem(attemptingToApplyTo));
        player.sendMessage(this.feature.prefix("&7You have applied a {0} &7on your {1}&7.", balloon.getDisplayName(), ItemNames.lookup(attemptingToApplyTo)));
        player.playSound(player.getLocation(), Sound.NOTE_PLING, 0.7F, 1.0F);
        player.updateInventory();
    }

    @EventHandler(ignoreCancelled = true, priority = EventPriority.HIGH)
    public void onPlace(BlockPlaceEvent event) {
        Player player = event.getPlayer();
        ItemStack itemStack = player.getItemInHand();

        if (!this.feature.getManager().isBalloonItem(itemStack))
            return;

        event.setCancelled(true);
        player.sendMessage(this.feature.prefix("&cYou can't place balloons on the ground."));
    }

    @EventHandler(ignoreCancelled = true, priority = EventPriority.LOW)
    public void onRightClick(InventoryClickEvent event) {
        if (event.getClick() != ClickType.RIGHT)
            return;

        if (event.getClickedInventory() instanceof org.bukkit.inventory.PlayerInventory) {
            Player player = (Player) event.getWhoClicked();
            ItemStack itemStack = event.getCurrentItem();

            if (itemStack == null || !MaterialList.WEAPONS.hasMaterial(itemStack.getType()))
                return;

            Balloon balloon = this.feature.getManager().getBalloonEquipped(itemStack);

            if (balloon == null)
                return;

            event.setCancelled(true);
            event.getClickedInventory().setItem(event.getSlot(), balloon.removeFromItem(itemStack));

            player.getInventory().addItem(balloon.getBalloonItemAsItem());
            player.updateInventory();
            player.playSound(player.getLocation(), Sound.NOTE_SNARE_DRUM, 1.5F, 1.0F);
        }
    }

    @EventHandler
    public void onApply(PlayerItemHeldEvent event) {
        if (event.isCancelled())
            return;

        Player player = event.getPlayer();
        ItemStack item = player.getInventory().getItem(event.getNewSlot());

        if (item == null || item.getType() == Material.AIR)
            return;

        if (this.feature.getManager().fetch(player) != null)
            return;

        if (!MaterialList.WEAPONS.hasMaterial(item.getType()))
            return;

        Balloon balloon = this.feature.getManager().getBalloonEquipped(item);

        if (balloon == null)
            return;

        if (NeedleStarItem.getDisabled().containsKey(player.getUniqueId()) || player.getWorld().getName().equals("world_the_end"))
            return;

        this.feature.getManager().handleBalloonEquip(player, balloon);
    }

    @EventHandler
    public void onBalloonAttack(EntityDamageByEntityEvent event) {
        if (!(event.getDamager() instanceof Player) || !(event.getEntity() instanceof LivingEntity))
            return;

        Player player = (Player) event.getDamager();
        LivingEntity entity = (LivingEntity) event.getEntity();
        Balloon balloon = this.feature.getManager().fetch(player);

        if (balloon == null)
            return;

        if (NeedleStarItem.getDisabled().containsKey(player.getUniqueId()) || player.getWorld().getName().equals("world_the_end"))
            return;

        balloon.applyAttackEffect(player, entity, event);
    }

    @EventHandler
    public void onBalloonDefense(EntityDamageByEntityEvent event) {
        if (!(event.getEntity() instanceof Player) || !(event.getDamager() instanceof LivingEntity))
            return;

        Player attacked = (Player) event.getEntity();
        LivingEntity attacker = (LivingEntity) event.getDamager();

        Balloon balloon = this.feature.getManager().fetch(attacked);

        if (balloon == null)
            return;

        if (NeedleStarItem.getDisabled().containsKey(attacked.getUniqueId()) || attacker.getWorld().getName().equals("world_the_end"))
            return;

        balloon.applyDefenseEffect(attacked, attacker, event);
    }

    @EventHandler
    public void onDeath(PlayerDeathEvent event) {
        Player player = event.getEntity();
        Balloon balloon = this.feature.getManager().fetch(player);

        if (balloon != null) {
            balloon.applyUnequipEffect(player);
            balloon.killVisual(player);
        }
    }

    @EventHandler
    public void onInteract(PlayerInteractEvent event) {
        Player player = event.getPlayer();
        ItemStack i = event.getItem();
        if (i == null || i.getType() == Material.AIR)
            return;

        Balloon balloonCheck = this.feature.getManager().getByItem(i);

        if (balloonCheck instanceof FounderBalloon && event.getAction() == Action.RIGHT_CLICK_AIR && player.isSneaking()) {
            new FounderBalloonSelectMenu().getInventory().open(player);
            return;
        }

        if (!MaterialList.WEAPONS.hasMaterial(i.getType()))
            return;

        Balloon balloon = this.feature.getManager().getBalloonEquipped(i);

        if (this.feature.getManager().fetch(player) == null)
            return;

        if (balloon == null || balloon != this.feature.getManager().fetch(player))
            return;

        if (!player.isSneaking())
            return;

        if (!LocUtil.canPvp(player, player.getLocation()))
            return;

        if (player.getWorld().getName().equals("world_the_end"))
            return;

        ArcadeManager arcadeFeature = FeatureManager.getInstance().getByClass(ArcadeFeature.class).getManager();

        if(arcadeFeature.isInArcade(player) && arcadeFeature.getPlayerMatch(player) == null && !arcadeFeature.isInDarkZone(player)) {
            player.sendMessage(this.feature.prefix("&7You cannot activate your balloon whilst not in an arcade match."));
            return;
        }

        Action action = event.getAction();
        switch (action) {
            case RIGHT_CLICK_AIR:
            case RIGHT_CLICK_BLOCK:
                balloon.activate(player);
        }
    }

    @EventHandler
    public void onWarpWorld(PlayerChangedWorldEvent event) {
        handleDestroyEvent(event.getPlayer(), event.getFrom());
        handleCreateEvent(event.getPlayer());
    }

    @EventHandler
    public void onTeleport(PlayerTeleportEvent event) {
        handleDestroyEvent(event.getPlayer(), event.getFrom().getWorld());
        RunnableBuilder.bind(() -> handleCreateEvent(event.getPlayer())).runAsyncLater(2L);
    }

    @EventHandler
    public void onJoin(PlayerJoinEvent event) {
        handleCreateEvent(event.getPlayer());

        for (Player player : event.getPlayer().getWorld().getPlayers()) {
            Balloon balloon = this.feature.getManager().fetch(player);
            if (balloon != null) {
                NMSBalloon nms = balloon.getBalloons().get(player.getUniqueId());
                if (nms != null)
                    nms.sendShowPackets(event.getPlayer());
            }
        }
    }

    @EventHandler
    public void onLeave(PlayerQuitEvent event) {
        if (event.getPlayer() != null)
            handleDestroyEvent(event.getPlayer(), event.getPlayer().getWorld());
    }

    public void handleCreateEvent(Player player) {
        Balloon balloon = this.feature.getManager().fetch(player);
        if (balloon != null) {
            NMSBalloon nms = balloon.getBalloons().get(player.getUniqueId());
            if (nms != null)
                for (Player player1 : player.getWorld().getPlayers())
                    balloon.getBalloons().get(player.getUniqueId()).sendShowPackets(player1);
        }
    }

    public void handleDestroyEvent(Player player, World from) {
        Balloon balloon = this.feature.getManager().fetch(player);
        if (balloon != null) {
            NMSBalloon nms = balloon.getBalloons().get(player.getUniqueId());
            if (nms != null)
                for (Player player1 : from.getPlayers())
                    balloon.getBalloons().get(player.getUniqueId()).sendDestroyPackets(player1);
        }
    }
}


