package org.infusedpvp.features.types.coinflip.data;

import java.util.Optional;

import org.bukkit.entity.Player;
import org.infusedpvp.features.FeatureManager;
import org.infusedpvp.features.types.event.outpost.OutpostFeature;
import org.infusedpvp.features.types.event.stronghold.StrongholdFeature;
import org.infusedpvp.features.types.phases.MapPhaseManager;
import org.infusedpvp.features.types.phases.MapPhasesFeature;
import org.infusedpvp.features.types.phases.data.Phase;

public class CoinFlipEntry {
    private final Player creator;

    private final long amount;

    private final CoinFlipType type;

    private CoinFlipSide chosenSide;

    private boolean started;

    public void setChosenSide(CoinFlipSide chosenSide) {
        this.chosenSide = chosenSide;
    }

    public void setStarted(boolean started) {
        this.started = started;
    }

    public Player getCreator() {
        return this.creator;
    }

    public long getAmount() {
        return this.amount;
    }

    public CoinFlipType getType() {
        return this.type;
    }

    public CoinFlipSide getChosenSide() {
        return this.chosenSide;
    }

    public boolean isStarted() {
        return this.started;
    }

    public CoinFlipEntry(Player creator, long amount, CoinFlipType type) {
        this.creator = creator;
        this.amount = amount;
        this.type = type;
    }

    public long getTaxCut() {
        StrongholdFeature feature = FeatureManager.getInstance().getByClass(StrongholdFeature.class);
        OutpostFeature outpostFeature = FeatureManager.getInstance().getByClass(OutpostFeature.class);
        if (this.creator.hasPermission("group.galactic"))
            return 0L;
        MapPhaseManager mapPhaseManager = FeatureManager.getInstance().getByClass(MapPhasesFeature.class).getMapPhaseManager();
        Optional<Phase> currentPhaseOptional = mapPhaseManager.getCurrentPhase();
        if (currentPhaseOptional.isPresent() && currentPhaseOptional.get() == mapPhaseManager.getPhase("gambler"))
            return 0L;
        if (feature.getManager().isControlling(this.creator, "Frozen"))
            return 0L;
        if (outpostFeature.isControlling(this.creator, "Equinox"))
            return 0L;
        return (long) (this.amount * 0.05D);
    }
}


