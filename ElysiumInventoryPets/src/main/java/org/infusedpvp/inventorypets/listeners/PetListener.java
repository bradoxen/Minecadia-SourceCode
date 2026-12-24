package org.infusedpvp.inventorypets.listeners;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockPlaceEvent;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerKickEvent;
import org.bukkit.event.player.PlayerPickupItemEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.event.player.PlayerRespawnEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.PlayerInventory;
import org.infusedpvp.commons.runnable.RunnableBuilder;
import org.infusedpvp.commons.utils.LocUtil;
import org.infusedpvp.commons.utils.PlayerUtils;
import org.infusedpvp.commons.utils.RandomUtil;
import org.infusedpvp.commons.utils.StringUtil;
import org.infusedpvp.features.FeatureManager;
import org.infusedpvp.features.types.arcade.ArcadeFeature;
import org.infusedpvp.features.types.arcade.struct.MatchInfo;
import org.infusedpvp.features.types.event.stronghold.StrongholdFeature;
import org.infusedpvp.inventorypets.events.PetApplyActiveEvent;
import org.infusedpvp.inventorypets.events.PetPreApplyEvent;
import org.infusedpvp.inventorypets.items.FounderCollar;
import org.infusedpvp.inventorypets.items.MaxedPetCandy;
import org.infusedpvp.inventorypets.items.ShinyScroll;
import org.infusedpvp.inventorypets.items.PetCandy;
import org.infusedpvp.inventorypets.items.PetCollar;
import org.infusedpvp.inventorypets.items.PetHolster;
import org.infusedpvp.inventorypets.items.PetSteak;
import org.infusedpvp.inventorypets.menu.FounderPetCategoryMenu;
import org.infusedpvp.inventorypets.pets.InventoryPet;
import org.infusedpvp.inventorypets.pets.PetManager;
import org.infusedpvp.inventorypets.struct.ActivePet;
import org.infusedpvp.inventorypets.struct.PetTier;
import org.infusedpvp.inventorypets.struct.PetType;

public class PetListener implements Listener {
  private final PetManager petSystem;
  
  private final ArcadeFeature feature;
  
  private final Map<UUID, List<ItemStack>> items;
  
  public PetListener(PetManager petSystem) {
    this.petSystem = petSystem;
    this.items = new HashMap<>();
    this.feature = FeatureManager.getInstance().getByClass(ArcadeFeature.class);
  }
  
  @EventHandler(ignoreCancelled = true, priority = EventPriority.HIGH)
  public void onPlace(BlockPlaceEvent event) {
    Player player = event.getPlayer();
    ItemStack itemStack = player.getItemInHand();
    if (!this.petSystem.isPet(itemStack))
      return; 
    event.setCancelled(true);
    player.sendMessage(this.petSystem.prefix("&cYou can't place pets on the ground."));
  }
  
