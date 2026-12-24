package org.infusedpvp.factionextras.feature.wild;

import lombok.Getter;
import org.bukkit.Bukkit;
import org.infusedpvp.factionextras.FactionExtras;
import org.infusedpvp.factionextras.feature.wild.command.WildCommand;
import org.infusedpvp.factionextras.feature.wild.listener.FactionsWildListener;
import org.infusedpvp.factionextras.feature.wild.manager.WildManager;
import org.infusedpvp.features.Feature;

public class WildFeature extends Feature {

    @Getter
    private WildManager manager;

    public WildFeature() {
        super("Wild", "&2&lWilderness &8➼ &7");
    }

    @Override
    public void onEnable() {
        this.manager = new WildManager(this);
        manager.enable();
        Bukkit.getPluginManager().registerEvents(new FactionsWildListener(this), FactionExtras.getInstance());
        FactionExtras.getInstance().getPaperCommandManager().registerCommand(new WildCommand(this));
    }

    @Override
    public void onDisable() {
        manager.disable();
    }
}
