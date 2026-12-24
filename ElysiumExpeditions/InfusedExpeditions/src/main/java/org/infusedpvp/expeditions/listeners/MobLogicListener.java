package org.infusedpvp.expeditions.listeners;

import com.rit.sucy.WorldGuardUtils;
import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.function.Consumer;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.entity.Projectile;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.EntityBlockFormEvent;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityDeathEvent;
import org.bukkit.event.entity.EntityTeleportEvent;
import org.bukkit.plugin.Plugin;
import org.bukkit.scheduler.BukkitRunnable;
import org.infusedpvp.armorsets.ArmorSetPlugin;
import org.infusedpvp.armorsets.sets.ArmorSet;
import org.infusedpvp.bins.BinPlugin;
import org.infusedpvp.bins.struct.CollectionItem;
import org.infusedpvp.bins.struct.CollectionType;
import org.infusedpvp.commons.item.ItemBuilder;
import org.infusedpvp.commons.utils.PlayerUtils;
import org.infusedpvp.commons.utils.RandomUtil;
import org.infusedpvp.commons.utils.SerializedItemStack;
import org.infusedpvp.commons.utils.StringUtil;
import org.infusedpvp.expeditions.ExpeditionPlugin;
import org.infusedpvp.expeditions.manager.ExpeditionManager;
import org.infusedpvp.expeditions.struct.bonus.BonusType;
import org.infusedpvp.expeditions.struct.bonus.ExpeditionBonus;
import org.infusedpvp.expeditions.struct.chest.ChestLocation;
import org.infusedpvp.expeditions.struct.chest.ChestStatus;
import org.infusedpvp.expeditions.struct.mobs.ExpeditionMob;
import org.infusedpvp.expeditions.utils.IndicatorUtil;
import org.infusedpvp.features.FeatureManager;
import org.infusedpvp.features.types.phases.MapPhaseManager;
import org.infusedpvp.features.types.phases.MapPhasesFeature;
import org.infusedpvp.features.types.phases.data.Phase;
import org.infusedpvp.lootmanager.struct.Rarity;
import org.infusedpvp.lootmanager.struct.Reward;
import org.infusedpvp.lootmanager.utils.RewardUtils;
import org.infusedpvp.modules.ModulesPlugin;
import org.infusedpvp.modules.profiles.Profile;

public class MobLogicListener implements Listener {
  private final ExpeditionPlugin plugin;
  
  public MobLogicListener(ExpeditionPlugin plugin) {
    this.plugin = plugin;
  }
  
  @EventHandler
  public void onTeleport(EntityTeleportEvent event) {
    if (event.getEntity() instanceof org.bukkit.entity.Enderman)
      event.setCancelled(true); 
  }
  
  @EventHandler(ignoreCancelled = true)
  public void onDamageEvent(EntityDamageByEntityEvent event) {
    if (event.getEntity() instanceof LivingEntity) {
      LivingEntity entity = (LivingEntity)event.getEntity();

      if (!entity.hasMetadata("expoMob"))
        return;

      String name = entity.getMetadata("expoMob").get(0).asString();
      ExpeditionMob mob = this.plugin.getExpeditionMobManager().getByName(name);

      mob.onDefenseAbility(event);
    } 
  }
  
  @EventHandler(ignoreCancelled = true)
  public void onDamage2(EntityDamageByEntityEvent event) {
    if (event.getDamager() instanceof LivingEntity) {
      LivingEntity entity = (LivingEntity)event.getDamager();

      if (!entity.hasMetadata("expoMob"))
        return;

      String name = entity.getMetadata("expoMob").get(0).asString();
      ExpeditionMob mob = this.plugin.getExpeditionMobManager().getByName(name);

      mob.onAttackAbility(event);
    } 
  }
  
  @EventHandler(ignoreCancelled = true)
  public void onRangeDamage(EntityDamageByEntityEvent event) {
    if (event.getDamager() instanceof Projectile && ((Projectile)event.getDamager()).getShooter() instanceof LivingEntity && event.getEntity() instanceof Player) {
      LivingEntity damager = (LivingEntity)((Projectile)event.getDamager()).getShooter();

      if (!damager.hasMetadata("expoMob"))
        return;

      String name = damager.getMetadata("expoMob").get(0).asString();
      ExpeditionMob mob = ExpeditionPlugin.getInstance().getExpeditionMobManager().getByName(name);
      mob.onAttackAbility(event);
    } 
  }
  
