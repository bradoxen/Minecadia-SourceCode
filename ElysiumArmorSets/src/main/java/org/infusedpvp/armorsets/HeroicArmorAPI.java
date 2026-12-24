package org.infusedpvp.armorsets;

import com.comphenix.protocol.PacketType;
import com.comphenix.protocol.ProtocolLibrary;
import com.comphenix.protocol.events.ListenerPriority;
import com.comphenix.protocol.events.PacketAdapter;
import com.comphenix.protocol.events.PacketContainer;
import com.comphenix.protocol.events.PacketEvent;
import com.massivecraft.factions.zcore.nbtapi.NBTItem;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.server.v1_8_R3.EntityPlayer;
import net.minecraft.server.v1_8_R3.Packet;
import net.minecraft.server.v1_8_R3.PacketPlayOutEntityEquipment;
import net.minecraft.server.v1_8_R3.PacketPlayOutSetSlot;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Color;
import org.bukkit.DyeColor;
import org.bukkit.GameMode;
import org.bukkit.Material;
import org.bukkit.craftbukkit.v1_8_R3.entity.CraftPlayer;
import org.bukkit.craftbukkit.v1_8_R3.inventory.CraftItemStack;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemFlag;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.inventory.meta.LeatherArmorMeta;
import org.bukkit.plugin.Plugin;
import org.bukkit.scheduler.BukkitRunnable;
import org.infusedpvp.armorsets.listeners.HeroicArmorListener;
import org.infusedpvp.armorsets.sets.ArmorSet;
import org.infusedpvp.armorsets.struct.heroic.HeroicArmorColor;
import org.infusedpvp.armorsets.struct.heroic.HeroicArmorType;
import org.infusedpvp.armorsets.struct.heroic.HeroicWeaponType;
import org.infusedpvp.armorsets.struct.heroic.Rainbow;
import org.infusedpvp.armorsets.struct.heroic.RainbowArmorInfo;
import org.infusedpvp.commons.item.ItemBuilder;
import org.infusedpvp.commons.utils.MaterialList;
import org.infusedpvp.commons.utils.MaterialUtil;
import org.infusedpvp.commons.utils.MathUtil;
import org.infusedpvp.commons.utils.PlayerUtils;

public class HeroicArmorAPI {
  private final Rainbow rainbow;
  
  private final Map<Integer, Player> playersById;
  
  private final Map<Player, List<RainbowArmorInfo>> rainbowInfo;
  
  private final ArmorSetPlugin plugin;
  
