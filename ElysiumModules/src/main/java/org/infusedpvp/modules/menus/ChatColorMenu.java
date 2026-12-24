package org.infusedpvp.modules.menus;

import com.google.common.collect.Lists;
import com.massivecraft.factions.zcore.nbtapi.NBTItem;
import java.util.List;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.DyeColor;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.ItemFlag;
import org.bukkit.inventory.ItemStack;
import org.infusedpvp.modules.utils.WoolUtil;
import org.infusedpvp.modules.profiles.ProfileHandler;
import org.infusedpvp.commons.item.ItemBuilder;
import org.infusedpvp.commons.utils.PlayerUtils;
import org.infusedpvp.commons.utils.StringUtil;
import org.infusedpvp.commons.utils.inventory.ClickableItem;
import org.infusedpvp.commons.utils.inventory.SmartInventory;
import org.infusedpvp.commons.utils.inventory.content.InventoryContents;
import org.infusedpvp.commons.utils.inventory.content.InventoryProvider;
import org.infusedpvp.features.FeatureManager;
import org.infusedpvp.features.types.tags.ChatTagsFeature;
import org.infusedpvp.modules.ModulesPlugin;
import org.infusedpvp.modules.struct.CustomSound;

public class ChatColorMenu implements InventoryProvider, Listener {
  public static SmartInventory getInventory() {
    return inventory;
  }
  
  private static final SmartInventory inventory = SmartInventory.builder()
    .id("chatcolor=menu")
    .provider(new ChatColorMenu())
    .title(StringUtil.color("&8Select a Color"))
    .size(4, 9)
    .build();
  
  private static final List<ChatColor> BLACKLISTED = Lists.newArrayList(ChatColor.DARK_GRAY, ChatColor.BLACK, ChatColor.ITALIC, ChatColor.MAGIC, ChatColor.UNDERLINE, ChatColor.BOLD, ChatColor.STRIKETHROUGH, ChatColor.RESET, ChatColor.BLUE);
  
  public static String createRainbowString(String input) {
    char[] rainbowColors = { 'c', '6', 'e', 'a', 'b', '3', '1', 'd' };
    StringBuilder rainbowString = new StringBuilder();
    int colorIndex = 0;
    for (char c : input.toCharArray()) {
      if (c != '&') {
        rainbowString.append("&").append(rainbowColors[colorIndex]).append(c);
        colorIndex = (colorIndex + 1) % rainbowColors.length;
      } else {
        rainbowString.append(c);
      } 
    } 
    return rainbowString.toString();
  }
  
  public void init(Player player, InventoryContents contents) {
    PlayerUtils.playSound(player, Sound.BAT_TAKEOFF, 0.75F);
    ItemBuilder des = new ItemBuilder(Material.EMPTY_MAP)
      .name("&b&lChat Color")
      .lore("&7Chat Colors are a cosmetic feature you", "&7can unlock from playing the server or the store!")
      
      .lore("")
      .lore("&bInformation:")
      .lore(" &f• &fLeft Click&7 on the color to select it.")
      .lore(" &f• &fRight Click&7 on color to unselect it.")
      .lore("")
      .lore("&7Preview the Chat Colors by hovering over the wool!");
    ItemBuilder wrap = new ItemBuilder(Material.STAINED_GLASS_PANE).durability(DyeColor.GRAY.getData()).name(" ");
    contents.fillBorders(ClickableItem.empty(wrap));
    contents.set(4, ClickableItem.empty(des));
    for (ChatColor color : ChatColor.values()) {
      if (!BLACKLISTED.contains(color)) {
        ItemBuilder itemBuilder = new ItemBuilder(Material.WOOL).durability((short) WoolUtil.convertChatColorToWoolData(color)).name(color + color.name());
        itemBuilder.lore("&7Chat Colors are a cosmetic feature you", "&7can unlock from playing the server or the store!");
        itemBuilder.lore("");
        itemBuilder.lore(color + " • " + color + " &lPREVIEW&7: &f\"" + color + "InfusedPvP&f\"");
        itemBuilder.lore("");
        boolean bool = player.hasPermission("infused.color." + color.name());
        itemBuilder.lore(bool ? "&a&lUNLOCKED" : "&c&lLOCKED");
        itemBuilder.lore("&7Click me to enable this chat color.");
        contents.add(ClickableItem.of(itemBuilder, event -> {
                if (!bool) {
                  player.sendMessage("");
                  player.sendMessage(StringUtil.color("&b&lChat Color &8➼ &cYou do not have this chat color unlocked."));
                  player.sendMessage(StringUtil.color("&7Unlock this color @ &fstore.infusedpvp.org&7!"));
                  player.sendMessage("");
                  PlayerUtils.playSound(player, Sound.ITEM_BREAK, 0.75F);
                  return;
                } 
                ProfileHandler handler = ModulesPlugin.getInstance().getProfileManager();
                if (event.isRightClick()) {
                  handler.getProfile(player.getUniqueId()).setChatColor("WHITE");
                  player.sendMessage(StringUtil.color("&b&lChat Color &8➼ &aYour chatcolor has been reset"));
                  handler.save(player);
                  return;
                } 
                handler.getProfile(player.getUniqueId()).setChatColor(color.name());
                handler.save(player);
                player.sendMessage(StringUtil.color("&b&lChat Color &8➼ &aYou have selected the color '" + color + color.name() + "&a'!"));
                CustomSound sound = CustomSound.SUCCESS;
                PlayerUtils.playSound(player, sound.getSound(), sound.getAudio());
                player.closeInventory();
              }));
      } 
    } 
    ItemBuilder builder = new ItemBuilder(Material.STAINED_GLASS_PANE).name(createRainbowString("Rainbow"));
    builder.lore("&7Chat Colors are a cosmetic feature you", "&7can unlock from playing the server or the store!");
    builder.lore("");
    builder.lore(" &D•  &d&lPREVIEW&7: &f\"" + createRainbowString("InfusedPvP") + "&f\"");
    builder.lore("");
    boolean unlocked = player.hasPermission("infused.color.rainbow");
    builder.lore(unlocked ? "&a&lUNLOCKED" : "&c&lLOCKED");
    builder.lore("&7Click me to enable this chat color.");
    contents.add(ClickableItem.of(builder, event -> {
            if (!unlocked) {
              player.sendMessage("");
              player.sendMessage(StringUtil.color("&b&lChat Color &8➼ &cYou do not have this chat color unlocked."));
              player.sendMessage(StringUtil.color("&7Unlock this color @ &fstore.infusedpvp.org&7!"));
              player.sendMessage("");
              PlayerUtils.playSound(player, Sound.ITEM_BREAK, 0.75F);
              return;
            } 
            ProfileHandler handler = ModulesPlugin.getInstance().getProfileManager();
            handler.getProfile(player.getUniqueId()).setChatColor("RAINBOW");
            handler.save(player);
            player.sendMessage(StringUtil.color("&b&lChat Color &8➼ &aYou have selected the color '" + createRainbowString("Rainbow") + "&a'!"));
            CustomSound sound = CustomSound.SUCCESS;
            PlayerUtils.playSound(player, sound.getSound(), sound.getAudio());
            player.closeInventory();
          }));
  }
  
