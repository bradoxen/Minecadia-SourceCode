package org.infusedpvp.features.types.deadmanchest;

import co.aikar.commands.BaseCommand;
import co.aikar.commands.annotation.CommandAlias;
import co.aikar.commands.annotation.CommandPermission;
import co.aikar.commands.annotation.Default;
import co.aikar.commands.annotation.Subcommand;

import java.util.ArrayList;
import java.util.List;

import org.bukkit.Location;
import org.bukkit.Sound;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.infusedpvp.commons.item.ItemBuilder;
import org.infusedpvp.commons.menu.button.Button;
import org.infusedpvp.commons.menu.type.paginated.PaginatedMenu;
import org.infusedpvp.commons.utils.PlayerUtils;
import org.infusedpvp.commons.utils.RandomUtil;
import org.infusedpvp.lootmanager.struct.Reward;
import org.infusedpvp.lootmanager.struct.SubLootTable;
import org.infusedpvp.lootmanager.utils.RewardUtils;

@CommandAlias("deadmanchest|dmc")
public class DeadmanChestCommand extends BaseCommand {
    private final DeadmanChestFeature feature;

    public DeadmanChestCommand(DeadmanChestFeature feature) {
        this.feature = feature;
    }

    @Default
    public void onDefault(CommandSender sender) {
        if (this.feature.getConquestGame().isRunning()) {
            Location chestLoc = this.feature.getConquestGame().getChestLocation();
            if (chestLoc != null) {
                sender.sendMessage(this.feature.prefix("&3&lDead Man Chest&7 is currently running at (&7{0}&7, &7{1}&7)!", chestLoc.getBlockX(), chestLoc.getBlockZ()));
            } else {
                sender.sendMessage(this.feature.prefix("&3&lDead Man Chest&7&7 is currently running!"));
            }
            return;
        }
        int secsUntilNext = (this.feature.getAutoStartService()).secsUntilNext;
        int mins = secsUntilNext / 60;
        int secs = secsUntilNext % 60;
        int hours = mins / 60;
        mins %= 60;
        int minsTens = mins / 10;
        int minsOnes = mins % 10;
        int secsTens = secs / 10;
        int secsOnes = secs % 10;
        String time = hours + ":" + minsTens + minsOnes + ":" + secsTens + secsOnes;
        sender.sendMessage(this.feature.prefix("&3&lDead Man Chest&7 will begin in &a{0}", time));
    }

    @Subcommand("start")
    @CommandPermission("infused.admin")
    public void onStart(CommandSender sender) {
        this.feature.getConquestGame().start();
    }

    @Subcommand("stop")
    @CommandPermission("infused.admin")
    public void onStop(CommandSender sender) {
        this.feature.getConquestGame().stop(false);
    }

    @Subcommand("tp")
    @CommandPermission("infused.admin")
    public void onTP(Player player) {
        if (this.feature.getConquestGame().isRunning())
            player.teleport(this.feature.getConquestGame().getChestLocation().clone().add(0.0D, 5.0D, 0.0D));
    }

    @Subcommand("testloot")
    @CommandPermission("infused.admin")
    public void onTestLoot(Player player, @Default("1") Integer amount) {
        List<Reward> pulled = new ArrayList<>();
        SubLootTable active = this.feature.getLootManager().findLootTable("Dead_Mans_Chest").getActiveTable();
        if (active.getRewards().isEmpty()) {
            player.sendMessage(this.feature.prefix("&cThere are no rewards for this crate."));
            return;
        }
        for (int x = 0; x < amount; x++) {
            for (int i = 0; i < 6; i++) {
                Reward reward = RewardUtils.getRandomReward(active.getRewards());
                pulled.add(reward);
            }
        }
        player.sendMessage(this.feature.prefix("Finished pulling rewards&7."));
        PlayerUtils.playSound(player, Sound.LEVEL_UP, 1.0F);
        PaginatedMenu menu = new PaginatedMenu("DMC Loot Test", 6, 28);
        menu.fillSides(Button.PLACEHOLDER);
        pulled.forEach(reward -> menu.addButton(new ItemBuilder(reward.getItemStack().clone()).amount((reward.getMin() == reward.getMax()) ? reward.getMin() : RandomUtil.getRandInt(reward.getMin(), reward.getMax()))));
        menu.buildInventory();
        menu.show(player);
    }
}


 