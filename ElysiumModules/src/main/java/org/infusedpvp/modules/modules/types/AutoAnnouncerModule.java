package org.infusedpvp.modules.modules.types;

import org.infusedpvp.modules.modules.Module;
import org.infusedpvp.modules.modules.ModuleInfo;
import org.infusedpvp.modules.ModulesPlugin;
import org.infusedpvp.modules.tasks.AutoAnnounceTask;

@ModuleInfo(getInternalName = "AUTO_BROADCAST")
public class AutoAnnouncerModule extends Module {
  public void onStart() {
    runTask(new AutoAnnounceTask(ModulesPlugin.getInstance()).runTaskTimerAsynchronously(ModulesPlugin.getInstance(), 20L, ModulesPlugin.getInstance().getConfig().getInt("announcer.delay") * 20L));
  }
}


/*
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.2.26
 */