  public HeroicArmorAPI(ArmorSetPlugin plugin) {
    this.plugin = plugin;
    this.rainbow = new Rainbow();
    this.playersById = new ConcurrentHashMap<>();
    this.rainbowInfo = new ConcurrentHashMap<>();
    Bukkit.getPluginManager().registerEvents(new HeroicArmorListener(), plugin);
    ProtocolLibrary.getProtocolManager().addPacketListener(new PacketAdapter(ArmorSetPlugin.getInstance(), ListenerPriority.LOW, PacketType.Play.Server.ENTITY_EQUIPMENT, PacketType.Play.Server.SET_SLOT, PacketType.Play.Server.WINDOW_ITEMS) {
          public void onPacketSending(PacketEvent event) {
            try {
              Player sender = event.getPlayer();
              PacketContainer packet = event.getPacket();
              PacketType packetType = event.getPacketType();
              if (packetType == PacketType.Play.Server.ENTITY_EQUIPMENT) {
                int slot = packet.getIntegers().read(1);
                if (slot != 0)
                  return; 
                int entityId = packet.getIntegers().read(0);
                if (entityId == sender.getEntityId() && sender.getGameMode() != GameMode.SURVIVAL)
                  return; 
                ItemStack itemStack = packet.getItemModifier().read(0);
                if (itemStack == null || (!HeroicArmorAPI.this.isHeroicHook(itemStack, true) && !HeroicArmorAPI.this.isHeroicWeapon(itemStack, true)))
                  return; 
                HeroicWeaponType weaponType = HeroicWeaponType.fromPossibleType(itemStack.getType());
                if (weaponType == null)
                  return; 
                packet.getItemModifier().write(0, new ItemBuilder(itemStack).enchantments(itemStack.getEnchantments()).type(weaponType.getType()));
              } else if (packetType == PacketType.Play.Server.SET_SLOT) {
                if (event.getPlayer().getGameMode() != GameMode.SURVIVAL)
                  return; 
                ItemStack itemStack = packet.getItemModifier().read(0);
                if (itemStack == null || (!HeroicArmorAPI.this.isHeroicHook(itemStack, true) && !HeroicArmorAPI.this.isHeroicWeapon(itemStack, true)))
                  return; 
                HeroicWeaponType weaponType = HeroicWeaponType.fromPossibleType(itemStack.getType());
                if (weaponType == null)
                  return; 
                int oldDurability = itemStack.getDurability();
                Material type = weaponType.getType(), oldType = itemStack.getType();
                itemStack.setType(type);
                itemStack.addUnsafeEnchantment(Enchantment.DURABILITY, 10);
                itemStack.setDurability((short)MathUtil.scaleBetween(oldDurability, 0, type.getMaxDurability(), 0, oldType.getMaxDurability()));
                ItemMeta itemMeta = itemStack.getItemMeta();
                itemMeta.addItemFlags(ItemFlag.HIDE_ATTRIBUTES);
                itemStack.setItemMeta(itemMeta);
                packet.getItemModifier().write(0, itemStack);
              } 
              if (packetType == PacketType.Play.Server.WINDOW_ITEMS) {
                if (event.getPlayer().getGameMode() != GameMode.SURVIVAL)
                  return; 
                ItemStack[] itemStacks = packet.getItemArrayModifier().read(0);
                if (itemStacks == null)
                  return; 
                for (int i = 0; i < itemStacks.length; i++) {
                  ItemStack itemStack = itemStacks[i];
                  if (itemStack != null && (HeroicArmorAPI.this.isHeroicHook(itemStack, true) || HeroicArmorAPI.this.isHeroicWeapon(itemStack, true))) {
                    HeroicWeaponType weaponType = HeroicWeaponType.fromPossibleType(itemStack.getType());
                    if (weaponType != null) {
                      int oldDurability = itemStack.getDurability();
                      Material type = weaponType.getType(), oldType = itemStack.getType();
                      itemStack.setType(type);
                      itemStack.addUnsafeEnchantment(Enchantment.DURABILITY, 10);
                      itemStack.setDurability((short)MathUtil.scaleBetween(oldDurability, 0, type.getMaxDurability(), 0, oldType.getMaxDurability()));
                      ItemMeta itemMeta = itemStack.getItemMeta();
                      itemMeta.addItemFlags(ItemFlag.HIDE_ATTRIBUTES);
                      itemStack.setItemMeta(itemMeta);
                      itemStacks[i] = itemStack;
                    } 
                  } 
                } 
                packet.getItemArrayModifier().write(0, itemStacks);
              } 
            } catch (Throwable $ex) {
              throw $ex;
            } 
          }
        });
    new BukkitRunnable() {
        public void run() {
          if (HeroicArmorAPI.this.rainbowInfo.isEmpty())
            return; 
          HeroicArmorAPI.this.rainbow.update(1);
          Map<HeroicArmorType, Color> colors = new HashMap<>();
          for (HeroicArmorType heroicArmorType : HeroicArmorType.values())
            colors.put(heroicArmorType, HeroicArmorAPI.this.rainbow.getColorAtPercentDecimal(heroicArmorType.getRainbowPercent())); 
          synchronized (HeroicArmorAPI.this.rainbowInfo) {
            Iterator<Map.Entry<Player, List<RainbowArmorInfo>>> it = HeroicArmorAPI.this.rainbowInfo.entrySet().iterator();
            while (it.hasNext()) {
              Map.Entry<Player, List<RainbowArmorInfo>> entry = it.next();
              Player player = entry.getKey();
              if (player == null || !player.isOnline() || player.isDead()) {
                it.remove();
                continue;
              } 
              if (player.hasMetadata("invis") || player.hasMetadata("vanish"))
                continue; 
              for (RainbowArmorInfo rainbowArmorInfo : entry.getValue()) {
                Color color = colors.get(rainbowArmorInfo.getArmorType());
                if (color != null) {
                  rainbowArmorInfo.update(color);
                  HeroicArmorAPI.this.sendArmorUpdate(player, rainbowArmorInfo.getItemStack(), rainbowArmorInfo.getArmorType());
                } 
              } 
            } 
          } 
        }
      }.runTaskTimerAsynchronously(ArmorSetPlugin.getInstance(), 200L, 2L);
  }
  
