package org.infusedpvp.features.types.event;

import co.aikar.commands.BaseCommand;
import co.aikar.commands.annotation.CommandAlias;
import co.aikar.commands.annotation.Default;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.infusedpvp.commons.item.ItemBuilder;
import org.infusedpvp.commons.menu.button.Button;
import org.infusedpvp.commons.menu.type.chest.ChestMenu;
import org.infusedpvp.commons.utils.TimeUnits;
import org.infusedpvp.features.FeaturesPlugin;
import org.infusedpvp.features.types.event.koth.KothFeature;

import java.sql.Timestamp;

@CommandAlias("events|event")
public class EventsCommand extends BaseCommand {
    @Default
    public void onDefault(Player player) {
        ChestMenu menu = new ChestMenu("All Events", 5);
        menu.fillSides(Button.PLACEHOLDER);

        KothFeature kothFeature = FeaturesPlugin.getInstance().getFeatureManager().getByClass(KothFeature.class);
        String timeUntil;
        String kothActive;

        if(kothFeature.getKoth() != null) {
            timeUntil = "&fnow";
            kothActive = "&a&lACTIVE";
        } else {
            timeUntil = TimeUnits.getTimeUntil(new Timestamp(FeaturesPlugin.getInstance().getFeatureManager().getByClass(KothFeature.class).getNextKoth()));
            kothActive = "&c&lNOT ACTIVE";
        }

        menu.setButton(11, new Button(new ItemBuilder(Material.NETHER_BRICK).name("&c&lHell KOTH").lore("&fCapture the hell koth zone in the nether", "&ffor a certain amount of time without leaving", "&fto become the King of the Hill with your team.", "", "&cInformation:", " &f• First player on the Zone is the Capper", " &f• Capper leaving the zone resets progress", " &f• Located in the Nether", "", "&cLast Controller: &fN/A", "", "&cStatus: ", " &f• &c&lNOT ACTIVE", "", "&7The next koth commences in &f30 minutes&7!")).getStack());
        menu.setButton(13, new Button(new ItemBuilder(Material.ENDER_PEARL).name("&3&lWarp KOTH").lore("&fCapture the Warp Koth located in a seperate world", "&fwith only one life until you become deathbanned", "&fhowever keep inventory is turned on", "", "&3Information:", " &f• First player on the Zone is the Capper", " &f• Capper leaving the zone resets progress", " &f• Located at /warp koth", "", "&3Last Controller: &fN/A", "", "&3Status: ", " &f• &c&lNOT ACTIVE", "", "&7The next warp koth commences in &f30 minutes&7!")).getStack());
        menu.setButton(15, new Button(new ItemBuilder(Material.DIAMOND_PICKAXE).name("&9&lDestroy the Core").lore("&fMine the obsidian block to deplete", "&fthe core's health in order to win", "", "&9Information:", " &f• Core has a health of 500", " &f• Core can regenerate", " &f• Last faction to mine wins", "", "&9Last Controller: &fN/A", "", "&9Status: ", " &f• &c&lNOT ACTIVE", "", "&7The next DTC commences in &f30 minutes&7!")).getStack());

        menu.setButton(29, new Button(new ItemBuilder(Material.GOLD_INGOT).name("&d&lTreasure Cove").lore("&fLocate the chests in the treasure cove", "&flocated in a cave in the nether to", "&fgain insane rewards for your team.", "", "&dInformation:", " &f• Open chests to gain rare loot", " &f• Located in the Nether", "", "&dStatus: ", " &f• &c&lNOT ACTIVE", "", "&7The next treasure cove in &f30 minutes&7!")).getStack());
        menu.setButton(31, new Button(new ItemBuilder(Material.TORCH).name("&a&lSpawn Envoy").lore("&fHead to spawn to break envoy chests to", "&fgain loot and make your faction rich!", "", "&aInformation:", " &f• Break envoy chests for loot", " &f• Located at Spawn", "", "&aStatus: ", " &f• &c&lNOT ACTIVE", "", "&7The next envoy commences in &f30 minutes&7!")).getStack());
        menu.setButton(33, new Button(new ItemBuilder(Material.REDSTONE_TORCH_ON).name("&c&lHeroic Envoy").lore("&fHead to spawn to break heroic envoy chests to", "&fgain rare loot to boost your faction to the top", "", "&cInformation:", " &f• Break heroic envoy chests for rare loot", " &f• Located at Spawn", "", "&cStatus: ", " &f• &c&lNOT ACTIVE", "", "&7The next heroic envoy commences in &f30 minutes&7!")).getStack());

        menu.buildInventory();
        menu.show(player);
    }
}
