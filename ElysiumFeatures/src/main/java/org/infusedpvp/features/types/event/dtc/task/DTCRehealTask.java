package org.infusedpvp.features.types.event.dtc.task;

import org.infusedpvp.features.types.event.dtc.data.DestroyTheCore;

public class DTCRehealTask implements Runnable {
    private DestroyTheCore core;

    public void setCore(DestroyTheCore core) {
        this.core = core;
    }

    public DestroyTheCore getCore() {
        return this.core;
    }

    public DTCRehealTask(DestroyTheCore core) {
        this.core = core;
    }

    public void run() {
        this.core.updateHologram();
        if (System.currentTimeMillis() - this.core.getLastBreak() > 60000L)
            this.core.reheal();
    }
}


