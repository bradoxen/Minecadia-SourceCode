package org.infusedpvp.features.types.staritems.data;

import com.infusedpvp.commons.nbt.NBTItem;

import java.util.ArrayList;
import java.util.List;

import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.inventory.ItemStack;
import org.infusedpvp.commons.item.ItemBuilder;
import org.infusedpvp.commons.utils.MaterialList;
import org.infusedpvp.commons.utils.StringUtil;

public abstract class StarItem {
    private final String name;

    protected String attatched;

    private boolean isViewable;

    private boolean isUpdate;

    private List<ItemStack> updating;

    public void setAttatched(String attatched) {
        this.attatched = attatched;
    }

    public void setViewable(boolean isViewable) {
        this.isViewable = isViewable;
    }

    public void setUpdate(boolean isUpdate) {
        this.isUpdate = isUpdate;
    }

    public void setUpdating(List<ItemStack> updating) {
        this.updating = updating;
    }

    public String getName() {
        return this.name;
    }

    public String getAttatched() {
        return this.attatched;
    }

    public boolean isViewable() {
        return this.isViewable;
    }

    public boolean isUpdate() {
        return this.isUpdate;
    }

    public List<ItemStack> getUpdating() {
        return this.updating;
    }

    public StarItem(String name) {
        this.name = name;
        this.isViewable = true;
        this.isUpdate = false;
        if (this.isUpdate)
            this.updating = new ArrayList<>();
    }

    public ItemStack getStarItemAsItem() {
        ItemBuilder builder = new ItemBuilder(getDisplayMaterial()).name(getDisplayName());
        builder.lore(StringUtil.formatLore(getLore()));
        builder.lore("");
        builder.lore("&eAbilities: ");
        for (String s1 : getBuffLore())
            builder.lore("&f • " + s1);
        builder.lore("");
        builder.lore("&7&oAttach this to any " + getApplyable().getDisplayName());
        builder.lore("&7&oto give it a visual override!");
        builder.lore("");
        builder.lore("&7To attach, place this on a " + getApplyable().getDisplayName() + ".");
        builder.lore("&7Once attached, it cannot be removed.");
        NBTItem item = new NBTItem(builder);
        item.setString("starItem", this.name);
        return item.getItem();
    }

    public ItemStack applyToItem(ItemStack item) {
        ItemBuilder builder = new ItemBuilder(item);
        builder.lore("&f&lSTAR ITEM: " + getDisplayName());
        NBTItem nbtItem = new NBTItem(builder);
        nbtItem.setString("starType", this.name);
        if (this instanceof org.infusedpvp.features.types.staritems.data.impl.SuperiorProtectionUpgrade || this instanceof org.infusedpvp.features.types.staritems.data.impl.helmet.FounderStarItem) {
            ItemBuilder builder1 = new ItemBuilder(nbtItem.getItem());
            builder1.addUnsafeEnchantment(Enchantment.PROTECTION_ENVIRONMENTAL, 5);
            NBTItem addString = new NBTItem(builder1);
            addString.setBoolean("noExtractor", true);
            return addString.getItem();
        }
        if (this instanceof org.infusedpvp.features.types.staritems.data.impl.SuperiorSharpnessUpgrade || this instanceof org.infusedpvp.features.types.staritems.data.impl.weapon.FounderCrystalStarItem) {
            ItemBuilder builder1 = new ItemBuilder(nbtItem.getItem());
            builder1.addUnsafeEnchantment(Enchantment.DAMAGE_ALL, 6);
            NBTItem addString = new NBTItem(builder1);
            addString.setBoolean("noExtractor", true);
            return addString.getItem();
        }
        return nbtItem.getItem();
    }

    public void applyEquipEffect(Player user) {
    }

    public void applyUnequipEffect(Player user) {
    }

    public void applyAttackEffect(Player user, LivingEntity target, EntityDamageByEntityEvent event) {
    }

    public void applyDefenseEffect(Player user, LivingEntity attacker, EntityDamageByEntityEvent event) {
    }

    public void onApply(Player user, ItemStack clickedItem) {
    }

    public abstract List<String> getBuffLore();

    public abstract String getLore();

    public abstract ItemStack getDisplayMaterial();

    public abstract MaterialList getApplyable();

    public abstract String getDisplayName();
}


