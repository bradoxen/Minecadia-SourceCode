package org.infusedpvp.features.types.partneritems.items;

import java.util.List;

import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.ProjectileLaunchEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.ItemFlag;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.infusedpvp.commons.item.ItemBuilder;
import org.infusedpvp.commons.utils.StringUtil;
import org.infusedpvp.features.types.partneritems.data.PartnerItem;

public class SuperPearlItem extends PartnerItem implements Listener {
    private final String itemDisplay;

    public SuperPearlItem() {
        super("Super_Pearl", ChatColor.GOLD);
        this.itemDisplay = StringUtil.color("&8» &6&lSuper Pearl &8«");
    }

    public int getCooldown() {
        return 60;
    }

    public ItemStack createItem() {
        return new ItemBuilder(Material.ENDER_PEARL).enchantment(Enchantment.DURABILITY, 3).name(this.itemDisplay).lore("", "&fWith this special pearl, you", "&fare able to go 2.5x further", "&fthan a normal enderpearl.", "")
                .flag(ItemFlag.HIDE_ATTRIBUTES).flag(ItemFlag.HIDE_ENCHANTS);
    }

    public boolean isItem(ItemStack itemStack) {
        if (itemStack == null || itemStack.getType() != Material.ENDER_PEARL)
            return false;
        ItemMeta meta = itemStack.getItemMeta();
        if (meta == null)
            return false;
        String displayName = meta.getDisplayName();
        if (displayName == null || !displayName.equals(this.itemDisplay))
            return false;
        List<String> lore = meta.getLore();
        if (lore == null || lore.size() <= 1)
            return false;
        return lore.get(2).endsWith("further");
    }

    public boolean removeItem() {
        return true;
    }

    public String getDescription() {
        return "";
    }

    public boolean performAbility(Player player, PlayerInteractEvent event) {
        return true;
    }

    @EventHandler
    public void onProjectileLaunch(ProjectileLaunchEvent event) {
        if (event.getEntity().getShooter() instanceof Player && event.getEntity() instanceof org.bukkit.entity.EnderPearl) {
            Player player = (Player) event.getEntity().getShooter();
            if (player.getItemInHand() != null && player.getItemInHand().getType() != Material.AIR && isItem(player.getItemInHand()))
                event.getEntity().setVelocity(event.getEntity().getVelocity().multiply(1.5F));
        }
    }
}


