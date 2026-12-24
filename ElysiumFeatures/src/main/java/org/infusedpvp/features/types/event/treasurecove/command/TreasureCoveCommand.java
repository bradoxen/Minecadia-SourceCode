package org.infusedpvp.features.types.event.treasurecove.command;

import co.aikar.commands.BaseCommand;
import co.aikar.commands.annotation.CommandAlias;
import co.aikar.commands.annotation.CommandPermission;
import co.aikar.commands.annotation.Default;
import co.aikar.commands.annotation.Subcommand;
import com.massivecraft.factions.zcore.nbtapi.NBTItem;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemFlag;
import org.bukkit.inventory.ItemStack;
import org.infusedpvp.commons.item.ItemBuilder;
import org.infusedpvp.commons.menu.Menu;
import org.infusedpvp.commons.menu.button.Button;
import org.infusedpvp.commons.menu.type.chest.ChestMenu;
import org.infusedpvp.features.types.event.treasurecove.TreasureCoveFeature;
import org.infusedpvp.features.types.event.treasurecove.TreasureCoveManager;

@CommandAlias("treasurecove|cove|treasure")
public class TreasureCoveCommand extends BaseCommand {
    private final TreasureCoveManager treasureCoveManager;

    private final TreasureCoveFeature treasureCoveFeature;

    public TreasureCoveCommand(TreasureCoveManager treasureCoveManager, TreasureCoveFeature treasureCoveFeature) {
        this.treasureCoveManager = treasureCoveManager;
        this.treasureCoveFeature = treasureCoveFeature;
    }

    @Default
    public void onDefault(Player player) {
        showMenu(player);
    }

    @Subcommand("placer")
    @CommandPermission("infused.admin")
    public void onPlacer(Player player) {
        ItemBuilder itemBuilder = new ItemBuilder(Material.CHEST);
        itemBuilder.name("&d&lTreasure Cove Placer");
        itemBuilder.lore("&7Place me to register a chest!");
        NBTItem nbtItem = new NBTItem(itemBuilder);
        nbtItem.setString("treasureCove", "placer");
        player.getInventory().addItem(nbtItem.getItem());
    }

    @Subcommand("start")
    @CommandPermission("infused.admin")
    public void onStart(Player player) {
        player.sendMessage(this.treasureCoveFeature.prefix("You have started the treasure cove event!"));
        this.treasureCoveManager.startTreasureCove();
    }

    private void showMenu(Player player) {
        Menu menu = new ChestMenu("Treasure Cove", 1);
        menu.setButton(4, new Button(() -> {
            ItemBuilder builder = new ItemBuilder(Material.CHEST);
            builder.name("&d&lTreasure Cove");
            builder.lore("&fInside of the &dTreasure Cove", "&fplayers can find lootable chests", "&ffilled with wonderous rewards.", " ", "&dInformation:", " &f• Chests Remaining: &d" + (

                    this.treasureCoveManager.getTreasureChests().size() - this.treasureCoveManager.getClaimedChests().size()), " &f• PvP Enabled", "", "&dStatus:", " &f• World: &cNether", " &f• Location: &d53, 87, 95");
            if (this.treasureCoveManager.isRunning()) {
                builder.lore(" &f• &a&lACTIVE", "");
            } else {
                builder.lore(" &f• Regenerating in &d" + this.treasureCoveManager.getTimeUntilTreasureCoveFormatted(), "&7");
            }
            return builder.flag(ItemFlag.HIDE_ATTRIBUTES);
        }));
        menu.fill(Button.PLACEHOLDER);
        menu.setRefresh(true);
        menu.show(player);
    }
}


