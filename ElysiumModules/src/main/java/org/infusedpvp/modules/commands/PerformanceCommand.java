package org.infusedpvp.modules.commands;

import co.aikar.commands.BaseCommand;
import co.aikar.commands.annotation.CommandAlias;
import co.aikar.commands.annotation.CommandPermission;
import co.aikar.commands.annotation.Default;
import java.lang.management.ManagementFactory;
import net.minecraft.server.v1_8_R3.MinecraftServer;
import org.bukkit.Bukkit;
import org.bukkit.Sound;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.infusedpvp.commons.utils.PlayerUtils;
import org.infusedpvp.commons.utils.StringUtil;

@CommandAlias("performance|perform|lag")
@CommandPermission("infused.admin")
public class PerformanceCommand extends BaseCommand {
  @Default
  public void onCommand(CommandSender sender) {
    Runtime runtime = Runtime.getRuntime();
    double tps = Math.min(20.0D, Math.max(0.0D, (MinecraftServer.getServer()).recentTps[0]));
    double cpu = ManagementFactory.getOperatingSystemMXBean().getSystemLoadAverage() / Runtime.getRuntime().availableProcessors();
    sender.sendMessage("");
    sender.sendMessage(StringUtil.color("&5&lElysiumNetwork &7(Performance)"));
    sender.sendMessage(StringUtil.color(""));
    sender.sendMessage(StringUtil.color("&F&l • &fServer: &dFactions"));
    sender.sendMessage(StringUtil.color("&F&l • &fCount: &d" + Bukkit.getOnlinePlayers().size() + " &7(U: " + PlayerUtils.getUniquePlayerCount() + ")"));
    sender.sendMessage(StringUtil.color("&F&l • &fRam Usage: &d" + ((runtime.maxMemory() - runtime.freeMemory()) / 1048576L) + "MB / " + (runtime.maxMemory() / 1048576L) + "MB (free: " + (runtime.freeMemory() / 1048576L) + "MB)"));
    sender.sendMessage(StringUtil.color("&F&l • &fCPU Usage: &d" + String.format("%.2f", cpu * 100.0D) + "%"));
    sender.sendMessage(StringUtil.color("&F&l • &fTPS: &d" + String.format("%.2f", tps)));
    sender.sendMessage(StringUtil.color(""));
    if (sender instanceof Player)
      ((Player)sender).playSound(((Player)sender).getLocation(), Sound.ANVIL_USE, 1.0F, 0.75F); 
  }
}


/*
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.2.26
 */