  @EventHandler(ignoreCancelled = true, priority = EventPriority.LOW)
  public void onClick(InventoryClickEvent event) {
    if (!(event.getClickedInventory() instanceof PlayerInventory))
      return; 
    ItemStack clicked = event.getCurrentItem();
    if (clicked == null || clicked.getType() == Material.AIR)
      return; 
    if (!this.petSystem.isPet(clicked) && !PetHolster.isPetHolster(clicked))
      return; 
    boolean successful = false;
    Player player = (Player)event.getWhoClicked();
    ItemStack cursor = event.getCursor();
    if (cursor == null || cursor.getType() == Material.AIR)
      return; 
    if (PetCollar.isCollar(cursor)) {
      if (FounderCollar.hasCollar(clicked)) {
        player.sendMessage(this.petSystem.prefix("&cThis pet already has a &4&lFounder Pet Collar &capplied to it!"));
        return;
      } 
      if (PetCollar.hasCollar(clicked)) {
        player.sendMessage(this.petSystem.prefix("&cThis pet already has a &6&lPet Collar &capplied to it!"));
        return;
      } 
      successful = true;
      PetCollar.applyToItem(clicked);
    } else if (PetCandy.isCandy(cursor)) {
      if (this.petSystem.getByItem(clicked) instanceof org.infusedpvp.inventorypets.pets.FounderPet) {
        player.sendMessage(this.petSystem.prefix("&cYou cannot apply &a&lPet Candy&c to &4&lFounder Pets&7."));
        return;
      } 
      int level = this.petSystem.getLevel(clicked);
      if (level == 100) {
        player.sendMessage(this.petSystem.prefix("&cThis pet is already at it's max level! (100)"));
        return;
      } 
      PetTier tier = this.petSystem.getByItem(clicked).getPetTier();
      if (tier == PetTier.CURSED || this.petSystem.isMutated(clicked)) {
        player.sendMessage(this.petSystem.prefix("&cYou cannot apply &a&lPet Candy&c on this pet."));
        return;
      } 
      successful = true;
      clicked = this.petSystem.getByItem(clicked).buildPet(level + 1, 0, PetCollar.hasCollar(clicked), FounderCollar.hasCollar(clicked), this.petSystem.isMutated(clicked));
    } else if (MaxedPetCandy.isCandy(cursor)) {
      if (this.petSystem.getByItem(clicked) instanceof org.infusedpvp.inventorypets.pets.FounderPet) {
        player.sendMessage(this.petSystem.prefix("&cYou cannot apply &c&lMaxed Pet Candy&c to &4&lFounder Pets&7."));
        return;
      } 
      int level = this.petSystem.getLevel(clicked);
      if (level == 100) {
        player.sendMessage(this.petSystem.prefix("&cThis pet is already at it's max level! (100)"));
        return;
      } 
      PetTier tier = this.petSystem.getByItem(clicked).getPetTier();
      if (tier == PetTier.CURSED || this.petSystem.isMutated(clicked)) {
        player.sendMessage(this.petSystem.prefix("&cYou cannot apply &c&lMaxed Pet Candy&c on this pet."));
        return;
      } 
      successful = true;
      int amt = 100 - level;
      clicked = this.petSystem.getByItem(clicked).buildPet(level + amt, 0, PetCollar.hasCollar(clicked), FounderCollar.hasCollar(clicked), this.petSystem.isMutated(clicked));
    } else if (FounderCollar.isCollar(cursor)) {
      if (FounderCollar.hasCollar(clicked)) {
        player.sendMessage(this.petSystem.prefix("&cThis pet already has a &4&lFounder Pet Collar &capplied to it!"));
        return;
      } 
      if (PetCollar.hasCollar(clicked)) {
        player.sendMessage(this.petSystem.prefix("&cThis pet already has a &6&lPet Collar &capplied to it!"));
        return;
      } 
      successful = true;
      FounderCollar.applyToItem(clicked);
    } else if (PetSteak.isSteak(cursor)) {
      int maxLevel;
      InventoryPet pet = this.petSystem.getByItem(clicked);
      if (pet == null)
        return; 
      int level = this.petSystem.getLevel(clicked);
      PetTier petTier = pet.getPetTier();
      boolean hasShinyScroll = this.petSystem.isMutated(clicked);
      boolean isShinyPet = pet.isCanMutate();
      if (petTier == PetTier.CURSED) {
        maxLevel = hasShinyScroll ? 150 : 100;
      } else if (petTier == PetTier.NONE) {
        maxLevel = hasShinyScroll ? 150 : 100;
      } else if (isShinyPet && hasShinyScroll) {
        maxLevel = 150;
      } else {
        player.sendMessage(this.petSystem.prefix("&cYou can only use Pet Steak on Cursed Pets or Shiny Pets with a Shiny Scroll applied."));
        return;
      } 
      if (level >= maxLevel) {
        player.sendMessage(this.petSystem.prefix("&cThis pet is already at its max level! (" + maxLevel + ")"));
        return;
      } 
      successful = true;
      clicked = this.petSystem.getByItem(clicked).buildPet(level + 1, 0, PetCollar.hasCollar(clicked), FounderCollar.hasCollar(clicked), this.petSystem.isMutated(clicked));
    } else if (ShinyScroll.isScroll(cursor)) {
      if (this.petSystem.isMutated(clicked)) {
        player.sendMessage(this.petSystem.prefix("&cThis pet is already shiny!"));
        return;
      } 
      InventoryPet pet = this.petSystem.getByItem(clicked);
      if (!pet.isCanMutate()) {
        player.sendMessage(this.petSystem.prefix("&cThis pet cannot be set to shiny!"));
        return;
      } 
      int level = this.petSystem.getLevel(clicked);
      if (level < 100) {
        player.sendMessage(this.petSystem.prefix("&cThis pet is must be level 100!"));
        return;
      } 
      int xp = this.petSystem.getExperience(clicked);
      successful = true;
      clicked = this.petSystem.getByItem(clicked).buildPet(level, xp, PetCollar.hasCollar(clicked), FounderCollar.hasCollar(clicked), true);
    } 
    if (successful) {
      event.setCancelled(true);
      if (cursor.getAmount() > 1) {
        cursor.setAmount(cursor.getAmount() - 1);
        player.setItemOnCursor(cursor);
      } else {
        player.setItemOnCursor(null);
      } 
      player.updateInventory();
      event.setCurrentItem(clicked);
      PlayerUtils.playSound(player, Sound.LEVEL_UP, 1.0F);
    } 
  }
  
