package org.infusedpvp.modules.profiles;

import com.google.common.collect.Lists;
import com.mongodb.client.MongoCollection;
import com.mongodb.client.model.Filters;
import com.mongodb.client.model.Projections;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import org.bson.Document;
import org.bson.conversions.Bson;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.infusedpvp.commons.utils.Logger;
import org.infusedpvp.commons.utils.StringUtil;
import org.infusedpvp.modules.database.mongo.MongoManager;
import org.infusedpvp.modules.ModulesPlugin;

public class ProfileHandler {
  private final Map<UUID, Profile> activeProfiles = new ConcurrentHashMap<>();
  private final boolean useMongo;

  // ✅ Constructor with boolean flag
  public ProfileHandler(boolean useMongo) {
    this.useMongo = useMongo;
  }

  public Map<UUID, Profile> getActiveProfiles() {
    return this.activeProfiles;
  }

  public Profile loadProfile(UUID uuid) {
    float currentTime = (float) System.currentTimeMillis();
    Profile profile = this.activeProfiles.get(uuid);
    if (profile != null) return profile;

    // If Mongo is disabled, skip DB and just create new profile
    if (!useMongo || !MongoManager.isConnected()) {
      Logger.log("Mongo disabled or not connected, creating offline profile for " + uuid);
      return createProfile(uuid);
    }

    try {
      MongoCollection<Document> collection = MongoManager
              .getCollection("modules", "profiles")
              .getSync();

      Bson filter = Filters.eq("_id", uuid.toString());
      Bson projection = Projections.include(
              "name", "kills", "deaths", "chatColor", "expeditionXP", "expeditionLevel",
              "expeditionKills", "expeditionBossKills", "goldBalance", "goldStreak",
              "lastGoldRedeem", "playTime", "sector", "trustedLoot"
      );

      Document newFindings = collection.find(filter).projection(projection).first();
      if (newFindings == null) {
        Player player = Bukkit.getPlayer(uuid);
        if (player != null) return createProfile(player);
        return createProfile(uuid);
      }

      Profile newProfile = new Profile(uuid);
      newProfile.setName(newFindings.getString("name"));
      newProfile.setKills(newFindings.getInteger("kills", 0));
      newProfile.setDeaths(newFindings.getInteger("deaths", 0));
      newProfile.setChatColor(newFindings.getString("chatColor"));
      newProfile.setExpeditionXP(newFindings.getInteger("expeditionXP", 0));
      newProfile.setExpeditionLevels(newFindings.getInteger("expeditionLevel", 0));
      newProfile.setExpeditionKills(newFindings.getInteger("expeditionKills", 0));
      newProfile.setExpeditionBossKills(newFindings.getInteger("expeditionBossKills", 0));
      newProfile.setGold(newFindings.getInteger("goldBalance", 0));
      newProfile.setGoldStreak(newFindings.getInteger("goldStreak", 0));
      newProfile.setLastGoldRedeem(newFindings.getLong("lastGoldRedeem"));
      newProfile.setPlayTime(newFindings.getLong("playTime"));
      newProfile.setSector(newFindings.getString("sector"));
      newProfile.setTrustedLoot(newFindings.getList("trustedLoot", String.class));

      this.activeProfiles.put(uuid, newProfile);
      Logger.log("Loading profile for " + uuid + " completed in " +
              ((float) System.currentTimeMillis() - currentTime) + "ms.");
      return newProfile;
    } catch (Exception e) {
      Logger.log("&c[ProfileHandler] Failed to load profile for " + uuid + ": " + e.getMessage());
      e.printStackTrace();
      return createProfile(uuid);
    }
  }

  public Profile createProfile(Player player) {
    Profile newProfile = new Profile(
            player.getUniqueId(), player.getName(),
            0, 0, "WHITE",
            0, 0, 0, 0, 0, 0,
            0L, System.currentTimeMillis(), "",
            Lists.newArrayList()
    );
    newProfile.save();
    this.activeProfiles.put(player.getUniqueId(), newProfile);
    return newProfile;
  }

  public Profile createProfile(UUID uuid) {
    Profile newProfile = new Profile(
            uuid, null,
            0, 0, "WHITE",
            0, 0, 0, 0, 0, 0,
            0L, System.currentTimeMillis(), "",
            Lists.newArrayList()
    );
    newProfile.save();
    this.activeProfiles.put(uuid, newProfile);
    return newProfile;
  }

  public void save() {
    for (Map.Entry<UUID, Profile> all : this.activeProfiles.entrySet()) {
      all.getValue().save();
    }
  }

  public void save(Player player) {
    getProfile(player.getUniqueId()).save();
  }

  public void removeProfile(Player player) {
    getProfile(player.getUniqueId()).save();
    this.activeProfiles.remove(player.getUniqueId());
  }

  public Profile getProfile(UUID uuid) {
    return this.activeProfiles.get(uuid);
  }

  private void notify(UUID toNotify, long oldMS) {
    Logger.log(ModulesPlugin.getInstance(),
            StringUtil.color("&5&l[PROFILE] &7A profile is being generated."));
    Logger.log(ModulesPlugin.getInstance(),
            StringUtil.color("&7" + toNotify + " has been loaded."));
    for (Player player : Bukkit.getOnlinePlayers()) {
      if (!player.hasPermission("infused.admin")) continue;
      player.sendMessage("");
      player.sendMessage(StringUtil.color("&5&l[PROFILE] &7A profile is being generated. &a(" +
              Bukkit.getPlayer(toNotify).getName() + ")"));
      player.sendMessage(StringUtil.color("&f" + toNotify +
              "&7 has been loaded. &a(" + (System.currentTimeMillis() - oldMS) + "ms)"));
      player.sendMessage("");
    }
  }
}
