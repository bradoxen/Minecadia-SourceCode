package org.infusedpvp.inventorypets.items;

import com.massivecraft.factions.zcore.nbtapi.NBTItem;
import java.util.List;
import java.util.stream.Collectors;
import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.infusedpvp.commons.item.ItemBuilder;
import org.infusedpvp.commons.utils.StringUtil;
import org.infusedpvp.inventorypets.PetsPlugin;
import org.infusedpvp.inventorypets.struct.PetBuilder;

public class PetSocket {
  public static ItemStack build() {
    ItemBuilder builder = new ItemBuilder(Material.TRIPWIRE_HOOK);
    builder.name("&8» &a&lPet Socket &8«");
    builder.lore("", "&fApply this socket to any piece of armor.", "&fOnce attached, you gain the ability to add", "&fany &e&lPASSIVE &fpet to that armor piece.", "", "&7&oPlace this on any armor piece to attach it.", "");
    NBTItem item = new NBTItem(builder);
    item.setString("petSocket", "yes");
    return item.getItem();
  }
  
  public static boolean hasSocketEquipped(ItemStack is) {
    return (is != null && is.getType() != Material.AIR && new NBTItem(is).hasKey("socketEquipped"));
  }
  
  public static ItemStack applyPetToSocket(ItemStack is, PetBuilder pet) {
    ItemBuilder builder = new ItemBuilder(is);
    ItemStack itemWithReplacedLore = replaceLoreLine(builder, "Pet Socket", "&a&lPet Socket &8&l[" + pet.getPet().getPetTier().getColor() + "&l" + pet.getPet().getDisplayName() + " Pet&8&l]");
    NBTItem item = new NBTItem(itemWithReplacedLore);
    String serializedString = pet.getPet().getInternalName() + ":" + pet.getLevel() + ":" + pet.getExp() + ":" + pet.isLeashed() + ":" + pet.isFoundered() + ":" + pet.isMutated();
    item.setString("socketEquipped", serializedString);
    return item.getItem();
  }
  
  public static ItemStack removePetFromSocket(ItemStack is) {
    ItemBuilder builder = new ItemBuilder(is);
    ItemStack itemWithReplacedLore = replaceLoreLine(builder, "Pet Socket", "&a&lPet Socket &8&l[&fEmpty&8&l]");
    NBTItem item = new NBTItem(itemWithReplacedLore);
    item.setString("socketEquipped", "null");
    return item.getItem();
  }
  
  public static ItemStack applyPetSocket(ItemStack is) {
    ItemBuilder builder = new ItemBuilder(is);
    builder.lore("&a&lPet Socket &8&l[&fEmpty&8&l]");
    NBTItem item = new NBTItem(builder);
    item.setString("socketEquipped", "null");
    return item.getItem();
  }
  
  public static boolean isPetSocket(ItemStack itemStack) {
    if (itemStack == null || itemStack.getType() != Material.TRIPWIRE_HOOK)
      return false; 
    NBTItem item = new NBTItem(itemStack);
    return item.hasKey("petSocket");
  }
  
  public static PetBuilder getPetInSocket(ItemStack itemStack) {
    if (itemStack == null || itemStack.getType() == Material.AIR)
      return null; 
    NBTItem item = new NBTItem(itemStack);
    if (!item.hasKey("socketEquipped"))
      return null; 
    String[] splitter = item.getString("socketEquipped").split(":");
    if (splitter.length != 6)
      return null; 
    String name = splitter[0];
    int level = Integer.parseInt(splitter[1]);
    int exp = Integer.parseInt(splitter[2]);
    boolean collared = Boolean.parseBoolean(splitter[3]);
    boolean foundered = Boolean.parseBoolean(splitter[4]);
    boolean mutated = Boolean.parseBoolean(splitter[5]);
    return new PetBuilder(PetsPlugin.getInstance().getPetRegistry().getByName(name), level, exp, collared, foundered, mutated);
  }
  
  public static boolean hasPetInSocket(ItemStack is) {
    return (getPetInSocket(is) != null);
  }
  
  private static ItemStack replaceLoreLine(ItemStack item, String target, String replacement) {
    ItemMeta meta = item.getItemMeta();
    if (meta != null && meta.hasLore()) {
      List<String> lore = meta.getLore().stream().map(line -> line.contains(target) ? replacement : line).collect(Collectors.toList());
      meta.setLore(StringUtil.color(lore));
      item.setItemMeta(meta);
    } 
    return item;
  }
}


/*
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.2.26
 */