  @EventHandler(priority = EventPriority.LOWEST)
  public void onDeath(PlayerDeathEvent event) {
    Player killer;
    if (event.getKeepInventory())
      return; 
    boolean didCollar = false;
    Player player = event.getEntity();
    if (player.getWorld().getName().equalsIgnoreCase("arenas") || player.getWorld().getName().contains("sn"))
      return; 
    if (player.hasMetadata("knifed")) {
      killer = Bukkit.getPlayer(player.getMetadata("knifed").get(0).asString());
    } else {
      killer = player.getKiller();
    } 
    List<ItemStack> itemStacks = new ArrayList<>();
    Iterator<ItemStack> iterator = event.getDrops().iterator();
    while (iterator.hasNext()) {
      ItemStack itemStack = iterator.next();
      if (PetCollar.hasCollar(itemStack) || FounderCollar.hasCollar(itemStack)) {
        iterator.remove();
        itemStacks.add(itemStack);
        didCollar = true;
      } 
    } 
    if (didCollar && !itemStacks.isEmpty()) {
      Iterator<ItemStack> it = itemStacks.iterator();
      while (it.hasNext()) {
        ItemStack itemStack2 = it.next();
        boolean foundered = FounderCollar.hasCollar(itemStack2);
        if (!foundered)
          PetCollar.removeFromItem(itemStack2); 
        boolean isKnifed = (killer != null && player.hasMetadata("knifed"));
        boolean isInfused = (killer != null && player.hasMetadata("knifed"));
        boolean isZooKeepered = (killer != null && killer.hasMetadata("zooKeeperMask") && RandomUtil.getChance(20.0D) && !foundered);
        boolean isPokeBalled = (killer != null && killer.hasMetadata("pokeballBalloon") && RandomUtil.getChance(25.0D) && !foundered);
        boolean isSanta = (killer != null && killer.hasMetadata("santasbeardStarItem") && RandomUtil.getChance(50.0D) && !foundered);
        if (isKnifed) {
          if (foundered) {
            player.sendMessage(this.petSystem.prefix("&c{0} &7negated one of your &4&lFounder Pet Collars &7with their &8» &6&lThe Golden Knife &8«&7.", killer.getName()));
            killer.sendMessage(this.petSystem.prefix("&7You negated one of &c{0} &4&Founder Pet Collars &7with your &8» &6&lThe Golden Knife &8«&7.", player.getName()));
          } else {
            player.sendMessage(this.petSystem.prefix("&c{0} &7negated one of your &6&lPet Collars &7with their &8» &6&lThe Golden Knife &8«&7.", killer.getName()));
            killer.sendMessage(this.petSystem.prefix("&7You negated one of &c{0} &6&lPet Collars &7with your &8» &6&lThe Golden Knife &8«&7.", player.getName()));
          } 
          event.getDrops().add(itemStack2);
          it.remove();
          continue;
        } 
        if (isInfused) {
          if (foundered && RandomUtil.getChance(1.0D)) {
            player.sendMessage(this.petSystem.prefix("&c{0} &7negated one of your &4&lFounder Pet Collars &7with their &2&lInfused &7Rank&7.", killer.getName()));
            killer.sendMessage(this.petSystem.prefix("&7You negated one of &c{0} &4&Founder Pet Collars &7with your &2&lInfused &7Rank&7.", player.getName()));
          } else if (RandomUtil.getChance(35.0D)) {
            player.sendMessage(this.petSystem.prefix("&c{0} &7negated one of your &6&lPet Collars &7with their &2&lInfused &7Rank&7.", killer.getName()));
            killer.sendMessage(this.petSystem.prefix("&7You negated one of &c{0} &6&lPet Collars &7with your &2&lInfused &7Rank&7.", player.getName()));
          } 
          event.getDrops().add(itemStack2);
          it.remove();
          continue;
        } 
        if (isZooKeepered) {
          player.sendMessage(this.petSystem.prefix("&c{0} &7negated one of your &6&lPet Collars &7with their &a&lZoo Keeper Mask&7.", killer.getName()));
          killer.sendMessage(this.petSystem.prefix("&7You negated one of &c{0} &6&lPet Collars &7with your &a&lZoo Keeper Mask&7.", player.getName()));
          event.getDrops().add(itemStack2);
          it.remove();
          continue;
        } 
        if (isPokeBalled) {
          player.sendMessage(this.petSystem.prefix("&c{0} &7negated one of your &6&lPet Collars &7with their &c&lPoke&f&lball &7Balloon.", killer.getName()));
          killer.sendMessage(this.petSystem.prefix("&7You negated one of &c{0} &6&lPet Collars &7with your &c&lPoke&f&lball &7Balloon.", player.getName()));
          event.getDrops().add(itemStack2);
          it.remove();
          continue;
        } 
        if (isSanta) {
          player.sendMessage(this.petSystem.prefix("&c{0} &7negated one of your &6&lPet Collars &7with their &c&lSanta's &f&lBeard &7.", killer.getName()));
          killer.sendMessage(this.petSystem.prefix("&7You negated one of &c{0} &6&lPet Collars &7with your &c&lSanta's &f&lBeard &7.", player.getName()));
          event.getDrops().add(itemStack2);
          it.remove();
          continue;
        }
      } 
      this.items.put(player.getUniqueId(), itemStacks);
    } 
  }
  
