package org.infusedpvp.features.types.staff;

import java.util.Iterator;
import java.util.Map;
import java.util.UUID;

import org.bukkit.plugin.Plugin;
import org.infusedpvp.features.Feature;
import org.infusedpvp.features.FeaturesPlugin;
import org.infusedpvp.features.types.staff.listener.FreezeListener;
import org.infusedpvp.features.types.staff.listener.StaffItemsListener;
import org.infusedpvp.features.types.staff.listener.StaffListener;
import org.infusedpvp.features.types.staff.manager.StaffManager;
import org.infusedpvp.features.types.staff.manager.StaffPlayer;
import org.infusedpvp.features.types.staff.task.FreezeNotifierTask;

public class StaffFeature extends Feature {
    private StaffManager staffManager;

    public StaffManager getStaffManager() {
        return this.staffManager;
    }

    public StaffFeature() {
        super("Staff_Feature", "&3&lStaff &8➼ &7");
    }

    public void onDisable() {
        Iterator<Map.Entry<UUID, StaffPlayer>> it = this.staffManager.getActiveStaff().entrySet().iterator();
        if (it.hasNext())
            it.next().getValue().restorePlayer();
    }

    public void onEnable() {
        this.staffManager = new StaffManager();
        new FreezeNotifierTask().runTaskTimerAsynchronously(getMain(), 0L, 600L);

        FeaturesPlugin.getInstance().getPaperCommandManager().registerCommand(new StaffCommand(this));
        FeaturesPlugin.getInstance().getPaperCommandManager().registerCommand(new PlayerCommand(this));

        registerListener(new StaffListener());
        registerListener(new StaffItemsListener(this));
        registerListener(new FreezeListener());
    }
}


