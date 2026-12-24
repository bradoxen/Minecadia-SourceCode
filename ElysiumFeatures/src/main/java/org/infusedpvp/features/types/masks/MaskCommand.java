package org.infusedpvp.features.types.masks;

import co.aikar.commands.BaseCommand;
import co.aikar.commands.annotation.CommandAlias;
import co.aikar.commands.annotation.CommandCompletion;
import co.aikar.commands.annotation.CommandPermission;
import co.aikar.commands.annotation.Default;
import co.aikar.commands.annotation.HelpCommand;
import co.aikar.commands.annotation.Optional;
import co.aikar.commands.annotation.Subcommand;
import co.aikar.commands.bukkit.contexts.OnlinePlayer;
import org.bukkit.Bukkit;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.infusedpvp.commons.utils.inventory.InvUtil;
import org.infusedpvp.features.types.masks.data.AncientMultiMask;
import org.infusedpvp.features.types.masks.data.Mask;
import org.infusedpvp.features.types.masks.data.MultiMask;
import org.infusedpvp.features.types.masks.type.PantherMask;

@CommandAlias("|givemask|mask")
public class MaskCommand extends BaseCommand {
    private final MasksFeature feature;

    public MaskCommand(MasksFeature feature) {
        this.feature = feature;
    }

    @HelpCommand
    public void onHelp(CommandSender sender) {
        if (!sender.isOp()) {
            if (sender instanceof Player)
                Bukkit.dispatchCommand(sender, "viewmasks");
            return;
        }
        sender.sendMessage(this.feature.prefix("&cUsage: /masks <name|random> (player)"));
    }

    @Default
    @CommandPermission("infused.admin")
    @CommandCompletion("@masks @players")
    public void onGiveMask(CommandSender sender, Mask mask, @Optional OnlinePlayer targetPlayer) {
        Player target;
        if (targetPlayer != null) {
            target = targetPlayer.getPlayer();
        } else {
            target = (Player) sender;
        }
        target.getInventory().addItem(mask.getMask());
        target.sendMessage(this.feature.prefix("&aYou've received the {0} Mask&7!", mask.getDisplayName()));
        if (target != sender)
            sender.sendMessage(this.feature.prefix("&aYou've given {0} the {1} Mask&7!", target.getName(), mask.getDisplayName()));
    }

    @Subcommand("multi")
    @CommandPermission("infused.admin")
    @CommandCompletion("@players")
    public void onMultiMask(CommandSender sender, @Optional OnlinePlayer targetPlayer) {
        Player target;
        if (targetPlayer != null) {
            target = targetPlayer.getPlayer();
        } else {
            target = (Player) sender;
        }
        target.getInventory().addItem(new MultiMask().getMask());
        target.sendMessage(this.feature.prefix("You've received an &f&lEmpty Mask&7!"));
        if (target != sender)
            sender.sendMessage(this.feature.prefix("You've given {0} an &f&lEmpty Mask&7!", target.getName()));
    }

    @Subcommand("ancient")
    @CommandPermission("infused.admin")
    @CommandCompletion("@players")
    public void onAncientMask(CommandSender sender, @Optional OnlinePlayer targetPlayer) {
        Player target;
        if (targetPlayer != null) {
            target = targetPlayer.getPlayer();
        } else {
            target = (Player) sender;
        }
        target.getInventory().addItem(new AncientMultiMask().getMask());
        target.sendMessage(this.feature.prefix("You've received an &b&lEmpty Mask&7!"));
        if (target != sender)
            sender.sendMessage(this.feature.prefix("You've given {0} an &b&lEmpty Mask&7!", target.getName()));
    }

    @Subcommand("random")
    @CommandPermission("command.givemask")
    @CommandCompletion("@players")
    public void onRandomMask(CommandSender sender, @Optional OnlinePlayer targetPlayer) {
        Player target;
        if (targetPlayer != null) {
            target = targetPlayer.getPlayer();
        } else {
            target = (Player) sender;
        }
        InvUtil.addItems(target, this.feature.getMaskRegistry().getRandomMaskItem());
        target.sendMessage(this.feature.prefix("&aYou've received a &6&lRandom Mask&a!"));
        if (target != sender)
            sender.sendMessage(this.feature.prefix("&aYou've given {0} &aa &6&lRandom Mask&a!", target.getName()));
    }

    @Subcommand("setdata")
    @CommandPermission("command.givemask")
    @CommandCompletion("@players")
    public void onRandomMask(CommandSender sender, @Optional OnlinePlayer targetPlayer, Integer integer) {
        Player target;
        if (targetPlayer != null) {
            target = targetPlayer.getPlayer();
        } else {
            target = (Player) sender;
        }
        PantherMask.PantherData data = PantherMask.datas.get(target.getUniqueId());
        if (data == null) {
            sender.sendMessage(this.feature.prefix("&cThis is currently null for this player."));
            return;
        }
        data.set(integer);
        sender.sendMessage(this.feature.prefix("You set the damage to " + integer));
    }
}


