package org.infusedpvp.armorsets.sets.types;

import com.massivecraft.factions.zcore.nbtapi.NBTItem;
import java.util.Optional;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.metadata.FixedMetadataValue;
import org.bukkit.plugin.Plugin;
import org.infusedpvp.armorsets.ArmorSetPlugin;
import org.infusedpvp.armorsets.configuration.DefaultConfig;
import org.infusedpvp.armorsets.sets.ArmorSet;
import org.infusedpvp.armorsets.sets.FounderShard;
import org.infusedpvp.armorsets.struct.ArmorCrystal;
import org.infusedpvp.armorsets.struct.ArmorPiece;
import org.infusedpvp.commons.item.ItemBuilder;
import org.infusedpvp.commons.utils.Cooldown;
import org.infusedpvp.commons.utils.FactionUtil;
import org.infusedpvp.commons.utils.LocUtil;
import org.infusedpvp.commons.utils.RandomUtil;
import org.infusedpvp.commons.utils.StringUtil;
import org.infusedpvp.features.FeatureManager;
import org.infusedpvp.features.types.staritems.StarItemFeature;

@ArmorCrystal(name = "Phantom", lore = {""}, outgoing = 5.0D, incoming = 0.0D)
public class PirateSet extends ArmorSet {
  public PirateSet(DefaultConfig defaultConfig) {
    super("Pirate", "&c&lPirate", ChatColor.RED, new ItemBuilder(Material.FLINT_AND_STEEL), defaultConfig.getArmorOutgoing("pirate"), defaultConfig.getArmorIncoming("pirate"), 0.0D, 0.0D);
  }
  
  public ItemStack buildArmor(ArmorPiece armorPiece) {
    if (armorPiece == ArmorPiece.AXE || armorPiece == ArmorPiece.BOW)
      return null; 
    if (armorPiece == ArmorPiece.SWORD)
      return addNBT(new ItemBuilder(armorPiece.getDefaultMaterial()).enchantment(Enchantment.DAMAGE_ALL, 5).enchantment(Enchantment.DURABILITY, 3).name(getPieceName(armorPiece)).lore("", "&c&lEffects:", "&f • Have a 15% chance to negate Holy White Scrolls.", ""), getInternalName());
    return addNBT(new ItemBuilder(armorPiece.getDefaultMaterial()).enchantment(Enchantment.PROTECTION_ENVIRONMENTAL, 4).enchantment(Enchantment.DURABILITY, 3).name(StringUtil.color(getPieceName(armorPiece))).lore(" ", "&7&oOne of the most deadly set for", "&7&othose who are aggressive damage", "&7&odealers!", "", "&c&lEffects:", "&f • Deal an extra 20% damage to all enemies.", "&f • Look cool with a neat fire effect.", "", "&c&lAbility:",
            "&fWhile wearing this set, you can become", "&fa Phoenix and go up to full health!", ""), getInternalName());
  }
  
  public void onEquip(Player player) {
    player.setMetadata("piratePhoenix", new FixedMetadataValue(ArmorSetPlugin.getInstance(), true));
  }
  
  public void onUnEquip(Player player) {
    player.removeMetadata("piratePhoenix", ArmorSetPlugin.getInstance());
  }
  
  public String getPieceName(ArmorPiece armorPiece) {
    switch (armorPiece) {
      case HELMET:
        return "&8» &c&lPirate Cap &8«";
      case CHESTPLATE:
        return "&8» &c&lPirate Coat &8«";
      case LEGGINGS:
        return "&8» &c&lPirate Pantaloons &8«";
      case BOOTS:
        return "&8» &c&lPirate Boots &8«";
      case SWORD:
        return "&8» &c&lPirate Scythe &8«";
    } 
    return super.getPieceName(armorPiece);
  }
  
  @EventHandler(priority = EventPriority.NORMAL)
  public void onPreDeath(EntityDamageByEntityEvent event) {
    if (!(event.getEntity() instanceof Player))
      return; 
    Player player = (Player)event.getEntity();
    boolean phoenix = (player.hasMetadata("piratePhoenix") && RandomUtil.getChance(50.0D));
    if (!phoenix)
      return; 
    Cooldown cooldown = getAbilityCooldowns().get(player.getUniqueId());
    if (cooldown != null && !cooldown.isOver())
      return; 
    double finalDamage = player.getHealth() - event.getFinalDamage();
    if (finalDamage <= 0.0D) {
      Optional<Player> hasKingslayer = player.getNearbyEntities(32.0D, 32.0D, 32.0D).stream()
        .filter(Player.class::isInstance)
        .map(Player.class::cast)
        .filter(player1 -> LocUtil.canPvp(player1, player1.getLocation()))
        .filter(player1 -> !FactionUtil.isAlly(player1, player))
        .filter(player1 -> player1.hasMetadata("kingslayer"))
        .findAny();
      getAbilityCooldowns().put(player.getUniqueId(), new Cooldown(RandomUtil.getRandInt(180, 210)));
      if (!FounderShard.hasFounderShardEquipped(player) && hasKingslayer.isPresent()) {
        sendAbilityMessage(player, "&c&lPirate Phoenix", "{0} &cFailed &7due to {1} &4&lKingslayer Mask&7.", player.getName(), hasKingslayer.get().getName());
        return;
      } 
      EntityDamageEvent lastDamageCause = player.getLastDamageCause();
      if (lastDamageCause instanceof EntityDamageByEntityEvent) {
        EntityDamageByEntityEvent entityDamageEvent = (EntityDamageByEntityEvent)lastDamageCause;
        if (entityDamageEvent.getDamager() instanceof Player) {
          Player damager = (Player)entityDamageEvent.getDamager();
          ItemStack itemStack = damager.getEquipment().getItemInHand();
          boolean crimsonMask = (damager.hasMetadata("crimson_phoenix") && RandomUtil.getChance(25.0D));
          boolean roverSword = (itemStack != null && itemStack.getType() != Material.AIR && new NBTItem(itemStack).getString("armorSet").equalsIgnoreCase("rover") && damager.hasMetadata("rover_set"));
          boolean amethystSet = damager.hasMetadata("soulReaper");
          boolean gravityBalloon = (damager.hasMetadata("gravityBalloon") && RandomUtil.getChance(25.0D));
          if (gravityBalloon) {
            player.sendMessage(FeatureManager.getInstance().getByClass(StarItemFeature.class).prefix("&cDue to {0}'s &9&lGravity &7Balloon&c, Your phoenix was blocked.", damager.getName()));
            return;
          } 
          if (crimsonMask) {
            player.sendMessage(FeatureManager.getInstance().getByClass(StarItemFeature.class).prefix("&cDue to {0}'s &d&lGalaxy Mask&c, Your phoenix was blocked.", damager.getName()));
            return;
          } 
          if (roverSword) {
            player.sendMessage(FeatureManager.getInstance().getByClass(StarItemFeature.class).prefix("&cDue to {0}'s &f&lRover Weapon&c, Your phoenix was blocked.", damager.getName()));
            return;
          } 
          if (amethystSet) {
            player.sendMessage(FeatureManager.getInstance().getByClass(StarItemFeature.class).prefix("&cDue to {0}'s &8&lSoul Reaper&c, Your phoenix was blocked.", damager.getName()));
            return;
          } 
        } 
      } 
      event.setCancelled(true);
      player.setHealth(player.getMaxHealth());
      sendAbilityMessage(player, "&c&lPirate Phoenix", "{0}", player.getName());
    } 
  }
}


/*
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.2.26
 */