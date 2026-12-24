package org.infusedpvp.armorsets.sets.types.expedition.sets.types.nextmap.sets.types;

import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.metadata.FixedMetadataValue;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.util.Vector;
import org.infusedpvp.armorsets.ArmorSetPlugin;
import org.infusedpvp.armorsets.configuration.DefaultConfig;
import org.infusedpvp.armorsets.sets.types.expedition.sets.types.nextmap.sets.ArmorSet;
import org.infusedpvp.armorsets.struct.ArmorCrystal;
import org.infusedpvp.armorsets.struct.ArmorPiece;
import org.infusedpvp.commons.item.ItemBuilder;
import org.infusedpvp.commons.utils.Cooldown;
import org.infusedpvp.commons.utils.RandomUtil;
import org.infusedpvp.commons.utils.StringUtil;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

@ArmorCrystal(name = "Rogue", lore = {""}, outgoing = 0.0D, incoming = 0.0D, abilityChance = 0.0D)
public class RogueSet extends ArmorSet {
  private final String display;
  
  private final Map<UUID, Cooldown> cooldowns;
  
  public String getDisplay() {
    return this.display;
  }
  
  public Map<UUID, Cooldown> getCooldowns() {
    return this.cooldowns;
  }
  
  public RogueSet(DefaultConfig defaultConfig) {
    super("Rogue", "&8&lRogue", ChatColor.DARK_GRAY, new ItemBuilder(Material.STONE_SWORD), defaultConfig.getArmorOutgoing("rogue"), defaultConfig.getArmorIncoming("rogue"), 0.0D, 0.0D);
    this.cooldowns = new HashMap<>();
    this.display = StringUtil.color("&8» &8&lRogue {0} &8«");
  }
  
  public ItemStack buildArmor(ArmorPiece armorPiece) {
    if (armorPiece == ArmorPiece.AXE || armorPiece == ArmorPiece.BOW || armorPiece == ArmorPiece.SWORD)
      return null; 
    Material material = Material.getMaterial("CHAINMAIL_" + armorPiece.name());
    if (material == null)
      return null; 
    return addNBT(new ItemBuilder(material).enchantment(Enchantment.PROTECTION_ENVIRONMENTAL, 4).enchantment(Enchantment.DURABILITY, 3).name(StringUtil.format(this.display, getPieceName(armorPiece))).lore("", "&8&lEffects:", " &f• Permanent Speed IV effect.", " &f• Permanent Resistance I effect.", " &f• Increased Execute proc chance.", " &f• Backstab an enemy with a stone sword", "    &fdeal major damage.", "", "&7This armor acts like diamond armor"), getInternalName());
  }
  
  public String getPieceName(ArmorPiece armorPiece) {
    switch (armorPiece) {
      case HELMET:
        return "Hat";
      case CHESTPLATE:
        return "Robe";
      case LEGGINGS:
        return "Trousers";
      case BOOTS:
        return "Boots";
    } 
    return super.getPieceName(armorPiece);
  }
  
  public void onEquip(Player player) {
    player.setMetadata("rogueArmorSet", new FixedMetadataValue(ArmorSetPlugin.getInstance(), true));
    player.addPotionEffect(new PotionEffect(PotionEffectType.SPEED, Integer.MAX_VALUE, 3), true);
    player.addPotionEffect(new PotionEffect(PotionEffectType.DAMAGE_RESISTANCE, Integer.MAX_VALUE, 0), true);
  }
  
  public void onUnEquip(Player player) {
    player.removePotionEffect(PotionEffectType.SPEED);
    player.removePotionEffect(PotionEffectType.DAMAGE_RESISTANCE);
    player.removeMetadata("rogueArmorSet", ArmorSetPlugin.getInstance());
    this.cooldowns.remove(player.getUniqueId());
  }
  
  public void onAttack(Player armorHolder, LivingEntity attacked, EntityDamageByEntityEvent event) {
    if (!(attacked instanceof Player))
      return; 
    ItemStack itemStack = armorHolder.getItemInHand();
    if (itemStack == null || itemStack.getType() != Material.STONE_SWORD)
      return; 
    Cooldown cooldown = getAbilityCooldowns().get(armorHolder.getUniqueId());
    if (cooldown != null && !cooldown.isOver())
      return; 
    Player damaged = (Player)attacked;
    Vector c = damaged.getEyeLocation().toVector().subtract(armorHolder.getEyeLocation().toVector());
    Vector d = damaged.getEyeLocation().getDirection();
    double delta = c.dot(d);
    if (delta > 0.0D) {
      this.cooldowns.put(armorHolder.getUniqueId(), new Cooldown(RandomUtil.getRandInt(10, 15)));
      getAbilityCooldowns().put(armorHolder.getUniqueId(), new Cooldown(RandomUtil.getRandInt(10, 15)));
      armorHolder.setItemInHand(null);
      armorHolder.updateInventory();
      armorHolder.getWorld().playSound(armorHolder.getLocation(), Sound.ITEM_BREAK, 1.0F, 1.0F);
      armorHolder.sendMessage(ArmorSetPlugin.getPrefix(StringUtil.format("&7You have back-stabbed &c{0}&7!", damaged.getName()), false));
      damaged.sendMessage(ArmorSetPlugin.getPrefix(StringUtil.format("&7You have been back-stabbed by &c{0}&7!", armorHolder.getName()), false));
      event.setCancelled(true);
      damaged.damage(0.0D);
      damaged.setHealth(Math.max(2.0D, damaged.getHealth() - RandomUtil.getRandDouble(10.0D, 16.0D)));
    } 
  }
}


/*
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.2.26
 */