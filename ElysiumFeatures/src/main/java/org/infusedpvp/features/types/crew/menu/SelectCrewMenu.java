package org.infusedpvp.features.types.crew.menu;

import com.massivecraft.factions.util.CC;
import org.bukkit.Bukkit;
import org.bukkit.DyeColor;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.infusedpvp.commons.item.ItemBuilder;
import org.infusedpvp.commons.utils.inventory.ClickableItem;
import org.infusedpvp.commons.utils.inventory.SmartInventory;
import org.infusedpvp.commons.utils.inventory.content.InventoryContents;
import org.infusedpvp.commons.utils.inventory.content.InventoryProvider;
import org.infusedpvp.features.FeatureManager;
import org.infusedpvp.features.types.crew.CrewFeature;
import org.infusedpvp.features.types.crew.data.Crew;

public class SelectCrewMenu implements InventoryProvider {
    private final SmartInventory inventory;

    private final Crew crew;

    public SmartInventory getInventory() {
        return this.inventory;
    }

    public Crew getCrew() {
        return this.crew;
    }

    private final CrewFeature feature = FeatureManager.getInstance().getByClass(CrewFeature.class);

    public CrewFeature getFeature() {
        return this.feature;
    }

    public SelectCrewMenu(Crew crew) {
        this.crew = crew;
        this.inventory = SmartInventory.builder().title(CC.translate("&8Choose a Crew")).provider(this).size(3, 9).build();
    }

    public void init(Player player, InventoryContents contents) {
        ItemBuilder glass = new ItemBuilder(Material.STAINED_GLASS_PANE).name(" ").durability(DyeColor.GRAY.getWoolData());
        contents.fillBorders(ClickableItem.empty(glass));
        ItemBuilder itemBuilder = new ItemBuilder(this.crew.getMaterial());
        itemBuilder.name("&8» &r" + this.crew.getColor() + this.crew.getFriendlyName() + "&7 Sector &8«");
        itemBuilder.lore("&7You must choose your Sector wisely", "&7as the buffs it provide an not be swapped", "&7with ease.", "",

                this.crew.getColor() + "Buffs:");
        for (String buffs : this.crew.getBuffLore())
            itemBuilder.lore("&f • " + buffs);
        itemBuilder.lore("", "&7Click me to select the " +
                this.crew.getColor() + this.crew.getFriendlyName() + "&7 Crew.");
        contents.set(13, ClickableItem.of(itemBuilder, event -> {
            this.feature.getManager().setPlayerCrew(player, this.crew);
            player.teleport(Bukkit.getWorld("world").getSpawnLocation());
            Bukkit.broadcastMessage(this.feature.prefix("&r{0}&7 has joined the {1}&7 crew.", player.getDisplayName(), this.crew.getColor() + this.crew.getFriendlyName()));
        }));
    }
}


 