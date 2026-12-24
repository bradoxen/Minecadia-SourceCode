package org.infusedpvp.features.types.tags;

import co.aikar.commands.BaseCommand;
import co.aikar.commands.annotation.CommandAlias;
import co.aikar.commands.annotation.CommandCompletion;
import co.aikar.commands.annotation.CommandPermission;
import co.aikar.commands.annotation.HelpCommand;
import co.aikar.commands.annotation.Subcommand;
import co.aikar.commands.bukkit.contexts.OnlinePlayer;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.infusedpvp.commons.utils.inventory.InvUtil;
import org.infusedpvp.features.types.tags.data.ChatTag;

@CommandAlias("tag|chattag")
@CommandPermission("infused.admin")
public class ChatTagCommand extends BaseCommand {
    private final ChatTagsFeature feature;

    public ChatTagCommand(ChatTagsFeature feature) {
        this.feature = feature;
    }

    @HelpCommand
    public void onHelp(CommandSender sender) {
        sender.sendMessage(this.feature.prefix("&cUsage: /chattag <create;give;lore> <name> (displayName;player;lore)"));
    }

    @Subcommand("delete")
    @CommandCompletion("@chattags")
    public void onDelete(CommandSender sender, ChatTag tag) {
        sender.sendMessage(this.feature.prefix("You have removed the {0}&7 chat tag."));
        this.feature.getManager().removeFromConfig(tag);
        this.feature.getManager().getRegisteredChatTags().remove(tag);
    }

    @Subcommand("create")
    public void onCreate(CommandSender sender, String internalName, String displayName) {
        if (internalName == null || internalName.isEmpty()) {
            sender.sendMessage(this.feature.prefix("&cYou must provide an internal name to make a title."));
            return;
        }
        if (this.feature.getManager().isInternalNameBlacklisted(internalName)) {
            sender.sendMessage(this.feature.prefix("&cThis internal name is already used."));
            return;
        }
        if (displayName == null || displayName.isEmpty()) {
            sender.sendMessage(this.feature.prefix("&cYou must provide a display name to make a title."));
            return;
        }
        ChatTag tag = new ChatTag(internalName, displayName);
        sender.sendMessage(this.feature.prefix("&7You have created the {0} &7title with display name {1}&7.", tag.getInternalName(), tag.getDisplayName()));
        this.feature.getManager().addToConfig(tag);
    }

    @Subcommand("give")
    @CommandCompletion("@chattags @players")
    public void onGive(CommandSender sender, ChatTag tag, OnlinePlayer player) {
        ItemStack item = tag.getRedeemableVoucher();
        Player target = player.getPlayer();
        InvUtil.addItems(target, item);
        target.updateInventory();
        target.sendMessage(this.feature.prefix("You've received a {0} &7tag!", tag.getDisplayName()));
        sender.sendMessage(this.feature.prefix("You gave {0} a {1} &7tag.", target.getName(), tag.getDisplayName()));
    }

    @Subcommand("lore")
    @CommandCompletion("@chattags")
    public void onLore(CommandSender sender, ChatTag tag, String lore) {
        if (lore == null || lore.equals("")) {
            sender.sendMessage(this.feature.prefix("&cYou must provide a valid lore."));
            return;
        }
        sender.sendMessage(this.feature.prefix("&7You have updated the lore for {0}&7.", tag.getDisplayName()));
        tag.setLore(lore);
        this.feature.getFile().getConfig().set(tag.getInternalName(), null);
        this.feature.getManager().addToConfig(tag);
    }
}


