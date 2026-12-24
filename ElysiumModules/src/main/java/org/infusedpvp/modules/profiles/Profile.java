package org.infusedpvp.modules.profiles;

import com.google.gson.annotations.SerializedName;
import com.mongodb.client.model.Filters;
import com.mongodb.client.model.ReplaceOptions;
import java.util.List;
import java.util.UUID;
import org.bson.Document;
import org.bukkit.ChatColor;
import org.infusedpvp.modules.ModulesPlugin;
import org.infusedpvp.modules.database.mongo.MongoManager;

public class Profile {
  @SerializedName("_id")
  private UUID uuid;

  private String name;
  private String chatColor;
  private String sector;
  private int kills;
  private int deaths;
  private int voyageScore;
  private int voyageWins;
  private int expeditionXP;
  private int expeditionLevels;
  private int expeditionKills;
  private int expeditionBossKills;
  private int gold;
  private int goldStreak;
  private long lastGoldRedeem;
  private long playTime;
  private List<String> trustedLoot;

  public void setUuid(UUID uuid) {
    this.uuid = uuid;
  }

  public void setName(String name) {
    this.name = name;
  }

  public void setChatColor(String chatColor) {
    this.chatColor = chatColor;
  }

  public void setSector(String sector) {
    this.sector = sector;
  }

  public void setKills(int kills) {
    this.kills = kills;
  }

  public void setDeaths(int deaths) {
    this.deaths = deaths;
  }

  public void setVoyageScore(int voyageScore) {
    this.voyageScore = voyageScore;
  }

  public void setVoyageWins(int voyageWins) {
    this.voyageWins = voyageWins;
  }

  public void setExpeditionXP(int expeditionXP) {
    this.expeditionXP = expeditionXP;
  }

  public void setExpeditionLevels(int expeditionLevels) {
    this.expeditionLevels = expeditionLevels;
  }

  public void setExpeditionKills(int expeditionKills) {
    this.expeditionKills = expeditionKills;
  }

  public void setExpeditionBossKills(int expeditionBossKills) {
    this.expeditionBossKills = expeditionBossKills;
  }

  public void setGold(int gold) {
    this.gold = gold;
  }

  public void setGoldStreak(int goldStreak) {
    this.goldStreak = goldStreak;
  }

  public void setLastGoldRedeem(long lastGoldRedeem) {
    this.lastGoldRedeem = lastGoldRedeem;
  }

  public void setPlayTime(long playTime) {
    this.playTime = playTime;
  }

  public void setTrustedLoot(List<String> trustedLoot) {
    this.trustedLoot = trustedLoot;
  }

  public UUID getUuid() {
    return this.uuid;
  }

  public String getName() {
    return this.name;
  }

  public String getSector() {
    return this.sector;
  }

  public int getKills() {
    return this.kills;
  }

  public int getDeaths() {
    return this.deaths;
  }

  public int getVoyageScore() {
    return this.voyageScore;
  }

  public int getVoyageWins() {
    return this.voyageWins;
  }

  public int getExpeditionXP() {
    return this.expeditionXP;
  }

  public int getExpeditionLevels() {
    return this.expeditionLevels;
  }

  public int getExpeditionKills() {
    return this.expeditionKills;
  }

  public int getExpeditionBossKills() {
    return this.expeditionBossKills;
  }

  public int getGold() {
    return this.gold;
  }

  public int getGoldStreak() {
    return this.goldStreak;
  }

  public long getLastGoldRedeem() {
    return this.lastGoldRedeem;
  }

  public long getPlayTime() {
    return this.playTime;
  }

  public List<String> getTrustedLoot() {
    return this.trustedLoot;
  }

  public Profile(UUID uuid, String name, int kills, int deaths, String chatColor, int expeditionXP, int expeditionLevel, int expeditionKills, int expeditionBossKills, int gold, int goldStreak, long lastGoldRedeem, long playTime, String sector, List<String> trustedLoot) {
    this.uuid = uuid;
    this.name = name;
    this.kills = kills;
    this.deaths = deaths;
    this.chatColor = chatColor;
    this.expeditionXP = expeditionXP;
    this.expeditionLevels = expeditionLevel;
    this.expeditionKills = expeditionKills;
    this.expeditionBossKills = expeditionBossKills;
    this.gold = gold;
    this.goldStreak = goldStreak;
    this.lastGoldRedeem = lastGoldRedeem;
    this.playTime = playTime;
    this.sector = sector;
    this.trustedLoot = trustedLoot;
  }

  public Profile(UUID id) {
    this.uuid = id;
  }

  public void save() {
    if (!ModulesPlugin.getInstance().getConfig().getBoolean("use-mongo", false)) {
      return;
    }
    if (!MongoManager.isConnected()) {
      return;
    }
    MongoManager.getCollection("modules", "profiles").getSync()
            .replaceOne(Filters.eq("_id", this.uuid.toString()), toBson(), new ReplaceOptions().upsert(true));
  }

  public ChatColor getChatColor() {
    return ChatColor.valueOf(isRainbow() ? "WHITE" : this.chatColor);
  }

  public boolean isRainbow() {
    return this.chatColor.equalsIgnoreCase("RAINBOW");
  }

  private Document toBson() {
    return new Document("_id", this.uuid.toString())
            .append("name", this.name)
            .append("kills", this.kills)
            .append("deaths", this.deaths)
            .append("chatColor", this.chatColor)
            .append("expeditionXP", this.expeditionXP)
            .append("expeditionLevel", this.expeditionLevels)
            .append("expeditionKills", this.expeditionKills)
            .append("expeditionBossKills", this.expeditionBossKills)
            .append("goldBalance", this.gold)
            .append("goldStreak", this.goldStreak)
            .append("lastGoldRedeem", this.lastGoldRedeem)
            .append("playTime", this.playTime)
            .append("sector", this.sector)
            .append("trustedLoot", this.trustedLoot);
  }
}