  @EventHandler
  public void onPlayerClickEvent(PlayerInteractEvent event) {
    ItemStack interacted = event.getItem();
    if (interacted == null || interacted.getType().equals(Material.AIR))
      return; 
    NBTItem nbtItem = new NBTItem(interacted);
    if (!nbtItem.hasKey("chatColor"))
      return; 
    ChatColor color = ChatColor.valueOf(nbtItem.getString("chatColor"));
    redeem(event.getPlayer(), color);
  }
  
  public boolean canUse(Player player, ChatColor color) {
    return player.hasPermission("infused.color." + color.name());
  }
  
  public void redeem(Player player, ChatColor color) {
    if (canUse(player, color)) {
      player.sendMessage(FeatureManager.getInstance().getByClass(ChatTagsFeature.class).prefix("&cYou already have access to this chat color."));
      return;
    } 
    Bukkit.getServer().dispatchCommand(Bukkit.getConsoleSender(), "lp user " + player.getName() + " permission set infused.color." + color.name());
    if (player.getItemInHand().getAmount() > 1) {
      player.getItemInHand().setAmount(player.getItemInHand().getAmount() - 1);
    } else {
      player.setItemInHand(null);
    } 
    player.updateInventory();
    player.sendMessage(FeatureManager.getInstance().getByClass(ChatTagsFeature.class).prefix("&7You have gained access to the " + capitalizeFirstLetter(color.name().toLowerCase()) + " &7chat color!"));
    player.playSound(player.getLocation(), Sound.LEVEL_UP, 1.0F, 1.0F);
  }
  
  public static ItemStack getRedeemableVoucher(ChatColor color) {
    ItemBuilder builder = new ItemBuilder(Material.NAME_TAG)
      .name("&b&lChat Color \"" + color + "&l" + capitalizeFirstLetter(color.name().toLowerCase().replace("_", " ")) + "&b&l\"")
      .lore(" ", "&7Right click me to redeem", "&7access to the &b" + 
        
        capitalizeFirstLetter(color.name().toLowerCase().replace("_", " ")) + "&7 chat color.")
      .flag(ItemFlag.HIDE_ATTRIBUTES);
    NBTItem item = new NBTItem(builder);
    item.setString("chatColor", color.name());
    return item.getItem();
  }
  
  public static String capitalizeFirstLetter(String sentence) {
    if (sentence == null || sentence.isEmpty())
      return sentence; 
    String[] words = sentence.split("\\s+");
    StringBuilder capitalizedSentence = new StringBuilder();
    for (String word : words) {
      if (!word.isEmpty()) {
        char[] chars = word.toCharArray();
        chars[0] = Character.toUpperCase(chars[0]);
        capitalizedSentence.append(new String(chars)).append(" ");
      } 
    } 
    return capitalizedSentence.toString().trim();
  }
}


/*
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.2.26
 */