package org.infusedpvp.kits.struct;

import com.earth2me.essentials.I18n;
import com.earth2me.essentials.User;
import com.earth2me.essentials.utils.DateUtil;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.google.common.collect.Lists;
import java.util.ArrayList;
import java.util.GregorianCalendar;
import java.util.HashMap;
import java.util.List;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.infusedpvp.enchants.enchant.EnchantManager;
import org.infusedpvp.enchants.enchant.EnchantType;
import org.infusedpvp.enchants.enchant.InfusedEnchant;
import org.infusedpvp.enchants.item.scroll.TransmogScroll;
import org.infusedpvp.enchants.struct.Rarity;
import org.infusedpvp.enchants.util.RandomUtil;
import org.infusedpvp.kits.KitsPlugin;

public class KitData {
  private String internalName;
  
  private String displayName;
  
  private String permission;
  
  private Material icon;
  
  private List<String> lore;
  
  private List<KitReward> inventory;
  
  private int cooldown;
  
  private boolean oneTimeUse;
  
  private KitType kitType;
  
  private boolean allowCDShards;
  
  private int slot;
  
  public KitData() {}
  
  public KitData(String internalName) {
    this.internalName = internalName;
    this.displayName = "&c" + internalName;
    this.permission = "infused.kits." + internalName;
    this.icon = Material.DIAMOND;
    this.lore = Lists.newArrayList();
    this.inventory = Lists.newArrayList();
    this.cooldown = 86400;
    this.allowCDShards = true;
    this.oneTimeUse = false;
    this.kitType = KitType.NORMAL;
  }
  
  @JsonIgnore
  public List<ItemStack> getInventoryContents() {
    ArrayList<ItemStack> all = new ArrayList<>();
    this.inventory.forEach(s -> all.add(s.getItemStack()));
    return all;
  }
  
  public KitType getKitType() {
    return this.kitType;
  }
  
  public void setKitType(KitType kitType) {
    this.kitType = kitType;
  }
  
  @JsonIgnore
  public void executeKit(Player player) {
    ArrayList<KitReward> certain = Lists.newArrayList();
    for (int i = 0; i < getInventory().size(); i++) {
      KitReward reward = getInventory().get(i);
      if (reward.getChance() >= 1.0D) {
        certain.add(reward);
      } else if (Math.random() <= reward.getChance()) {
        certain.add(reward);
      } 
    } 
    for (KitReward reward : certain) {
      ItemStack item = reward.getItemStack();
      HashMap<InfusedEnchant, Integer> heroicEnchants = new HashMap<>();
      if (!reward.getEnchants().isEmpty())
        for (KitEnchant enchant : reward.getEnchants()) {
          InfusedEnchant infusedEnchant = EnchantManager.getInfusedEnchants().get(enchant.getEnchant());
          if (enchant.getChance() >= 1.0D) {
            if (EnchantType.fromName(enchant.getEnchant()).getRarity() == Rarity.HEROIC) {
              heroicEnchants.put(infusedEnchant, RandomUtil.getRandInt(enchant.getMin(), enchant.getMax()));
              continue;
            } 
            infusedEnchant.addToItem(item, RandomUtil.getRandInt(enchant.getMin(), enchant.getMax()));
            continue;
          } 
          if (Math.random() > enchant.getChance())
            continue; 
          if (EnchantType.fromName(enchant.getEnchant()).getRarity() == Rarity.HEROIC) {
            heroicEnchants.put(infusedEnchant, RandomUtil.getRandInt(enchant.getMin(), enchant.getMax()));
            continue;
          } 
          infusedEnchant.addToItem(item, RandomUtil.getRandInt(enchant.getMin(), enchant.getMax()));
        }  
      for (InfusedEnchant infusedEnchant : heroicEnchants.keySet()) {
        if (infusedEnchant.getRequirement() != null)
          infusedEnchant.getRequirement().removeFromItem(item); 
        infusedEnchant.addToItem(item, heroicEnchants.get(infusedEnchant));
      } 
      item.setAmount((reward.getMin() == reward.getMax()) ? reward.getMax() : RandomUtil.getRandInt(reward.getMin(), reward.getMax()));
      if (!reward.getEnchants().isEmpty())
        TransmogScroll.get().tryToApply(player, item, new ItemStack(Material.STONE)); 
      player.getInventory().addItem(item);
    } 
    player.sendMessage(KitsPlugin.prefix("You have successfully used your {0}&7 kit.", this.displayName));
  }
  
  @JsonIgnore
  public void setTime(User user) {
    GregorianCalendar time = new GregorianCalendar();
    user.setKitTimestamp(getInternalName().toLowerCase(), time.getTimeInMillis());
  }
  
  @JsonIgnore
  public boolean hasDelay(User user) {
    return hasDelay(user, false);
  }
  
  @JsonIgnore
  public boolean hasDelay(User user, boolean message) {
    long nextUse = getNextUse(user);
    if (nextUse == 0L)
      return false; 
    if (message)
      user.sendMessage(I18n.tl("kitTimed", DateUtil.formatDateDiff(nextUse)));
    return true;
  }
  
  @JsonIgnore
  public long getNextUse(User user) {
    if (user.isAuthorized("factions.gkits.exemptdelay") || (user.getBase() != null && user.getBase().isOp()))
      return 0L;

    GregorianCalendar time = new GregorianCalendar();
    double delay;

    if(this.getKitType() == KitType.VKIT) {
      delay = 259200.0D;
    } else {
      delay = 86400.0D;
    }

    long lastTime = user.getKitTimestamp(getInternalName().toLowerCase());
    GregorianCalendar delayTime = new GregorianCalendar();

    delayTime.setTimeInMillis(lastTime);

    delayTime.add(13, (int)delay);
    delayTime.add(14, (int)(delay * 1000.0D % 1000.0D));

    if (lastTime == 0L || lastTime > time.getTimeInMillis())
      return 0L;

    if (delayTime.before(time))
      return 0L;

    return delayTime.getTimeInMillis();
  }
  
  public List<KitReward> getInventory() {
    return this.inventory;
  }
  
  public void setInventory(List<KitReward> inventory) {
    this.inventory = inventory;
  }
  
  public int getSlot() {
    return this.slot;
  }
  
  public void setSlot(int i) {
    this.slot = i;
  }
  
  public String getInternalName() {
    return this.internalName;
  }
  
  public void setInternalName(String internalName) {
    this.internalName = internalName;
  }
  
  public String getDisplayName() {
    return this.displayName;
  }
  
  public void setDisplayName(String displayName) {
    this.displayName = displayName;
  }
  
  public List<String> getLore() {
    return this.lore;
  }
  
  public void setLore(List<String> lore) {
    this.lore = lore;
  }
  
  public boolean isAllowCDShards() {
    return this.allowCDShards;
  }
  
  public void setAllowCDShards(boolean a) {
    this.allowCDShards = a;
  }
  
  public int getCooldown() {
    return this.cooldown;
  }
  
  public void setCooldown(int cooldown) {
    this.cooldown = cooldown;
  }
  
  public Material getIcon() {
    return this.icon;
  }
  
  public void setIcon(Material icon) {
    this.icon = icon;
  }
  
  public String getPermission() {
    return this.permission;
  }
  
  public void setPermission(String permission) {
    this.permission = permission;
  }
  
  public boolean isOneTimeUse() {
    return this.oneTimeUse;
  }
  
  public void setOneTimeUse(boolean oneTimeUse) {
    this.oneTimeUse = oneTimeUse;
  }
}


/*
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.2.26
 */