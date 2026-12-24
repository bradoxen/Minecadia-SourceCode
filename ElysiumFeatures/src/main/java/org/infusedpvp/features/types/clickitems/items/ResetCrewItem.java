package org.infusedpvp.features.types.clickitems.items;

import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.block.Action;
import org.bukkit.inventory.ItemStack;
import org.bukkit.potion.PotionEffect;
import org.infusedpvp.commons.item.ItemBuilder;
import org.infusedpvp.features.FeatureManager;
import org.infusedpvp.features.types.clickitems.ClickItem;
import org.infusedpvp.features.types.crew.CrewFeature;
import org.infusedpvp.features.types.crew.data.Crew;
import org.infusedpvp.modules.ModulesPlugin;

public class ResetCrewItem extends ClickItem {
    public String getName() {
        return "reset_crew";
    }

    public ItemStack createItem() {
        ItemBuilder builder = new ItemBuilder(Material.EMERALD).name("&8» &d&lReset Sector &8«");
        builder.lore("", "&fAre you feeling out of place?", "&fAre you unable to walk the walk?", "&fHave you lost that lovin'' feeling?", "&fWell, look no further. Goosey, with", "&fthis item, you can reset your sector.", "");
        return builder;
    }

    public boolean onClick(Player p0, ItemStack p1, Action p2) {
        CrewFeature feature = FeatureManager.getInstance().getByClass(CrewFeature.class);
        Crew crew = feature.getManager().getCrew(p0);
        if (crew == null) {
            p0.sendMessage(feature.prefix("&cYou must have a crew to use this item."));
            return false;
        }
        if (p0.hasMetadata("ignoreSector")) {
            p0.sendMessage(feature.prefix("&cThis may not be used now."));
            return false;
        }
        if (ModulesPlugin.getInstance().getCombatManager().isInCombat(p0))
            return false;
        feature.getManager().setPlayerCrew(p0, null);
        p0.teleport(Bukkit.getWorld("world_crew").getSpawnLocation());
        for (PotionEffect potionEffect : p0.getActivePotionEffects())
            p0.removePotionEffect(potionEffect.getType());
        p0.sendMessage(feature.prefix("You reset your sector."));
        return true;
    }
}


