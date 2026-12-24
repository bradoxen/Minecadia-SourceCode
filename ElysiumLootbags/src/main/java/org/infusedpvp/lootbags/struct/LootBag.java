package org.infusedpvp.lootbags.struct;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.google.common.collect.Lists;
import com.massivecraft.factions.shade.nbtapi.NBTItem;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.ThreadLocalRandom;
import java.util.function.Consumer;
import java.util.stream.Collectors;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.infusedpvp.commons.item.ItemBuilder;
import org.infusedpvp.commons.utils.DeserializedItemStack;
import org.infusedpvp.commons.utils.SerializedItemStack;
import org.infusedpvp.commons.utils.StringUtil;
import org.infusedpvp.features.FeatureManager;
import org.infusedpvp.features.types.noties.NotificationFeature;
import org.infusedpvp.features.types.noties.data.NotificationType;
import org.infusedpvp.lootbags.LootBagPlugin;
import org.infusedpvp.lootbags.menus.hype.HypeBox;
import org.infusedpvp.lootmanager.struct.Reward;
import org.infusedpvp.lootmanager.utils.RewardUtils;
import org.infusedpvp.modules.utils.ItemUtil;

public class LootBag {
  private String internalName;
  
  private String displayName;
  
  private String item;
  
  private List<Reward> rewards;
  
  private List<Reward> jackpotRewards;
  
  private List<Reward> bonusRewards;
  
  private int minRewards;
  
  private int maxRewards;
  
  private boolean broadcast;
  
  private boolean bundle;
  
  private boolean glowing;
  
  private boolean bonusLore;
  
  private boolean rewardLore;
  
  private boolean alwaysMax;
  
  private boolean showcasedLootBag;
  
  private AnimationType animationType;
  
  private CrateType type;
  
  public LootBag(String internalName) {
    this.internalName = internalName;
    this.displayName = "&6" + internalName;
    this.item = new SerializedItemStack(new ItemBuilder(Material.CHEST).name(this.displayName)).get();
    this.rewards = Lists.newArrayList();
    this.jackpotRewards = Lists.newArrayList();
    this.bonusRewards = Lists.newArrayList();
    this.minRewards = 1;
    this.maxRewards = 1;
    this.broadcast = false;
    this.bundle = false;
    this.glowing = false;
    this.bonusLore = true;
    this.alwaysMax = true;
    this.showcasedLootBag = false;
    this.rewardLore = true;
    this.type = CrateType.LOOTBAG;
    this.animationType = AnimationType.NORMAL;
  }
  
  public LootBag() {}
  
  @JsonIgnore
  public String getDisplayName() {
    ItemStack item = new DeserializedItemStack(this.item).get();
    ItemMeta meta = item.getItemMeta();
    return meta.hasDisplayName() ? meta.getDisplayName() : item.getType().name();
  }
  
  public void setDisplayName(String displayName) {
    this.displayName = displayName;
  }
  
  @JsonIgnore
  public void setDisplay(String displayName) {
    ItemStack item = new DeserializedItemStack(this.item).get();
    ItemMeta meta = item.getItemMeta();
    meta.setDisplayName(StringUtil.color(displayName));
    item.setItemMeta(meta);
    this.item = new SerializedItemStack(item).get();
  }
  
  @JsonIgnore
  public Material getMaterial() {
    ItemStack item = new DeserializedItemStack(this.item).get();
    return item.getType();
  }
  
  @JsonIgnore
  public void setMaterial(Material material) {
    ItemStack item = new DeserializedItemStack(this.item).get();
    item.setType(material);
    this.item = new SerializedItemStack(item).get();
  }
  
  @JsonIgnore
  public List<String> getLore() {
    ItemStack item = new DeserializedItemStack(this.item).get();
    ItemMeta meta = item.getItemMeta();
    return meta.hasLore() ? meta.getLore() : Lists.newArrayList();
  }
  
