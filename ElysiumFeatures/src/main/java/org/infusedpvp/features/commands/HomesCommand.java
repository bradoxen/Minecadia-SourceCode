package org.infusedpvp.features.commands;

import co.aikar.commands.BaseCommand;
import co.aikar.commands.annotation.CommandAlias;
import co.aikar.commands.annotation.Default;
import com.earth2me.essentials.User;

import java.util.concurrent.CompletableFuture;

import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.entity.Player;
import org.bukkit.event.player.PlayerTeleportEvent;
import org.infusedpvp.commons.item.ItemBuilder;
import org.infusedpvp.commons.menu.button.Button;
import org.infusedpvp.commons.menu.button.ClickInformation;
import org.infusedpvp.commons.menu.type.paginated.PaginatedMenu;
import org.infusedpvp.commons.utils.StringUtil;
import org.infusedpvp.features.FeaturesPlugin;

@CommandAlias("homes")
public class HomesCommand extends BaseCommand {
    @Default
    public void onCommand(Player player) {
        showHomeMenu(player);
    }

    private void showHomeMenu(Player player) {
        try {
            User user = FeaturesPlugin.getInstance().getEssentials().getUser(player);
            if (user.getHomes().isEmpty()) {
                player.sendMessage(StringUtil.color("&c&l[!] &cYou do not have any homes."));
                return;
            }

            PaginatedMenu menu = new PaginatedMenu(player.getName() + " Homes", 2, 16);

            for (int i = 0; i < 9; i++) {
              menu.addButton(Button.PLACEHOLDER);
            }

            for (String home : user.getHomes()) {
                Location l = user.getHome(home);
                menu.addButton(new Button(new ItemBuilder(Material.ENDER_PEARL).name("&cHome #" + (user.getHomes().lastIndexOf(home) + 1)).lore("", "&fName: " + home, "&fWorld: " + getWorldName(l.getWorld()), "&fCoords: &7(&f" + l.getBlockX() + "&7, &f" + l.getBlockZ() + "&7", ""), (player1, clickInformation) ->
                        user.getAsyncTeleport().teleport(l, null, PlayerTeleportEvent.TeleportCause.COMMAND, new CompletableFuture<>())));
            }

            menu.buildInventory();
            menu.show(player);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private String getWorldName(World world) {
        String worldName = world.getName().toLowerCase();
        if (worldName.equals("world"))
            return "&aOverworld";
        if (worldName.contains("world_nether"))
            return "&cNether";
        if (worldName.contains("world_the_end"))
            return "&eEnd";
        return "&aOverworld";
    }
}


