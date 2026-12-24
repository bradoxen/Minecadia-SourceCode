package org.infusedpvp.features.types.staff.manager;

import java.util.*;

import com.google.common.collect.Sets;
import com.sun.org.apache.xpath.internal.operations.Bool;
import lombok.Getter;
import org.bukkit.Bukkit;
import org.bukkit.GameMode;
import org.bukkit.Material;
import org.bukkit.SkullType;
import org.bukkit.entity.Player;
import org.infusedpvp.commons.item.ItemBuilder;
import org.infusedpvp.commons.utils.PlayerUtils;
import org.infusedpvp.features.FeatureManager;
import org.infusedpvp.features.types.staff.StaffFeature;

public class StaffManager {

    @Getter
    private final HashMap<UUID, StaffPlayer> activeStaff = new HashMap<>();

    @Getter
    private final Set<UUID> staffChat = new HashSet<>();

    @Getter
    private final Set<UUID> vanishedStaff = new HashSet<>();

    @Getter
    private final Set<UUID> frozen = new HashSet<>();

    @Getter
    private final List<Report> reports = new ArrayList<>();

    public static StaffManager getInstance() {
        return FeatureManager.getInstance().getByClass(StaffFeature.class).getStaffManager();
    }

    public boolean isInStaffMode(Player player) {
        return this.activeStaff.containsKey(player.getUniqueId());
    }

    public void setActiveStaff(Player player) {
        StaffPlayer staffPlayer = new StaffPlayer(player.getUniqueId(), player.getInventory().getContents(), player.getInventory().getArmorContents());
        this.activeStaff.put(player.getUniqueId(), staffPlayer);

        player.closeInventory();
        PlayerUtils.clearInventory(player);

        player.setHealth(player.getMaxHealth());
        player.setFoodLevel(20);
        player.setGameMode(GameMode.CREATIVE);

        ItemBuilder zoom = new ItemBuilder(Material.COMPASS).name("&6Zoomer").lore("&7Right click to zoom.");
        ItemBuilder freeze = new ItemBuilder(Material.SKULL_ITEM, (byte) SkullType.PLAYER.ordinal()).texture("eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvNTZhYWI1OGZhMDFmY2U5YWY0NjllZDc0N2FlZDgxMWQ3YmExOGM0NzZmNWE3ZjkwODhlMTI5YzMxYjQ1ZjMifX19").name("&bPlayer Freeze").lore("&7Right click to freeze a player.");
        ItemBuilder follower = new ItemBuilder(Material.LEASH).name("&aFollowing: " + ((staffPlayer.getFollowing() == null) ? "No One..." : staffPlayer.getFollowing().getName())).lore("&7Right click to follow a player");
        ItemBuilder viewer = new ItemBuilder(Material.BOOK).name("&eInventory Viewer").lore("&7Right click to view a players inventory.");
        ItemBuilder reports = new ItemBuilder(Material.SKULL_ITEM, (byte) SkullType.PLAYER.ordinal()).texture("eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvOTMxODRkNmFkNGEwZTE1YjNhNzFkYWRmNDVmNmM3Y2U5ZWM5NjE3MmJjOWZmMjVmZDNhZjc4N2EzNzliZDEifX19").name("&aReport View").lore("&7Right click to view the report menu.");
        ItemBuilder randomtp = new ItemBuilder(Material.REDSTONE).name("&4&lRandom Teleport").lore("&7Right click to teleport to a random player.");

        player.getInventory().setItem(0, zoom);
        player.getInventory().setItem(1, follower);
        player.getInventory().setItem(3, reports);
        player.getInventory().setItem(5, freeze);
        player.getInventory().setItem(7, viewer);
        player.getInventory().setItem(8, randomtp);

        vanishedStaff.add(player.getUniqueId());
        Collection<Player> players = new ArrayList<>(Bukkit.getOnlinePlayers());
        players.removeIf(lPlayer -> lPlayer.hasPermission("infused.vanish"));
        players.forEach(lPlayer -> lPlayer.hidePlayer(player));
    }

    public void removeStaffMode(Player player) {
        StaffPlayer staffPlayer = this.activeStaff.get(player.getUniqueId());
        player.closeInventory();

        PlayerUtils.clearInventory(player);
        player.setGameMode(GameMode.SURVIVAL);

        player.getInventory().setArmorContents(staffPlayer.getArmorContents());
        player.getInventory().setContents(staffPlayer.getInventoryContents());

        this.activeStaff.remove(player.getUniqueId());

        vanishedStaff.remove(player.getUniqueId());
        Collection<Player> players = new ArrayList<>(Bukkit.getOnlinePlayers());
        players.removeIf(lPlayer -> lPlayer.hasPermission("infused.vanish"));
        players.forEach(lPlayer -> lPlayer.showPlayer(player));
    }

    public boolean isFrozen(Player player) {
        return getFrozen().contains(player.getUniqueId());
    }

    public void freezePlayer(Player player) {
        player.sendMessage(FeatureManager.getInstance().getByClass(StaffFeature.class).prefix("&cYou have been frozen."));
        this.frozen.add(player.getUniqueId());
    }

    public void unfreezePlayer(Player player) {
        this.frozen.remove(player.getUniqueId());
        player.sendMessage(FeatureManager.getInstance().getByClass(StaffFeature.class).prefix("&aYou have been unfrozen, you may continue playing."));
    }
}


