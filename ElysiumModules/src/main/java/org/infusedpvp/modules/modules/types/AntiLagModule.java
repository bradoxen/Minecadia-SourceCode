package org.infusedpvp.modules.modules.types;

import org.bukkit.Bukkit;
import org.infusedpvp.modules.modules.Module;
import org.infusedpvp.modules.modules.ModuleInfo;
import org.infusedpvp.modules.ModulesPlugin;

@ModuleInfo(getInternalName = "PERFORMANCE_CHECK")
public class AntiLagModule extends Module {
  public void onStart() {
    runTask(Bukkit.getScheduler().runTaskTimer(ModulesPlugin.getInstance(), () -> Bukkit.dispatchCommand(Bukkit.getConsoleSender(), "performance"), 20L, 3600L));
  }
}


/*
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.2.26
 */