  @JsonIgnore
  public void setLore(List<String> lore) {
    ItemStack item = new DeserializedItemStack(this.item).get();
    ItemMeta meta = item.getItemMeta();
    meta.setLore(lore);
    item.setItemMeta(meta);
    this.item = new SerializedItemStack(item).get();
  }
  
  @JsonIgnore
  public ItemStack getItemStack() {
    return new DeserializedItemStack(this.item).get();
  }
  
  @JsonIgnore
  public void addReward(ItemStack item) {
    this.rewards.add(new Reward(item));
  }
  
  @JsonIgnore
  public void addBonus(Reward reward) {
    this.bonusRewards.add(reward);
  }
  
  @JsonIgnore
  public void addJackpot(Reward reward) {
    this.jackpotRewards.add(reward);
  }
  
  @JsonIgnore
  public ItemStack getItemDisplay() {
    ItemBuilder builder = new ItemBuilder(getItemStack()).name(getDisplayName());
    return builder;
  }
  
  @JsonIgnore
  public ItemStack getLootBag() {
    ItemBuilder builder = new ItemBuilder(getItemStack()).name(getDisplayName());
    if (this.type != CrateType.MONTHLY) {
      if (this.bonusLore) {
        LootBagPlugin.getInstance().getConfig().getStringList("bonus-lore").forEach(s -> builder.lore(s.replace("%amount%", (this.minRewards == this.maxRewards) ? ("" + this.maxRewards) : (this.minRewards + " - " + this.maxRewards))));
        builder.lore("");
      } 
      if (this.rewardLore) {
        if (!this.bonusRewards.isEmpty()) {
          builder.lore("&f&lBonus Rewards &f&l(&7" + this.bonusRewards.size() + " items&f&l)");
          for (Reward reward2 : this.bonusRewards) {
            String rewardDisplayName = ItemUtil.getDisplayName(reward2.getItemStack());
            builder.lore(" &f&l• &f&l" + reward2.getItemStack().getAmount() + "x &r" + rewardDisplayName);
          } 
          if (isRewardLore())
            builder.lore(""); 
        } 
        String rewardsTitle = isBundle() ? "&f&lBundle Rewards" : "&f&lRandom Rewards";
        String rewardsCount = String.valueOf(getMaxRewards());
        if (getMaxRewards() != getMinRewards())
          rewardsCount = getMinRewards() + " - " + getMaxRewards(); 
        builder.lore(rewardsTitle + " &f&l(&7" + rewardsCount + " items&f&l)");
        if (this.rewards.isEmpty()) {
          builder.lore("&fThis Loot Bag has no rewards :(");
        } else {
          for (Reward reward3 : this.rewards) {
            String rewardDisplayName = ItemUtil.getDisplayName(reward3.getItemStack());
            builder.lore(" &f&l• &f&l" + reward3.getItemStack().getAmount() + "x &r" + rewardDisplayName);
          } 
        } 
      } 
    } else {
      List<Reward> filteredRewards = this.rewards.stream().filter(reward -> !getBonusRewards().contains(reward)).collect(Collectors.toList());
      builder.lore("&6&lLEGENDARY");
      for (Reward reward4 : filteredRewards)
        builder.lore("&e •" + reward4.getData().displayTheString() + " &f&l" + reward4.getMax() + "x " + reward4.getItemStack().getItemMeta().getDisplayName()); 
      builder.lore("");
      builder.lore("&4&LSUPERIOR");
      List<Reward> bonus = getBonusRewards();
      for (Reward reward5 : bonus)
        builder.lore("&c&l •" + reward5.getData().displayTheString() + " &f&l" + reward5.getMax() + "x " + reward5.getItemStack().getItemMeta().getDisplayName()); 
      builder.lore("");
    } 
    NBTItem item = new NBTItem(builder);
    item.setString("lootBagType", getInternalName());
    return item.getItem();
  }
  
