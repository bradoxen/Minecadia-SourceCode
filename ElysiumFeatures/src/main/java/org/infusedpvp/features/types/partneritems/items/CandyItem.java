package org.infusedpvp.features.types.partneritems.items;

import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.Player;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.ItemFlag;
import org.bukkit.inventory.ItemStack;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.infusedpvp.commons.item.ItemBuilder;
import org.infusedpvp.commons.utils.EffectUtil;
import org.infusedpvp.commons.utils.StringUtil;
import org.infusedpvp.features.types.partneritems.data.PartnerItem;

public class CandyItem extends PartnerItem {
    private final String itemDisplay;

    public CandyItem() {
        super("Candy", ChatColor.LIGHT_PURPLE);
        this.itemDisplay = StringUtil.color("&8» &d&lCandy &8«");
        this.fullDescription = getDescription();
    }

    public int getCooldown() {
        return 60;
    }

    public ItemStack createItem() {
        return new ItemBuilder(Material.SUGAR).enchantment(Enchantment.DURABILITY, 10).name(this.itemDisplay).lore("", "&fConsume this magical sugar for", "&fa temporary buff of Speed V", "&ffor 5 seconds.", "").flag(ItemFlag.HIDE_ATTRIBUTES).flag(ItemFlag.HIDE_ENCHANTS);
    }

    public boolean isItem(ItemStack itemStack) {
        return (itemStack.getType() == Material.SUGAR && itemStack.hasItemMeta() && itemStack.getItemMeta().hasDisplayName() && itemStack.getItemMeta().getDisplayName().equals(this.itemDisplay) && itemStack.getItemMeta().hasLore() && itemStack.getItemMeta().getLore().size() > 1 && itemStack.getItemMeta().getLore().get(3).endsWith("5 seconds."));
    }

    public boolean removeItem() {
        return true;
    }

    public String getDescription() {
        return "You have received Speed V for 5 seconds.";
    }

    public boolean performAbility(Player player, PlayerInteractEvent event) {
        EffectUtil.applyEffect(player, new PotionEffect(PotionEffectType.SPEED, 100, 4));
        return true;
    }
}


 