  @EventHandler(priority = EventPriority.LOW)
  public void onInteract(PlayerInteractEvent event) {
    if (!event.getAction().name().contains("RIGHT"))
      return; 
    Player player = event.getPlayer();
    ItemStack itemStack = player.getItemInHand();
    if (!this.petSystem.isPet(itemStack))
      return; 
    event.setCancelled(true);
    InventoryPet pet = this.petSystem.getByItem(itemStack);
    if (itemStack.getAmount() > 1) {
      player.sendMessage(StringUtil.color(this.petSystem.prefix("&cYou can only activate 1 pet at a time.")));
      return;
    } 
    if (pet == null)
      return; 
    if (event.getPlayer().isSneaking() && pet instanceof org.infusedpvp.inventorypets.pets.FounderPet && !LocUtil.canPvp(player, player.getLocation())) {
      new FounderPetCategoryMenu().getInventory().open(event.getPlayer());
      return;
    } 
    if (pet.getType() == PetType.PASSIVE) {
      player.sendMessage(this.petSystem.prefix("&cThis is not an {0}&c pet.", PetType.ACTIVE.getDisplay()));
      return;
    } 
    if ((player.getWorld().getName().toLowerCase().contains("exp") || player.getWorld().getName().toLowerCase().contains("world_the_end")) && pet.getType() == PetType.ACTIVE) {
      player.sendMessage(this.petSystem.prefix("&cYou cannot use {0} pets in this world.", PetType.ACTIVE.getDisplay()));
      return;
    } 
    PetPreApplyEvent preApplyEvent = new PetPreApplyEvent(player, pet);
    preApplyEvent.call();
    if (preApplyEvent.isCancelled())
      return; 
    if (!LocUtil.canPvp(player, player.getLocation())) {
      player.sendMessage(this.petSystem.prefix("&cYou cannot use pets in non-PvP regions."));
      return;
    } 
    int level = this.petSystem.getLevel(itemStack);
    if (level < 0)
      return; 
    if (this.petSystem.getDisabledPets().contains(pet)) {
      player.sendMessage(this.petSystem.prefix("&cThis pet is currently disabled. If you believe this is a mistake, please message an administrator."));
      return;
    } 
    MatchInfo info = this.feature.getManager().getPlayerMatch(player);
    if (info == null && this.feature.getManager().isInArcade(player) && !this.feature.getManager().isInDarkZone(player)) {
      player.sendMessage(this.petSystem.prefix("&cYou cannot use pets in the arcade unless you are in a match."));
      return;
    } 
    if (!pet.tryCooldown(player, level))
      return; 
    if (player.hasMetadata("lockdowned")) {
      player.sendMessage(this.petSystem.prefix("&7You are currently &clockdowned &7and are refrained from using pets!"));
      return;
    } 
    if (player.hasMetadata("ignorePets")) {
      player.sendMessage(this.petSystem.prefix("&cYou may not use this pet now."));
      return;
    } 
    pet.applyActiveEffect(player, level);
    pet.applyCooldown(player, level);
    PetApplyActiveEvent activeEvent = new PetApplyActiveEvent(player, pet);
    activeEvent.call();
    int xpGain = RandomUtil.getRandInt(15, 30);
    this.petSystem.upgradePet(player, itemStack, xpGain);
  }
  
