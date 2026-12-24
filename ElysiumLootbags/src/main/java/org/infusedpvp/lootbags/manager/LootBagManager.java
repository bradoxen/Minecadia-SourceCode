package org.infusedpvp.lootbags.manager;

import com.fasterxml.jackson.annotation.JsonAutoDetect;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.databind.introspect.VisibilityChecker;
import com.google.common.collect.Lists;
import java.io.File;
import java.io.IOException;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import org.bukkit.plugin.java.JavaPlugin;
import org.infusedpvp.lootbags.LootBagPlugin;
import org.infusedpvp.lootbags.struct.LootBag;

public class LootBagManager {
  private final JavaPlugin plugin;
  
  private final String path;
  
  private final String file;
  
  private List<LootBag> LootBags = Lists.newArrayList();
  
  private List<LootBag> originalDump;
  
  public LootBagManager(JavaPlugin plugin, String path, String file) {
    this.plugin = plugin;
    this.path = path;
    this.file = file;
    initialize();
  }
  
  public static LootBagManager getInstance() {
    return LootBagPlugin.getInstance().getManager();
  }
  
  public void addLootBag(LootBag LootBag2) {
    this.LootBags.add(LootBag2);
    this.originalDump.add(LootBag2);
  }
  
  public void initialize() {
    File file = new File(this.path);
    if (!file.exists())
      file.mkdir(); 
    if (!(file = new File(this.path + "/" + this.file)).exists())
      try {
        file.createNewFile();
      } catch (IOException e) {
        throw new RuntimeException(e);
      }  
  }
  
  public LootBag getByName(String name) {
    for (LootBag LootBag2 : this.LootBags) {
      if (!LootBag2.getInternalName().equalsIgnoreCase(name))
        continue; 
      return LootBag2;
    } 
    return null;
  }
  
  public LootBag findLootBag(String name) {
    for (LootBag LootBag2 : this.LootBags) {
      if (!LootBag2.getInternalName().equalsIgnoreCase(name))
        continue; 
      return LootBag2;
    } 
    return null;
  }
  
  public boolean isLootBag(String name) {
    for (LootBag LootBag2 : this.LootBags) {
      if (!LootBag2.getInternalName().equalsIgnoreCase(name))
        continue; 
      return true;
    } 
    return false;
  }
  
  public void removeLootBag(LootBag bag) {
    if (bag == null)
      return; 
    this.LootBags.remove(bag);
    File file = new File(getPath() + "/lootbags/" + bag.getInternalName());
    if (file.exists())
      file.delete(); 
  }
  
  public LootBag findShowcasedLootBag() {
    return getLootBags().stream().filter(LootBag::isShowcasedLootBag).findFirst().orElse(null);
  }
  
  public boolean isAlreadyToggled() {
    return (findShowcasedLootBag() != null);
  }
  
  public void loadFromDisk() {
    File file = new File(getPath() + "/lootbags");
    this.LootBags = Lists.newArrayList();
    if (!file.exists())
      return; 
    ObjectMapper mapper = new ObjectMapper();
    mapper.disable(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES);
    mapper.setVisibility(VisibilityChecker.Std.defaultInstance().withFieldVisibility(JsonAutoDetect.Visibility.ANY));
    for (File f : Objects.requireNonNull(file.listFiles())) {
      try {
        this.LootBags.add(mapper.readValue(f, LootBag.class));
      } catch (Exception e) {}
    } 
    this.LootBags.sort(Comparator.comparing(LootBag::getInternalName));
    this.originalDump = Lists.newArrayList(this.LootBags);
  }
  
  public void saveToDisk() {
    File file = new File(this.path + "/lootbags");
    file.mkdir();
    ObjectMapper mapper = new ObjectMapper();
    mapper.enable(SerializationFeature.INDENT_OUTPUT);
    for (LootBag LootBag2 : this.originalDump) {
      if (!this.LootBags.contains(LootBag2)) {
        new File(this.path + "/lootbags/" + LootBag2.getInternalName() + ".json").delete();
        continue;
      } 
      file = new File(this.path + "/lootbags/" + LootBag2.getInternalName() + ".json");
      if (file.exists())
        file.delete(); 
      try {
        file.createNewFile();
      } catch (IOException e) {
        throw new RuntimeException(e);
      } 
      try {
        mapper.writeValue(file, LootBag2);
      } catch (IOException e) {
        throw new RuntimeException(e);
      } 
    } 
    this.originalDump = Lists.newArrayList(this.LootBags);
  }
  
  public JavaPlugin getPlugin() {
    return this.plugin;
  }
  
  public String getPath() {
    return this.path;
  }
  
  public String getFile() {
    return this.file;
  }
  
  public List<LootBag> getLootBags() {
    return this.LootBags;
  }
  
  public List<LootBag> getOriginalDump() {
    return this.originalDump;
  }
}


/*
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.2.26
 */