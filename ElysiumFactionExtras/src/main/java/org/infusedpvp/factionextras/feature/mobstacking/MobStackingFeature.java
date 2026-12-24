package org.infusedpvp.factionextras.feature.mobstacking;

import com.comphenix.protocol.ProtocolLibrary;
import lombok.Getter;
import org.bukkit.Bukkit;
import org.infusedpvp.factionextras.FactionExtras;
import org.infusedpvp.factionextras.feature.mobstacking.listener.MobStackingListener;
import org.infusedpvp.factionextras.feature.mobstacking.listener.packet.PacketListener;
import org.infusedpvp.factionextras.feature.mobstacking.manager.MobStackingManager;
import org.infusedpvp.features.Feature;

@Getter
public class MobStackingFeature extends Feature {

    private MobStackingManager manager;

    public MobStackingFeature() {
        super("Mob_Stacking", "&6&lMob Stacker &8➼ &7");
    }

    @Override
    public void onEnable() {
        manager = new MobStackingManager(this);
        ProtocolLibrary.getProtocolManager().addPacketListener(new PacketListener(manager));
        Bukkit.getPluginManager().registerEvents(new MobStackingListener(this), FactionExtras.getInstance());
    }

    @Override
    public void onDisable() {
        manager.killAll();
    }

}
