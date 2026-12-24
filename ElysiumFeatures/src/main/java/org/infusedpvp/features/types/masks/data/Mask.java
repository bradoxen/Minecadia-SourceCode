package org.infusedpvp.features.types.masks.data;

import com.massivecraft.factions.zcore.nbtapi.NBTItem;

import java.beans.ConstructorProperties;
import java.util.ArrayList;
import java.util.List;

import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.SkullType;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.inventory.ItemFlag;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.infusedpvp.commons.item.ItemBuilder;
import org.infusedpvp.commons.utils.StringUtil;

public abstract class Mask {
    public String name;

    private final ChatColor color;

    @ConstructorProperties({"name", "color"})
    public Mask(String name, ChatColor color) {
        this.name = name;
        this.color = color;
    }

    public ChatColor getColor() {
        return this.color;
    }

    public void apply(Player player) {
    }

    public void applyEquipEffect(Player player) {
    }

    public void applyUnequipEffect(Player player) {
    }

    public void applyEffect(Player player, LivingEntity target, EntityDamageByEntityEvent event) {
    }

    public void applyDefenseEffect(Player player, LivingEntity attacker, EntityDamageByEntityEvent event) {
    }

    public String getName() {
        return this.name.replace("_", " ");
    }

    public String getDisplayName() {
        return this.color + ChatColor.BOLD.toString() + getName();
    }

    public ItemStack getMask() {
        return getMask(false);
    }

    public ItemStack getMask(boolean onlySkull) {
        ItemBuilder builder = new ItemBuilder(Material.SKULL_ITEM, (byte) SkullType.PLAYER.ordinal()).texture(getSkullTexture());
        if (onlySkull)
            return builder;
        List<String> lore = new ArrayList<>();
        for (String s : StringUtil.formatLore(getDescription()))
            lore.add("&f" + ChatColor.stripColor(s));
        lore.add("&7&o - " + getOrigin());
        lore.add("");
        lore.add(getColor() + "Abilities:");
        for (String s : getAbilities())
            lore.add("&f • " + s);
        lore.add("");
        lore.add("&7&oAttach this masks to any helmet");
        lore.add("&7&oto give it a visual override!");
        lore.add("");
        lore.add("&7To attach, place this masks on a helmet.");
        lore.add("&7To unattach, right-click helmet while attached.");
        builder.name(getDisplayName() + " Mask").lore(lore).flag(ItemFlag.HIDE_ATTRIBUTES);
        NBTItem item = new NBTItem(builder);
        item.setString("masks", this.name);
        return item.getItem();
    }

    public ItemStack applyTo(ItemStack itemStack) {
        ItemMeta itemMeta = itemStack.getItemMeta();
        List<String> lore = itemMeta.hasLore() ? itemMeta.getLore() : new ArrayList<>();
        lore.add(StringUtil.color("&7ATTACHED: " + getDisplayName() + " Mask"));
        itemMeta.setLore(lore);
        itemStack.setItemMeta(itemMeta);
        NBTItem item = new NBTItem(itemStack);
        item.setString("attachedMask", this.name);
        return item.getItem();
    }

    public ItemStack removeFrom(ItemStack itemStack) {
        ItemMeta itemMeta = itemStack.getItemMeta();
        List<String> lore = itemMeta.hasLore() ? itemMeta.getLore() : new ArrayList<>();
        lore.removeIf(line -> line.contains("ATTACHED: "));
        itemMeta.setLore(lore);
        itemStack.setItemMeta(itemMeta);
        NBTItem item = new NBTItem(itemStack);
        item.removeKey("attachedMask");
        return item.getItem();
    }

    public abstract String getOrigin();

    public abstract String getDescription();

    public abstract String getSkullTexture();

    public abstract List<String> getAbilities();
}


