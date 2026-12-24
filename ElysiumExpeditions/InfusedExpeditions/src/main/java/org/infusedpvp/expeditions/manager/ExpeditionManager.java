package org.infusedpvp.expeditions.manager;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import com.massivecraft.factions.zcore.nbtapi.NBTItem;

import java.io.*;
import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.function.Consumer;

import lombok.Getter;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.entity.Player;
import org.bukkit.event.player.PlayerTeleportEvent;
import org.bukkit.inventory.ItemStack;
import org.infusedpvp.commons.item.ItemBuilder;
import org.infusedpvp.expeditions.ExpeditionPlugin;
import org.infusedpvp.expeditions.event.ExpeditionJoinEvent;
import org.infusedpvp.expeditions.struct.ExpeditionTier;
import org.infusedpvp.expeditions.struct.bonus.ExpeditionBonus;
import org.infusedpvp.expeditions.struct.chest.ChestLocation;
import org.infusedpvp.expeditions.tasks.MobHologramTask;
import org.infusedpvp.lootmanager.struct.Reward;

public class ExpeditionManager {
  private final List<ChestLocation> locations = new ArrayList<>();
  
  public List<ChestLocation> getLocations() {
    return this.locations;
  }
  
  private final List<ExpeditionBonus> currentBonuses = new ArrayList<>();
  
  public List<ExpeditionBonus> getCurrentBonuses() {
    return this.currentBonuses;
  }
  
  private final List<MobHologramTask> tasks = new ArrayList<>();
  
  private final List<String> expeditionWorlds;
  private Gson gson = new Gson();
  
  public List<MobHologramTask> getTasks() {
    return this.tasks;
  }
  
  public List<String> getExpeditionWorlds() {
    return this.expeditionWorlds;
  }
  
  private final Map<UUID, Map<String, String>> inExpeditions = new HashMap<>();
  @Getter private final HashMap<UUID, List<String>> toggledRewards = new HashMap<>();
  @Getter private final HashMap<UUID, Boolean> filterEnabled = new HashMap<>();

  public Map<UUID, Map<String, String>> getInExpeditions() {
    return this.inExpeditions;
  }
  
  public ExpeditionManager() {
    this.expeditionWorlds = Arrays.asList("exp_uncharted_isles_1", "exp_uncharted_isles_2", "exp_uncharted_isles_3", "exp_uncharted_isles_4");
  }
  
  public void addPlayerToExpeditions(Player player, World world) {
    if (!this.inExpeditions.containsKey(player.getUniqueId()))
      player.sendMessage(ExpeditionPlugin.prefix("&7You have joined an expedition."));
    this.inExpeditions.compute(player.getUniqueId(), (uuid, stringMap) -> new HashMap()).put(world.getName(), "None");
  }
  
  public void setPlayerTier(Player player, ExpeditionTier tier) {
    if (!this.inExpeditions.containsKey(player.getUniqueId()))
      return; 
    String string = this.inExpeditions.get(player.getUniqueId()).keySet().stream().findFirst().orElse("none");
    this.inExpeditions.get(player.getUniqueId()).replace(string, tier.name());
  }
  
  public void removePlayerFromExpeditions(Player player) {
    this.inExpeditions.remove(player.getUniqueId());
    player.sendMessage(ExpeditionPlugin.prefix("&cYou have left your current expedition."));
  }
  
  public ChestLocation getChestByUUID(UUID uuid) {
    return this.locations.stream().filter(chestLocation -> chestLocation.getAssignedUUID().equals(uuid)).findFirst().orElse(null);
  }
  
  public ExpeditionTier getFromMaterial(ItemStack itemStack) {
    if (itemStack == null || itemStack.getType() == Material.AIR)
      return null; 
    NBTItem item = new NBTItem(itemStack);
    if (!item.hasKey("expoChest"))
      return null; 
    return ExpeditionTier.fromName(item.getString("expoTier"));
  }
  
  public ItemStack makeBuilder(ExpeditionTier tier) {
    ItemBuilder builder = new ItemBuilder(Material.CHEST).name("&c&lExpedition Chest Placer");
    builder.lore("");
    builder.lore("&7Place me to start an expedition.");
    NBTItem item = new NBTItem(builder);
    item.setBoolean("expoChest", Boolean.TRUE);
    item.setString("expoTier", tier.name());
    return item.getItem();
  }
  
  public boolean isChestPlacer(ItemStack item) {
    return (item != null && item.getType() != Material.AIR && new NBTItem(item).hasKey("expoChest"));
  }
  
  public void queueTeleport(Player player, Location location) {
    CompletableFuture<Boolean> future = new CompletableFuture<>();
    ExpeditionPlugin.getInstance().getEssentials().getUser(player).getAsyncTeleport().teleport(location, null, PlayerTeleportEvent.TeleportCause.COMMAND, future);
    future.thenAccept((Consumer<? super Boolean>)(aBoolean -> {
          if (aBoolean) {
            ExpeditionJoinEvent event = new ExpeditionJoinEvent(player);
            Bukkit.getPluginManager().callEvent(event);
          } 
        }));
  }

  public void saveToggledRewards(File file) {
    try (Writer writer = new FileWriter(file)) {
      gson.toJson(toggledRewards, writer);
    } catch (IOException e) {
      e.printStackTrace();
    }
  }

  public void loadToggledRewards(File file) {
    if (!file.exists()) return;

    try (Reader reader = new FileReader(file)) {
      Type type = new TypeToken<HashMap<UUID, List<String>>>() {}.getType();
      HashMap<UUID, List<String>> loadedRewards = gson.fromJson(reader, type);

      if (loadedRewards != null) {
        for (UUID uuid : loadedRewards.keySet()) {
          toggledRewards.put(uuid, loadedRewards.get(uuid));
        }
      }
    } catch (IOException e) {
      e.printStackTrace();
    }
  }

}


/*
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.2.26
 */