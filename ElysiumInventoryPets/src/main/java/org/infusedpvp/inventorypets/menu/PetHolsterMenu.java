package org.infusedpvp.inventorypets.menu;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryCloseEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.infusedpvp.commons.CommonsPlugin;
import org.infusedpvp.commons.item.ItemBuilder;
import org.infusedpvp.commons.utils.PlayerUtils;
import org.infusedpvp.commons.utils.StringUtil;
import org.infusedpvp.commons.utils.inventory.ClickableItem;
import org.infusedpvp.commons.utils.inventory.InventoryListener;
import org.infusedpvp.commons.utils.inventory.SmartInventory;
import org.infusedpvp.commons.utils.inventory.content.InventoryContents;
import org.infusedpvp.commons.utils.inventory.content.InventoryProvider;
import org.infusedpvp.inventorypets.PetsPlugin;
import org.infusedpvp.inventorypets.items.FounderCollar;
import org.infusedpvp.inventorypets.items.PetCollar;
import org.infusedpvp.inventorypets.items.PetHolster;
import org.infusedpvp.inventorypets.pets.InventoryPet;
import org.infusedpvp.inventorypets.pets.PetManager;
import org.infusedpvp.inventorypets.struct.PetBuilder;
import org.infusedpvp.inventorypets.struct.PetType;

public class PetHolsterMenu implements InventoryProvider, Listener {
  private static final ItemStack PANES = new ItemBuilder(Material.STAINED_GLASS_PANE).durability(7).name(" ");
  
  private static final ItemStack EMPTY = new ItemBuilder(Material.STAINED_GLASS_PANE).name("&3&lEmpty Slot &7(Insert Pet)").lore("", "&b&l • &fClick on any &a&LACTIVE &fpet to", "&b&l • &fattach it to the Pet Holster", "", "&7MAX PET SIZE: &f2");
  
  private final SmartInventory inventory;
  
  private final PetsPlugin plugin;
  
  private List<PetBuilder> appliedPets;
  
  private InventoryContents contents;
  
  public SmartInventory getInventory() {
    return this.inventory;
  }
  
  public PetsPlugin getPlugin() {
    return this.plugin;
  }
  
  public List<PetBuilder> getAppliedPets() {
    return this.appliedPets;
  }
  
  public InventoryContents getContents() {
    return this.contents;
  }
  
  public PetHolsterMenu(PetsPlugin plugin, List<PetBuilder> appliedPets) {
    this.plugin = plugin;
    this.appliedPets = appliedPets;
    this.inventory = SmartInventory.builder().id(UUID.randomUUID().toString()).provider(this).title(StringUtil.color("&8Pet Holster")).size(3, 9).listener(new InventoryListener<>(InventoryCloseEvent.class, event -> {
            if (event.getPlayer().getItemInHand() != null && event.getPlayer().getItemInHand().getType() == Material.CAULDRON_ITEM)
              event.getPlayer().setItemInHand(PetHolster.build(event.getPlayer().getItemInHand(), this.appliedPets));
          })).build();
    plugin.getServer().getPluginManager().registerEvents(this, plugin);
  }
  
  public void init(Player player, InventoryContents contents) {
    this.contents = contents;
    int i = 0;
    contents.fill(ClickableItem.empty(PANES));
    if (this.appliedPets.isEmpty()) {
      contents.set(12, ClickableItem.empty(EMPTY));
      contents.set(14, ClickableItem.empty(EMPTY));
    } else if (this.appliedPets.size() != 1) {
      for (PetBuilder pet : this.appliedPets) {
        ItemStack is = pet.build();
        contents.set(12 + i, ClickableItem.of(is, event -> {
                this.appliedPets.remove(pet);
                init(player, contents);
                PlayerUtils.giveOrDropProtectedItem(player, is, 30);
                PlayerUtils.playSound(player, Sound.PISTON_RETRACT, 2.5F);
              }));
        i += 2;
      } 
    } else {
      PetBuilder pet = this.appliedPets.get(0);
      ItemStack is = pet.build();
      contents.set(12, ClickableItem.of(is, event -> {
              this.appliedPets.remove(pet);
              init(player, contents);
              PlayerUtils.giveOrDropProtectedItem(player, is, 30);
              PlayerUtils.playSound(player, Sound.PISTON_RETRACT, 2.5F);
            }));
      contents.set(14, ClickableItem.empty(EMPTY));
    } 
  }
  
  private PetBuilder getPet(InventoryPet pet) {
    return this.appliedPets.stream().filter(petBuilder -> (petBuilder.getPet() == pet)).findFirst().orElse(null);
  }
  
  @EventHandler(priority = EventPriority.MONITOR)
  public void onClick(InventoryClickEvent event) {
    if (!event.getView().getTopInventory().getTitle().equalsIgnoreCase(StringUtil.color("&8Pet Holster")))
      return; 
    if (!CommonsPlugin.getInstance().getInventoryManager().getOpenedPlayers(this.inventory).contains(event.getWhoClicked()))
      return; 
    event.setCancelled(true);
    ItemStack clickedItem = event.getCurrentItem();
    if (!PetsPlugin.getInstance().getPetRegistry().isPet(clickedItem))
      return; 
    Inventory clickedInventory = event.getClickedInventory();
    if (!(clickedInventory instanceof org.bukkit.inventory.PlayerInventory))
      return; 
    Player player = (Player)event.getWhoClicked();
    if (event.getWhoClicked() != player)
      return; 
    if (this.appliedPets.size() >= 2) {
      player.sendMessage(PetsPlugin.getInstance().getPetRegistry().holsterPrefix("&cYou have already inserted the maximum number of Pets."));
      return;
    } 
    InventoryPet pet = this.plugin.getPetRegistry().getByItem(clickedItem);
    if (pet == null)
      return; 
    if (getPet(pet) != null) {
      player.sendMessage(PetsPlugin.getInstance().getPetRegistry().holsterPrefix("&cYou already have this pet applied."));
      return;
    } 
    if (pet.getType() != PetType.ACTIVE) {
      player.sendMessage(PetsPlugin.getInstance().getPetRegistry().holsterPrefix("&cYou can only insert Active Pets."));
      return;
    } 
    if (PetHolster.getDisallowed().contains(pet)) {
      player.sendMessage(PetsPlugin.getInstance().getPetRegistry().holsterPrefix("&cYou cannot insert this pet."));
      return;
    } 
    int level = this.plugin.getPetRegistry().getLevel(clickedItem);
    List<PetBuilder> newAppliedPets = new ArrayList<>(this.appliedPets);
    newAppliedPets.add(new PetBuilder(pet, level, this.plugin.getPetRegistry().getExperience(clickedItem), PetCollar.hasCollar(clickedItem), FounderCollar.hasCollar(clickedItem), PetsPlugin.getInstance().getPetRegistry().isMutated(clickedItem)));
    this.appliedPets = newAppliedPets;
    clickedItem.setAmount(clickedItem.getAmount() - 1);
    if (clickedItem.getAmount() == 0)
      event.setCurrentItem(null); 
    if (this.contents != null) {
      PlayerUtils.playSound(player, Sound.NOTE_PLING, 0.75F);
      init(player, this.contents);
    } 
  }
}


/*
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.2.26
 */