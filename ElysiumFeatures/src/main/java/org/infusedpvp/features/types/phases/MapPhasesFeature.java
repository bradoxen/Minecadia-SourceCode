package org.infusedpvp.features.types.phases;

import org.infusedpvp.features.Feature;
import org.infusedpvp.features.FeaturesPlugin;
import org.infusedpvp.features.types.phases.command.MapPhaseCommand;
import org.infusedpvp.features.types.phases.listener.MapPhaseListener;

public class MapPhasesFeature extends Feature {
    private MapPhaseManager mapPhaseManager;

    public MapPhaseManager getMapPhaseManager() {
        return this.mapPhaseManager;
    }

    public MapPhasesFeature() {
        super("Map_Phases", "&3&lMap Phases &8➼ &7");
    }

    public void onEnable() {
        this.mapPhaseManager = new MapPhaseManager(this);
        FeaturesPlugin.getInstance().getPaperCommandManager().registerCommand(new MapPhaseCommand(this.mapPhaseManager));
        registerListener(new MapPhaseListener(this.mapPhaseManager));
    }
}


