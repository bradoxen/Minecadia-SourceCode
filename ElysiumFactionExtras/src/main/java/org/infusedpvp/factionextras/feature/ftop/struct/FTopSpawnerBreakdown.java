package org.infusedpvp.factionextras.feature.ftop.struct;

import com.massivecraft.factions.Faction;
import lombok.Getter;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.InventoryCloseEvent;
import org.infusedpvp.commons.item.ItemBuilder;
import org.infusedpvp.commons.utils.StringUtil;
import org.infusedpvp.commons.utils.inventory.ClickableItem;
import org.infusedpvp.commons.utils.inventory.InventoryListener;
import org.infusedpvp.commons.utils.inventory.SmartInventory;
import org.infusedpvp.commons.utils.inventory.content.InventoryContents;
import org.infusedpvp.commons.utils.inventory.content.InventoryProvider;
import org.infusedpvp.factionextras.FactionExtras;
import org.infusedpvp.factionextras.feature.ftop.FTopFeature;
import org.infusedpvp.factionextras.feature.ftop.struct.ValuedLocation;
import org.infusedpvp.factionextras.feature.ftop.util.FTopUtil;
import org.infusedpvp.features.FeatureManager;

import java.util.Map;

@Getter
public class FTopSpawnerBreakdown implements InventoryProvider {

    private final Faction faction;
    private final SmartInventory inventory;

    public FTopSpawnerBreakdown(Faction faction) {
        this.faction = faction;
        this.inventory = SmartInventory.builder().provider(this).title(StringUtil.color("&8Spawner Breakdown")).size(2, 9).listener(new InventoryListener<>(InventoryCloseEvent.class, (event) -> {
            Bukkit.getScheduler().runTask(FactionExtras.getInstance(), () -> new FTopMenu().getInventory().open((Player) event.getPlayer()));
        })).build();
    }


    @Override
    public void init(Player player, InventoryContents inventoryContents) {
        Map<Location, ValuedLocation> totalValue = FeatureManager.getInstance().getByClass(FTopFeature.class).getManager().getTopFactionsMap().get(faction.getTag());
        Map<EntityType, Integer> counts = FTopUtil.getCounts(totalValue);

        for (EntityType type : counts.keySet()) {
            inventoryContents.add(ClickableItem.empty(makeDisplaySpawner(type, counts.get(type))));
        }
    }

    private ItemBuilder makeDisplaySpawner(EntityType type, int count) {
        ItemBuilder builder = new ItemBuilder(Material.MOB_SPAWNER);
        builder.amount(count == 0 ? 1 : Math.min(count, 64));
        builder.name("&5&l" + type.toString().replace("_", " ") + " Spawners");
        builder.lore("&5 • &fCount: " + count + "x Spawners");
        return builder;
    }
}
