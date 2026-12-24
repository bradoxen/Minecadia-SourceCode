package org.infusedpvp.features.types.arcade.menu;

import com.earth2me.essentials.User;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ThreadLocalRandom;
import java.util.function.Consumer;

import lombok.Getter;
import org.bukkit.Bukkit;
import org.bukkit.DyeColor;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.player.PlayerTeleportEvent;
import org.infusedpvp.armorsets.ArmorSetPlugin;
import org.infusedpvp.armorsets.sets.ArmorSet;
import org.infusedpvp.commons.item.ItemBuilder;
import org.infusedpvp.commons.utils.PlayerUtils;
import org.infusedpvp.commons.utils.inventory.ClickableItem;
import org.infusedpvp.commons.utils.inventory.SmartInventory;
import org.infusedpvp.commons.utils.inventory.content.InventoryContents;
import org.infusedpvp.commons.utils.inventory.content.InventoryProvider;
import org.infusedpvp.features.FeaturesPlugin;
import org.infusedpvp.features.types.arcade.ArcadeFeature;
import org.infusedpvp.features.types.staff.StaffFeature;
import org.infusedpvp.lootmanager.utils.RetroUtils;

@Getter
public class ArcadeMenu implements InventoryProvider {
    private final ArcadeFeature feature;

    private final SmartInventory inventory;

    public ArcadeMenu(ArcadeFeature feature) {
        this.feature = feature;
        this.inventory = SmartInventory.builder().title("Warp Arcade").size(1, 9).provider(this).build();
    }

    public void init(Player player, InventoryContents inventoryContents) {
    }

    public void update(Player player, InventoryContents contents) {
        int state = contents.property("state", 0);
        contents.setProperty("state", state + 1);

        if (state % 20 != 0)
            return;

        ItemBuilder glass = new ItemBuilder(Material.STAINED_GLASS_PANE)
                .durability(DyeColor.GRAY.getWoolData())
                .name(" ");

        contents.fillBorders(ClickableItem.empty(glass));
        List<Player> players = (Bukkit.getWorld("world_arcade") == null) ? new ArrayList<>() : Bukkit.getWorld("world_arcade").getPlayers();

        ItemBuilder builder = new ItemBuilder(Material.WOOL)
                .name(RetroUtils.formatBoolean(this.feature.getManager().isOpened()))
                .lore("&fThe Arcade is home to the most", "&fconfident warriors on infused.", "", "&fAttacking a player in this region", "&fwill lock you in combat with only", "&fthat player for thirty seconds. You", "&fmay still return to the safe zone", "&fduring this period.", "", "&fYou must have an Armor Set", "&fequipped to enter the Arcade.", "", "&4Current Info:", "&f • Players: &7" + players.size(), "", "&4Sets:");

        Map<ArmorSet, Integer> counts = new HashMap<>();

        players.forEach(player1 -> {
            ArmorSet armorSet = ArmorSetPlugin.getInstance().getArmorSetRegistry().getActiveSet(player1);
            if (armorSet != null)
                counts.merge(armorSet, 1, Integer::sum);
        });

        counts.forEach((armorSet, count) -> builder.lore(" &f• " + armorSet.getDisplayName() + " &7(" + count + ((count == 1) ? " wearer)" : " wearers)")));
        builder.durability((short) ThreadLocalRandom.current().nextInt(0, 13));

        contents.set(4, ClickableItem.of(builder, event -> {
            if (!this.feature.getManager().isOpened()) {
                player.sendMessage(this.feature.prefix("&cThe arcade is currently closed!"));
                PlayerUtils.playSound(player, Sound.ITEM_BREAK, 0.75F);
                return;
            }

            ArmorSet armorSet = ArmorSetPlugin.getInstance().getArmorSetRegistry().getActiveSet(player);

            if (ArmorSetPlugin.getInstance().getArmorSetRegistry().getCrystals(player).isEmpty() && armorSet == null && FeaturesPlugin.getInstance().getFeatureManager().getByClass(StaffFeature.class).getStaffManager().getVanishedStaff().contains(player.getUniqueId())) {
                player.sendMessage(this.feature.prefix("&cYou need an armorset to join the arcade."));
                PlayerUtils.playSound(player, Sound.ITEM_BREAK, 0.75F);
                return;
            }

            User user = FeaturesPlugin.getInstance().getEssentials().getUser(player);
            CompletableFuture<Boolean> future = new CompletableFuture<>();

            user.getAsyncTeleport().teleport(Bukkit.getWorld("world_arcade").getSpawnLocation(), null, PlayerTeleportEvent.TeleportCause.COMMAND, future);
            player.closeInventory();

            future.thenAccept((Consumer<? super Boolean>) (a -> {
                if (a) {
                    player.setAllowFlight(false);
                    player.setFlying(false);
                }
            }));
        }));
    }
}


