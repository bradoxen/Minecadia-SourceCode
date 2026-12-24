package org.infusedpvp.armorsets.sets.types.nextmap.sets;

import com.massivecraft.factions.zcore.nbtapi.NBTItem;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.inventory.ItemStack;
import org.infusedpvp.armorsets.ArmorSetPlugin;
import org.infusedpvp.armorsets.struct.ArmorCrystal;
import org.infusedpvp.armorsets.struct.ArmorPiece;
import org.infusedpvp.commons.item.ItemBuilder;
import org.infusedpvp.commons.utils.Cooldown;
import org.infusedpvp.commons.utils.StringUtil;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

@ArmorCrystal
public abstract class ArmorSet implements Listener {
  private final String internalName;
  
  private final double outgoing;
  
  private final double incoming;
  
  private final double weaponBonus;
  
  private final double weaponIncoming;
  
  private final ChatColor setColor;
  
  private final ArmorCrystal crystal;
  
  private final ItemStack material;
  
  private final Map<UUID, Cooldown> abilityCooldowns;
  
  protected String displayName;
  
  public String getInternalName() {
    return this.internalName;
  }
  
  public double getOutgoing() {
    return this.outgoing;
  }
  
  public double getIncoming() {
    return this.incoming;
  }
  
  public double getWeaponBonus() {
    return this.weaponBonus;
  }
  
  public double getWeaponIncoming() {
    return this.weaponIncoming;
  }
  
  public ChatColor getSetColor() {
    return this.setColor;
  }
  
  public ArmorCrystal getCrystal() {
    return this.crystal;
  }
  
  public ItemStack getMaterial() {
    return this.material;
  }
  
  public Map<UUID, Cooldown> getAbilityCooldowns() {
    return this.abilityCooldowns;
  }
  
  public String getDisplayName() {
    return this.displayName;
  }
  
  public ArmorSet(String internalName, String displayName, ChatColor setColor, ItemStack displayItem, double outgoing, double incoming, double weaponBonus, double weaponIncoming) {
    this.material = displayItem;
    this.internalName = internalName;
    this.displayName = displayName;
    this.outgoing = outgoing;
    this.incoming = incoming;
    this.weaponBonus = weaponBonus;
    this.weaponIncoming = weaponIncoming;
    this.setColor = setColor;
    this.crystal = getClass().getAnnotation(ArmorCrystal.class);
    Bukkit.getPluginManager().registerEvents(this, ArmorSetPlugin.getInstance());
    this.abilityCooldowns = new HashMap<>();
  }
  
  public String armorEquipMessage() {
    return ArmorSetPlugin.getPrefix("&7You have equipped the " + getDisplayName() + " &7armor set!", false);
  }
  
  public ItemStack getDisplayMaterial() {
    return this.material;
  }
  
  public String armorUnequipMessage() {
    return ArmorSetPlugin.getPrefix("&7You have un-equipped the " + getDisplayName() + " &7armor set!", false);
  }
  
  public ItemStack addNBT(ItemStack is, String internalName) {
    NBTItem item = new NBTItem(is);
    item.setString("armorSet", internalName.toLowerCase());
    return item.getItem();
  }
  
  public ItemStack makeHeroic(ArmorPiece piece) {
    ItemStack piece1 = buildArmor(piece);
    if (piece1 == null)
      return piece1; 
    return ArmorSetPlugin.getInstance().getApi().makeHeroic(piece1);
  }
  
  public boolean isWearingPiece(ItemStack item) {
    if (item == null || item.getType().equals(Material.AIR))
      return false; 
    String set = new NBTItem(item).getString("armorSet");
    return (set != null && set.equalsIgnoreCase(this.internalName));
  }
  
  public boolean hasFullArmor(Player player) {
    for (ItemStack item : player.getInventory().getArmorContents()) {
      if (item == null || item.getType() == Material.AIR)
        return false; 
      if (!isWearingPiece(item))
        return false; 
    } 
    return true;
  }
  
