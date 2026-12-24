package org.infusedpvp.revives.struct;

import com.fasterxml.jackson.annotation.JsonIgnore;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;
import org.bukkit.inventory.ItemStack;
import org.infusedpvp.commons.utils.DeserializedItemStack;
import org.infusedpvp.revives.RevivePlugin;

public class PlayerDeath {
   private long timeOfDeath;
   private List<String> serializedArmor;
   private List<String> serializedInventory;
   private UUID killerUUID;
   private String killerName;
   private EnchantInfo info;
   @JsonIgnore
   private List<ItemStack> armor;
   @JsonIgnore
   private List<ItemStack> inventory;

   @JsonIgnore
   public List<ItemStack> getArmor() {
      if (this.armor == null) {
         this.armor = new ArrayList<>();
         this.armor.addAll(this.serializedArmor.stream()
                 .map(s -> new DeserializedItemStack(s).get())
                 .collect(Collectors.toList()));
      }
      return this.armor;
   }

   @JsonIgnore
   public List<ItemStack> getInventory() {
      if (this.inventory == null) {
         this.inventory = new ArrayList<>();
         this.inventory.addAll(this.serializedInventory.stream()
                 .map(s -> new DeserializedItemStack(s).get())
                 .collect(Collectors.toList()));
      }
      return this.inventory;
   }

   @JsonIgnore
   public void save(UUID uuid) {
      List<PlayerDeath> deaths = RevivePlugin.getInstance().getReviveManager()
              .getPlayerDeaths()
              .getOrDefault(uuid, new ArrayList<>());
      deaths.add(this);
   }

   @JsonIgnore
   public int getAge() {
      long now = System.currentTimeMillis();
      long then = this.timeOfDeath;
      return (int) ((now - then) / 1000L);
   }

   public long getTimeOfDeath() {
      return this.timeOfDeath;
   }

   public List<String> getSerializedArmor() {
      return this.serializedArmor;
   }

   public List<String> getSerializedInventory() {
      return this.serializedInventory;
   }

   public UUID getKillerUUID() {
      return this.killerUUID;
   }

   public String getKillerName() {
      return this.killerName;
   }

   public EnchantInfo getInfo() {
      return this.info;
   }

   public void setTimeOfDeath(long timeOfDeath) {
      this.timeOfDeath = timeOfDeath;
   }

   public void setSerializedArmor(List<String> serializedArmor) {
      this.serializedArmor = serializedArmor;
   }

   public void setSerializedInventory(List<String> serializedInventory) {
      this.serializedInventory = serializedInventory;
   }

   public void setKillerUUID(UUID killerUUID) {
      this.killerUUID = killerUUID;
   }

   public void setKillerName(String killerName) {
      this.killerName = killerName;
   }

   public void setInfo(EnchantInfo info) {
      this.info = info;
   }

   public void setArmor(List<ItemStack> armor) {
      this.armor = armor;
   }

   public void setInventory(List<ItemStack> inventory) {
      this.inventory = inventory;
   }

   @Override
   public boolean equals(Object o) {
      if (o == this) return true;
      if (!(o instanceof PlayerDeath)) return false;
      PlayerDeath other = (PlayerDeath) o;
      if (!other.canEqual(this)) return false;
      if (this.getTimeOfDeath() != other.getTimeOfDeath()) return false;

      if (!equalsNullable(this.getSerializedArmor(), other.getSerializedArmor())) return false;
      if (!equalsNullable(this.getSerializedInventory(), other.getSerializedInventory())) return false;
      if (!equalsNullable(this.getKillerUUID(), other.getKillerUUID())) return false;
      if (!equalsNullable(this.getKillerName(), other.getKillerName())) return false;
      if (!equalsNullable(this.getInfo(), other.getInfo())) return false;
      if (!equalsNullable(this.getArmor(), other.getArmor())) return false;
      return equalsNullable(this.getInventory(), other.getInventory());
   }

   private boolean equalsNullable(Object a, Object b) {
      return (a == null && b == null) || (a != null && a.equals(b));
   }

   protected boolean canEqual(Object other) {
      return other instanceof PlayerDeath;
   }

   @Override
   public int hashCode() {
      int result = 1;
      long $timeOfDeath = this.getTimeOfDeath();
      result = result * 59 + (int) ($timeOfDeath >>> 32 ^ $timeOfDeath);
      result = result * 59 + (this.getSerializedArmor() == null ? 43 : this.getSerializedArmor().hashCode());
      result = result * 59 + (this.getSerializedInventory() == null ? 43 : this.getSerializedInventory().hashCode());
      result = result * 59 + (this.getKillerUUID() == null ? 43 : this.getKillerUUID().hashCode());
      result = result * 59 + (this.getKillerName() == null ? 43 : this.getKillerName().hashCode());
      result = result * 59 + (this.getInfo() == null ? 43 : this.getInfo().hashCode());
      result = result * 59 + (this.getArmor() == null ? 43 : this.getArmor().hashCode());
      result = result * 59 + (this.getInventory() == null ? 43 : this.getInventory().hashCode());
      return result;
   }

   @Override
   public String toString() {
      return "PlayerDeath(timeOfDeath=" + this.getTimeOfDeath() +
              ", serializedArmor=" + this.getSerializedArmor() +
              ", serializedInventory=" + this.getSerializedInventory() +
              ", killerUUID=" + this.getKillerUUID() +
              ", killerName=" + this.getKillerName() +
              ", info=" + this.getInfo() +
              ", armor=" + this.getArmor() +
              ", inventory=" + this.getInventory() + ")";
   }
}
