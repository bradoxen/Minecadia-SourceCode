package org.infusedpvp.enchants.enchant.armor.leggings;

import com.lunarclient.bukkitapi.LunarClientAPI;
import com.lunarclient.bukkitapi.nethandler.client.LCPacketCooldown;

import java.util.*;
import java.util.stream.Collectors;

import org.bukkit.Bukkit;
import org.bukkit.Effect;
import org.bukkit.GameMode;
import org.bukkit.Sound;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.metadata.FixedMetadataValue;
import org.bukkit.plugin.Plugin;
import org.bukkit.scheduler.BukkitRunnable;
import org.infusedpvp.commons.utils.Cooldown;
import org.infusedpvp.commons.utils.FactionUtil;
import org.infusedpvp.enchants.Enchants;
import org.infusedpvp.enchants.enchant.EnchantInfo;
import org.infusedpvp.enchants.enchant.InfusedEnchant;
import org.infusedpvp.enchants.item.souls.SoulGem;
import org.infusedpvp.enchants.util.LocUtil;
import org.infusedpvp.enchants.util.RandomUtil;
import org.infusedpvp.enchants.util.material.MaterialList;
import org.infusedpvp.features.FeatureManager;
import org.infusedpvp.features.FeaturesPlugin;
import org.infusedpvp.features.types.arcade.ArcadeFeature;
import org.infusedpvp.features.types.arcade.manager.ArcadeManager;
import org.infusedpvp.features.types.arcade.struct.MatchInfo;

@EnchantInfo(maxLevel = 4, description = "Use the power of nature to strike your opponents by slowing their movement and damaging them.")
public class NatureWrathEnchantment extends InfusedEnchant implements Listener {
  private final Map<UUID, Cooldown> cooldowns;
  
  public NatureWrathEnchantment() {
    super("Natures Wrath", MaterialList.LEGGINGS);
    this.cooldowns = new HashMap<>();
  }
  
  public void applyDefenseEffect(LivingEntity user, LivingEntity target, int enchantLevel, EntityDamageEvent event) {
    if (!(target instanceof Player) || !(user instanceof Player))
      return;

    double chance = 0.3D * enchantLevel;

    if (!RandomUtil.getChance(chance))
      return;

    Cooldown cooldown = this.cooldowns.get(user.getUniqueId());

    if (cooldown != null && !cooldown.isOver()) return;
    if (!SoulGem.isSoulMode((Player)user)) return;
    if (!SoulGem.updateSoulGem((Player)user, 250, true, "Natures Wrath")) return;

    List<Player> willBeAffected = user.getNearbyEntities(32.0D, 32.0D, 32.0D).stream().filter(Player.class::isInstance).map(Player.class::cast).filter(player -> !player.hasMetadata("shock")).filter(player -> !FactionUtil.isAlly(player, (Player)user)).collect(Collectors.toList());
    ArcadeManager arcadeManager = FeatureManager.getInstance().getByClass(ArcadeFeature.class).getManager();

    List<Player> modifiedEffected = new ArrayList<>();

    if(arcadeManager.isInArcade((Player) user) && !arcadeManager.isInDarkZone((((Player) user)))) {
      for (Player player : willBeAffected) {
        MatchInfo match = arcadeManager.getPlayerMatch(player);
        MatchInfo match2 = arcadeManager.getPlayerMatch((Player) user);

        if(match != null && match2 != null) {
          if ((match.getPlayer1().equals(match2.getPlayer1()) && match.getPlayer2().equals(match2.getPlayer2())) || (match.getPlayer1().equals(match2.getPlayer2()) && match.getPlayer2().equals(match2.getPlayer1()))) {
            modifiedEffected.add(player);
          }
        }
      }
    } else {
      modifiedEffected = willBeAffected;
    }

    modifiedEffected.forEach(player -> setupPlayer(player, false));

    Player actual = (Player)user;
    int time = enchantLevel + enchantLevel / 2;
    int cool = RandomUtil.getRandInt(110, 150);

    this.cooldowns.put(user.getUniqueId(), new Cooldown(cool));
    LunarClientAPI.getInstance().sendPacket(actual, new LCPacketCooldown("Natures Wrath", cool * 1000L, 331));

    List<Player> finalModifiedEffected = modifiedEffected;
    new BukkitRunnable() {
        int counter = 0;
        
        public void run() {
          if (this.counter >= time) {
            finalModifiedEffected.forEach(player -> {
              NatureWrathEnchantment.this.setupPlayer(player, true);
            });
            cancel();
          }

          for (Player player : finalModifiedEffected) {
            if (player == null || !player.isOnline() || player.isDead() || !LocUtil.canPvp(player, player.getLocation()) || player == actual)
              continue;

            if (player.isDead()) {
              finalModifiedEffected.remove(player);
            }

            NatureWrathEnchantment.this.procNaturesWrathOnPlayer(player);
          } 
          this.counter++;
        }
      }.runTaskTimer(Enchants.getInstance(), 0L, 20L);
  }
  
  public void setupPlayer(Player player, boolean remove) {
    if (remove) {
      if (player != null && player.isOnline()) {
        player.setWalkSpeed(0.2F);
        player.removeMetadata("naturesWrath", Enchants.getInstance());
      } 
    } else if (player != null && player.isOnline()) {
      player.setWalkSpeed(0.0F);
      player.setMetadata("naturesWrath", new FixedMetadataValue(Enchants.getInstance(), true));
    } 
  }
  
  public void procNaturesWrathOnPlayer(Player player) {
    if (player.getGameMode() == GameMode.CREATIVE || player.getGameMode() == GameMode.CREATIVE)
      return;

    if(!LocUtil.canPvp(player, player.getLocation()))
      return;

    player.getWorld().strikeLightningEffect(player.getLocation());
    player.damage(RandomUtil.getRandInt(10, 12));
    player.playSound(player.getLocation(), Sound.GHAST_SCREAM2, 2.0F, 2.0F);
    player.sendMessage(Enchants.prefix("&c&l* {0} &7You have been struck.", this.enchantName));
    player.getWorld().playEffect(player.getLocation(), Effect.SPELL, 35);
  }
  
  @EventHandler
  public void onJoin(PlayerJoinEvent event) {
    Player player = event.getPlayer();
    if (player.hasMetadata("naturesWrath")) {
      player.removeMetadata("naturesWrath", Enchants.getInstance());
      player.setWalkSpeed(0.2F);
    } 
  }
}


/*
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.2.26
 */