package org.infusedpvp.enchants.item;

import org.infusedpvp.enchants.item.books.EnchantBook;
import org.infusedpvp.enchants.item.crystals.SlotCrystal;
import org.infusedpvp.enchants.item.misc.HolyWater;
import org.infusedpvp.enchants.item.orbs.ArmorOrb;
import org.infusedpvp.enchants.item.orbs.WeaponOrb;
import org.infusedpvp.enchants.item.scroll.BlackScroll;
import org.infusedpvp.enchants.item.scroll.CleanseScroll;
import org.infusedpvp.enchants.item.scroll.FounderScroll;
import org.infusedpvp.enchants.item.scroll.HolyWhiteScroll;
import org.infusedpvp.enchants.item.scroll.StatTrackerScroll;
import org.infusedpvp.enchants.item.scroll.TransmogScroll;
import org.infusedpvp.enchants.item.scroll.WhiteScroll;
import org.infusedpvp.enchants.item.shard.DepthStriderShard;

public enum ItemType {
  SLOT_CRYSTAL(new SlotCrystal()),
  ARMOR_ORB(new ArmorOrb()),
  WEAPON_ORB(new WeaponOrb()),
  ENCHANT_BOOK(new EnchantBook()),
  HOLY_WHITE_SCROLL(new HolyWhiteScroll()),
  BLACK_SCROLL(new BlackScroll()),
  WHITE_SCROLL(new WhiteScroll()),
  TRANSMOG_SCROLL(new TransmogScroll()),
  DEPTH_SHARD(new DepthStriderShard()),
  FOUNDER_SCROLL(new FounderScroll());
  
  private final ApplicableItem item;
  
  private final Class<? extends ApplicableItem> itemClass;
  
  ItemType(ApplicableItem item) {
    this.item = item;
    this.itemClass = item.getClass();
  }
  
  public ApplicableItem getItem() {
    return this.item;
  }
  
  public Class<? extends ApplicableItem> getItemClass() {
    return this.itemClass;
  }
}


/*
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.2.26
 */