  private void sendArmorUpdate(Player player, ItemStack itemStack, HeroicArmorType armorType) {
    int armorSlot = getArmorSlotOfType(armorType);
    if (armorSlot == -1)
      return; 
    updateForPlayer(player, armorSlot, itemStack);
    for (Player nearbyPlayer : PlayerUtils.getNearbyPlayers(player.getLocation(), 24.0D, 24.0D, 24.0D)) {
      if (player == nearbyPlayer)
        continue; 
      updateForOnline(nearbyPlayer, player, armorSlot, itemStack);
    } 
  }
  
  private void updateForOnline(Player observer, Player other, int slot, ItemStack content) {
    PacketPlayOutEntityEquipment entityEquipment = new PacketPlayOutEntityEquipment(
        other.getEntityId(), slot, CraftItemStack.asNMSCopy(content));
    (((CraftPlayer)observer).getHandle()).playerConnection.sendPacket(entityEquipment);
  }
  
  private void updateForPlayer(Player player, int armorSlot, ItemStack content) {
    EntityPlayer craft = ((CraftPlayer)player).getHandle();
    int inventorySlot = convertToInventorySlot(armorSlot);
    PacketPlayOutSetSlot slotPacket = new PacketPlayOutSetSlot(craft.defaultContainer.windowId, inventorySlot, 
        CraftItemStack.asNMSCopy(content));
    craft.playerConnection.sendPacket(slotPacket);
  }
  
  private int getArmorSlotOfType(HeroicArmorType armorType) {
    switch (armorType) {
      case HELMET:
        return 5;
      case CHESTPLATE:
        return 4;
      case LEGGINGS:
        return 3;
      case BOOTS:
        return 2;
    } 
    return -1;
  }
  
  private int convertToInventorySlot(int entityEquipmentSlot) {
    switch (entityEquipmentSlot) {
      case 5:
        return 5;
      case 4:
        return 6;
      case 3:
        return 7;
      case 2:
        return 8;
    } 
    return -1;
  }
  
  public boolean isHeroicArmor(ItemStack itemStack) {
    if (itemStack == null || itemStack.getType() == Material.AIR)
      return false; 
    NBTItem item = new NBTItem(itemStack);
    return (MaterialList.ARMOR.hasMaterial(item.getItem().getType()) && item.getBoolean("heroic"));
  }
  
  public boolean isHeroicWeapon(ItemStack itemStack) {
    if (itemStack == null || itemStack.getType() == Material.AIR)
      return false; 
    NBTItem item = new NBTItem(itemStack);
    return (MaterialList.WEAPONS.hasMaterial(item.getItem().getType()) && item.getBoolean("heroic"));
  }
  
  public boolean isHeroicWeapon(ItemStack itemStack, boolean starItem) {
    if (itemStack == null || itemStack.getType() == Material.AIR)
      return false; 
    NBTItem item = new NBTItem(itemStack);
    return (MaterialList.WEAPONS.hasMaterial(item.getItem().getType()) && item.getBoolean("heroic") && !item.hasKey("starType"));
  }
  
  public boolean isHeroicHook(ItemStack itemStack) {
    if (itemStack == null || itemStack.getType() == Material.AIR)
      return false; 
    NBTItem item = new NBTItem(itemStack);
    return item.hasKey("heroicHook");
  }
  
  public boolean isHeroicHook(ItemStack itemStack, boolean starItem) {
    if (itemStack == null || itemStack.getType() == Material.AIR)
      return false; 
    NBTItem item = new NBTItem(itemStack);
    return (item.hasKey("heroicHook") && !item.hasKey("starType"));
  }
  
  public boolean isRainbowArmor(ItemStack itemStack) {
    if (itemStack == null || itemStack.getType() == Material.AIR)
      return false; 
    NBTItem item = new NBTItem(itemStack);
    return (MaterialList.ARMOR.hasMaterial(itemStack.getType()) && item.getBoolean("rainbow"));
  }
  
  public boolean isUpgrade(ItemStack itemStack) {
    if (itemStack == null || itemStack.getType() == Material.AIR)
      return false; 
    NBTItem item = new NBTItem(itemStack);
    return (item.getItem().getType() != Material.AIR && item.hasKey("heroicUpgrade"));
  }
  
  public boolean isNormalUpgrade(ItemStack itemStack) {
    if (itemStack == null || itemStack.getType() == Material.AIR)
      return false; 
    NBTItem item = new NBTItem(itemStack);
    return (item.getItem().getType() != Material.AIR && item.hasKey("heroicUpgrade") && !item.hasKey("armorSet"));
  }
  
