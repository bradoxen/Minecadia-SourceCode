package org.infusedpvp.features.types.goldenknife;

import co.aikar.commands.BaseCommand;
import co.aikar.commands.annotation.CommandAlias;
import co.aikar.commands.annotation.CommandPermission;
import co.aikar.commands.annotation.Default;
import co.aikar.commands.annotation.Subcommand;
import co.aikar.commands.bukkit.contexts.OnlinePlayer;
import org.bukkit.command.CommandSender;
import org.bukkit.inventory.ItemStack;
import org.infusedpvp.commons.utils.WebHookUtils;
import org.infusedpvp.commons.utils.inventory.InvUtil;

@CommandAlias("givegk|giveknife")
@CommandPermission("command.goldenknife")
public class GoldenKnifeCommand extends BaseCommand {
    public static boolean DISABLED = false;

    private final GoldenKnifeFeature system;

    public GoldenKnifeCommand(GoldenKnifeFeature system) {
        this.system = system;
    }

    @Default
    @CommandPermission("infused.admin")
    public void onGive(CommandSender sender, OnlinePlayer targetPlayer, @Default("true") boolean expire) {
        try {
            sender.sendMessage(this.system.prefix("You have given " + targetPlayer.player.getName() + " a " + this.system.getGoldenKnifeDisplay() + "&7."));
            InvUtil.addItems(targetPlayer.player, this.system.getGoldenKnife(expire));
            targetPlayer.player.sendMessage(this.system.prefix("You have been given a " + this.system.getGoldenKnifeDisplay() + "&7."));
            WebHookUtils utils = new WebHookUtils("REPLACE_WITH_WEBHOOK_URL");
            utils.setContent(sender.getName() + " has spawned in a Golden Knife.");
            utils.execute();
        } catch (Throwable ex) {
            ex.printStackTrace();
        }
    }

    @Subcommand("disable")
    @CommandPermission("infused.admin")
    public void onDisable(CommandSender sender) {
        DISABLED = !DISABLED;
        sender.sendMessage(this.system.prefix("Golden Knives are now {0}", DISABLED ? "&c&lDisabled" : "&a&lEnabled"));
    }
}


 