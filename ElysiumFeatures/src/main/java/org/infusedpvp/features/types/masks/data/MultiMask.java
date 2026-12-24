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

public class MultiMask extends Mask {
    private final Set<Mask> masks;

    public MultiMask() {
        this(Collections.emptySet());
    }

    public MultiMask(Set<Mask> masks) {
        super("EmptyMask", ChatColor.WHITE);
        this.masks = new LinkedHashSet<>(masks);
    }

    public String getDisplayName() {
        return getColor() + ChatColor.BOLD.toString() + (this.masks.isEmpty() ? "Empty" : "Multi");
    }

    public String getOrigin() {
        return null;
    }

    public String getDescription() {
        return null;
    }

    public String getSkullTexture() {
        return (this.masks.size() >= 2) ? "eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvZWNjNThjYjU1YjFhMTFlNmQ4OGMyZDRkMWE2MzY2YzIzODg3ZGVlMjYzMDRiZGE0MTJjNGE1MTgyNWYxOTkifX19" : "eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvNTM1OWQ5MTI3NzI0MmZjMDFjMzA5YWNjYjg3YjUzM2YxOTI5YmUxNzZlY2JhMmNkZTYzYmY2MzVlMDVlNjk5YiJ9fX0=";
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
            builder.name(ChatColor.WHITE + ChatColor.BOLD.toString() + "Empty Mask").lore("", "&fThis masks is currently &f&nempty&f.", "&fAttach masks to it to use it.", "", "&7Left click me with a masks", "&7to attach it.", "");
        } else {
            List<String> lore = new ArrayList<>();
            lore.add("");
            lore.add("&fThis masks contains the powers of:");
            for (Mask mask2 : this.masks) {
                lore.add("&f* " + mask2.getDisplayName() + mask2.getColor() + ChatColor.BOLD + " Mask");
                for (String s : mask2.getAbilities())
                    lore.add("  &f* " + s);
            }
            lore.add("");
            lore.add("&7&oAttach this masks to any helmet");
            lore.add("&7&oto give it a visual override!");
            lore.add("");
            lore.add("&7To attach, place this masks on a helmet.");
            lore.add("&7To unattach, right-click helmet while attached.");
            builder.name(StringUtil.color("&f&lMulti Mask (" + this.masks.stream().map(other -> other.getDisplayName() + " Mask").collect(Collectors.joining(ChatColor.WHITE + ", ")) + "&f&l)")).lore(lore);
        }
        NBTItem item = new NBTItem(builder);
        item.setString("masks", "multi:" + (this.masks.isEmpty() ? "empty" : this.masks.stream().map(mask -> mask.name).map(String::toLowerCase).collect(Collectors.joining(","))));
        return item.getItem();
    }

    public ItemStack applyTo(ItemStack itemStack) {
        ItemMeta itemMeta = itemStack.getItemMeta();
        List<String> lore = itemMeta.hasLore() ? itemMeta.getLore() : new ArrayList<>();
        lore.removeIf(line -> line.contains("ATTACHED:"));
        lore.add(ChatColor.GRAY + "ATTACHED: (" + this.masks.stream().map(other -> other.getDisplayName() + " Mask").collect(Collectors.joining(ChatColor.GRAY + ", ")) + ChatColor.GRAY + ")");
        itemMeta.setLore(lore);
        itemStack.setItemMeta(itemMeta);
        NBTItem item = new NBTItem(itemStack);
        item.setString("attachedMask", "multi:" + (this.masks.isEmpty() ? "empty" : this.masks.stream().map(mask -> mask.name).map(String::toLowerCase).collect(Collectors.joining(","))));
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


 