  @JsonIgnore
  public ItemStack getLootBag(Player player) {
    ItemBuilder builder = new ItemBuilder(getItemStack()).name(getDisplayName());
    if (this.type != CrateType.MONTHLY) {
      if (this.bonusLore)
        LootBagPlugin.getInstance().getConfig().getStringList("bonus-lore").forEach(builder::lore); 
      if (this.rewardLore) {
        if (!this.bonusRewards.isEmpty()) {
          builder.lore("&f&lBonus Rewards &f&l(&7" + this.bonusRewards.size() + " items&f&l)");
          for (Reward reward2 : this.bonusRewards) {
            String rewardDisplayName = ItemUtil.getDisplayName(reward2.getItemStack());
            builder.lore(" &f&l• &f&l" + reward2.getItemStack().getAmount() + "x &r" + rewardDisplayName);
          } 
          if (isRewardLore())
            builder.lore(""); 
        } 
        String rewardsTitle = isBundle() ? "&f&lBundle Rewards" : "&f&lRandom Rewards";
        String rewardsCount = String.valueOf(getMaxRewards());
        if (getMaxRewards() != getMinRewards())
          rewardsCount = getMinRewards() + " - " + getMaxRewards(); 
        builder.lore(rewardsTitle + " &f&l(&7" + rewardsCount + " items&f&l)");
        if (this.rewards.isEmpty()) {
          builder.lore("&fThis Loot Bag has no rewards :(");
        } else {
          for (Reward reward3 : this.rewards) {
            String rewardDisplayName = ItemUtil.getDisplayName(reward3.getItemStack());
            builder.lore("&f&l➥ &7&l" + reward3.getItemStack().getAmount() + "x &r" + rewardDisplayName);
          } 
        } 
      } 
    } else {
      ArrayList<Reward> filteredRewards = new ArrayList<>(this.rewards.stream().filter(reward -> !getBonusRewards().contains(reward)).collect(Collectors.toList()));
      builder.lore("&fUnlocked by " + player.getDisplayName() + "&f at &b&nbuy.elysiumnetwork.com");
      builder.lore("");
      builder.lore("&6&lLEGENDARY");
      for (Reward reward4 : filteredRewards)
        builder.lore("&e&l• " + reward4.getData().displayTheString() + " &f&l" + reward4.getMax() + "x " + reward4.getItemStack().getItemMeta().getDisplayName()); 
      ArrayList<Reward> bonus = new ArrayList<>(getBonusRewards());
      builder.lore("");
      builder.lore("&4&lSUPERIOR");
      for (Reward reward5 : bonus)
        builder.lore("&c&l• " + reward5.getData().displayTheString() + " &f&l" + reward5.getMax() + "x " + reward5.getItemStack().getItemMeta().getDisplayName()); 
      builder.lore("");
    } 
    NBTItem item = new NBTItem(builder);
    item.setString("lootBagType", getInternalName());
    return item.getItem();
  }
  
