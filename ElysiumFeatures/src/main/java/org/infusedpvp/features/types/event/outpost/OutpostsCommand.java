package org.infusedpvp.features.types.event.outpost;

import co.aikar.commands.BaseCommand;
import co.aikar.commands.annotation.CommandAlias;
import co.aikar.commands.annotation.Default;
import com.earth2me.essentials.User;
import com.massivecraft.factions.FPlayer;
import com.massivecraft.factions.FPlayers;
import com.massivecraft.factions.Faction;

import java.beans.ConstructorProperties;
import java.util.Set;
import java.util.concurrent.CompletableFuture;
import java.util.stream.Collectors;

import org.bukkit.entity.Player;
import org.bukkit.event.player.PlayerTeleportEvent;
import org.bukkit.inventory.ItemFlag;
import org.bukkit.inventory.ItemStack;
import org.infusedpvp.commons.item.ItemBuilder;
import org.infusedpvp.commons.menu.Menu;
import org.infusedpvp.commons.menu.button.Button;
import org.infusedpvp.commons.menu.button.ClickInformation;
import org.infusedpvp.commons.menu.type.chest.ChestMenu;
import org.infusedpvp.commons.utils.Cooldown;
import org.infusedpvp.commons.utils.StringUtil;
import org.infusedpvp.commons.utils.TimeUnits;
import org.infusedpvp.features.FeaturesPlugin;
import org.infusedpvp.features.types.event.outpost.data.Outpost;

@CommandAlias("outposts")
public class OutpostsCommand extends BaseCommand {
    private final OutpostFeature outpostFeature;

    private Menu menu;

    @ConstructorProperties({"outpostFeature"})
    public OutpostsCommand(OutpostFeature outpostFeature) {
        this.outpostFeature = outpostFeature;
    }

    @Default
    public void onOutposts(Player player) {
        if (this.menu == null)
            loadMenu();
        this.menu.show(player);
    }

    private void loadMenu() {
        this.menu = new ChestMenu("Select an Outpost", 3);
        this.menu.fillSides(Button.PLACEHOLDER);
        for (Outpost outpost : this.outpostFeature.getOutposts().values()) {
            this.menu.setButton(outpost.getDisplaySlot(), new Button(() ->
                    getDisplayItem(outpost), (player, information) -> {
                if (!outpost.isEnabled() && !player.isOp()) {
                    player.sendMessage(this.outpostFeature.prefix("&cThis outpost is currently disabled."));
                    return;
                }
                if (outpost.getName().equals("Expedition")) {
                    player.closeInventory();
                    player.chat("/expeditions");
                    return;
                }
                if (outpost.getSpawnLocation() == null) {
                    player.sendMessage(this.outpostFeature.prefix("&cThis outpost does not have a spawn set."));
                    return;
                }
                FPlayer fPlayer = FPlayers.getInstance().getByPlayer(player);
                if (!fPlayer.hasFaction()) {
                    player.sendMessage(this.outpostFeature.prefix("&cYou cannot go the Outpost without being in a faction."));
                    return;
                }
                Cooldown cooldown = this.outpostFeature.getDeathbanned().get(player.getUniqueId());
                if (!player.isOp() && cooldown != null && !cooldown.isOver()) {
                    player.sendMessage(this.outpostFeature.prefix("&cYou cannot teleport back to the outpost while deathbanned."));
                    return;
                }
                player.closeInventory();
                User user = FeaturesPlugin.getInstance().getEssentials().getUser(player);
                user.getAsyncTeleport().teleport(outpost.getSpawnLocation(), null, PlayerTeleportEvent.TeleportCause.COMMAND, new CompletableFuture());
            }));
        }
        this.menu.setRefresh(true);
        this.menu.buildInventory();
    }

    private ItemStack getDisplayItem(Outpost outpost) {
        ItemBuilder builder = new ItemBuilder(outpost.getDisplayStack())
                .name(outpost.getDisplayName() + " &7&lOutpost")
                .lore(StringUtil.formatLore(outpost.getDescription()))
                //.lore(" ", outpost.getColor() + "Limits:").lore(outpost.getDisplayLimits())
                .lore(" ", outpost.getColor() + "Rewards:").lore(outpost.getDisplayRewards());
        if (outpost.isEnabled()) {
            Faction controller = outpost.getController();
            String controlDisplay = "&cNone";
            if (controller != null)
                controlDisplay = controller.getTag();
            String heldForDisplay = "&cN/A";
            if (controller != null)
                heldForDisplay = "&7" + TimeUnits.convertMillisToString(outpost.getTimeSinceCapture(), true);
            Set<Faction> attacking = outpost.getAttacking();
            String attackingDisplay = "&fAttacking: &cNone";
            if (!attacking.isEmpty())
                attackingDisplay = StringUtil.format("&fAttacker{0}: {1}", (attacking.size() == 1) ? "" : "s", attacking.stream().map(faction -> "&c" + faction.getTag()).collect(Collectors.joining("&f,")));
            builder.lore(" ",

                    outpost.getColor() + "Current Info:", "&fStatus: " +
                            outpost.getStatus().getDisplayName(), "&fController: " + controlDisplay, "&fHeld For: " + heldForDisplay, attackingDisplay,

                    String.format("&fPercentage: %.2f", outpost.getPercentage().get()) + "%", "&fProgress: &7[" +
                            StringUtil.getProgressBar(Math.min(outpost.getPercentage().intValue(), 100), 100, 20) + "&7]", " ", "&7Click me to &7&nteleport&7 to", "&7the outpost spawn point.");
        } else {
            builder.lore(" ", "&7This outpost is &4&lDISABLED&7.", "&7You cannot teleport here.");
        }
        return builder.flag(ItemFlag.HIDE_ATTRIBUTES);
    }
}


