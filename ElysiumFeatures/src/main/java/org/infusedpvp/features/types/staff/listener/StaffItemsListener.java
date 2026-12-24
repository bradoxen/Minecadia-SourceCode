package org.infusedpvp.features.types.staff.listener;

import com.massivecraft.factions.util.CC;

import java.util.List;
import java.util.stream.Collectors;

import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerInteractEntityEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.util.Vector;
import org.infusedpvp.commons.item.ItemBuilder;
import org.infusedpvp.commons.utils.PlayerUtils;
import org.infusedpvp.commons.utils.RandomUtil;
import org.infusedpvp.features.types.staff.StaffFeature;
import org.infusedpvp.features.types.staff.manager.StaffManager;
import org.infusedpvp.features.types.staff.manager.StaffPlayer;
import org.infusedpvp.modules.menus.InvseeMenu;

public class StaffItemsListener implements Listener {
    private final StaffFeature feature;

    public StaffItemsListener(StaffFeature feature) {
        this.feature = feature;
    }

    @EventHandler
    public void onClick(PlayerInteractEvent event) {
        Player player = event.getPlayer();
        if (!StaffManager.getInstance().isInStaffMode(player))
            return;

        ItemStack hand = player.getItemInHand();
        if (hand == null || hand.getType().equals(Material.AIR))
            return;

        if (!event.getAction().name().contains("RIGHT"))
            return;

        if (hand.getType().equals(Material.COMPASS)) {
            Vector vector = player.getLocation().getDirection();
            player.setVelocity(vector.multiply(7.0D));
            return;
        }

        if (hand.getType() == Material.REDSTONE) {
            List<Player> toChoose = Bukkit.getOnlinePlayers().stream().filter(player1 -> !player1.hasPermission("infused.staff")).collect(Collectors.toList());

            if (toChoose.isEmpty()) {
                player.sendMessage(this.feature.prefix("&cThere are no online players to choose."));
                return;
            }

            player.teleport(toChoose.get(RandomUtil.getRandInt(0, toChoose.size() - 1)));
            return;
        }

        if (hand.getItemMeta().getDisplayName().contains("Report")) {
            player.chat("/reports");
            return;
        }

        if (hand.getType().equals(Material.LEASH)) {
            Player following = StaffManager.getInstance().getActiveStaff().get(player.getUniqueId()).getFollowing();
            if (following == null) {
                player.sendMessage(this.feature.prefix("&cThat player cannot be followed."));
                return;
            }

            player.teleport(following.getLocation());
            PlayerUtils.playSound(player, Sound.ENDERMAN_TELEPORT, 0.75F);
        }
    }

    @EventHandler
    public void onFollow(PlayerInteractEntityEvent event) {
        Player player = event.getPlayer();
        if (!StaffManager.getInstance().isInStaffMode(player))
            return;

        ItemStack hand = player.getItemInHand();

        if (hand == null || hand.getType().equals(Material.AIR))
            return;

        if (!(event.getRightClicked() instanceof Player))
            return;

        Player following = (Player) event.getRightClicked();

        if (hand.getType().equals(Material.LEASH)) {
            ItemBuilder update = new ItemBuilder(hand);
            update.name("&aFollowing: &f" + following.getName());
            player.setItemInHand(update);
            StaffManager.getInstance().getActiveStaff().get(player.getUniqueId()).setFollowing(following);
            player.sendMessage(this.feature.prefix("You are now following " + following.getName() + "."));
            return;
        }

        if (hand.getItemMeta().getDisplayName().contains("Freeze")) {
            player.chat("/freeze " + following.getName());
            return;
        }

        if (hand.getType().equals(Material.BOOK)) {
            new InvseeMenu(following).getInventory().open(player);
            player.sendMessage(this.feature.prefix("&7Viewing " + following.getName() + "'s inventory."));
        }
    }
}