  @JsonIgnore
  public void executeLootBag(Player player, boolean remove) {
    if (this.type == CrateType.HYPE_BOX) {
      new HypeBox(this, player);
      if (remove) {
        ItemStack hand = player.getItemInHand();
        if (hand.getAmount() > 1) {
          hand.setAmount(hand.getAmount() - 1);
          player.setItemInHand(hand);
        } else {
          player.setItemInHand(null);
        } 
      } 
      return;
    } 
    if (this.animationType == AnimationType.CIRCLE) {
      if (LootBagPlugin.getInstance().getAnimationManager().getAnimationHashMap().containsKey(player.getUniqueId())) {
        player.sendMessage(LootBagPlugin.prefix("&cYou are currently rolling a lootbag!"));
        return;
      } 
      LootBagPlugin.getInstance().getAnimationManager().addPlayer(player, new CrateAnimation(player, this, getMaxRewards()));
      player.playSound(player.getLocation(), Sound.CHEST_OPEN, 1.0F, 0.3F);
      if (this.broadcast)
        for (Player all : Bukkit.getOnlinePlayers()) {
          if (FeatureManager.getInstance().getByClass(NotificationFeature.class).isDisabledFor(player, NotificationType.LOOTBAG))
            continue; 
          all.sendMessage("");
          all.sendMessage(StringUtil.color("&5&lInfused &7┃ &6" + player.getName() + "&f is opening " + getDisplayName()));
          all.sendMessage("");
        }  
      if (remove) {
        ItemStack hand = player.getItemInHand();
        if (hand.getAmount() > 1) {
          hand.setAmount(hand.getAmount() - 1);
          player.setItemInHand(hand);
        } else {
          player.setItemInHand(null);
        } 
      } 
      return;
    } 
    if (this.type == CrateType.LUCKY_BLOCK) {
      //new LuckyBlockMenu(this).getInventory().open(player);
      if (remove) {
        ItemStack hand = player.getItemInHand();
        if (hand.getAmount() > 1) {
          hand.setAmount(hand.getAmount() - 1);
          player.setItemInHand(hand);
        } else {
          player.setItemInHand(null);
        } 
      } 
      return;
    } 
    ArrayList<Reward> toGive = new ArrayList<>();
    List<Reward> filteredRewards = this.rewards.stream().filter(reward -> !getBonusRewards().contains(reward)).collect(Collectors.toList());
    if (isBundle()) {
      toGive.addAll(filteredRewards);
    } else {
      int random = (getMinRewards() == getMaxRewards()) ? getMaxRewards() : ThreadLocalRandom.current().nextInt(this.minRewards, this.maxRewards);
      for (int i = 0; i < random; i++) {
        Reward reward = RewardUtils.getRandomReward(filteredRewards);
        if (reward.getMaxPulls() != -1) {
          while (reward.getMaxPulls() == reward.getTimesPulled())
            reward = RewardUtils.getRandomReward(filteredRewards); 
          reward.setTimesPulled(reward.getTimesPulled() + 1);
        } 
        toGive.add(reward);
      } 
    } 
    player.playSound(player.getLocation(), Sound.CHEST_OPEN, 1.0F, 0.3F);
    if (isBroadcast()) {
      Bukkit.broadcastMessage("");
      Bukkit.broadcastMessage(StringUtil.colorFormat("{0} has opened a {1}&7 and has received the following rewards:", player.getDisplayName(), getDisplayName()));
      for (Reward reward2 : toGive) {
        ItemStack rewardItem = reward2.getItemStack();
        Bukkit.broadcastMessage(StringUtil.color(" &f&l• &7&l" + rewardItem.getAmount() + "x &r" + ItemUtil.getDisplayName(rewardItem)));
        reward2.handleGive(player);
      } 
      if (!this.bonusRewards.isEmpty()) {
        Bukkit.broadcastMessage("");
        Bukkit.broadcastMessage(StringUtil.color("&f&lBonus Items &7(" + this.bonusRewards.size() + " Items)"));
        for (Reward reward3 : this.bonusRewards) {
          reward3.handleGive(player);
          Bukkit.broadcastMessage(StringUtil.color(" &f&l• &7&l" + reward3.getItemStack().getAmount() + "x &r" + ItemUtil.getDisplayName(reward3.getItemStack())));
        } 
      } 
      Bukkit.broadcastMessage("");
      if (remove) {
        ItemStack hand = player.getItemInHand();
        if (hand.getAmount() > 1) {
          hand.setAmount(hand.getAmount() - 1);
          player.setItemInHand(hand);
        } else {
          player.setItemInHand(null);
        } 
      } 
    } else {
      player.sendMessage(LootBagPlugin.prefix("You've received your rewards for the {0}&r &7loot bag.", getDisplayName()));
      toGive.forEach((Consumer<? super Reward>)(reward -> reward.handleGive(player)));
      if (!this.bonusRewards.isEmpty())
        this.bonusRewards.forEach(reward -> reward.handleGive(player)); 
      if (remove) {
        ItemStack hand = player.getItemInHand();
        if (hand.getAmount() > 1) {
          hand.setAmount(hand.getAmount() - 1);
          player.setItemInHand(hand);
        } else {
          player.setItemInHand(null);
        } 
      } 
    } 
  }
  
