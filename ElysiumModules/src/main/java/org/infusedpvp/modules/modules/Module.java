package org.infusedpvp.modules.modules;

import co.aikar.commands.BaseCommand;
import com.google.common.collect.Lists;
import java.lang.reflect.Method;
import java.util.Iterator;
import java.util.List;
import org.bukkit.Bukkit;
import org.bukkit.event.EventHandler;
import org.bukkit.event.HandlerList;
import org.bukkit.event.Listener;
import org.bukkit.scheduler.BukkitScheduler;
import org.bukkit.scheduler.BukkitTask;
import org.infusedpvp.modules.ModulesPlugin;

@ModuleInfo
public abstract class Module {
  public void setEnabled(boolean enabled) {
    this.enabled = enabled;
  }
  
  public void setCommandList(List<BaseCommand> commandList) {
    this.commandList = commandList;
  }
  
  public void setTaskList(List<Integer> taskList) {
    this.taskList = taskList;
  }
  
  public void setModuleInfo(ModuleInfo moduleInfo) {
    this.moduleInfo = moduleInfo;
  }
  
  private boolean enabled = false;
  
  public boolean isEnabled() {
    return this.enabled;
  }
  
  private List<BaseCommand> commandList = Lists.newArrayList();
  
  public List<BaseCommand> getCommandList() {
    return this.commandList;
  }
  
  private List<Integer> taskList = Lists.newArrayList();
  
  public List<Integer> getTaskList() {
    return this.taskList;
  }
  
  private ModuleInfo moduleInfo = getClass().getAnnotation(ModuleInfo.class);
  
  public ModuleInfo getModuleInfo() {
    return this.moduleInfo;
  }
  
  public final void enable() {
    this.enabled = true;
    if (this instanceof Listener)
      Bukkit.getPluginManager().registerEvents((Listener)this, ModulesPlugin.getInstance());
    onStart();
  }
  
  public void onStart() {}
  
  public void onStop() {}
  
  public void toggle() {
    if (!this.enabled) {
      disable();
    } else {
      enable();
    } 
  }
  
  public void registerEvents() {
    for (Method method : getClass().getMethods()) {
      if (method.isAnnotationPresent(EventHandler.class)) {
        ModulesPlugin.getInstance().getServer().getPluginManager().registerEvents((Listener)this, ModulesPlugin.getInstance());
        break;
      } 
    } 
  }
  
  public void registerCommand(BaseCommand command) {
    ModulesPlugin.getInstance().getPaperCommandManager().registerCommand(command);
    this.commandList.add(command);
  }
  
  public void runTask(BukkitTask task) {
    this.taskList.add(task.getTaskId());
  }
  
  public final void disable() {
    this.enabled = false;
    cancelTasks();
    unregisterCommands();
    if (this instanceof Listener)
      HandlerList.unregisterAll((Listener)this); 
    onStop();
  }
  
  public void unregisterCommands() {
    this.commandList.forEach(ModulesPlugin.getInstance().getPaperCommandManager()::unregisterCommand);
  }
  
  private void cancelTasks() {
    for (Iterator<Integer> iterator = this.taskList.iterator(); iterator.hasNext(); ) {
      int i = iterator.next();
      BukkitScheduler scheduler = ModulesPlugin.getInstance().getServer().getScheduler();
      if (scheduler.isCurrentlyRunning(i) || scheduler.isQueued(i))
        scheduler.cancelTask(i); 
    } 
    this.taskList.clear();
  }
}


/*
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.2.26
 */