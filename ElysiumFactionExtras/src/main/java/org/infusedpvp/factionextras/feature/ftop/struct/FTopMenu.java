package org.infusedpvp.factionextras.feature.ftop.struct;

import com.massivecraft.factions.FPlayer;
import com.massivecraft.factions.Faction;
import com.massivecraft.factions.Factions;
import com.massivecraft.factions.struct.Role;
import io.netty.util.internal.ConcurrentSet;
import lombok.Getter;
import org.bukkit.DyeColor;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.infusedpvp.commons.item.ItemBuilder;
import org.infusedpvp.commons.utils.StringUtil;
import org.infusedpvp.commons.utils.inventory.ClickableItem;
import org.infusedpvp.commons.utils.inventory.SmartInventory;
import org.infusedpvp.commons.utils.inventory.content.InventoryContents;
import org.infusedpvp.commons.utils.inventory.content.InventoryProvider;
import org.infusedpvp.factionextras.feature.ftop.FTopFeature;
import org.infusedpvp.factionextras.feature.ftop.manager.FTopManager;
import org.infusedpvp.factionextras.feature.ftop.util.FTopUtil;
import org.infusedpvp.factionextras.util.SkullUtils;
import org.infusedpvp.features.FeatureManager;
import org.infusedpvp.modules.utils.FactionUtils;

import java.util.Map;

@Getter
public class FTopMenu implements InventoryProvider {

    private static final int[] slots = {9, 10, 11, 12, 13, 14, 15, 16, 17, 19, 20, 21, 22, 23, 24, 25};
    private final SmartInventory inventory;

    public FTopMenu() {
        inventory = SmartInventory.builder().size(5, 9).title(StringUtil.color("&8Top 16 Factions")).provider(this).build();
    }


    @Override
    public void init(Player player, InventoryContents contents) {
        ItemStack glass = new ItemBuilder(Material.STAINED_GLASS_PANE).durability(7);
        contents.fill(ClickableItem.empty(glass));
        FTopManager fTopManager = FeatureManager.getInstance().getByClass(FTopFeature.class).getManager();
        int iter = 0;
        fTopManager.setTopFactionsMap(FTopUtil.organizeFactionMap(fTopManager.getTopFactionsMap()));
        for (Map.Entry<String, Map<Location, ValuedLocation>> entry : fTopManager.getTopFactionsMap().entrySet()) {
            if (iter >= 16) {
                return;
            }

            Faction faction = Factions.getInstance().getByTag(entry.getKey());
            if (faction == null) {
                continue;
            }
            contents.set(slots[iter], ClickableItem.of(makeFactionButton(player, faction, iter), event -> {
                if (event.isLeftClick()) {
                    new FTopSpawnerBreakdown(faction).getInventory().open(player);
                } else {
                    player.closeInventory();
                    player.chat("/f who " + entry.getKey());
                }
            }));
            iter++;
        }
    }

    private ItemBuilder makeFactionButton(Player you, Faction faction, int position) {
        ItemBuilder builder = new ItemBuilder(faction != null && faction.getFPlayerLeader() != null ? SkullUtils.fromName(SkullUtils.Type.ITEM, faction.getFPlayerLeader().getName()) : SkullUtils.fromUrl(SkullUtils.Type.ITEM, "http://textures.minecraft.net/texture/6f00991ae79cac34e358357c13db69ca6fed82b8a59a92189f3fe4fdb2e4e589"));
        if (faction == null) {
            builder.name("&5&l???");
            return builder;
        }
        ConcurrentSet<FPlayer> toIterate = new ConcurrentSet<>();
        toIterate.addAll(faction.getFPlayers());
        Map<Location, ValuedLocation> totalValue = FeatureManager.getInstance().getByClass(FTopFeature.class).getManager().getTopFactionsMap().get(faction.getTag());
        Map<EntityType, Integer> counts = FTopUtil.getCounts(totalValue);
        if (faction.getFPlayerLeader() == null) return builder.lore("&5&l???");

        toIterate.remove(faction.getFPlayerLeader());

        builder.name( FactionUtils.getRelationTo(faction, FactionUtils.getFaction(you)).getColor() + faction.getTag() + "&7 (Rank: #" + (position + 1) + "&7)");
        builder.lore("");
        builder.lore("&5&lLeader");
        builder.lore(" &f" + faction.getFPlayerLeader().getName());
        builder.lore("");
        builder.lore("&5&lStatistics");
        builder.lore("&5  • &bTotal Value: &2$&a" + StringUtil.formatMoneySymbol(FeatureManager.getInstance().getByClass(FTopFeature.class).getManager().getCompletedValue(faction.getTag())));
        builder.lore("&5  • &eTotal Spawners: &f" + counts.size());
        builder.lore("&5  • &aTotal Members: &f" + faction.getFPlayers().size());
        builder.lore("");
        builder.lore("&fLeft Click&7 to view spawner breakdown.");
        builder.lore("&f&oRight Click&7 to view faction info.");
        //        builder.lore("");
//        builder.lore("&5Co-Leaders:");
//        for (FPlayer player : toIterate) {
//            if (player.getRole() == Role.COLEADER) {
//                builder.lore("   &7- &f" + player.getName());
//                toIterate.remove(player);
//            }
//        }
//        builder.lore("");
//        builder.lore("&5Moderators:");
//        for (FPlayer player : toIterate) {
//            if (player.getRole() == Role.MODERATOR) {
//                builder.lore("   &7- &f" + player.getName());
//                toIterate.remove(player);
//            }
//        }
//        builder.lore("");
//        builder.lore("&5Members:");
//        for (FPlayer player : toIterate) {
//            builder.lore("   &7- &f" + player.getName());
//            toIterate.remove(player);
//        }
        return builder;
    }
}
