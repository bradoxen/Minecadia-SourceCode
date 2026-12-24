package org.infusedpvp.modules.tasks;

import com.massivecraft.factions.util.CC;
import java.util.HashSet;
import java.util.Iterator;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ThreadLocalRandom;
import org.bukkit.Bukkit;
import org.bukkit.Sound;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.scheduler.BukkitRunnable;
import org.infusedpvp.modules.struct.GiveawayManager;
import org.infusedpvp.modules.utils.ItemUtil;
import org.infusedpvp.modules.utils.fanciful.FancyMessage;
import org.infusedpvp.commons.utils.PlayerUtils;
import org.infusedpvp.commons.utils.StringUtil;
import org.infusedpvp.commons.utils.TimeUtil;

public class GiveawayTask extends BukkitRunnable {
  private final Player personHosting;
  
  public Player getPersonHosting() {
    return this.personHosting;
  }
  
  private final Set<UUID> players = new HashSet<>();
  
  private final ItemStack item;
  
  private final int originalTime;
  
  private final String identifier;
  
  private int time;
  
  public Set<UUID> getPlayers() {
    return this.players;
  }
  
  public ItemStack getItem() {
    return this.item;
  }
  
  public int getOriginalTime() {
    return this.originalTime;
  }
  
  public String getIdentifier() {
    return this.identifier;
  }
  
  public int getTime() {
    return this.time;
  }
  
  public GiveawayTask(Player personHosting, ItemStack item, int time, String identifier) {
    this.personHosting = personHosting;
    this.item = item.clone();
    if (item.getAmount() < 1)
      item.setAmount(1); 
    this.time = time;
    this.originalTime = time;
    this.identifier = identifier;
  }
  
  public void addPlayer(Player player) {
    if (this.players.contains(player.getUniqueId()))
      return; 
    this.players.add(player.getUniqueId());
  }
  
  public void broadcastMessage() {
    for (Player all : Bukkit.getOnlinePlayers()) {
      all.sendMessage("");
      all.sendMessage(StringUtil.color("&d&lGiveaway &f(Hosted By: " + this.personHosting.getDisplayName() + "&f)"));
      all.sendMessage(StringUtil.color(" &d• &fItem: &d" + ItemUtil.getDisplayName(this.item) + "&7 (x" + this.item.getAmount() + ")"));
      all.sendMessage(StringUtil.color(" &d• &fTime left: &d" + TimeUtil.formatSeconds(this.time)));
      all.sendMessage("");
      new FancyMessage("").text(StringUtil.color(" &d• &7Click Here To Join This Giveaway! &f(" + this.players.size() + " Entries)")).tooltip(CC.Gray + "Click Here To Join!").command("/giveaway join " + this.identifier).send(all);
      all.sendMessage("");
      all.playSound(all.getLocation(), Sound.NOTE_PLING, 1.0F, 1.25F);
    } 
  }
  
  public void giveItemToPlayer() {
    boolean empty = this.players.isEmpty();
    Player chosen = null;
    if (!empty) {
      Set<UUID> onlinePlayers = new HashSet<>(this.players.size());
      for (UUID uuid : this.players) {
        Player player = Bukkit.getPlayer(uuid);
        if (player != null && player.isOnline())
          onlinePlayers.add(uuid); 
      } 
      int size = onlinePlayers.size();
      if (size > 0) {
        int index = ThreadLocalRandom.current().nextInt(size);
        Iterator<UUID> iterator = onlinePlayers.iterator();
        for (int i = 0; i < index; i++)
          iterator.next(); 
        chosen = Bukkit.getPlayer(iterator.next());
      } 
    } 
    if (chosen != null) {
      ItemStack item = getItem();
      for (Player pl : Bukkit.getOnlinePlayers()) {
        pl.sendMessage("");
        pl.sendMessage(StringUtil.color("&d&lGiveaway &7(" + this.players.size() + " Entries)"));
        pl.sendMessage(StringUtil.color(" &d• &fWinner: &d" + chosen.getDisplayName()));
        pl.sendMessage(StringUtil.color(" &d• &fItem: &f" + ItemUtil.getDisplayName(item) + "&7 (x" + item.getAmount() + ")"));
        pl.sendMessage("");
        pl.sendMessage(StringUtil.color("&d• &7You had a &d" + calculatePercent(this.players.size()) + "&7 to win this giveaway!"));
      } 
      PlayerUtils.giveOrDropProtectedItem(chosen, item, 30);
    } else {
      Bukkit.broadcastMessage("");
      Bukkit.broadcastMessage(StringUtil.color("&d&lGiveaway &7(" + this.players.size() + " Entries)"));
      Bukkit.broadcastMessage(StringUtil.color(" &d• &fWinner: &dNo One :("));
      Bukkit.broadcastMessage(StringUtil.color(" &d• &fItem: &f" + ItemUtil.getDisplayName(this.item) + "&7 (x" + this.item.getAmount() + ")"));
      Bukkit.broadcastMessage("");
      Bukkit.broadcastMessage(StringUtil.color(" &d• &7You had a &d100.00%&7 to win this giveaway!"));
    } 
  }
  
  public void run() {
    if (this.time <= 0) {
      giveItemToPlayer();
      this.players.clear();
      GiveawayManager.getInstance().cancelGiveaway(this);
      return;
    } 
    double half = this.originalTime / this.time;
    if (this.time == this.originalTime || (this.time >= 60 && (half == 2.0D || half == 4.0D || half == 8.0D))) {
      broadcastMessage();
    } else if (this.time == 30 || this.time == 10 || this.time <= 5) {
      broadcastMessage();
    } 
    this.time--;
  }
  
  private String calculatePercent(int number) {
    if (number == 0)
      return "0%"; 
    double percent = 1.0D / number * 100.0D;
    return String.format("%.2f%%", percent);
  }
}


/*
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.2.26
 */