  @EventHandler
  public void onMobDeath(EntityDeathEvent event) {
    LivingEntity entity = event.getEntity();
    Player player = entity.getKiller();

    if (!entity.hasMetadata("expoUuid"))
      return;

    String uuid = entity.getMetadata("expoUuid").get(0).asString();
    String name = entity.getMetadata("expoMob").get(0).asString();

    ChestLocation location = this.plugin.getExpeditionManager().getChestByUUID(UUID.fromString(uuid));
    Profile profile = ModulesPlugin.getInstance().getProfileManager().getProfile(player.getUniqueId());
    ExpeditionMob mob = this.plugin.getExpeditionMobManager().getByName(name);

    ArmorSet set = ArmorSetPlugin.getInstance().getArmorSetRegistry().getActiveSet(player);
    List<ExpeditionBonus> bonuses = this.plugin.getExpeditionManager().getCurrentBonuses();

    if (location == null)
      return;

    location.getActiveMobs().remove(entity);

    if (location.getActiveMobs().isEmpty()) {
      location.setStatus(ChestStatus.CLAIMING);
      location.updateHologram(true);
    }

    event.getDrops().clear();
    profile.setExpeditionKills(profile.getExpeditionKills() + 1);

    int expToGive = mob.getExpGiven();
    int amountToGive = RandomUtil.getRandInt(1, 2);

    if (set instanceof org.infusedpvp.armorsets.sets.types.expedition.RelicSet) {
      amountToGive += RandomUtil.getRandInt(1, 2);
    }

    if (player.hasPermission("group.infused")) {
      amountToGive += 2;
    } else if(player.hasPermission("group.exodus")) {
      amountToGive += 3;
    }

    if (!bonuses.isEmpty()) {
      for (ExpeditionBonus bonus : bonuses) {
        if (!bonus.isValid()) {
          bonus.expire();
          continue;
        }

        BonusType type = bonus.getType();
        double multi = bonus.getMulti();

        switch (type) {
          case EXTRA_REWARDS:
            amountToGive = (int) (amountToGive * multi);
          case EXTRA_XP:
            expToGive = (int) (expToGive * multi);
        }
      }
    }
    profile.setExpeditionXP(profile.getExpeditionXP() + expToGive);
    int expToLevel = profile.getExpeditionLevels() * 125;

    IndicatorUtil.sendToPlayer(entity, player, "&a&l+ " + expToGive + " XP");

    if (profile.getExpeditionXP() - expToLevel >= 0) {
      profile.setExpeditionXP(profile.getExpeditionXP() - expToLevel);
      profile.setExpeditionLevels(profile.getExpeditionLevels() + 1);

      player.sendMessage(ExpeditionPlugin.prefix("&7You have levelled up to {0}.", profile.getExpeditionLevels()));
      PlayerUtils.playSound(player, Sound.LEVEL_UP, 1.0F);
    }

    if (RandomUtil.getChance(40.0D)) {
      ArrayList<Reward> toAdd = new ArrayList<>();
      for (int i = 0; i < amountToGive; i++) {
        Reward reward2 = RewardUtils.getRandomReward(location.getTier().getLootTable().getActiveTable().getRewards());
        if (reward2.getMaxPulls() != -1) {
          while (reward2.getTimesPulled() == reward2.getMaxPulls())
            reward2 = RewardUtils.getRandomReward(location.getTier().getLootTable().getActiveTable().getRewards()); 
          reward2.setTimesPulled(reward2.getTimesPulled() + 1);
        }

        toAdd.add(reward2);
        if (reward2.getRarity() == Rarity.LEGENDARY)
          Bukkit.broadcastMessage(ExpeditionPlugin.prefix("&f{0} &7has pulled a {1} &7from there expedition!", player.getName(), reward2.getItemStack().getItemMeta().getDisplayName()));
      }

      ExpeditionManager expeditionManager = ExpeditionPlugin.getInstance().getExpeditionManager();
      expeditionManager.getFilterEnabled().putIfAbsent(player.getUniqueId(), false);

      if (expeditionManager.getToggledRewards().get(player.getUniqueId()) == null) {
        expeditionManager.getToggledRewards().put(player.getUniqueId(), new ArrayList<>());
        System.out.println("Added " + player.getUniqueId() + " to filter map as they did not exist.");
      }

      List<Reward> filteredRewards = new ArrayList<>(toAdd);

      if(expeditionManager.getFilterEnabled().get(player.getUniqueId())) {
        for (Reward reward : toAdd) {
          if (!expeditionManager.getToggledRewards().get(player.getUniqueId()).contains(reward.getItem())) {
            filteredRewards.remove(reward);
          }
        }
      }

      filteredRewards.forEach(reward -> {
        BinPlugin.getInstance().getBinManager().addItem(player, new CollectionItem(
                CollectionType.EXPEDITION, System.currentTimeMillis(),
                new SerializedItemStack(new ItemBuilder(reward.getItemStack()).amount(RandomUtil.getRandInt(reward.getMin(), reward.getMax()))).get()
        ));
      });

      player.sendMessage(ExpeditionPlugin.prefix("You have received {0} item in your expedition claim.", amountToGive));
    } 
  }
  
  @EventHandler
  public void snow(EntityBlockFormEvent e) {
    if ((e.getEntity() instanceof org.bukkit.entity.Snowman || e.getEntity() instanceof org.infusedpvp.expeditions.struct.mobs.impl.tiersix.FrostedGolemMob) && e.getNewState().getType() == Material.SNOW)
      e.setCancelled(true); 
  }
  
  @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
  public void onDamage(EntityDamageByEntityEvent event) {
    if (!(event.getDamager() instanceof Player) || !(event.getEntity() instanceof LivingEntity))
      return;

    Player damager = (Player)event.getDamager();

    final LivingEntity victim = (LivingEntity)event.getEntity();
    final Location victimLoc = victim.getLocation();

    if ((victim instanceof Player && !WorldGuardUtils.isPvPEnabled(victimLoc)) || !WorldGuardUtils.isPvPEnabled(damager.getLocation()))
      return;

    if (victim instanceof Player)
      return;

    final double oldHealth = victim.getHealth();

    new BukkitRunnable() {
        public void run() {
          double newHealth = victim.getHealth();
          double diff = oldHealth - newHealth;

          if (diff < 2.0D || newHealth <= 0.0D)
            return;

          DecimalFormat df = new DecimalFormat("#.##");
          double rounded = Double.parseDouble(df.format(Math.abs(diff)));

          String color = (rounded <= 4.0D) ? "&e&l" : ((rounded <= 10.0D) ? "&c&l" : "&4&l");
          IndicatorUtil.sendToNearbyPlayers(victim, victimLoc, 10.0D, StringUtil.color(color + "- " + rounded + " HP"));
        }
      }.runTaskLater(this.plugin, 1L);
  }
}


/*
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.2.26
 */