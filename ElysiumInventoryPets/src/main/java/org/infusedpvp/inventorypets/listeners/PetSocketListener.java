package org.infusedpvp.inventorypets.listeners;

import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockPlaceEvent;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryType;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.infusedpvp.armorsets.events.PlayerArmorEquipEvent;
import org.infusedpvp.armorsets.events.PlayerArmorUnEquipEvent;
import org.infusedpvp.commons.utils.MaterialList;
import org.infusedpvp.commons.utils.PlayerUtils;
import org.infusedpvp.inventorypets.PetsPlugin;
import org.infusedpvp.inventorypets.items.FounderCollar;
import org.infusedpvp.inventorypets.items.PetCollar;
import org.infusedpvp.inventorypets.items.PetSocket;
import org.infusedpvp.inventorypets.pets.InventoryPet;
import org.infusedpvp.inventorypets.struct.ActivePet;
import org.infusedpvp.inventorypets.struct.PetBuilder;
import org.infusedpvp.inventorypets.struct.PetType;

public class PetSocketListener implements Listener {
  private final PetsPlugin plugin;
  
  public PetSocketListener(PetsPlugin plugin) {
    this.plugin = plugin;
  }
  
  @EventHandler(priority = EventPriority.LOW)
  public void onSocketApply(InventoryClickEvent event) {
    Inventory clickedInventory = event.getClickedInventory();
    if (!(clickedInventory instanceof org.bukkit.inventory.PlayerInventory))
      return; 
    Player player = (Player)event.getWhoClicked();
    if (event.getWhoClicked() != player)
      return; 
    ItemStack hand = event.getCursor();
    if (hand == null || hand.getType() == Material.AIR)
      return; 
    if (!PetSocket.isPetSocket(hand))
      return; 
    ItemStack clicked = event.getCurrentItem();
    if (clicked == null || !MaterialList.ARMOR.hasMaterial(clicked.getType()))
      return; 
    event.setCancelled(true);
    if (PetSocket.hasSocketEquipped(clicked)) {
      player.sendMessage(this.plugin.getPetRegistry().prefix("&cThis item already has a pet socket equipped, right click to remove it"));
      return;
    } 
    if (hand.getAmount() > 1) {
      hand.setAmount(hand.getAmount() - 1);
    } else {
      event.setCursor(null);
    } 
    ItemStack newItem = PetSocket.applyPetSocket(clicked);
    event.setCurrentItem(newItem);
    player.sendMessage(this.plugin.getPetRegistry().prefix("&7You have applied a pet socket to your item!"));
    PlayerUtils.playSound(player, Sound.LEVEL_UP, 1.5F);
  }
  
  @EventHandler(ignoreCancelled = true, priority = EventPriority.HIGH)
  public void onPlace(BlockPlaceEvent event) {
    Player player = event.getPlayer();
    ItemStack itemStack = player.getItemInHand();
    if (itemStack == null || itemStack.getType() == Material.AIR)
      return; 
    if (!PetSocket.isPetSocket(itemStack))
      return; 
    event.setCancelled(true);
  }
  
  @EventHandler
  public void onPetApply(InventoryClickEvent event) {
    Inventory clickedInventory = event.getClickedInventory();
    if (!(clickedInventory instanceof org.bukkit.inventory.PlayerInventory))
      return; 
    if (!event.getClick().isLeftClick())
      return; 
    Player player = (Player)event.getWhoClicked();
    if (event.getWhoClicked() != player)
      return; 
    ItemStack hand = event.getCursor();
    if (hand == null || hand.getType() == Material.AIR)
      return; 
    InventoryPet pet = this.plugin.getPetRegistry().getByItem(hand);
    if (pet == null)
      return; 
    ItemStack clicked = event.getCurrentItem();
    if (clicked == null || !MaterialList.ARMOR.hasMaterial(clicked.getType()))
      return; 
    if (!PetSocket.hasSocketEquipped(clicked))
      return; 
    event.setCancelled(true);
    if (PetSocket.hasPetInSocket(clicked)) {
      player.sendMessage(this.plugin.getPetRegistry().prefix("&cYou already a pet equipped to this socket!"));
      return;
    } 
    if (pet.getType() != PetType.PASSIVE) {
      player.sendMessage(this.plugin.getPetRegistry().prefix("&cYou can only apply passive pets to sockets!"));
      return;
    } 
    PetBuilder builder = new PetBuilder(pet, PetsPlugin.getInstance().getPetRegistry().getLevel(hand), PetsPlugin.getInstance().getPetRegistry().getExperience(hand), PetCollar.hasCollar(hand), FounderCollar.hasCollar(hand), PetsPlugin.getInstance().getPetRegistry().isMutated(hand));
    if (hand.getAmount() > 1) {
      hand.setAmount(hand.getAmount() - 1);
    } else {
      event.setCursor(null);
    } 
    ItemStack newItem = PetSocket.applyPetToSocket(clicked, builder);
    event.setCurrentItem(newItem);
    player.sendMessage(this.plugin.getPetRegistry().prefix("&7You have attached the {0} &7Pet to your socket!", pet.getPetTier().getColor() + "&l" + pet.getDisplayName()));
    PlayerUtils.playSound(player, Sound.HORSE_ARMOR, 1.5F);
  }
  
