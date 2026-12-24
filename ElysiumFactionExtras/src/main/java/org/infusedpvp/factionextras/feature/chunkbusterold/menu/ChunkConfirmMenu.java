package org.infusedpvp.factionextras.feature.chunkbusterold.menu;

import org.bukkit.Chunk;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.infusedpvp.commons.item.ItemBuilder;
import org.infusedpvp.commons.menu.button.Button;
import org.infusedpvp.commons.menu.type.chest.ChestMenu;
import org.infusedpvp.commons.runnable.RunnableBuilder;
import org.infusedpvp.commons.cooldown.Cooldown;
import org.infusedpvp.factionextras.feature.chunkbusterold.ChunkbusterFeature;
import org.infusedpvp.features.FeatureManager;


public class ChunkConfirmMenu {

    private final ChestMenu menu;
    private ChunkbusterFeature feature = FeatureManager.getInstance().getByClass(ChunkbusterFeature.class);

    public ChunkConfirmMenu () {
        this.menu = new ChestMenu("Are you sure?", 3);
    }

    public void show(Player player, Chunk chunk) {
        menu.setButton(10, new Button(new ItemBuilder(Material.EMERALD_BLOCK).name("&a[Click to Accept]").lore("", "&7Click me to proceed placing the chunk buster.", ""), (player1, clickInformation) -> {
            player1.sendMessage(feature.prefix("&7You have placed a chunkbuster. It will activate in 5 seconds."));
            if (player1.getItemInHand().getAmount() > 1) {
                player1.getItemInHand().setAmount(player1.getItemInHand().getAmount() - 1);
            } else {
                player1.setItemInHand(null);
            }
            player1.updateInventory();
            RunnableBuilder.bind(() -> feature.getManager().handlePlace(chunk)).runSyncLater(100L);
            feature.getManager().getCooldowns().put(player1.getUniqueId(), new Cooldown(5L));
            player1.closeInventory();
        }));

        menu.setButton(16, new Button(new ItemBuilder(Material.REDSTONE_BLOCK).name("&a[Click to Decline]").lore("", "&7Click me to revoke placing the chunk buster.", ""), (player1, clickInformation) -> {
            menu.close(player1);
        }));

        menu.buildInventory();
        menu.show(player);
    }
}
