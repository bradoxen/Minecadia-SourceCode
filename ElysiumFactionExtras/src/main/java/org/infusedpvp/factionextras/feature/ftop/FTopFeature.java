package org.infusedpvp.factionextras.feature.ftop;

import lombok.Getter;
import org.bukkit.Bukkit;

import org.infusedpvp.factionextras.FactionExtras;
import org.infusedpvp.factionextras.feature.ftop.cmd.FTopCommand;
import org.infusedpvp.factionextras.feature.ftop.data.FTopFile;
import org.infusedpvp.factionextras.feature.ftop.listener.FTopListener;
import org.infusedpvp.factionextras.feature.ftop.manager.FTopManager;
import org.infusedpvp.features.Feature;


@Getter
public class FTopFeature extends Feature {

    private FTopManager manager;
    private FTopFile file;

    public FTopFeature() {
        super("FactionsTop", "&b&lFTop &8➼ &7");
    }

    @Override
    public void onEnable() {
        file = new FTopFile();
        manager = new FTopManager(this);
        manager.setup();
        Bukkit.getPluginManager().registerEvents(new FTopListener(this), FactionExtras.getInstance());
        FactionExtras.getInstance().getPaperCommandManager().registerCommand(new FTopCommand(this));
    }

    @Override
    public void onDisable() {
        manager.disable();
    }
}
