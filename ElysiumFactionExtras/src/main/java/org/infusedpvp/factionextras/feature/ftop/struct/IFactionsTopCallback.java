package org.infusedpvp.factionextras.feature.ftop.struct;

public abstract class IFactionsTopCallback {
    public int cooldown = 10;

    public boolean console() {
        return false;
    }

    public abstract void response();

    public abstract void update(String paramString);
}