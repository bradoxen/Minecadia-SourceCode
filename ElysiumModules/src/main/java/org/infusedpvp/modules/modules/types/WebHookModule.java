package org.infusedpvp.modules.modules.types;

import java.awt.Color;
import java.io.IOException;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.concurrent.TimeUnit;
import litebans.api.Database;
import litebans.api.Entry;
import litebans.api.Events;
import net.luckperms.api.event.EventBus;
import net.luckperms.api.event.node.NodeAddEvent;
import net.luckperms.api.event.node.NodeRemoveEvent;
import net.luckperms.api.node.types.InheritanceNode;
import org.bukkit.event.Listener;
import org.infusedpvp.modules.modules.Module;
import org.infusedpvp.modules.modules.ModuleInfo;
import org.infusedpvp.modules.utils.LuckPermsUtils;
import org.infusedpvp.commons.utils.WebHookUtils;

@ModuleInfo(getInternalName = "WebHook")
public class WebHookModule extends Module implements Listener {
  private static final long ONE_DAY_IN_MILLIS = TimeUnit.DAYS.toMillis(1L);
  
  private static final long ONE_HOUR_IN_MILLIS = TimeUnit.HOURS.toMillis(1L);
  
  private static final long ONE_MINUTE_IN_MILLIS = TimeUnit.MINUTES.toMillis(1L);
  
  private static final long ONE_SECOND_IN_MILLIS = TimeUnit.SECONDS.toMillis(1L);
  
  public void onStart() {
    EventBus eventBus = LuckPermsUtils.getAPI().getEventBus();
    eventBus.subscribe(NodeAddEvent.class, this::onPromote);
    eventBus.subscribe(NodeRemoveEvent.class, this::onDemote);
    Events.get().register(new Events.Listener() {
          public void entryAdded(Entry entry) {
            WebHookModule.this.entryAdded(entry);
          }
          
          public void entryRemoved(Entry entry) {
            WebHookModule.this.entryRemoved(entry);
          }
        });
  }
  
  public void onPromote(NodeAddEvent event) {
    if (!event.isUser())
      return; 
    if (event.getNode() instanceof InheritanceNode) {
      String groupName = ((InheritanceNode)event.getNode()).getGroupName();
      SimpleDateFormat formatter = new SimpleDateFormat("dd/MM/yyyy HH:mm:ss");
      Date date = new Date();
      WebHookUtils webHookUtils = new WebHookUtils("REPLACE_WITH_WEBHOOK_URL");
      webHookUtils.addEmbed(new WebHookUtils.EmbedObject()
          .setTitle("Server - Adding Rank")
          .setThumbnail("https://cravatar.eu/helmavatar/" + event.getTarget().getFriendlyName() + "/100.png")
          
          .setDescription(event.getTarget().getFriendlyName() + " has received a new rank.")
          .addField("Rank", groupName, true)
          .setColor(Color.GREEN).setFooter(formatter.format(date), ""));
      try {
        webHookUtils.execute();
      } catch (IOException e) {
        e.printStackTrace();
      } 
    } 
  }
  
  public void onDemote(NodeRemoveEvent event) {
    if (!event.isUser())
      return; 
    if (event.getNode() instanceof InheritanceNode) {
      String groupName = ((InheritanceNode)event.getNode()).getGroupName();
      SimpleDateFormat formatter = new SimpleDateFormat("dd/MM/yyyy HH:mm:ss");
      Date date = new Date();
      WebHookUtils webHookUtils = new WebHookUtils("REPLACE_WITH_WEBHOOK_URL");
      webHookUtils.addEmbed(new WebHookUtils.EmbedObject()
          .setThumbnail("https://cravatar.eu/helmavatar/" + event.getTarget().getFriendlyName() + "/100.png")
          .setTitle("Server - Removing Rank")
          .setDescription(event.getTarget().getFriendlyName() + "'s rank has been removed.")
          .addField("Rank", groupName, true)
          .setColor(Color.RED).setFooter(formatter.format(date), ""));
      try {
        webHookUtils.execute();
      } catch (IOException e) {
        e.printStackTrace();
      } 
    } 
  }
  
