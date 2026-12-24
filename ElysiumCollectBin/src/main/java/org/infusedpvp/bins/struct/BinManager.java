package org.infusedpvp.bins.struct;

import com.fasterxml.jackson.annotation.JsonAutoDetect;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.databind.introspect.VisibilityChecker;
import com.fasterxml.jackson.databind.util.StdDateFormat;
import com.google.common.collect.Lists;
import java.io.File;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;
import org.bukkit.entity.Player;
import org.infusedpvp.bins.BinPlugin;
import org.infusedpvp.commons.utils.DeserializedItemStack;

public class BinManager {
  private final Map<UUID, List<CollectionItem>> uuidListMap;
  
  private final BinPlugin plugin;
  
  private final File dataFolder;
  
  private final ObjectMapper mapper;
  
  public Map<UUID, List<CollectionItem>> getUuidListMap() {
    return this.uuidListMap;
  }
  
  public BinPlugin getPlugin() {
    return this.plugin;
  }
  
  public File getDataFolder() {
    return this.dataFolder;
  }
  
  public ObjectMapper getMapper() {
    return this.mapper;
  }
  
  public BinManager(BinPlugin plugin) {
    this.plugin = plugin;
    this.dataFolder = plugin.getDataFolder();
    this.uuidListMap = new ConcurrentHashMap<>();
    this.mapper = new ObjectMapper();
    this.mapper.disable(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES);
    this.mapper.setVisibility(VisibilityChecker.Std.defaultInstance().withFieldVisibility(JsonAutoDetect.Visibility.ANY));
    this.mapper.setDateFormat(new StdDateFormat());
    this.mapper.enable(SerializationFeature.INDENT_OUTPUT);
    initialize();
  }
  
  public void addItem(Player player, CollectionItem item) {
    this.uuidListMap.getOrDefault(player.getUniqueId(), Lists.newArrayList()).add(item);
  }
  
  public List<CollectionItem> getFromType(Player player, CollectionType type) {
    return this.uuidListMap.get(player.getUniqueId()).stream().filter(item -> (item.getType() == type)).collect(Collectors.toList());
  }
  
  private void initialize() {
    File data = new File(this.dataFolder, "data");
    if (!data.exists())
      data.mkdir(); 
  }
  
  public void loadPlayerData(Player player) {
    File file = new File(this.dataFolder, "data/" + player.getUniqueId() + ".json");
    if (!file.exists()) {
      this.uuidListMap.put(player.getUniqueId(), Lists.newArrayList());
      return;
    } 
    try {
      List<CollectionItem> itemsListed = this.mapper.readValue(file, new TypeReference<List<CollectionItem>>() {
          
          });
      if (itemsListed == null || itemsListed.isEmpty()) {
        this.uuidListMap.put(player.getUniqueId(), Lists.newArrayList());
        return;
      } 
      for (CollectionItem collectionItem : itemsListed)
        collectionItem.setItem(new DeserializedItemStack(collectionItem.getSerializedItem()).get()); 
      this.uuidListMap.put(player.getUniqueId(), itemsListed);
    } catch (Exception e) {
      e.printStackTrace();
    } 
  }
  
  public void savePlayerData(Player player) {
    if (!this.uuidListMap.containsKey(player.getUniqueId()))
      return; 
    try {
      File file = new File(this.dataFolder, "data/" + player.getUniqueId() + ".json");
      if (!file.exists())
        file.createNewFile(); 
      this.mapper.writeValue(file, this.uuidListMap.get(player.getUniqueId()));
      this.uuidListMap.remove(player.getUniqueId());
    } catch (Exception e) {
      e.printStackTrace();
    } 
  }
  
  public void savePlayerData(UUID uuid) {
    if (!this.uuidListMap.containsKey(uuid))
      return; 
    try {
      File file = new File(this.dataFolder, "data/" + uuid + ".json");
      if (!file.exists())
        file.createNewFile(); 
      this.mapper.writeValue(file, this.uuidListMap.get(uuid));
      this.uuidListMap.remove(uuid);
    } catch (Exception e) {
      e.printStackTrace();
    } 
  }
}


/*
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.2.26
 */