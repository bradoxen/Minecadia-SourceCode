package org.infusedpvp.lootbags.animation;

import com.gmail.filoghost.holographicdisplays.api.Hologram;
import com.gmail.filoghost.holographicdisplays.api.HologramsAPI;
import com.gmail.filoghost.holographicdisplays.api.line.HologramLine;
import com.gmail.filoghost.holographicdisplays.api.line.ItemLine;
import com.gmail.filoghost.holographicdisplays.api.line.TextLine;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ThreadLocalRandom;
import java.util.stream.Collectors;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.Plugin;
import org.bukkit.scheduler.BukkitRunnable;
import org.github.paperspigot.Title;
import org.infusedpvp.commons.particle.ParticleEffect;
import org.infusedpvp.commons.utils.StringUtil;
import org.infusedpvp.features.FeatureManager;
import org.infusedpvp.features.types.noties.NotificationFeature;
import org.infusedpvp.features.types.noties.data.NotificationType;
import org.infusedpvp.lootbags.LootBagPlugin;
import org.infusedpvp.lootbags.struct.CrateAnimation;
import org.infusedpvp.lootmanager.struct.Reward;
import org.infusedpvp.lootmanager.utils.RewardUtils;
import org.infusedpvp.modules.utils.ItemUtil;

public class RevolvingCircleTask extends BukkitRunnable {
  private static final int TICKS_TO_STOP_ROTATING = 200;
  
  private final CrateAnimation crate;
  
  private final List<Hologram> holograms;
  
  private final Map<Hologram, HologramLine[]> spinningHolograms;
  
  private final List<Reward> rewardsToGive;
  
  private final double radius;
  
  private Hologram centerHologram;
  
  private double currentAngle = 0.0D;
  
  private int tickCounter = 0;
  
  private int armorIndex = 0;
  
  private boolean rotating = true;
  
  private boolean completeRotating = false;
  
  private float glassBreak = 0.45F;
  
  public RevolvingCircleTask(CrateAnimation crate) {
    this.crate = crate;
    this.holograms = new ArrayList<>();
    this.spinningHolograms = new ConcurrentHashMap<>();
    this.rewardsToGive = new ArrayList<>();
    this.centerHologram = createCenterHologram();
    this.radius = (int)Math.round(crate.getAmountToGive() * 1.25D / Math.PI);
  }
  
