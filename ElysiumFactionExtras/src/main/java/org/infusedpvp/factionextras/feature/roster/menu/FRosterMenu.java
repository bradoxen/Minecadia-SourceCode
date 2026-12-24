package org.infusedpvp.factionextras.feature.roster.menu;

import com.massivecraft.factions.FPlayer;
import com.massivecraft.factions.FPlayers;
import com.massivecraft.factions.Faction;
import com.massivecraft.factions.struct.Role;
import lombok.Getter;
import org.bukkit.*;
import org.bukkit.entity.Player;
import org.infusedpvp.commons.item.ItemBuilder;
import org.infusedpvp.commons.utils.PlayerUtils;
import org.infusedpvp.commons.utils.StringUtil;
import org.infusedpvp.commons.utils.inventory.ClickableItem;
import org.infusedpvp.commons.utils.inventory.SmartInventory;
import org.infusedpvp.commons.utils.inventory.content.*;
import org.infusedpvp.factionextras.feature.roster.FRosterFeature;
import org.infusedpvp.factionextras.feature.roster.manager.FRosterManager;
import org.infusedpvp.factionextras.feature.roster.struct.RosterFaction;
import org.infusedpvp.factionextras.feature.roster.struct.RosterPlayer;
import org.infusedpvp.features.FeatureManager;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Getter
public class FRosterMenu implements InventoryProvider {

    private Faction faction;
    private SmartInventory inventory;
    private FRosterManager manager = FeatureManager.getInstance().getByClass(FRosterFeature.class).getManager();

    public FRosterMenu(Faction faction) {
        this.faction = faction;
        this.inventory = SmartInventory.builder().provider(this).title(StringUtil.color("&7" + faction.getTag() + " Faction Roster")).size(5, 9).build();
    }

    @Override
    public void init(Player player, InventoryContents contents) {
        RosterFaction rosterFaction = manager.getLoadedFactions().get(faction.getTag());
        Pagination pagination = contents.pagination();
        ClickableItem[] all = new ClickableItem[rosterFaction.getRosterPlayers().size()];
        List<UUID> playerList = new ArrayList<>(rosterFaction.getRosterPlayers().keySet());
        for (int i = 0; i < all.length; i++) {
            FPlayer fPlayer = FPlayers.getInstance().getById(String.valueOf(playerList.get(i)));
            all[i] = getButton(fPlayer, player);
        }
        pagination.setItems(all);
        pagination.setItemsPerPage(36);
        pagination.addToIterator(contents.newIterator(SlotIterator.Type.HORIZONTAL, 0, 0));
        contents.set(SlotPos.of(4, 3), ClickableItem.of(new ItemBuilder(Material.ARROW).name("&c&lPrevious Page").lore("", "&7Click me to go back."), event -> {
            if(pagination.isFirst()) {
                return;
            }
            inventory.open(player, pagination.previous().getPage());
        }));
        contents.set(SlotPos.of(4, 5),  ClickableItem.of(new ItemBuilder(Material.ARROW).name("&a&lNext Page").lore("", "&7Click me to go forward."), event -> {
            if(pagination.isLast()) {
                return;
            }
            inventory.open(player, pagination.next().getPage());
        }));
    }

    private ClickableItem getButton(FPlayer player, Player clicker) {
        RosterFaction rosterFaction = manager.getLoadedFactions().get(faction.getTag());
        ItemBuilder builder = new ItemBuilder(Material.SKULL_ITEM, (byte) SkullType.PLAYER.ordinal());
        builder.owner(player.getName());
        builder.name(player.isOnline() ? "&a" + player.getName() : "&c" + player.getName());
        builder.lore("");
        for(Role role : Role.values()) {
            UUID uuid = UUID.fromString(player.getId());
            RosterPlayer rosterPlayer = rosterFaction.getRosterPlayers().get(uuid);
            if(rosterPlayer == null) {
                manager.addPlayerToRoster(player.getFaction(), uuid);
            }
            Role theirRole = rosterPlayer.getRank();
            if(theirRole != null && theirRole == role) {
                builder.lore("&a • " + (role.getRoleCapitalized().toLowerCase()));
            } else {
                builder.lore("&c • " + (role.getRoleCapitalized().toLowerCase()));
            }
        }
        builder.lore("");
        builder.lore("&7Left-Click to go up one role");
        builder.lore("&7Right-Click to go down one role.");
        builder.lore("&7Shift-Left-Click to remove player.");
        return ClickableItem.of(builder, event -> {
            if (event.isLeftClick() && !event.isShiftClick()) {
                RosterPlayer rosterPlayer = rosterFaction.getRosterPlayers().get(UUID.fromString(player.getId()));
                if(rosterPlayer.getRank() == Role.LEADER) {
                    clicker.sendMessage(manager.getFeature().prefix("&c{0} is already a leader.", player.getName()));
                    return;
                }
                clicker.sendMessage(manager.getFeature().prefix("You have moved {0}'s role up by one.", player.getName()));
                manager.setRosterPlayerRole(faction, UUID.fromString(player.getId()), Role.getByValue(rosterPlayer.getRank().value + 1));
                PlayerUtils.playSound(clicker, Sound.NOTE_PLING, 1.0F);
            } else if (event.isRightClick()) {
                RosterPlayer rosterPlayer = rosterFaction.getRosterPlayers().get(UUID.fromString(player.getId()));
                if(rosterPlayer.getRank() == Role.RECRUIT) {
                    clicker.sendMessage(manager.getFeature().prefix("&c{0} is already a recruit.", player.getName()));
                    return;
                }
                clicker.sendMessage(manager.getFeature().prefix("You have moved {0}'s role down by one.", player.getName()));
                manager.setRosterPlayerRole(faction, UUID.fromString(player.getId()), Role.getByValue(rosterPlayer.getRank().value - 1));
                PlayerUtils.playSound(clicker, Sound.NOTE_BASS, 1.0F);
            } else if(event.isLeftClick() && event.isShiftClick()) {
                if(player.isOnline() && player.getRole() == Role.LEADER) {
                    clicker.sendMessage(manager.getFeature().prefix("&cYou cannot remove the active leader, move it to someone else."));
                    return;
                }
                clicker.sendMessage(manager.getFeature().prefix("You have removed {0} from your roster.", player.getName()));
                manager.removePlayerFromRoster(faction, UUID.fromString(player.getId()));
                faction.removeFPlayer(player);
                PlayerUtils.playSound(clicker, Sound.WITHER_IDLE, 1.25F);
            }
            Optional<InventoryContents> contents = getInventory().getManager().getContents(clicker);
            contents.ifPresent(inventoryContents -> init(clicker, inventoryContents));
        });

    }
}
