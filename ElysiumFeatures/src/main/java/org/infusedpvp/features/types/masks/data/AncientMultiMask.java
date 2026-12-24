package org.infusedpvp.features.types.masks.data;

import com.massivecraft.factions.zcore.nbtapi.NBTItem;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.SkullType;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.infusedpvp.commons.item.ItemBuilder;
import org.infusedpvp.commons.utils.StringUtil;

public class AncientMultiMask extends Mask {
    private final Set<Mask> masks;

    public AncientMultiMask() {
        this(Collections.emptySet());
    }

    public AncientMultiMask(Set<Mask> masks) {
        super("AncientMask", ChatColor.AQUA);
        this.masks = new LinkedHashSet<>(masks);
    }

    public String getDisplayName() {
        return StringUtil.color("&3&lAncient ") + getColor() + ChatColor.BOLD + (this.masks.isEmpty() ? "Empty" : "Multi");
    }

    public String getOrigin() {
        return null;
    }

    public String getDescription() {
        return null;
    }

    public String getSkullTexture() {
        return "eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvM2ZkYWI0MDQzNGVkNWQwMWY1OGM0NWNhMGM5ZmFkYTQ2NjJlMTc3MmZmNDNlMjk3NDk3OTQ0MGE1Y2ZlMTVjOSJ9fX0=";
    }

    public List<String> getAbilities() {
        return null;
    }

    public void apply(Player player) {
        this.masks.forEach(mask -> mask.apply(player));
    }

    public void applyEffect(Player player, LivingEntity target, EntityDamageByEntityEvent event) {
        this.masks.forEach(mask -> mask.applyEffect(player, target, event));
    }

    public void applyDefenseEffect(Player player, LivingEntity attacker, EntityDamageByEntityEvent event) {
        this.masks.forEach(mask -> mask.applyDefenseEffect(player, attacker, event));
    }

    public void applyEquipEffect(Player player) {
        this.masks.forEach(mask -> mask.applyEquipEffect(player));
    }

    public void applyUnequipEffect(Player player) {
        this.masks.forEach(mask -> mask.applyUnequipEffect(player));
    }

    public ItemStack getMask() {
        return getMask(false);
    }

    public ItemStack getMask(boolean onlySkull) {
        ItemBuilder builder = new ItemBuilder(Material.SKULL_ITEM, (byte) SkullType.PLAYER.ordinal()).texture(getSkullTexture());
        if (onlySkull)
            return builder;
        if (this.masks.isEmpty()) {
            builder.name("&3&lAncient &b&lEmpty Mask").lore("", "&bThis mask is currently &b&nempty&f.", "&bAttach masks to it to use it.", "&bMust have &l3&b masks to use it.", "", "&7Left click me with a masks", "&7to attach it.", "");
        } else {
            List<String> lore = new ArrayList<>();
            lore.add("");
            lore.add("&bThis masks contains the powers of:");
            for (Mask mask2 : this.masks) {
                lore.add("&3* " + mask2.getDisplayName() + mask2.getColor() + ChatColor.BOLD + " Mask");
                for (String s : mask2.getAbilities())
                    lore.add("  &b* " + s);
            }
            lore.add("");
            lore.add("&7&oAttach this masks to any helmet");
            lore.add("&7&oto give it a visual override!");
            lore.add("");
            lore.add("&7To attach, place this masks on a helmet.");
            lore.add("&7To unattach, right-click helmet while attached.");
            builder.name(StringUtil.color("&3&lAncient &b&lMulti Mask (" + this.masks.stream().map(other -> other.getDisplayName() + " Mask").collect(Collectors.joining(ChatColor.WHITE + ", ")) + "&b&l)")).lore(lore);
        }
        NBTItem item = new NBTItem(builder);
        item.setString("masks", "ancientmulti:" + (this.masks.isEmpty() ? "empty" : this.masks.stream().map(mask -> mask.name).map(String::toLowerCase).collect(Collectors.joining(","))));
        return item.getItem();
    }

    public ItemStack applyTo(ItemStack itemStack) {
        ItemMeta itemMeta = itemStack.getItemMeta();
        List<String> lore = itemMeta.hasLore() ? itemMeta.getLore() : new ArrayList<>();
        lore.removeIf(line -> line.contains("ATTACHED:"));
        lore.add(ChatColor.AQUA + "ATTACHED: (" + this.masks.stream().map(other -> other.getDisplayName() + " Mask").collect(Collectors.joining(ChatColor.AQUA + ", ")) + ChatColor.AQUA + ")");
        itemMeta.setLore(lore);
        itemStack.setItemMeta(itemMeta);
        NBTItem item = new NBTItem(itemStack);
        item.setString("attachedMask", "ancientmulti:" + (this.masks.isEmpty() ? "empty" : this.masks.stream().map(mask -> mask.name).map(String::toLowerCase).collect(Collectors.joining(","))));
        return item.getItem();
    }

    public boolean addMask(Mask mask) {
        return this.masks.add(mask);
    }

    public void removeMask(Mask mask) {
        this.masks.remove(mask);
    }

    public void clear() {
        this.masks.clear();
    }

    public Set<Mask> getMasks() {
        return this.masks;
    }
}