  public boolean isRainbowUpgrade(ItemStack itemStack) {
    if (itemStack == null || itemStack.getType() == Material.AIR)
      return false; 
    NBTItem item = new NBTItem(itemStack);
    return (item.getItem().getType() != Material.AIR && item.hasKey("heroicUpgrade") && item.getBoolean("rainbowUpgrade"));
  }
  
  public boolean isArmorSetUpgrade(ItemStack itemStack) {
    if (itemStack == null || itemStack.getType() == Material.AIR)
      return false; 
    NBTItem item = new NBTItem(itemStack);
    return (item.getItem().getType() != Material.AIR && item.hasKey("heroicUpgrade") && item.hasKey("armorSet"));
  }
  
  public boolean isHookUpgrade(ItemStack itemStack) {
    if (itemStack == null || itemStack.getType() == Material.AIR)
      return false; 
    NBTItem item = new NBTItem(itemStack);
    return (item.getItem().getType() != Material.AIR && item.hasKey("hookUpgrade"));
  }
  
  public int getChance(ItemStack itemStack) {
    if (itemStack == null || itemStack.getType() == Material.AIR)
      return 0; 
    NBTItem item = new NBTItem(itemStack);
    if (isNormalUpgrade(itemStack))
      return item.getInteger("chance"); 
    if (isArmorSetUpgrade(itemStack) || isRainbowUpgrade(itemStack))
      return item.getInteger("chance"); 
    if (isHookUpgrade(itemStack))
      return item.getInteger("chance"); 
    return 100;
  }
  
  public ItemStack getNormalUpgrade() {
    return getNormalUpgrade(100, false);
  }
  
  public ItemStack getNormalUpgrade(int chance, boolean forArmor) {
    NBTItem item = new NBTItem(new ItemBuilder(Material.INK_SACK, DyeColor.RED.getDyeData()).name("&6&lHeroic Upgrade (&e" + chance + "%&6&l)").lore(" ", "&7Apply this to any non-specialty", "&7" + (forArmor ? "Armor Piece" : "Weapon") + " to imbue it with Heroic power.", " ").glow());
    item.setBoolean("heroicUpgrade", true);
    item.setInteger("chance", chance);
    if (forArmor)
      item.setString("armorUpgrade", "yessir"); 
    return item.getItem();
  }
  
  public ItemStack getHookUpgrade(int chance) {
    NBTItem item = new NBTItem(new ItemBuilder(Material.FIREBALL).name("&6&lHeroic (&b&lDiamond Hook&6&l) Upgrade (&e" + chance + "%&6&l)").lore("", "&7Apply this to &b&lDiamond Hook", "&7to imbue it with Heroic power.", ""));
    item.setBoolean("hookUpgrade", true);
    item.setInteger("chance", chance);
    return item.getItem();
  }
  
  public ItemStack getHookUpgrade() {
    return getHookUpgrade(100);
  }
  
  public ItemStack getRainbowUpgrade() {
    return getRainbowUpgrade(100);
  }
  
  public ItemStack getRainbowUpgrade(int chance) {
    NBTItem item = new NBTItem(new ItemBuilder(Material.INK_SACK, DyeColor.RED.getDyeData()).name("&6&lHeroic (&c&lR&6&la&e&li&a&ln&b&lb&d&lo&5&lw&6&l) Upgrade").lore(" ", "&7Apply this to &7&nany&r&7 armor piece", "&7for a &e" + chance + "% &7chance to imbue it with the", "&7power of Heroic Armor and a", "&7special Rainbow ability.", " ").glow());
    item.setBoolean("heroicUpgrade", true);
    item.setBoolean("rainbowUpgrade", true);
    item.setInteger("chance", chance);
    return item.getItem();
  }
  
  public ItemStack getArmorSetUpgrade(ArmorSet armorSet) {
    return getArmorSetUpgrade(armorSet, 100, false);
  }
  
  public ItemStack getArmorSetUpgrade(ArmorSet armorSet, int chance, boolean forArmor) {
    NBTItem item = new NBTItem(new ItemBuilder(Material.INK_SACK, DyeColor.RED.getDyeData()).name("&6&lHeroic (" + armorSet.getDisplayName() + "&6&l) Upgrade").lore(" ", "&7Apply this to any " + armorSet.getDisplayName() + " &7" + (forArmor ? "Armor Piece" : "Weapon"), "&7for a &e" + chance + "% &7chance to imbue it", "&7with the power of Heroic Armor.", " ").glow());
    item.setBoolean("heroicUpgrade", true);
    item.setString("armorSet", armorSet.getInternalName());
    item.setInteger("chance", chance);
    if (forArmor)
      item.setString("armorUpgrade", "yessir"); 
    return item.getItem();
  }
  
