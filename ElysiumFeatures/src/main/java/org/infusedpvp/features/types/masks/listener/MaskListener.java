package org.infusedpvp.features.types.masks.listener;

import java.beans.ConstructorProperties;
import java.util.stream.Collectors;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Sound;
import org.bukkit.command.CommandSender;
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
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerKickEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.inventory.ItemStack;
import org.infusedpvp.armorsets.events.PlayerArmorEquipEvent;
import org.infusedpvp.armorsets.events.PlayerArmorUnEquipEvent;
import org.infusedpvp.commons.runnable.RunnableBuilder;
import org.infusedpvp.features.types.masks.MasksFeature;
import org.infusedpvp.features.types.masks.data.AncientMultiMask;
import org.infusedpvp.features.types.masks.data.Mask;
import org.infusedpvp.features.types.masks.data.MultiMask;
import org.infusedpvp.features.types.masks.manager.MaskRegistry;

public class MaskListener implements Listener {
    private final MaskRegistry maskSystem;

    private final MasksFeature feature;

    @ConstructorProperties({"maskSystem", "feature"})
    public MaskListener(MaskRegistry maskSystem, MasksFeature feature) {
        this.maskSystem = maskSystem;
        this.feature = feature;
    }

    @EventHandler(ignoreCancelled = true, priority = EventPriority.HIGH)
    public void onPlace(BlockPlaceEvent event) {
        Player player = event.getPlayer();
        ItemStack itemStack = player.getItemInHand();
        if (itemStack == null || !this.maskSystem.isMask(itemStack))
            return;
        event.setCancelled(true);
        player.sendMessage(this.feature.prefix("&cYou can't place masks on the ground."));
    }

    @EventHandler(ignoreCancelled = true, priority = EventPriority.HIGH)
    public void onApplyMask(InventoryClickEvent event) {
        Player player = (Player) event.getWhoClicked();
        ItemStack itemStack = event.getCurrentItem();
        if (itemStack == null || !itemStack.getType().name().endsWith("_HELMET"))
            return;
        ItemStack cursor = event.getCursor();
        if (cursor == null || !this.maskSystem.isMask(cursor))
            return;
        Mask attachedMask = this.maskSystem.getAttached(itemStack);
        if (attachedMask != null) {
            player.sendMessage(this.feature.prefix("&cThis item already has a {0} Mask &capplied to it.", attachedMask.getDisplayName()));
            return;
        }
        if (this.maskSystem.getMasks().values().stream().anyMatch(it -> it instanceof MultiMask)) {
            player.sendMessage(this.feature.prefix("&cThis item already has a &F&LMulti Mask &capplied to it."));
            return;
        }
        if (this.maskSystem.getMasks().values().stream().anyMatch(it -> it instanceof MultiMask)) {
            player.sendMessage(this.feature.prefix("&cThis item already has a &3&LAncient &b&lMulti Mask &capplied to it."));
            return;
        }
        Mask mask = this.maskSystem.getMask(cursor);
        if (mask == null)
            return;
        MultiMask multiMask;
        if (mask instanceof MultiMask && ((multiMask = (MultiMask) mask).getMasks().isEmpty() || multiMask.getMasks().size() == 1)) {
            player.sendMessage(this.feature.prefix("&cYou must have multiple masks attached in order to apply to a helmet!"));
            return;
        }
        AncientMultiMask ancientMultiMask;
        if (mask instanceof AncientMultiMask && ((ancientMultiMask = (AncientMultiMask) mask).getMasks().isEmpty() || ancientMultiMask.getMasks().size() < 3)) {
            player.sendMessage(this.feature.prefix("&cYou must have multiple masks attached in order to apply to a helmet!"));
            return;
        }
        event.setCancelled(true);
        event.getClickedInventory().setItem(event.getSlot(), mask.applyTo(itemStack));
        if (cursor.getAmount() > 1) {
            cursor.setAmount(cursor.getAmount() - 1);
            player.setItemOnCursor(cursor);
        } else {
            player.setItemOnCursor(null);
        }
        player.updateInventory();
        player.playSound(player.getLocation(), Sound.NOTE_PLING, 0.7F, 1.0F);
    }

