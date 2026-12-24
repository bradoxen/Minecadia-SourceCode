package org.infusedpvp.features.types.event.stronghold.command;

import co.aikar.commands.BaseCommand;
import co.aikar.commands.annotation.CommandAlias;
import co.aikar.commands.annotation.Default;
import com.google.common.base.Strings;
import com.massivecraft.factions.Faction;

import java.util.Set;
import java.util.stream.Collectors;

import org.bukkit.ChatColor;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemFlag;
import org.bukkit.inventory.ItemStack;
import org.infusedpvp.commons.item.ItemBuilder;
import org.infusedpvp.commons.menu.Menu;
import org.infusedpvp.commons.menu.button.Button;
import org.infusedpvp.commons.menu.type.chest.ChestMenu;
import org.infusedpvp.commons.utils.StringUtil;
import org.infusedpvp.commons.utils.TimeUnits;
import org.infusedpvp.features.types.event.stronghold.StrongholdFeature;
import org.infusedpvp.features.types.event.stronghold.data.Stronghold;

@CommandAlias("strongholds")
public class StrongholdsCommand extends BaseCommand {
    private final StrongholdFeature strongholdSystem;

    private Menu menu;

    public StrongholdsCommand(StrongholdFeature strongholdSystem) {
        this.strongholdSystem = strongholdSystem;
    }

    @Default
    public void onOutposts(Player player) {
        loadMenu();
        this.menu.show(player);
    }

    private void loadMenu() {
        this.menu = new ChestMenu("All Available Strongholds", 3);
        this.menu.fillSides(Button.PLACEHOLDER);
        for (Stronghold stronghold : this.strongholdSystem.getManager().getRegisteredStrongholds())
            this.menu.setButton(stronghold.getSlot(), new Button(getDisplayItem(stronghold)));
        this.menu.setRefresh(true);
        this.menu.buildInventory();
    }

    private ItemStack getDisplayItem(Stronghold stronghold) {
        ItemBuilder builder = new ItemBuilder(stronghold.getDisplayMaterial()).name(stronghold.getDisplayName() + " Stronghold").lore(StringUtil.formatLore(stronghold.getDescription())).lore("");
        builder.lore(stronghold.getColor() + "Rewards: ");
        for (String s : stronghold.getBuffs())
            builder.lore("&f• " + s);
        Faction controller = stronghold.getController();
        String controlDisplay = "&cNone";
        if (controller != null)
            controlDisplay = controller.getTag();
        String heldForDisplay = "&cN/A";
        if (controller != null)
            heldForDisplay = "&7" + TimeUnits.convertMillisToString(stronghold.getTimeSinceCapture(), true);
        Set<Faction> attacking = stronghold.getAttacking();
        String attackingDisplay = stronghold.getColor() + "&fAttacking: &cNone";
        if (!attacking.isEmpty())
            attackingDisplay = StringUtil.format("&fAttacker{0}: &d{1}", (attacking.size() == 1) ? "" : "s", attacking.stream().map(faction -> "&c" + faction.getTag()).collect(Collectors.joining("&f,")));
        builder.lore(" ", stronghold.getColor() + "Current Info:", "&fStatus: &d" + stronghold.getStatus().getDisplayName(), "&fController: &d" + controlDisplay, "&fHeld For: &d" + heldForDisplay, attackingDisplay, String.format("&fPercentage: &c%.2f", stronghold.getPercentage()) + "%", "&fProgress: &8[" + getProgressBar((int) stronghold.getPercentage(), 100, 20, "|", ChatColor.GREEN, ChatColor.RED) + "&8]", " ", "&7World: &aOverworld", "&7Location: &7(&f" + stronghold.getHologramLoc().getBlockX() + "x&7, &f" + stronghold.getHologramLoc().getBlockZ() + "z&7)");
        return builder.flag(ItemFlag.HIDE_ATTRIBUTES);
    }

    public String getProgressBar(int current, int max, int totalBars, String symbol, ChatColor completedColor, ChatColor notCompletedColor) {
        float percent = current / max;
        int progressBars = (int) (totalBars * percent);
        return Strings.repeat(completedColor + symbol, progressBars) + Strings.repeat(notCompletedColor + symbol, totalBars - progressBars);
    }
}


 