  @EventHandler(priority = EventPriority.MONITOR)
  public void onRespawn(PlayerRespawnEvent event) {
    Player player = event.getPlayer();
    handleRemoval(player);
  }
  
  @EventHandler(priority = EventPriority.HIGH)
  public void onQuit(PlayerQuitEvent event) {
    Player player = event.getPlayer();
    handleRemoval(player);
  }
  
  @EventHandler(priority = EventPriority.HIGH)
  public void onQuit(PlayerKickEvent event) {
    Player player = event.getPlayer();
    handleRemoval(player);
  }
  
  private void handleRemoval(Player player) {
    List<ItemStack> itemStacks = this.items.remove(player.getUniqueId());
    if (itemStacks != null && !itemStacks.isEmpty())
      PlayerUtils.addItems(player, itemStacks.toArray(new ItemStack[0]));
  }
  
  @EventHandler(ignoreCancelled = true, priority = EventPriority.MONITOR)
  public void onClickPets(InventoryClickEvent event) {
    RunnableBuilder.bind(() -> checkForPets((Player)event.getWhoClicked())).runAsync();
  }
  
  @EventHandler(priority = EventPriority.MONITOR)
  public void onJoinPets(PlayerJoinEvent event) {
    RunnableBuilder.bind(() -> checkForPets(event.getPlayer())).runAsync();
  }
  
  @EventHandler(ignoreCancelled = true, priority = EventPriority.MONITOR)
  public void onPickupPets(PlayerPickupItemEvent event) {
    if (!this.petSystem.isPet(event.getItem().getItemStack()))
      return; 
    RunnableBuilder.bind(() -> checkForPets(event.getPlayer())).runAsync();
  }
  
  private void checkForPets(Player player) {
    PlayerInventory playerInventory = player.getInventory();
    for (int i = 0; i < playerInventory.getSize(); i++) {
      ItemStack itemStack = playerInventory.getItem(i);
      if (this.petSystem.isPet(itemStack)) {
        InventoryPet pet = this.petSystem.getByItem(itemStack);
        if (pet != null && 
          pet.getType() != PetType.ACTIVE) {
          ActivePet activePet = this.petSystem.getActivePet(player, i);
          if (activePet != null) {
            if (activePet.isActive())
              continue; 
            this.petSystem.getActivePets().remove(activePet);
          } 
          activePet = new ActivePet(player, pet, i);
          RunnableBuilder.bind(() -> pet.applyPassiveEffect(player, this.petSystem.getLevel(itemStack))).runSync();
          this.petSystem.getActivePets().add(activePet);
        } 
      } 
    } 
  }
}


/*
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.2.26
 */