  public void run() {
    this.tickCounter++;
    if (this.crate.getPlayer() == null || !this.crate.getPlayer().isOnline()) {
      this.crate.killAnimation();
      return;
    } 
    if (this.tickCounter % 20 == 0)
      for (int i = 0; i < 3; i++)
        ParticleEffect.FIREWORKS_SPARK.display(this.crate.getCenter(), ThreadLocalRandom.current().nextInt(0, 2), 1.0F, ThreadLocalRandom.current().nextInt(0, 2), 1.0F, 10);  
    if (!this.rotating) {
      if (this.centerHologram == null && this.holograms.isEmpty()) {
        this.crate.killAnimation();
        return;
      } 
      if (this.tickCounter % 15 == 0) {
        Hologram hologram2 = this.holograms.get(this.armorIndex);
        if (hologram2 != null) {
          hologram2.getWorld().strikeLightningEffect(hologram2.getLocation());
          hologram2.delete();
          this.holograms.remove(hologram2);
        } 
        this.armorIndex++;
        if (this.armorIndex >= this.holograms.size())
          this.armorIndex = 0; 
      } 
      if (this.holograms.isEmpty() && this.tickCounter % 15 != 0 && this.centerHologram != null) {
        this.centerHologram.getWorld().strikeLightningEffect(this.centerHologram.getLocation());
        int last = this.rewardsToGive.size() - 1;
        Reward reward2 = this.rewardsToGive.get(last);
        if (reward2.getMaxPulls() != -1)
          if (reward2.getTimesPulled() <= reward2.getMaxPulls()) {
            reward2.setTimesPulled(reward2.getTimesPulled() + 1);
          } else {
            while (reward2.getMaxPulls() == reward2.getTimesPulled())
              reward2 = RewardUtils.getRandomReward(this.crate.getLootBag().getBonusRewards()); 
          }  
        this.centerHologram.delete();
        this.centerHologram = null;
        LootBagPlugin.getInstance().getAnimationManager().getAnimationHashMap().remove(this.crate.getPlayer().getUniqueId());
        if (this.crate.getLootBag().isBroadcast())
          sendLootboxBroadcast(reward2); 
        this.rewardsToGive.forEach(reward1 -> reward1.handleGive(this.crate.getPlayer()));
      } 
      return;
    } 
    this.holograms.removeIf(hologram -> (hologram == null || hologram.isDeleted()));
    if (this.rotating) {
      if (this.tickCounter % 2 == 0) {
        this.glassBreak = (float)(this.glassBreak + 0.01D);
        this.crate.getPlayer().playSound(this.crate.getCenter(), Sound.CHICKEN_EGG_POP, 1.0F, this.glassBreak);
      } 
      if (this.holograms.size() < this.crate.getAmountToGive()) {
        int hologramsToAdd = this.crate.getAmountToGive() - this.holograms.size();
        for (int j = 0; j < hologramsToAdd; j++) {
          Hologram hologram3 = HologramsAPI.createHologram(LootBagPlugin.getInstance(), this.crate.getCenter());
          HologramLine[] lines = {hologram3.appendTextLine(""), hologram3.appendItemLine(new ItemStack(Material.AIR))};
          this.spinningHolograms.put(hologram3, lines);
          this.holograms.add(hologram3);
        } 
      } 
      double angleStep = 6.283185307179586D / this.holograms.size();
      for (int i = 0; i < this.holograms.size(); i++) {
        Hologram hologram4 = this.holograms.get(i);
        double angle = this.currentAngle + i * angleStep;
        double x = this.crate.getCenter().getX() + this.radius * Math.cos(angle);
        double y = this.crate.getCenter().getY() + 1.0D;
        double z = this.crate.getCenter().getZ() + this.radius * Math.sin(angle);
        hologram4.teleport(new Location(this.crate.getCenter().getWorld(), x, y, z));
        if (this.tickCounter % 10 == 0) {
          List regular = this.crate.getLootBag().getRewards().stream().filter(reward -> !this.crate.getLootBag().getBonusRewards().contains(reward)).collect(Collectors.toList());
          Reward regularReward = RewardUtils.getRandomReward(regular);
          if (regularReward.getMaxPulls() != -1)
            while (regularReward.getTimesPulled() >= regularReward.getMaxPulls())
              regularReward = RewardUtils.getRandomReward(regular);  
          HologramLine[] lines = this.spinningHolograms.get(hologram4);
          ((TextLine)lines[0]).setText(ItemUtil.getDisplayName(regularReward.getItemStack()));
          ItemStack reward3 = regularReward.getItemStack();
          reward3.setAmount(1);
          ((ItemLine)lines[1]).setItemStack(reward3);
          if (this.completeRotating)
            this.rewardsToGive.add(regularReward); 
        } 
      } 
      if (this.tickCounter % 10 == 0) {
        List<Reward> jackpot = this.crate.getLootBag().getBonusRewards();
        Reward jackpotReward = RewardUtils.getRandomReward(jackpot);
        if (jackpotReward.getMaxPulls() != -1)
          while (jackpotReward.getTimesPulled() == jackpotReward.getMaxPulls())
            jackpotReward = RewardUtils.getRandomReward(jackpot);  
        this.crate.updateHologram(ItemUtil.getDisplayName(jackpotReward.getItemStack()));
        ItemStack itemStack = jackpotReward.getItemStack();
        itemStack.setAmount(1);
        ((ItemLine)this.centerHologram.getLine(0)).setItemStack(itemStack);
        if (this.completeRotating)
          this.rewardsToGive.add(jackpotReward); 
      } 
      if (this.tickCounter >= 140) {
        this.currentAngle += 0.05D;
        if (this.currentAngle > 6.283185307179586D)
          this.currentAngle -= 6.283185307179586D; 
        if (this.tickCounter >= 200)
          this.currentAngle += 0.0D; 
      } else {
        this.currentAngle += 0.1D;
        if (this.currentAngle > 6.283185307179586D)
          this.currentAngle -= 6.283185307179586D; 
      } 
    } 
    if (this.tickCounter == 199)
      this.completeRotating = true; 
    if (this.rotating && this.tickCounter >= 200)
      this.rotating = false; 
  }
  