  @EventHandler
  public void onPetUnEquip(InventoryClickEvent event) {
    Inventory clickedInventory = event.getClickedInventory();
    if (!(clickedInventory instanceof org.bukkit.inventory.PlayerInventory))
      return; 
    if (event.getView().getType() != InventoryType.PLAYER)
      return; 
    if (!event.getClick().isRightClick())
      return; 
    Player player = (Player)event.getWhoClicked();
    if (event.getWhoClicked() != player)
      return; 
    ItemStack clicked = event.getCurrentItem();
    if (clicked == null || clicked.getType() == Material.AIR)
      return; 
    if (!PetSocket.hasSocketEquipped(clicked))
      return; 
    event.setCancelled(true);
    PetBuilder builder = PetSocket.getPetInSocket(clicked);
    if (builder == null)
      return; 
    player.sendMessage(this.plugin.getPetRegistry().prefix("You have un-equipped {0} &7from your Pet Socket. ", builder.getPet().getDisplayName()));
    event.setCurrentItem(builder.build());
    player.setItemOnCursor(PetSocket.removePetFromSocket(clicked));
    player.updateInventory();
    PlayerUtils.playSound(player, Sound.LAVA_POP, 1.0F);
  }
  
  @EventHandler
  public void onArmorEquip(PlayerArmorEquipEvent event) {
    ItemStack itemStack = event.getItemStack();
    Player player = event.getPlayer();
    if (itemStack == null || itemStack.getType() == Material.AIR)
      return; 
    if (!PetSocket.hasSocketEquipped(itemStack))
      return; 
    PetBuilder pet = PetSocket.getPetInSocket(itemStack);
    if (pet == null)
      return; 
    ActivePet pet1 = new ActivePet(player, pet.getPet(), getSlot(itemStack));
    this.plugin.getPetRegistry().getActivePets().add(pet1);
    pet1.getPet().applyPassiveEffect(pet1.getOwner(), pet.getLevel());
  }
  
  @EventHandler
  public void onArmorUnEquip(PlayerArmorUnEquipEvent event) {
    ItemStack itemStack = event.getItemStack();
    Player player = event.getPlayer();
    if (itemStack == null || itemStack.getType() == Material.AIR)
      return; 
    if (!PetSocket.hasSocketEquipped(itemStack))
      return; 
    if (PetSocket.getPetInSocket(itemStack) == null)
      return; 
    PetBuilder pet = PetSocket.getPetInSocket(itemStack);
    if (pet == null)
      return; 
    ActivePet pet1 = this.plugin.getPetRegistry().getActivePet(player, getSlot(itemStack));
    if (pet1 == null)
      return; 
    this.plugin.getPetRegistry().getActivePets().remove(pet1);
  }
  
  private int getSlot(ItemStack itemStack) {
    Material material = itemStack.getType();
    if (material.name().endsWith("BOOTS"))
      return 0; 
    if (material.name().endsWith("LEGGINGS"))
      return 1; 
    if (material.name().endsWith("CHESTPLATE"))
      return 2; 
    if (material.name().endsWith("HELMET"))
      return 3; 
    return -1;
  }
}


/*
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.2.26
 */