  public ItemStack makeHookHeroic(ItemStack item) {
    ItemBuilder builder = new ItemBuilder(item);
    builder.lore("&6This weapon is stronger than diamond.");
    NBTItem item2 = new NBTItem(item);
    item2.setBoolean("heroicHook", true);
    return item2.getItem();
  }
  
  public ItemStack makeHeroic(ItemStack itemStack) {
    if (MaterialUtil.isWeapon(itemStack.getType())) {
      HeroicWeaponType weaponType = HeroicWeaponType.fromPossibleType(itemStack.getType());
      if (weaponType == null)
        return itemStack; 
      HeroicArmorColor armorColor = getArmorColor(itemStack);
      if (armorColor == null)
        return itemStack; 
      ItemMeta itemMeta = itemStack.getItemMeta();
      List<String> lore = itemMeta.getLore();
      lore.add(armorColor.getChatColor() + "This weapon is stronger than diamond.");
      itemMeta.setLore(lore);
      itemStack.setItemMeta(itemMeta);
      NBTItem item = new NBTItem(itemStack);
      item.setBoolean("heroic", true);
      return item.getItem();
    } 
    if (MaterialUtil.isArmor(itemStack.getType())) {
      HeroicArmorType armorType = HeroicArmorType.fromPossibleType(itemStack.getType());
      if (armorType == null)
        return itemStack; 
      HeroicArmorColor armorColor = getArmorColor(itemStack);
      if (armorColor == null)
        return itemStack; 
      itemStack.setType(armorType.getLeatherType());
      ItemMeta itemMeta = itemStack.getItemMeta();
      ((LeatherArmorMeta)itemMeta).setColor(armorColor.getArmorColor());
      List<String> lore = itemMeta.getLore();
      lore.add(armorColor.getChatColor() + "This armor is stronger than diamond.");
      itemMeta.setLore(lore);
      itemStack.setItemMeta(itemMeta);
      NBTItem item = new NBTItem(itemStack);
      item.setBoolean("heroic", true);
      return item.getItem();
    } 
    return itemStack;
  }
  
  public HeroicArmorColor getArmorColor(ItemStack itemStack) {
    ItemMeta itemMeta = itemStack.getItemMeta();
    if (itemMeta == null || !itemMeta.hasDisplayName())
      return HeroicArmorColor.DARK_RED; 
    boolean darkGray = true;
    String displayName = itemStack.getItemMeta().getDisplayName().replace('§', '&');
    for (int index = 0; index < displayName.length(); index++) {
      char section = displayName.charAt(index);
      if (section == '&' && index < displayName.length() - 1) {
        char c = displayName.charAt(index + 1);
        ChatColor color = ChatColor.getByChar(c);
        if (color == ChatColor.DARK_GRAY) {
          darkGray = true;
        } else if (color != null) {
          return HeroicArmorColor.fromChatColor(color);
        } 
      } 
    } 
    return darkGray ? HeroicArmorColor.DARK_GRAY : HeroicArmorColor.RED;
  }
  
  public void addRainbowInfo(Player player, ItemStack itemStack) {
    NBTItem item = new NBTItem(itemStack);
    if (MaterialList.HELMET.hasMaterial(itemStack.getType()) && item.hasKey("attachedMask"))
      return; 
    List<RainbowArmorInfo> armorInfo = this.rainbowInfo.computeIfAbsent(player, p -> new ArrayList());
    armorInfo.add(new RainbowArmorInfo(player, HeroicArmorType.fromType(itemStack.getType()), itemStack));
  }
  
  public void removeRainbowInfo(Player player, ItemStack itemStack) {
    List<RainbowArmorInfo> armorInfo = this.rainbowInfo.computeIfAbsent(player, p -> new ArrayList());
    HeroicArmorType armorType = HeroicArmorType.fromType(itemStack.getType());
    armorInfo.removeIf(info -> (info.getArmorType() == armorType));
    if (armorInfo.isEmpty())
      this.rainbowInfo.remove(player); 
  }
  
  public Rainbow getRainbow() {
    return this.rainbow;
  }
  
  public Map<Integer, Player> getPlayersById() {
    return this.playersById;
  }
  
  public Map<Player, List<RainbowArmorInfo>> getRainbowInfo() {
    return this.rainbowInfo;
  }
}


/*
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.2.26
 */