  public String getInternalName() {
    return this.internalName;
  }
  
  public void setInternalName(String internalName) {
    this.internalName = internalName;
  }
  
  public String getItem() {
    return this.item;
  }
  
  public void setItem(String item) {
    this.item = item;
  }
  
  public List<Reward> getRewards() {
    return this.rewards;
  }
  
  public void setRewards(List<Reward> rewards) {
    this.rewards = rewards;
  }
  
  public List<Reward> getJackpotRewards() {
    return this.jackpotRewards;
  }
  
  public void setJackpotRewards(List<Reward> jackpotRewards) {
    this.jackpotRewards = jackpotRewards;
  }
  
  public List<Reward> getBonusRewards() {
    return this.bonusRewards;
  }
  
  public void setBonusRewards(List<Reward> bonusRewards) {
    this.bonusRewards = bonusRewards;
  }
  
  public int getMinRewards() {
    return this.minRewards;
  }
  
  public void setMinRewards(int minRewards) {
    this.minRewards = minRewards;
  }
  
  public int getMaxRewards() {
    return this.maxRewards;
  }
  
  public void setMaxRewards(int maxRewards) {
    this.maxRewards = maxRewards;
  }
  
  public boolean isBroadcast() {
    return this.broadcast;
  }
  
  public void setBroadcast(boolean broadcast) {
    this.broadcast = broadcast;
  }
  
  public boolean isBundle() {
    return this.bundle;
  }
  
  public void setBundle(boolean bundle) {
    this.bundle = bundle;
  }
  
  public boolean isGlowing() {
    return this.glowing;
  }
  
  public void setGlowing(boolean glowing) {
    this.glowing = glowing;
  }
  
  public boolean isBonusLore() {
    return this.bonusLore;
  }
  
  public void setBonusLore(boolean bonusLore) {
    this.bonusLore = bonusLore;
  }
  
  public boolean isRewardLore() {
    return this.rewardLore;
  }
  
  public void setRewardLore(boolean rewardLore) {
    this.rewardLore = rewardLore;
  }
  
  public boolean isAlwaysMax() {
    return this.alwaysMax;
  }
  
  public void setAlwaysMax(boolean alwaysMax) {
    this.alwaysMax = alwaysMax;
  }
  
  public boolean isShowcasedLootBag() {
    return this.showcasedLootBag;
  }
  
  public void setShowcasedLootBag(boolean showcasedLootBag) {
    this.showcasedLootBag = showcasedLootBag;
  }
  
  public AnimationType getAnimationType() {
    return this.animationType;
  }
  
  public void setAnimationType(AnimationType animationType) {
    this.animationType = animationType;
  }
  
  public CrateType getType() {
    return this.type;
  }
  
  public void setType(CrateType type) {
    this.type = type;
  }
  