  public String getPieceName(ArmorPiece armorPiece) {
    switch (armorPiece) {
      case HELMET:
        return "Helmet";
      case CHESTPLATE:
        return "Chestplate";
      case LEGGINGS:
        return "Leggings";
      case BOOTS:
        return "Boots";
      case SWORD:
        return "Sword";
      case AXE:
        return "Axe";
      case BOW:
        return "Bow";
    } 
    return "";
  }
  
  public boolean hasWeapon(Player player) {
    ItemStack item = player.getItemInHand();
    if (item == null || item.getType() == Material.AIR)
      return false; 
    if (DiamondHook.isHook(item) && DiamondHook.getFromHook(item) != null) {
      org.infusedpvp.armorsets.sets.ArmorSet armorSet = DiamondHook.getFromHook(item);
      return (ArmorSetPlugin.getInstance().getArmorSetRegistry().getActiveSet(player) != null && ArmorSetPlugin.getInstance().getArmorSetRegistry().getActiveSet(player) == armorSet);
    } 
    return isWearingPiece(item);
  }
  
  public ItemStack getRedeemItem(boolean heroic) {
    ItemBuilder builder = new ItemBuilder(Material.CHEST).name(getDisplayName() + " &7Crate").lore("", "&7Left click this crate to", "&7preview this armor set.", "", "&7Right click this crate to", "&7receive the &a" + getInternalName() + " &7armor set.");
    NBTItem item = new NBTItem(builder);
    item.setString("armorSet", getInternalName());
    item.setBoolean("redeemItem", true);
    if (heroic)
      item.setBoolean("heroicRedeem", true); 
    return item.getItem();
  }
  
  public ItemStack getRandomItem(boolean heroic) {
    ItemBuilder builder = new ItemBuilder(Material.CHEST).name(getDisplayName() + " &7Crate").lore("", "&7Left click this crate to", "&7preview this armor set.", "", "&7Right click this crate to", "&7receive a random piece of the &a" + getInternalName() + " &7armor set.");
    NBTItem item = new NBTItem(builder);
    item.setString("armorSet", getInternalName());
    item.setBoolean("randomItem", true);
    if (heroic)
      item.setBoolean("heroicRandom", true); 
    return item.getItem();
  }
  
  public ItemStack getRandomPiece() {
    ItemStack itemStack = buildArmor(ArmorPiece.random());
    if (itemStack != null)
      return itemStack; 
    return getRandomPiece();
  }
  
  public ItemStack getRandomWeapon() {
    ArmorPiece piece = ArmorPiece.SWORD;
    if (buildArmor(piece) == null) {
      piece = ArmorPiece.AXE;
      if (buildArmor(piece) == null)
        piece = ArmorPiece.BOW; 
    } 
    return buildArmor(piece);
  }
  
  public void sendAbilityMessage(LivingEntity entity, String ability, String message, Object... arguments) {
    String finalMessage = ArmorSetPlugin.getPrefix(StringUtil.colorFormat(getSetColor() + "&l* " + ability + " &7" + message, arguments), false);
    entity.getNearbyEntities(32.0D, 32.0D, 32.0D).stream().filter(Player.class::isInstance).map(Player.class::cast).forEach(player -> player.sendMessage(finalMessage));
    entity.sendMessage(finalMessage);
  }
  
  public void onAttack(Player armorHolder, LivingEntity attacked, EntityDamageByEntityEvent event) {}
  
  public void onAttackWithWeapon(Player armorHolder, LivingEntity attacked, EntityDamageByEntityEvent event) {}
  
  public void onProjectile(Player armorHolder, LivingEntity shot, EntityDamageByEntityEvent event) {}
  
  public void onDamaged(Player armorHolder, LivingEntity damager, EntityDamageByEntityEvent event) {}
  
  public void onDefenseWithWeapon(Player armorHolder, LivingEntity damager, EntityDamageByEntityEvent event) {}
  
  public void onEquip(Player player) {}
  
  public void onUnEquip(Player player) {}
  
  public abstract ItemStack buildArmor(ArmorPiece paramArmorPiece);
}


/*
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.2.26
 */