    @EventHandler(ignoreCancelled = true, priority = EventPriority.HIGH)
    public void onAttachToMultiMask(InventoryClickEvent event) {
        Player player = (Player) event.getWhoClicked();
        ItemStack itemStack = event.getCurrentItem();
        if (itemStack == null || !this.maskSystem.isMask(itemStack))
            return;
        Mask attachTo = this.maskSystem.getMask(itemStack);
        if (!(attachTo instanceof MultiMask))
            return;
        MultiMask multiMask = (MultiMask) attachTo;
        if (!player.isOp() && multiMask.getMasks().size() >= 2) {
            player.sendMessage(this.feature.prefix("&cYou cannot attach more than 2 masks to a &f&lMulti Mask&c!"));
            return;
        }
        ItemStack cursor = event.getCursor();
        if (cursor == null || !this.maskSystem.isMask(cursor))
            return;
        Mask toAttach = this.maskSystem.getMask(cursor);
        if (toAttach == null)
            return;
        if (toAttach instanceof MultiMask) {
            player.sendMessage(this.feature.prefix("&cYou cannot attach a &f&lMulti Mask &con another &f&lMulti Mask&c."));
            return;
        }
        if (toAttach instanceof AncientMultiMask) {
            player.sendMessage(this.feature.prefix("&cYou cannot attach a &b&lMulti Mask &con another &f&lMulti Mask&c."));
            return;
        }
        if (toAttach instanceof org.infusedpvp.features.types.masks.type.FounderMask) {
            player.sendMessage(this.feature.prefix("&cYou cannot attach a &4&lFounder Mask &con a &f&lMulti Mask&c."));
            return;
        }
        event.setCancelled(true);
        if (multiMask.addMask(toAttach)) {
            event.getClickedInventory().setItem(event.getSlot(), multiMask.getMask());
            if (cursor.getAmount() > 1) {
                cursor.setAmount(cursor.getAmount() - 1);
                player.setItemOnCursor(cursor);
            } else {
                player.setItemOnCursor(null);
            }
            player.updateInventory();
            player.playSound(player.getLocation(), Sound.NOTE_PLING, 0.7F, 1.0F);
        } else {
            player.sendMessage(this.feature.prefix("&cThis &f&lMulti Mask &calready has a {0} Mask &cattached to it.", toAttach.getDisplayName()));
        }
    }

    @EventHandler(ignoreCancelled = true, priority = EventPriority.HIGH)
    public void onAttachToAncientMultiMask(InventoryClickEvent event) {
        Player player = (Player) event.getWhoClicked();
        ItemStack itemStack = event.getCurrentItem();
        if (itemStack == null || !this.maskSystem.isMask(itemStack))
            return;
        Mask attachTo = this.maskSystem.getMask(itemStack);
        if (!(attachTo instanceof AncientMultiMask))
            return;
        AncientMultiMask ancientMultiMask = (AncientMultiMask) attachTo;
        if (!player.isOp() && ancientMultiMask.getMasks().size() >= 3) {
            player.sendMessage(this.feature.prefix("&cYou cannot attach more than 3 masks to a &b&lMulti Mask&c!"));
            return;
        }
        ItemStack cursor = event.getCursor();
        if (cursor == null || !this.maskSystem.isMask(cursor))
            return;
        Mask toAttach = this.maskSystem.getMask(cursor);
        if (toAttach == null)
            return;
        if (toAttach instanceof AncientMultiMask) {
            player.sendMessage(this.feature.prefix("&cYou cannot attach a &b&lMulti Mask &con another &b&lMulti Mask&c."));
            return;
        }
        if (toAttach instanceof MultiMask) {
            player.sendMessage(this.feature.prefix("&cYou cannot attach a &b&lMulti Mask &con another &f&lMulti Mask&c."));
            return;
        }
        if (toAttach instanceof org.infusedpvp.features.types.masks.type.FounderMask) {
            player.sendMessage(this.feature.prefix("&cYou cannot attach a &4&lFounder Mask &con a &b&lMulti Mask&c."));
            return;
        }
        event.setCancelled(true);
        if (ancientMultiMask.addMask(toAttach)) {
            event.getClickedInventory().setItem(event.getSlot(), ancientMultiMask.getMask());
            if (cursor.getAmount() > 1) {
                cursor.setAmount(cursor.getAmount() - 1);
                player.setItemOnCursor(cursor);
            } else {
                player.setItemOnCursor(null);
            }
            player.updateInventory();
            player.playSound(player.getLocation(), Sound.NOTE_PLING, 0.7F, 1.0F);
        } else {
            player.sendMessage(this.feature.prefix("&cThis &b&lMulti Mask &calready has a {0} Mask &cattached to it.", toAttach.getDisplayName()));
        }
    }