  private Hologram createCenterHologram() {
    Hologram hologram = HologramsAPI.createHologram(LootBagPlugin.getInstance(), this.crate.getCenter());
    hologram.appendItemLine(new ItemStack(Material.AIR));
    return hologram;
  }
  
  public void sendLootboxBroadcast(Reward reward) {
    for (Player all : Bukkit.getOnlinePlayers()) {
      if (FeatureManager.getInstance().getByClass(NotificationFeature.class).isDisabledFor(all, NotificationType.LOOTBAG))
        continue; 
      all.sendMessage(StringUtil.color("&5&l&m-----&d&l&m-----&5&l&m-----&d&l&m-----&5&l&m-----&d&l&m-----&5&l&m-----"));
      all.sendMessage(StringUtil.center(this.crate.getLootBag().getDisplayName()));
      all.sendMessage(StringUtil.center(StringUtil.color("&7► &dstore.infusedpvp.org&7◄")));
      all.sendMessage("");
      all.sendMessage(StringUtil.color("&6" + this.crate.getPlayer().getName() + " &fhas opened the following rewards:"));
      all.sendMessage("");
      all.sendMessage(StringUtil.color("&6&lLEGENDARY"));
      this.rewardsToGive.stream().limit((this.rewardsToGive.size() - 1)).forEach(r -> all.sendMessage(StringUtil.color("&e&l• &f&l" + r.getMax() + "x " + ItemUtil.getDisplayName(r.getItemStack()))));
      all.sendMessage("");
      all.sendMessage(StringUtil.color("&4&lSUPERIOR"));
      all.sendMessage(StringUtil.color("&4&l• &f&l" + reward.getMax() + "x " + ItemUtil.getDisplayName(reward.getItemStack())));
      all.sendMessage("");
      all.sendMessage(StringUtil.color("&5&l&m-----&d&l&m-----&5&l&m-----&d&l&m-----&5&l&m-----&d&l&m-----&5&l&m-----"));
    } 
  }
  
  public void sendLootboxTitle(Player player, Reward reward) {
    player.sendTitle(new Title(StringUtil.color(this.crate.getLootBag().getDisplayName()), StringUtil.color("&2You have won &f&l" + reward.getMax() + "x&r " + ItemUtil.getDisplayName(reward.getItemStack())), 40, 40, 40));
  }
  
  public CrateAnimation getCrate() {
    return this.crate;
  }
  
  public List<Hologram> getHolograms() {
    return this.holograms;
  }
  
  public Map<Hologram, HologramLine[]> getSpinningHolograms() {
    return this.spinningHolograms;
  }
  
  public List<Reward> getRewardsToGive() {
    return this.rewardsToGive;
  }
  
  public Hologram getCenterHologram() {
    return this.centerHologram;
  }
  
  public double getCurrentAngle() {
    return this.currentAngle;
  }
  
  public int getTickCounter() {
    return this.tickCounter;
  }
  
  public int getArmorIndex() {
    return this.armorIndex;
  }
  
  public boolean isRotating() {
    return this.rotating;
  }
  
  public boolean isCompleteRotating() {
    return this.completeRotating;
  }
  
  public float getGlassBreak() {
    return this.glassBreak;
  }
  
  public double getRadius() {
    return this.radius;
  }
}


/*
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.2.26
 */