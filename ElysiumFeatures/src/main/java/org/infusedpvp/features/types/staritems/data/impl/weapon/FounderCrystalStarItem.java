package org.infusedpvp.features.types.staritems.data.impl.weapon;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

import org.bukkit.Material;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.inventory.ItemStack;
import org.infusedpvp.commons.item.ItemBuilder;
import org.infusedpvp.commons.utils.MaterialList;
import org.infusedpvp.features.commands.FounderItemsCommand;
import org.infusedpvp.features.types.staritems.StarItemManager;
import org.infusedpvp.features.types.staritems.data.StarItem;

public class FounderCrystalStarItem extends StarItem {
    private final List<StarItem> allowed;

    public FounderCrystalStarItem(StarItemManager manager) {
        super("Founder_Crystal");
        setViewable(false);
        this.attatched = "Iron";
        this

                .allowed = manager.getCurrentItems().stream().filter(item -> (item.getApplyable() == MaterialList.WEAPONS)).collect(Collectors.toList());
        FounderItemsCommand.getFounders().add(getStarItemAsItem());
    }

    public List<String> getBuffLore() {
        List<String> abilities = new ArrayList<>();
        this.allowed.forEach(item -> abilities.add(item.getDisplayName() + " &7Abilities"));
        return abilities;
    }

    public String getLore() {
        return "A collision of stars obtaining the abilities of all applicable star items.";
    }

    public ItemStack getDisplayMaterial() {
        return new ItemBuilder(Material.PRISMARINE_CRYSTALS);
    }

    public MaterialList getApplyable() {
        return MaterialList.WEAPONS;
    }

    public String getDisplayName() {
        return "&4&lFounder Crystal";
    }

    public void applyEquipEffect(Player user) {
        this.allowed.forEach(item -> item.applyEquipEffect(user));
    }

    public void applyUnequipEffect(Player user) {
        this.allowed.forEach(item -> item.applyUnequipEffect(user));
    }

    public void applyAttackEffect(Player user, LivingEntity target, EntityDamageByEntityEvent event) {
        this.allowed.forEach(item -> item.applyAttackEffect(user, target, event));
    }

    public void applyDefenseEffect(Player user, LivingEntity attacker, EntityDamageByEntityEvent event) {
        this.allowed.forEach(item -> item.applyDefenseEffect(user, attacker, event));
    }
}