    @EventHandler(ignoreCancelled = true, priority = EventPriority.LOW)
    public void onRightClick(InventoryClickEvent event) {
        if (event.getClick() != ClickType.RIGHT)
            return;
        if (event.getClickedInventory() instanceof org.bukkit.inventory.PlayerInventory) {
            Player player = (Player) event.getWhoClicked();
            ItemStack itemStack = event.getCurrentItem();
            if (itemStack == null || !itemStack.getType().name().endsWith("_HELMET"))
                return;
            Mask mask = this.maskSystem.getAttached(itemStack);
            if (mask == null)
                return;
            event.setCancelled(true);
            event.getClickedInventory().setItem(event.getSlot(), mask.removeFrom(itemStack));
            player.getInventory().addItem(mask.getMask());
            player.updateInventory();
            player.playSound(player.getLocation(), Sound.NOTE_SNARE_DRUM, 1.5F, 1.0F);
        }
    }

    @EventHandler(priority = EventPriority.LOW)
    public void onInteract(PlayerInteractEvent event) {
        Action action = event.getAction();
        if (action == Action.PHYSICAL)
            return;
        ItemStack itemStack = event.getItem();
        if (itemStack == null || !this.maskSystem.isRandomItem(itemStack))
            return;
        event.setCancelled(true);
        Player player = event.getPlayer();
        switch (action) {
            case LEFT_CLICK_AIR:
            case LEFT_CLICK_BLOCK:
                Bukkit.dispatchCommand(player, "viewmasks");
                break;
            case RIGHT_CLICK_AIR:
            case RIGHT_CLICK_BLOCK:
                if (itemStack.getAmount() > 1) {
                    itemStack.setAmount(itemStack.getAmount() - 1);
                    player.setItemInHand(itemStack);
                } else {
                    player.setItemInHand(null);
                }
                player.updateInventory();
                RunnableBuilder.bind(() -> {
                    Mask mask = this.maskSystem.getRandomMask();
                    player.getInventory().addItem(mask.getMask());
                    player.sendMessage(this.feature.prefix("&7You've received the {0} &7Mask!", mask.getDisplayName()));
                    player.playSound(player.getLocation(), Sound.LEVEL_UP, 1.0F, 1.0F);
                }).runSync();
                break;
        }
    }

    @EventHandler(priority = EventPriority.MONITOR)
    public void onJoin(PlayerJoinEvent event) {
        Player player = event.getPlayer();
        ItemStack itemStack = player.getInventory().getHelmet();
        if (itemStack == null || !itemStack.getType().name().endsWith("_HELMET"))
            return;
        applyMask(player, itemStack);
    }

    @EventHandler(priority = EventPriority.HIGHEST)
    public void onEquipmentSet(PlayerArmorEquipEvent event) {
        ItemStack itemStack = event.getItemStack();
        if (itemStack == null || !itemStack.getType().name().endsWith("_HELMET"))
            return;
        Player player = event.getPlayer();
        applyMask(player, itemStack);
    }