  public boolean equals(Object o) {
    if (o == this)
      return true; 
    if (!(o instanceof LootBag))
      return false; 
    LootBag other = (LootBag)o;
    if (!other.canEqual(this))
      return false; 
    String this$internalName = getInternalName();
    String other$internalName = other.getInternalName();
    if (!Objects.equals(this$internalName, other$internalName))
      return false; 
    String this$displayName = getDisplayName();
    String other$displayName = other.getDisplayName();
    if (!Objects.equals(this$displayName, other$displayName))
      return false; 
    String this$item = getItem();
    String other$item = other.getItem();
    if (!Objects.equals(this$item, other$item))
      return false; 
    List<Reward> this$rewards = getRewards();
    List<Reward> other$rewards = other.getRewards();
    if (!Objects.equals(this$rewards, other$rewards))
      return false; 
    List<Reward> this$jackpotRewards = getJackpotRewards();
    List<Reward> other$jackpotRewards = other.getJackpotRewards();
    if (!Objects.equals(this$jackpotRewards, other$jackpotRewards))
      return false; 
    List<Reward> this$bonusRewards = getBonusRewards();
    List<Reward> other$bonusRewards = other.getBonusRewards();
    if (!Objects.equals(this$bonusRewards, other$bonusRewards))
      return false; 
    if (getMinRewards() != other.getMinRewards())
      return false; 
    if (getMaxRewards() != other.getMaxRewards())
      return false; 
    if (isBroadcast() != other.isBroadcast())
      return false; 
    if (isBundle() != other.isBundle())
      return false; 
    if (isGlowing() != other.isGlowing())
      return false; 
    if (isBonusLore() != other.isBonusLore())
      return false; 
    if (isRewardLore() != other.isRewardLore())
      return false; 
    if (isAlwaysMax() != other.isAlwaysMax())
      return false; 
    if (isShowcasedLootBag() != other.isShowcasedLootBag())
      return false; 
    AnimationType this$animationType = getAnimationType();
    AnimationType other$animationType = other.getAnimationType();
    if (!Objects.equals(this$animationType, other$animationType))
      return false; 
    CrateType this$type = getType();
    CrateType other$type = other.getType();
    return !(!Objects.equals(this$type, other$type));
  }
  
  protected boolean canEqual(Object other) {
    return other instanceof LootBag;
  }
  
  public int hashCode() {
    int PRIME = 59;
    int result = 1;
    String $internalName = getInternalName();
    result = result * 59 + (($internalName == null) ? 43 : $internalName.hashCode());
    String $displayName = getDisplayName();
    result = result * 59 + (($displayName == null) ? 43 : $displayName.hashCode());
    String $item = getItem();
    result = result * 59 + (($item == null) ? 43 : $item.hashCode());
    List<Reward> $rewards = getRewards();
    result = result * 59 + (($rewards == null) ? 43 : $rewards.hashCode());
    List<Reward> $jackpotRewards = getJackpotRewards();
    result = result * 59 + (($jackpotRewards == null) ? 43 : $jackpotRewards.hashCode());
    List<Reward> $bonusRewards = getBonusRewards();
    result = result * 59 + (($bonusRewards == null) ? 43 : $bonusRewards.hashCode());
    result = result * 59 + getMinRewards();
    result = result * 59 + getMaxRewards();
    result = result * 59 + (isBroadcast() ? 79 : 97);
    result = result * 59 + (isBundle() ? 79 : 97);
    result = result * 59 + (isGlowing() ? 79 : 97);
    result = result * 59 + (isBonusLore() ? 79 : 97);
    result = result * 59 + (isRewardLore() ? 79 : 97);
    result = result * 59 + (isAlwaysMax() ? 79 : 97);
    result = result * 59 + (isShowcasedLootBag() ? 79 : 97);
    AnimationType $animationType = getAnimationType();
    result = result * 59 + (($animationType == null) ? 43 : $animationType.hashCode());
    CrateType $type = getType();
    result = result * 59 + (($type == null) ? 43 : $type.hashCode());
    return result;
  }
  
  public String toString() {
    return "LootBag(internalName=" + getInternalName() + ", displayName=" + getDisplayName() + ", item=" + getItem() + ", rewards=" + getRewards() + ", jackpotRewards=" + getJackpotRewards() + ", bonusRewards=" + getBonusRewards() + ", minRewards=" + getMinRewards() + ", maxRewards=" + getMaxRewards() + ", broadcast=" + isBroadcast() + ", bundle=" + isBundle() + ", glowing=" + isGlowing() + ", bonusLore=" + isBonusLore() + ", rewardLore=" + isRewardLore() + ", alwaysMax=" + isAlwaysMax() + ", showcasedLootBag=" + isShowcasedLootBag() + ", animationType=" + getAnimationType() + ", type=" + getType() + ")";
  }
}


/*
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.2.26
 */