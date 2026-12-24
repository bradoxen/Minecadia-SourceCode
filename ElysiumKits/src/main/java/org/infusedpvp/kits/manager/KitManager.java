package org.infusedpvp.kits.manager;

import com.fasterxml.jackson.annotation.JsonAutoDetect;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.databind.introspect.VisibilityChecker;
import com.google.common.collect.Lists;
import java.io.File;
import java.io.IOException;
import java.util.List;
import java.util.Objects;
import org.infusedpvp.commons.utils.Logger;
import org.infusedpvp.kits.KitsPlugin;
import org.infusedpvp.kits.struct.KitData;

public class KitManager {
  private final String path;
  
  private final String file;
  
  private final List<KitData> registeredKits;
  
  public String getPath() {
    return this.path;
  }
  
  public String getFile() {
    return this.file;
  }
  
  public List<KitData> getRegisteredKits() {
    return this.registeredKits;
  }
  
  public KitManager(String path, String file) {
    this.path = path;
    this.file = file;
    this.registeredKits = Lists.newArrayList();
    initialize();
  }
  
  public static KitManager getInstance() {
    return KitsPlugin.getInstance().getKitManager();
  }
  
  public void registerKit(KitData kitData) {
    this.registeredKits.add(kitData);
    Logger.log(KitsPlugin.getInstance(), "Registered " + kitData.getInternalName() + " Kit");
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
  
  public KitData findKit(String name) {
    return this.registeredKits.stream().filter(crate -> name.equalsIgnoreCase(crate.getInternalName())).findFirst().orElse(null);
  }
  
  public void loadFromDisk() {
    File file = new File(getPath() + "/kits");
    if (!file.exists())
      return; 
    ObjectMapper mapper = new ObjectMapper();
    mapper.disable(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES);
    mapper.setVisibility(VisibilityChecker.Std.defaultInstance().withFieldVisibility(JsonAutoDetect.Visibility.ANY));
    for (File f : Objects.requireNonNull(file.listFiles())) {
      KitData kit = null;
      try {
        kit = mapper.readValue(f, KitData.class);
      } catch (IOException e) {
        throw new RuntimeException(e);
      } 
      this.registeredKits.add(kit);
    } 
  }
  
  public void saveToDisk() {
    File file = new File(this.path + "/kits");
    file.mkdir();
    ObjectMapper mapper = new ObjectMapper();
    mapper.enable(SerializationFeature.INDENT_OUTPUT);
    for (KitData kitData : this.registeredKits) {
      if (!this.registeredKits.contains(kitData)) {
        new File(this.path + "/kits/" + kitData.getInternalName() + ".json").delete();
        continue;
      } 
      file = new File(this.path + "/kits/" + kitData.getInternalName() + ".json");
      if (file.exists())
        file.delete(); 
      try {
        file.createNewFile();
      } catch (IOException e) {
        throw new RuntimeException(e);
      } 
      try {
        mapper.writeValue(file, kitData);
      } catch (IOException e) {
        throw new RuntimeException(e);
      } 
    } 
  }
}


/*
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.2.26
 */