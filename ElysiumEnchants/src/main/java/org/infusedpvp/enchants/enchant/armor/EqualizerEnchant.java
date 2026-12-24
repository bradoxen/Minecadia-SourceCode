package org.infusedpvp.enchants.enchant.armor;

import java.util.UUID;
import java.util.concurrent.TimeUnit;
import net.jodah.expiringmap.ExpiringMap;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.metadata.FixedMetadataValue;
import org.bukkit.plugin.Plugin;
import org.infusedpvp.commons.runnable.RunnableBuilder;
import org.infusedpvp.commons.utils.StringUtil;
import org.infusedpvp.enchants.Enchants;
import org.infusedpvp.enchants.enchant.EnchantInfo;
import org.infusedpvp.enchants.enchant.InfusedEnchant;
import org.infusedpvp.enchants.struct.EqualizerCombo;
import org.infusedpvp.enchants.util.RandomUtil;
import org.infusedpvp.enchants.util.material.MaterialList;

@EnchantInfo(maxLevel = 4, description = "If more than 3 enemies hit you in a short period of time you will receive a reduced amount of incoming damage for a period of time.")
public class EqualizerEnchant extends InfusedEnchant implements Listener {
  private final ExpiringMap<UUID, EqualizerCombo> expireHashMap = ExpiringMap.builder().expiration(5L, TimeUnit.SECONDS).build();
  
  public EqualizerEnchant() {
    super("Equalizer", MaterialList.ARMOR);
    this.stacks = true;
  }
  
  public void applyEquipEffect(Player player, int enchantLevel) {
    player.setMetadata("equalized", new FixedMetadataValue(Enchants.getInstance(), enchantLevel));
  }
  
  public void applyUnequipEffect(Player player, int enchantLevel) {
    player.removeMetadata("equalized", Enchants.getInstance());
  }
  
  @EventHandler
  public void onDamageEvent(EntityDamageByEntityEvent event) {
    if (!(event.getEntity() instanceof Player) || !(event.getDamager() instanceof Player))
      return; 
    Player player = (Player)event.getEntity();
    if (!player.hasMetadata("equalized"))
      return; 
    if (player.hasMetadata("equalizing")) {
      event.setDamage(event.getDamage() - event.getDamage() * 0.15D);
      return;
    } 
    Player attacker = (Player)event.getDamager();
    if (getCombo(player.getUniqueId()) == null) {
      this.expireHashMap.put(player.getUniqueId(), new EqualizerCombo(player.getUniqueId()));
      return;
    } 
    increaseCombo(player.getUniqueId(), attacker.getUniqueId());
    if (getCombo(player.getUniqueId()).getAttackers().size() > 2) {
      if (!RandomUtil.getChance(player.hasMetadata("luckyExtraProcs") ? player.getMetadata("equalized").get(0).asInt() : (0.75D * player.getMetadata("equalized").get(0).asInt())))
        return; 
      player.getNearbyEntities(16.0D, 16.0D, 16.0D).stream().filter(Player.class::isInstance).map(Player.class::cast).forEach(player1 -> player1.sendMessage(Enchants.prefix("&c&l* {0} &7{1} is now odd", this.enchantName, player.getName())));
      player.sendMessage(StringUtil.color(Enchants.prefix("&c&l* {0} &7You are now odd", this.enchantName)));
      player.setMetadata("equalizing", new FixedMetadataValue(Enchants.getInstance(), true));
      RunnableBuilder.bind(() -> {
            player.removeMetadata("equalizing", Enchants.getInstance());
            player.getNearbyEntities(16.0D, 16.0D, 16.0D).stream().filter(Player.class::isInstance).map(Player.class::cast).forEach(player1 -> player1.sendMessage(Enchants.prefix("&c&l* {0} &7{1} is no longer odd", this.enchantName, player.getName())));
            player.sendMessage(StringUtil.color(Enchants.prefix("&c&l* {0} &7You are no longer odd", this.enchantName)));
          }).runSyncLater(20L * player.getMetadata("equalized").get(0).asInt());
    } 
  }
  
  private EqualizerCombo getCombo(UUID uuid) {
    return this.expireHashMap.getOrDefault(uuid, null);
  }
  
  private void increaseCombo(UUID uuid, UUID other) {
    EqualizerCombo combo = getCombo(uuid);
    if (combo == null)
      return; 
    combo.getAttackers().add(other);
  }
}


/*
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.2.26
 */