    private void applyMask(Player player, ItemStack itemStack) {
        Mask mask = this.maskSystem.getAttached(itemStack);
        if (mask == null)
            return;
        if (this.maskSystem.getActiveMasks().put(player.getUniqueId(), mask) == null) {
            mask.applyEquipEffect(player);
            if (mask instanceof MultiMask) {
                player.sendMessage(this.feature.prefix("You have equipped a {0} Mask&7! ({1}&7)", mask.getDisplayName(), ((MultiMask) mask).getMasks().stream().map(other -> other.getDisplayName() + " Mask").collect(Collectors.joining(ChatColor.GRAY + ", "))));
            } else if (mask instanceof AncientMultiMask) {
                player.sendMessage(this.feature.prefix("You have equipped a {0} Mask&7! ({1}&7)", mask.getDisplayName(), ((AncientMultiMask) mask).getMasks().stream().map(other -> other.getDisplayName() + " Mask").collect(Collectors.joining(ChatColor.AQUA + ", "))));
            } else {
                player.sendMessage(this.feature.prefix("You have equipped the {0} Mask&7!", mask.getDisplayName()));
            }
            RunnableBuilder.bind(player::updateInventory).runSync();
        }
    }

    @EventHandler(priority = EventPriority.HIGH)
    public void onEquipmentUnset(PlayerArmorUnEquipEvent event) {
        ItemStack itemStack = event.getItemStack();
        if (itemStack == null || !itemStack.getType().name().endsWith("_HELMET"))
            return;
        if (this.maskSystem.getAttached(itemStack) == null)
            return;
        Player player = event.getPlayer();
        Mask mask = this.maskSystem.getActiveMasks().remove(player.getUniqueId());
        if (mask == null)
            return;
        mask.applyUnequipEffect(player);
        if (mask instanceof MultiMask) {
            player.sendMessage(this.feature.prefix("You have un-equipped a {0} Mask&7! ({1}&7)", mask.getDisplayName(), ((MultiMask) mask).getMasks().stream().map(other -> other.getDisplayName() + " Mask").collect(Collectors.joining(ChatColor.GRAY + ", "))));
        } else if (mask instanceof AncientMultiMask) {
            player.sendMessage(this.feature.prefix("You have un-equipped a {0} Mask&7! ({1}&7)", mask.getDisplayName(), ((AncientMultiMask) mask).getMasks().stream().map(other -> other.getDisplayName() + " Mask").collect(Collectors.joining(ChatColor.AQUA + ", "))));
        } else {
            player.sendMessage(this.feature.prefix("You have un-equipped the {0} Mask&7!", mask.getDisplayName()));
        }
    }

    @EventHandler(priority = EventPriority.LOWEST)
    public void onQuit(PlayerQuitEvent event) {
        Player player = event.getPlayer();
        handleRemoval(player);
    }

    @EventHandler(priority = EventPriority.LOWEST)
    public void onKick(PlayerKickEvent event) {
        Player player = event.getPlayer();
        handleRemoval(player);
    }

    @EventHandler(priority = EventPriority.LOWEST)
    public void onDeath(PlayerDeathEvent event) {
        Player player = event.getEntity();
        handleRemoval(player);
    }

    private void handleRemoval(Player player) {
        Mask mask = this.maskSystem.getActiveMasks().remove(player.getUniqueId());
        if (mask != null)
            mask.applyUnequipEffect(player);
        this.maskSystem.getPlayersById().remove(player.getEntityId());
    }

    @EventHandler(priority = EventPriority.LOWEST)
    public void onSwitchWorld(PlayerChangedWorldEvent event) {
        this.maskSystem.getPlayersById().remove(event.getPlayer().getEntityId());
    }

    @EventHandler(ignoreCancelled = true, priority = EventPriority.HIGH)
    public void onDamage(EntityDamageByEntityEvent event) {
        if (event.getDamage() <= 0.0D)
            return;
        if (event.getDamager() instanceof Player) {
            Player player = (Player) event.getDamager();
            Mask mask = this.maskSystem.getActiveMasks().get(player.getUniqueId());
            if (mask != null && event.getEntity() instanceof LivingEntity)
                mask.applyEffect(player, (LivingEntity) event.getEntity(), event);
        }
        if (event.getEntity() instanceof Player) {
            Player player = (Player) event.getEntity();
            Mask mask = this.maskSystem.getActiveMasks().get(player.getUniqueId());
            if (mask != null && event.getDamager() instanceof LivingEntity)
                mask.applyDefenseEffect(player, (LivingEntity) event.getDamager(), event);
        }
    }
}


 