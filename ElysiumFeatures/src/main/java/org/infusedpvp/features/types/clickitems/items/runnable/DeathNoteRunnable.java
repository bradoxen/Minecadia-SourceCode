package org.infusedpvp.features.types.clickitems.items.runnable;

import net.md_5.bungee.api.ChatColor;
import net.md_5.bungee.api.chat.ClickEvent;
import net.md_5.bungee.api.chat.ComponentBuilder;
import net.md_5.bungee.api.chat.HoverEvent;
import org.bukkit.Bukkit;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitRunnable;
import org.infusedpvp.commons.utils.StringUtil;
import org.infusedpvp.features.FeatureManager;
import org.infusedpvp.features.types.clickitems.ClickItemFeature;
import org.infusedpvp.modules.menus.InvseeMenu;
import org.infusedpvp.modules.utils.BragUtils;

public class DeathNoteRunnable extends BukkitRunnable {
    private final Player user;

    private final Player sentenced;

    private final ClickItemFeature feature;

    private int iteration;

    public DeathNoteRunnable(Player user, Player sentenced) {
        this.user = user;
        this.sentenced = sentenced;
        this.iteration = 15;
        this.feature = FeatureManager.getInstance().getByClass(ClickItemFeature.class);
    }

    public void run() {
        if (this.sentenced == null || !this.sentenced.isOnline()) {
            Bukkit.getServer().dispatchCommand(Bukkit.getConsoleSender(), "clickitem death_note " + this.user.getName());
            cancel();
        }
        if (this.iteration == 0) {
            if (this.sentenced != null) {
                this.sentenced.sendMessage(StringUtil.color("&8&lDeath Note &8➼ &7You have been sentenced to death!"));
                this.user.sendMessage(StringUtil.color("&8&lDeath Note &8➼ &7" + this.sentenced.getName() + " has been slain!"));
                BragUtils.getBragInventories().put(this.sentenced.getUniqueId(), new InvseeMenu(this.sentenced));
                this.sentenced.setHealth(0.0D);
                ComponentBuilder builder = new ComponentBuilder(StringUtil.center(StringUtil.color("&8&l» &d&l" + this.sentenced.getName() + "'s Inventory &8&l«")));
                builder.event(new HoverEvent(HoverEvent.Action.SHOW_TEXT, new ComponentBuilder("Click to view " + this.sentenced.getName() + "'s inventory.").color(ChatColor.LIGHT_PURPLE).create()));
                builder.event(new ClickEvent(ClickEvent.Action.RUN_COMMAND, "/brag " + this.sentenced.getName()));
                builder.append(" ", ComponentBuilder.FormatRetention.NONE);
                Bukkit.broadcastMessage("");
                Bukkit.broadcastMessage(StringUtil.center(StringUtil.color("&e" + this.user.getName() + " &6has slain &e" + this.sentenced.getName())));
                Bukkit.broadcastMessage(StringUtil.center(StringUtil.color("&eusing &8» &8&lDeath Note &8«")));
                Bukkit.getServer().spigot().broadcast(builder.create());
                Bukkit.broadcastMessage("");
            }
            cancel();
            return;
        }
        if ((this.iteration == 15 || this.iteration <= 5) &&
                this.sentenced != null)
            this.user.sendMessage(StringUtil.color("&8&lDeath Note &8➼ &7" + this.sentenced.getName() + " will be sentenced to death in " + this.iteration + " seconds."));
        this.iteration--;
    }
}


