package org.infusedpvp.revives;

import com.fasterxml.jackson.annotation.JsonAutoDetect.Visibility;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.databind.introspect.VisibilityChecker.Std;
import com.fasterxml.jackson.databind.util.StdDateFormat;
import java.io.File;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Consumer;
import org.bukkit.entity.Player;
import org.infusedpvp.revives.struct.PlayerDeath;

public class ReviveManager {
   private final Map<UUID, List<PlayerDeath>> playerDeaths;
   private final ObjectMapper mapper;
   private final File dataFolder;

   public ReviveManager(RevivePlugin plugin) {
      this.dataFolder = plugin.getDataFolder();
      this.playerDeaths = new ConcurrentHashMap();
      this.mapper = new ObjectMapper();
      this.mapper.disable(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES);
      this.mapper.setVisibility(Std.defaultInstance().withFieldVisibility(Visibility.ANY));
      this.mapper.setDateFormat(new StdDateFormat());
      this.mapper.enable(SerializationFeature.INDENT_OUTPUT);
      this.initialize();
   }

   private void initialize() {
      File data = new File(this.dataFolder, "data");
      if (!data.exists()) {
         data.mkdir();
      }

   }

   public void loadPlayerData(Player player, Consumer<List<PlayerDeath>> callback) {
      File file = new File(this.dataFolder, "data/" + player.getUniqueId() + ".json");
      if (!file.exists()) {
         this.playerDeaths.put(player.getUniqueId(), new ArrayList());
         callback.accept(new ArrayList());
      } else {
         try {
            List<PlayerDeath> profile = (List)this.mapper.readValue(file, new TypeReference<List<PlayerDeath>>() {
            });
            if (profile == null) {
               this.playerDeaths.put(player.getUniqueId(), new ArrayList());
               callback.accept(new ArrayList());
               return;
            }

            this.playerDeaths.put(player.getUniqueId(), profile);
            callback.accept(profile);
         } catch (Exception var5) {
            var5.printStackTrace();
         }

      }
   }

   public void getOrLoadProfile(Player player, Consumer<List<PlayerDeath>> callback) {
      List<PlayerDeath> profile = (List)this.playerDeaths.get(player.getUniqueId());
      if (profile != null) {
         callback.accept(profile);
      } else {
         this.loadPlayerData(player, callback);
      }
   }

   public void savePlayerData(Player player) {
      if (this.playerDeaths.containsKey(player.getUniqueId())) {
         try {
            File file = new File(this.dataFolder, "data/" + player.getUniqueId() + ".json");
            if (!file.exists()) {
               file.createNewFile();
            }

            this.mapper.writeValue(file, this.playerDeaths.get(player.getUniqueId()));
            this.playerDeaths.remove(player.getUniqueId());
         } catch (Exception var3) {
            var3.printStackTrace();
         }

      }
   }

   public void savePlayerData(UUID uuid) {
      if (this.playerDeaths.containsKey(uuid)) {
         try {
            File file = new File(this.dataFolder, "data/" + uuid + ".json");
            if (!file.exists()) {
               file.createNewFile();
            }

            this.mapper.writeValue(file, this.playerDeaths.get(uuid));
            this.playerDeaths.remove(uuid);
         } catch (Exception var3) {
            var3.printStackTrace();
         }

      }
   }

   public Map<UUID, List<PlayerDeath>> getPlayerDeaths() {
      return this.playerDeaths;
   }
}
