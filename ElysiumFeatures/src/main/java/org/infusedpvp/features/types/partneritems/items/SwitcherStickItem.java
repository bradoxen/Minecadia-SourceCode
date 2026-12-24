package org.infusedpvp.features.types.partneritems.items;

import java.util.Collections;
import java.util.List;

import org.bukkit.ChatColor;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.ItemFlag;
import org.bukkit.inventory.ItemStack;
import org.infusedpvp.commons.item.ItemBuilder;
import org.infusedpvp.commons.utils.StringUtil;
import org.infusedpvp.features.types.partneritems.data.PartnerItem;

public class SwitcherStickItem extends PartnerItem implements Listener {
    private final String itemDisplay;

    public SwitcherStickItem() {
        super("Switcher_Stick", ChatColor.DARK_AQUA);
        this.itemDisplay = StringUtil.color("&8» &3&lSwitcher Stick &8«");
    }

    public ItemStack createItem() {
        return new ItemBuilder(Material.STICK).enchantment(Enchantment.DURABILITY, 3).name(this.itemDisplay).lore("", "&fTurn your opponent around", "&fto confuse them.", "").flag(ItemFlag.HIDE_ATTRIBUTES).flag(ItemFlag.HIDE_ENCHANTS);
    }

    public int getCooldown() {
        return 60;
    }

    public boolean isItem(ItemStack itemStack) {
        return (itemStack.getType() == Material.STICK && itemStack.getItemMeta().getDisplayName().equals(this.itemDisplay) && itemStack.getItemMeta().getLore() != null && !itemStack.getItemMeta().getLore().isEmpty() && itemStack.getItemMeta().getLore().get(2).endsWith("confuse them."));
    }

    public boolean removeItem() {
        return true;
    }

    public String getDescription() {
        return "";
    }

    public boolean performAbility(Player player, PlayerInteractEvent event) {
        return false;
    }

    public List<Action> getValidActions() {
        return Collections.emptyList();
    }

    @EventHandler(ignoreCancelled = true, priority = EventPriority.HIGHEST)
    public void onEntityDamageByEntity(EntityDamageByEntityEvent event) {
        if (!(event.getDamager() instanceof Player) || !(event.getEntity() instanceof Player))
            return;
        Player damager = (Player) event.getDamager();
        ItemStack itemStack = damager.getItemInHand();
        if (!isItem(itemStack))
            return;
        Player damaged = (Player) event.getEntity();
        this.fullDescription = "You have rotated " + damaged.getName() + "'s head 180 degrees!";
        if (tryCooldown(damager)) {
            applyCooldown(damager);
            if (removeItem()) {
                if (itemStack.getAmount() > 1) {
                    itemStack.setAmount(itemStack.getAmount() - 1);
                    damager.setItemInHand(itemStack);
                } else {
                    damager.setItemInHand(null);
                }
                damager.updateInventory();
            }
            Location location = damaged.getLocation();
            location.setYaw(location.getYaw() + 180.0F);
            damaged.teleport(location);
            damaged.sendMessage(damager.getName() + ChatColor.RED + " has used the " + getDisplayName() + ChatColor.RED + " on you!");
        }
    }
}


 