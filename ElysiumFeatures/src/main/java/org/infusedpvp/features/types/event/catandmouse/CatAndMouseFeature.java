package org.infusedpvp.features.types.event.catandmouse;

import lombok.Getter;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.infusedpvp.features.Feature;
import org.infusedpvp.features.FeaturesPlugin;
import org.infusedpvp.features.types.event.catandmouse.command.CatAndMouseCommand;
import org.infusedpvp.modules.ModulesPlugin;

import java.time.Instant;

@Getter
public class CatAndMouseFeature extends Feature {
    private Player player;
    private Instant started;

    public CatAndMouseFeature() {
        super("CatAndMouse", "&5&lCat And Mouse &8➼ &7");
    }

    @Override
    public void onEnable() {
        FeaturesPlugin.getInstance().getPaperCommandManager().registerCommand(new CatAndMouseCommand(this));
    }

    public void start(Player player, Instant instant) {
        if(this.player != null || this.started != null) {
            return;
        }

        this.player = player;
        this.started = instant;

        Bukkit.getOnlinePlayers().forEach(lPlayer -> ModulesPlugin.getInstance().getScoreboardManager().addBoard(lPlayer.getUniqueId(), ModulesPlugin.getInstance().getScoreboardManager().getByName("CM_SCOREBOARD")));
    }

    public void end() {
        Bukkit.getOnlinePlayers().forEach(player -> ModulesPlugin.getInstance().getScoreboardManager().removeBoard(player.getUniqueId(), ModulesPlugin.getInstance().getScoreboardManager().getByName("CM_SCOREBOARD")));

        this.player = null;
        this.started = null;
    }
}
