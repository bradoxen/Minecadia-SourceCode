package org.infusedpvp.bins.struct;

import com.fasterxml.jackson.annotation.JsonIgnore;
import org.bukkit.inventory.ItemStack;
import org.infusedpvp.commons.utils.DeserializedItemStack;

public class CollectionItem {
  private CollectionType type;
  
  private Long date;
  
  private String serializedItem;
  
  private String origin;
  
  @JsonIgnore
  private ItemStack item;
  
  public void setType(CollectionType type) {
    this.type = type;
  }
  
  public CollectionType getType() {
    return this.type;
  }
  
  public void setDate(Long date) {
    this.date = date;
  }
  
  public Long getDate() {
    return this.date;
  }
  
  public void setSerializedItem(String serializedItem) {
    this.serializedItem = serializedItem;
  }
  
  public String getSerializedItem() {
    return this.serializedItem;
  }
  
  public void setOrigin(String origin) {
    this.origin = origin;
  }
  
  public String getOrigin() {
    return this.origin;
  }
  
  public CollectionItem(CollectionType type, Long date, String serializedItem) {
    this.type = type;
    this.date = date;
    this.serializedItem = serializedItem;
    this.origin = "???";
    if (serializedItem != null && !serializedItem.isEmpty())
      this.item = new DeserializedItemStack(serializedItem).get(); 
  }
  
  public CollectionItem() {}
  
  @JsonIgnore
  public ItemStack getItem() {
    if (this.item == null)
      this.item = new DeserializedItemStack(this.serializedItem).get(); 
    return this.item;
  }
  
  @JsonIgnore
  public void setItem(ItemStack item) {
    this.item = item;
  }
}


/*
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.2.26
 */