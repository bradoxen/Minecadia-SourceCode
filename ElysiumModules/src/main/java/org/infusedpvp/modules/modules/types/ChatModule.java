package org.infusedpvp.modules.modules.types;

import com.massivecraft.factions.FPlayer;
import com.massivecraft.factions.FPlayers;
import com.massivecraft.factions.struct.ChatMode;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import net.md_5.bungee.api.chat.BaseComponent;
import net.md_5.bungee.api.chat.ComponentBuilder;
import org.apache.commons.lang.StringUtils;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.AsyncPlayerChatEvent;
import org.bukkit.event.player.PlayerCommandPreprocessEvent;
import org.infusedpvp.modules.modules.Module;
import org.infusedpvp.modules.modules.ModuleInfo;
import org.infusedpvp.modules.menus.ChatColorMenu;
import org.infusedpvp.modules.profiles.Profile;
import org.infusedpvp.modules.utils.BragUtils;
import org.infusedpvp.commons.cooldown.Cooldown;
import org.infusedpvp.commons.utils.StringUtil;
import org.infusedpvp.features.FeatureManager;
import org.infusedpvp.features.types.tags.ChatTagsFeature;
import org.infusedpvp.features.types.tags.data.ActiveChatTag;
import org.infusedpvp.modules.ModulesPlugin;

@ModuleInfo(getInternalName = "CHAT_MODULE")
public class ChatModule extends Module implements Listener {
  private final Map<UUID, Cooldown> chatCooldowns = new HashMap<>();
  
  @EventHandler(priority = EventPriority.HIGH)
  public void onType(AsyncPlayerChatEvent event) {
    if (event.isCancelled())
      return; 
    Player player = event.getPlayer();
    String format = event.getFormat();
    ActiveChatTag activeChatTag = FeatureManager.getInstance().getByClass(ChatTagsFeature.class).getManager().getActiveChatTag(player);
    Profile profile = ModulesPlugin.getInstance().getProfileManager().getProfile(player.getUniqueId());
    String chatTag = "";
    if (activeChatTag != null && activeChatTag.getTag() != null)
      chatTag = StringUtil.color("&8[" + activeChatTag.getTag().getDisplayName().trim() + "&8] "); 
    format = format.replace("{CHAT_TAG}", chatTag);
    event.setFormat(format.trim());
    String message = event.getMessage();
    if (profile.isRainbow()) {
      message = StringUtil.color(ChatColorMenu.createRainbowString(message)).trim();
    } else {
      message = profile.getChatColor() + message;
    } 
    event.setMessage(message);
  }
  
  @EventHandler(priority = EventPriority.LOW)
  public void onItem(AsyncPlayerChatEvent event) {
    FPlayer me = FPlayers.getInstance().getByPlayer(event.getPlayer());
    ChatMode chat = me.getChatMode();
    if (chat != ChatMode.PUBLIC)
      return; 
    if (event.isCancelled())
      return; 
    Player player = event.getPlayer();
    Cooldown cooldown = this.chatCooldowns.get(player.getUniqueId());
    if ((!player.hasPermission("group.helper") || !player.hasPermission("group.infused")) && cooldown != null && !cooldown.isOver()) {
      player.sendMessage(StringUtil.colorFormat("&c&l[!] &cYou cannot chat for another {0}.", cooldown.getFormattedTime()));
      event.setCancelled(true);
      return;
    } 
    if (StringUtils.containsIgnoreCase(event.getMessage(), "[item]") || StringUtils.containsIgnoreCase(event.getMessage(), "[brag]") || StringUtils.containsIgnoreCase(event.getMessage(), "[inv]")) {
      if (StringUtils.containsIgnoreCase(event.getMessage(), "[item]") && (
        event.getPlayer().getItemInHand() == null || event.getPlayer().getItemInHand().getType().equals(Material.AIR)))
        return; 
      String chatFormat = StringUtil.color(player.getDisplayName() + " &8»&r ");
      ComponentBuilder builder = new ComponentBuilder(chatFormat);
      BaseComponent[] components = BragUtils.formatMessage(builder, player, event.getMessage());
      for (Player p : Bukkit.getOnlinePlayers())
        p.spigot().sendMessage(components); 
      event.setCancelled(true);
    } 
  }
  
  @EventHandler(priority = EventPriority.LOW)
  public void onCommand(PlayerCommandPreprocessEvent event) {
    String message = event.getMessage().trim();
    if (!StringUtils.startsWithIgnoreCase(message, "/brag"))
      return; 
    event.setCancelled(true);
    String targetName = message.split(" ")[1];
    Player target = Bukkit.getPlayer(targetName);
    if (target == null || !target.isOnline()) {
      event.getPlayer().sendMessage(StringUtil.color("&cThat player is not online."));
      return;
    } 
    if (!BragUtils.getBragInventories().containsKey(target.getUniqueId())) {
      event.getPlayer().sendMessage(StringUtil.color("&cThat player has not bragged their inventory."));
      return;
    } 
    BragUtils.getBragInventories().get(target.getUniqueId()).getInventory().open(event.getPlayer());
  }
}


/*
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.2.26
 */