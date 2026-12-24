package org.infusedpvp.inventorypets.struct;

import com.massivecraft.factions.zcore.nbtapi.NBTItem;
import java.util.Arrays;
import java.util.UUID;
import org.bukkit.ChatColor;
import org.bukkit.EntityEffect;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.PlayerInventory;
import org.infusedpvp.commons.item.ItemBuilder;
import org.infusedpvp.commons.utils.StringUtil;
import org.infusedpvp.inventorypets.PetsPlugin;
import org.infusedpvp.inventorypets.pets.InventoryPet;
import org.infusedpvp.inventorypets.pets.PetManager;

public class PetEgg {
  private final Player parent;
  
  private final PetTier petTier;
  
  private final int slot;
  
  private long hatchTime;
  
  private boolean hatching;
  
  public Player getParent() {
    return this.parent;
  }
  
  public PetTier getPetTier() {
    return this.petTier;
  }
  
  public int getSlot() {
    return this.slot;
  }
  
  public long getHatchTime() {
    return this.hatchTime;
  }
  
  public PetEgg(Player parent, PetTier petTier, int slot) {
    this.parent = parent;
    this.petTier = petTier;
    this.slot = slot;
    this.hatchTime = 10L;
  }
  
  public static boolean isEgg(ItemStack itemStack) {
    return (itemStack != null && itemStack.getType() == Material.MONSTER_EGG && itemStack.hasItemMeta() && itemStack.getItemMeta().hasDisplayName() && itemStack.getItemMeta().getDisplayName().endsWith("Pet Egg") && itemStack.getItemMeta().hasLore() && itemStack.getItemMeta().getLore().get(0).endsWith("pet."));
  }
  
  public static PetTier getTier(ItemStack itemStack) {
    return Arrays.stream(PetTier.values()).filter(tier -> itemStack.getItemMeta().getDisplayName().contains(tier.getName())).findFirst().orElse(null);
  }
  
  public static int getHatchTime(ItemStack itemStack) {
    return StringUtil.stringToInt(ChatColor.stripColor(itemStack.getItemMeta().getLore().get(3)));
  }
  
  public static void checkForEggs(Player player, PetManager petSystem) {
    PlayerInventory playerInventory = player.getInventory();
    for (int i = 0; i < 9; i++) {
      ItemStack itemStack = playerInventory.getItem(i);
      if (isEgg(itemStack)) {
        PetEgg currentEgg = petSystem.getEgg(player, i);
        if (currentEgg != null) {
          if (currentEgg.isActive())
            continue; 
          petSystem.getHatching().remove(currentEgg);
        } 
        if (itemStack.getAmount() > 1) {
          player.sendMessage(PetsPlugin.getInstance().getPetRegistry().prefix("&cYou must unstack your pet eggs inorder to active them."));
          return;
        } 
        currentEgg = new PetEgg(player, getTier(itemStack), i);
        currentEgg.setHatchTime(getHatchTime(itemStack));
        currentEgg.setHatching(true);
        petSystem.getHatching().add(currentEgg);
        player.getInventory().setItem(i, currentEgg.getItem());
        player.updateInventory();
      } 
    } 
  }
  
  public ItemStack getItem() {
    ItemBuilder itemBuilder = new ItemBuilder(Material.MONSTER_EGG).name(StringUtil.format("{0}&l{1} Pet Egg", this.petTier.getColor(), this.petTier.getName())).lore(StringUtil.format("&7This egg will hatch into a {0}&7 pet.", StringUtil.color(getPetTier().getColor() + "&l" + getPetTier().getDisplayName())), StringUtil.format(this.hatching ? "&7Your hotbar is warming up your egg." : "&7Place this egg in your hotbar to begin hatching."), " ", StringUtil.format("{0} &6&l({1}m)", this.hatching ? "&b&lHATCHING" : "&c&lNOT HATCHING", this.hatchTime));
    NBTItem item = new NBTItem(itemBuilder);
    item.setString("randomId", UUID.randomUUID().toString());
    return item.getItem();
  }
  
  public boolean isThisEgg(ItemStack itemStack) {
    return (itemStack != null && itemStack.getType() == Material.MONSTER_EGG && itemStack.hasItemMeta() && itemStack.getItemMeta().hasDisplayName() && itemStack.getItemMeta().getDisplayName().contains(this.petTier.getName()) && itemStack.getItemMeta().hasLore() && ChatColor.stripColor(itemStack.getItemMeta().getLore().get(0)).startsWith("This egg will hatch into a"));
  }
  
  public boolean isActive() {
    return (this.parent.isOnline() && this.parent.getInventory() != null && isThisEgg(this.parent.getInventory().getContents()[this.slot]));
  }
  
  public boolean update() {
    long hatchTime = this.hatchTime - 1L;
    this.hatchTime = hatchTime;
    if (hatchTime > 0L) {
      this.hatching = true;
      this.parent.getInventory().setItem(this.slot, getItem());
      this.parent.updateInventory();
      return false;
    } 
    PetManager petSystem = PetsPlugin.getInstance().getPetRegistry();
    InventoryPet newPet = petSystem.getRandomPet(this.petTier);
    this.parent.getInventory().setItem(this.slot, newPet.buildPet(1, 0, false, false, false));
    this.parent.playEffect(EntityEffect.VILLAGER_HAPPY);
    this.parent.sendMessage(petSystem.prefix("&7Your {0}&7 pet egg has hatched into a newborn {1} Pet&7!", this.petTier.getDisplayName(), StringUtil.color(newPet.getPetTier().getColor() + "&l" + newPet.getDisplayName())));
    this.parent.updateInventory();
    return true;
  }
  
  public PetEgg setHatchTime(long hatchTime) {
    this.hatchTime = hatchTime;
    return this;
  }
  
  public boolean isHatching() {
    return this.hatching;
  }
  
  public PetEgg setHatching(boolean hatching) {
    this.hatching = hatching;
    return this;
  }
}


/*
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.2.26
 */