  public void entryAdded(Entry entry) {
    SimpleDateFormat formatter = new SimpleDateFormat("dd/MM/yyyy HH:mm:ss");
    Date date = new Date();
    WebHookUtils webHookUtils = new WebHookUtils("REPLACE_WITH_WEBHOOK_URL");
    String punishment = null;
    String player = getPlayerName(entry.getUuid());
    if (entry.getType().equalsIgnoreCase("ban")) {
      punishment = "banned";
    } else if (entry.getType().equalsIgnoreCase("mute")) {
      punishment = "muted";
    } else if (entry.getType().equalsIgnoreCase("warn")) {
      punishment = "warned";
    } else if (entry.getType().equalsIgnoreCase("kick")) {
      punishment = "kicked";
    } 
    if (punishment == null)
      return; 
    if (punishment.equalsIgnoreCase("kicked")) {
      webHookUtils.addEmbed(new WebHookUtils.EmbedObject()
          .setTitle("Server - " + capitalizeFirstLetter(entry.getType()))
          .setThumbnail("https://cravatar.eu/helmavatar/" + entry.getExecutorName() + "/100.png")
          
          .setDescription(entry.getExecutorName() + " has **" + punishment + "** " + player + ".")
          .addField("Punishment Type", capitalizeFirstLetter(entry.getType()), true)
          .addField("Reason", entry.getReason(), true)
          .setColor(Color.GREEN).setFooter(formatter.format(date), ""));
    } else {
      webHookUtils.addEmbed(new WebHookUtils.EmbedObject()
          .setTitle("Server - " + capitalizeFirstLetter(entry.getType()))
          .setThumbnail("https://cravatar.eu/helmavatar/" + entry.getExecutorName() + "/100.png")
          
          .setDescription(entry.getExecutorName() + " has **" + punishment + "** " + player + ".")
          .addField("Punishment Type", capitalizeFirstLetter(entry.getType()), true)
          .addField("Duration", getDurationString(entry.getDuration()), true)
          .addField("Reason", entry.getReason(), true)
          .setColor(Color.GREEN).setFooter(formatter.format(date), ""));
    } 
    try {
      webHookUtils.execute();
    } catch (IOException e) {
      e.printStackTrace();
    } 
  }
  
  public void entryRemoved(Entry entry) {
    SimpleDateFormat formatter = new SimpleDateFormat("dd/MM/yyyy HH:mm:ss");
    Date date = new Date();
    WebHookUtils webHookUtils = new WebHookUtils("REPLACE_WITH_WEBHOOK_URL");
    String punishment = null;
    String player = getPlayerName(entry.getUuid());
    if (entry.getType().equalsIgnoreCase("ban")) {
      punishment = "banned";
    } else if (entry.getType().equalsIgnoreCase("mute")) {
      punishment = "muted";
    } else if (entry.getType().equalsIgnoreCase("warn")) {
      punishment = "warned";
    } 
    webHookUtils.addEmbed(new WebHookUtils.EmbedObject()
        .setTitle("Server - " + capitalizeFirstLetter(entry.getType()))
        .setThumbnail("https://cravatar.eu/helmavatar/" + entry.getExecutorName() + "/100.png")
        
        .setDescription(entry.getExecutorName() + " has **un" + punishment + "** " + player + ".")
        .addField("Punishment Type", capitalizeFirstLetter(entry.getType()), true)
        .addField("Reason", entry.getReason(), true)
        .setColor(Color.RED).setFooter(formatter.format(date), ""));
    try {
      webHookUtils.execute();
    } catch (IOException e) {
      e.printStackTrace();
    } 
  }
  
  private String getPlayerName(String uuid) {
    try (PreparedStatement stmt = Database.get().prepareStatement("SELECT name FROM {history} WHERE uuid = ? ORDER BY id DESC LIMIT 1")) {
      stmt.setString(1, uuid);
      ResultSet rs = stmt.executeQuery();
      if (rs.next()) {
        String str = rs.getString(1);
        return str;
      } 
    } catch (SQLException e) {
      e.printStackTrace();
    } 
    return null;
  }
  
  public static String capitalizeFirstLetter(String word) {
    if (word == null || word.isEmpty() || Character.isUpperCase(word.charAt(0)))
      return word; 
    char[] chars = word.toCharArray();
    chars[0] = Character.toUpperCase(chars[0]);
    return new String(chars);
  }
  
  public static String getDurationString(long duration) {
    long days = duration / ONE_DAY_IN_MILLIS;
    duration -= days * ONE_DAY_IN_MILLIS;
    long hours = duration / ONE_HOUR_IN_MILLIS;
    duration -= hours * ONE_HOUR_IN_MILLIS;
    long minutes = duration / ONE_MINUTE_IN_MILLIS;
    duration -= minutes * ONE_MINUTE_IN_MILLIS;
    long seconds = duration / ONE_SECOND_IN_MILLIS;
    StringBuilder sb = new StringBuilder();
    if (days > 0L) {
      sb.append(days);
      sb.append("d ");
    } 
    if (hours > 0L) {
      sb.append(hours);
      sb.append("h ");
    } 
    if (minutes > 0L) {
      sb.append(minutes);
      sb.append("m ");
    } 
    if (seconds > 0L || sb.length() == 0) {
      sb.append(seconds);
      sb.append("s");
    } 
    return sb.toString().trim();
  }
}


/*
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.2.26
 */