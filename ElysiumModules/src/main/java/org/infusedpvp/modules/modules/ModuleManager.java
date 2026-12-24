package org.infusedpvp.modules.modules;

import com.google.common.collect.Lists;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import org.bukkit.Bukkit;
import org.infusedpvp.modules.ModulesPlugin;
import org.infusedpvp.commons.utils.Logger;
import org.infusedpvp.commons.utils.StringUtil;

public class ModuleManager {
  private final Comparator<Module> MODULE_COMPARATOR;
  private final List<Module> modules;
  private final List<Module> disabledModules;
  private final List<String> disabledStrings;
  private final ModulesPlugin plugin;

  public Comparator<Module> getMODULE_COMPARATOR() {
    return this.MODULE_COMPARATOR;
  }

  public List<Module> getModules() {
    return this.modules;
  }

  public List<Module> getDisabledModules() {
    return this.disabledModules;
  }

  public List<String> getDisabledStrings() {
    return this.disabledStrings;
  }

  public ModulesPlugin getPlugin() {
    return this.plugin;
  }

  public ModuleManager(ModulesPlugin plugin) {
    this.MODULE_COMPARATOR = Comparator.comparing(modules1 -> modules1.getModuleInfo().getInternalName());
    this.modules = Lists.newArrayList();
    this.disabledModules = Lists.newArrayList();
    this.disabledStrings = Lists.newArrayList();
    this.plugin = plugin;
    this.disabledStrings.addAll(plugin.getConfig().getStringList("disabled-modules"));
  }

  public Module getByName(String name) {
    return this.modules.stream()
            .filter(mod -> mod.getModuleInfo().getInternalName().equalsIgnoreCase(name))
            .findFirst().orElse(null);
  }

  public void saveModuleState() {
    List<String> disabledModuleNames = new ArrayList<>();
    this.disabledModules.stream()
            .filter(Module::isEnabled)
            .peek(Module::disable)
            .map(mod -> mod.getModuleInfo().getInternalName())
            .forEach(disabledModuleNames::add);
    this.plugin.reloadConfig();
    this.plugin.getConfig().set("disabled-modules", disabledModuleNames);
    this.plugin.saveConfig();
    Logger.log("Saving Modules");
  }

  public void registerModule(Module module) {
    if (module.getModuleInfo().getInternalName() == null || module.getModuleInfo().getInternalName().isEmpty()) {
      Logger.log("[" + this.plugin.getName() + "] unable to load " + module + " [unfinished]");
      return;
    }
    if (!this.modules.contains(module)) {
      this.modules.add(module);
      this.modules.sort(this.MODULE_COMPARATOR);
    }
    if (this.disabledModules.contains(module) || this.disabledStrings.contains(module.getModuleInfo().getInternalName())) {
      this.disabledModules.add(module);
      Bukkit.getConsoleSender().sendMessage(StringUtil.color("&5[Infused Modules] &f" +
              module.getModuleInfo().getInternalName() + " &7is currently &cDisabled&7! &f(Skipping Module)"));
      return;
    }
    module.enable();
    Logger.log("&5[Infused Modules] &f" + module.getModuleInfo().getInternalName() + " &7has been &aEnabled&7! &f(" +
            module.getModuleInfo().getInternalName() + ")");
  }

  public void disableModule(Module module) {
    if (!this.modules.contains(module)) {
      Logger.log("[" + this.plugin.getName() + "] error disabling " + module.getModuleInfo().getInternalName() + "... (doesn't exist?)");
      return;
    }
    if (this.disabledModules.contains(module)) return;
    unregisterModule(module);
    this.disabledModules.add(module);
  }

  public void enableModule(Module module) {
    if (!this.modules.contains(module)) {
      Logger.log("[" + this.plugin.getName() + "] error enabling " + module.getModuleInfo().getInternalName() + "... (doesn't exist?)");
      return;
    }
    if (!this.disabledModules.contains(module)) return;
    Logger.log("&5[Infused Modules] &f" + module.getModuleInfo().getInternalName() +
            " &7has been &aEnabled&7! &f(" + module.getModuleInfo().getInternalName() + ")");
    this.disabledModules.remove(module);
    this.disabledStrings.remove(module.getModuleInfo().getInternalName());
    if (!module.isEnabled()) module.enable();
  }

  public void unregisterModule(Module module) {
    if (!this.modules.contains(module)) {
      Logger.log("[" + this.plugin.getName() + "] error unloading " + module.getModuleInfo().getInternalName() + "... (doesn't exist?)");
      return;
    }
    if (this.disabledModules.contains(module)) {
      Logger.log("&5[Infused Modules] &f" + module.getModuleInfo().getInternalName() + " &7is disabled!");
      return;
    }
    module.disable();
    Logger.log("&5[Infused Modules] &f" + module.getModuleInfo().getInternalName() +
            " &7has been &cunloaded&7! &f(" + module.getModuleInfo().getInternalName() + ")");
  }
}
