package org.infusedpvp.features.types.coinflip;

import co.aikar.commands.BaseCommand;
import co.aikar.commands.annotation.CommandAlias;
import co.aikar.commands.annotation.CommandCompletion;
import co.aikar.commands.annotation.CommandPermission;
import co.aikar.commands.annotation.Default;
import co.aikar.commands.annotation.HelpCommand;
import co.aikar.commands.annotation.Subcommand;

import java.util.HashSet;
import java.util.Set;

import org.bukkit.OfflinePlayer;
import org.bukkit.Sound;
import org.bukkit.entity.Player;
import org.infusedpvp.commons.CommonsPlugin;
import org.infusedpvp.commons.item.ItemBuilder;
import org.infusedpvp.commons.menu.button.Button;
import org.infusedpvp.commons.menu.button.ClickInformation;
import org.infusedpvp.commons.menu.type.chest.ChestMenu;
import org.infusedpvp.commons.utils.Cooldown;
import org.infusedpvp.commons.utils.Pair;
import org.infusedpvp.commons.utils.StringUtil;
import org.infusedpvp.features.types.coinflip.data.CoinFlipEntry;
import org.infusedpvp.features.types.coinflip.data.CoinFlipSide;
import org.infusedpvp.features.types.coinflip.data.CoinFlipType;
import org.infusedpvp.modules.ModulesPlugin;
import org.infusedpvp.modules.profiles.Profile;

@CommandAlias("cf|coinflip")
@CommandPermission("command.coinflip")
public class CoinFlipCommand extends BaseCommand {
    private final CoinFlipFeature coinFlipFeature;

    private final Set<Pair<Integer, CoinFlipSide>> entryInfo;

    public CoinFlipCommand(CoinFlipFeature coinFlipFeature) {
        this.coinFlipFeature = coinFlipFeature;
        (this.entryInfo = new HashSet<>()).add(new Pair<>(3, CoinFlipSide.HEADS));
        this.entryInfo.add(new Pair<>(5, CoinFlipSide.TAILS));
    }

    @HelpCommand
    @Subcommand("help")
    public void onHelp(Player player) {
        player.sendMessage(this.coinFlipFeature.prefix("&cUsage: /coinflip create <type>  <amount>"));
    }

    @Default
    public void onDefault(Player player) {
        this.coinFlipFeature.getEntryMenu().show(player);
    }

    @CommandCompletion("@coinFlipType")
    @Subcommand("create")
    public void onCoinFlip(Player player, CoinFlipType type, String amount) {
        if (StringUtil.isLong(amount)) {
            if (this.coinFlipFeature.getEntry(player) != null || this.coinFlipFeature.getActiveWager(player) != null) {
                player.sendMessage(this.coinFlipFeature.prefix("&cYou already have an active coin flip wager."));
                return;
            }
            Cooldown cooldown = CoinFlipFeature.getCooldowns().get(player.getUniqueId());
            if (!player.hasPermission("command.coinflip.bypasscooldown") && cooldown != null && !cooldown.isOver()) {
                player.sendMessage(this.coinFlipFeature.prefix("&cYou are still on cooldown for &a{0}&7.", cooldown.getFormattedTime()));
                return;
            }
            long parseAmount = StringUtil.tryParseLong(amount);
            if (type != CoinFlipType.GOLD) {
                if (parseAmount < 7500L) {
                    player.sendMessage(this.coinFlipFeature.prefix("&cThe amount must be greater than $7,500."));
                    return;
                }
                if (!CommonsPlugin.getInstance().getEconomy().has(player, parseAmount)) {
                    player.sendMessage(this.coinFlipFeature.prefix(StringUtil.insufficientBalanceMessage(player, parseAmount, "to gamble with")));
                    return;
                }
            } else {
                if (parseAmount < 100L) {
                    player.sendMessage(this.coinFlipFeature.prefix("&cThe amount must be greater than 100⛃."));
                    return;
                }
                Profile profile = ModulesPlugin.getInstance().getProfileManager().getProfile(player.getUniqueId());
                if (parseAmount > profile.getGold()) {
                    player.sendMessage(StringUtil.colorFormat("&cSadly, you need {0} gold to create this coin flip!", parseAmount - profile.getGold()));
                    return;
                }
            }
            if (this.coinFlipFeature.getQueue().size() >= 8) {
                player.sendMessage(this.coinFlipFeature.prefix("&cThe wager queue is currently full. Please try again later."));
                return;
            }
            openNewWagerInventory(player, parseAmount, type);
        }
    }

    @Subcommand("cancel")
    public void onCancel(Player player) {
        CoinFlipEntry entry = this.coinFlipFeature.removeEntry(player);
        if (entry == null) {
            player.sendMessage(this.coinFlipFeature.prefix("&cYou do not have an active coin flip wager."));
        } else if (entry.getType() == CoinFlipType.MONEY) {
            player.sendMessage(this.coinFlipFeature.prefix("You have cancelled your coin flip wager."));
            CommonsPlugin.getInstance().getEconomy().depositPlayer(player, entry.getAmount());
            player.playSound(player.getLocation(), Sound.NOTE_BASS, 1.0F, 1.0F);
        } else {
            Profile profile = ModulesPlugin.getInstance().getProfileManager().getProfile(player.getUniqueId());
            profile.setGold((int) (profile.getGold() + entry.getAmount()));
            player.sendMessage(this.coinFlipFeature.prefix("You have cancelled your coin flip wager."));
            player.playSound(player.getLocation(), Sound.NOTE_BASS, 1.0F, 1.0F);
        }
    }

    private void openNewWagerInventory(Player player, long amount, CoinFlipType type) {
        ChestMenu chestMenu = new ChestMenu("Select a Side", 1);
        for (Pair<Integer, CoinFlipSide> entryPair : this.entryInfo) {
            int slot = entryPair.getKey();
            CoinFlipSide side = entryPair.getValue();
            chestMenu.setButton(slot, new Button(new ItemBuilder(side.getMaterial()).name("&6&l" + side.getFriendlyName()), (plyer, information) -> {
                if (this.coinFlipFeature.getQueue().size() >= 8) {
                    player.sendMessage(this.coinFlipFeature.prefix("&cThe wager queue is currently full. Please try again later."));
                    return;
                }
                if (!CommonsPlugin.getInstance().getEconomy().has(player, amount)) {
                    player.sendMessage(this.coinFlipFeature.prefix(StringUtil.insufficientBalanceMessage(player, amount, "to gamble with")));
                    return;
                }
                if (type != CoinFlipType.GOLD) {
                    CommonsPlugin.getInstance().getEconomy().withdrawPlayer(player, amount);
                } else {
                    Profile profile = ModulesPlugin.getInstance().getProfileManager().getProfile(player.getUniqueId());
                    profile.setGold((int) (profile.getGold() - amount));
                }
                CoinFlipEntry entry = new CoinFlipEntry(player, amount, type);
                entry.setChosenSide(side);
                player.sendMessage(this.coinFlipFeature.prefix("You have entered the wager queue with the position of {0}.", side.getFriendlyName()));
                player.playSound(player.getLocation(), Sound.NOTE_PLING, 1.0F, 1.0F);
                player.closeInventory();
                this.coinFlipFeature.getQueue().add(entry);
            }));
        }
        chestMenu.fill(Button.PLACEHOLDER);
        chestMenu.show(player);
    }
}


