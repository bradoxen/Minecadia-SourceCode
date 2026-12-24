package org.infusedpvp.envoys.config.impl;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import org.apache.commons.io.FileUtils;
import org.infusedpvp.envoys.EnvoyPlugin;
import org.infusedpvp.envoys.config.api.Config;

public class ConfigService {
   private static final Gson GSON = (new GsonBuilder()).setPrettyPrinting().disableHtmlEscaping().create();
   private volatile Config config;

   public ConfigService() {
      this.loadConfig();
   }

   public void loadConfig() {
      try {
         String contents = FileUtils.readFileToString(this.getConfigFile(true), StandardCharsets.UTF_8);
         this.config = (Config)GSON.fromJson(contents, Config.class);
      } catch (Throwable var2) {
         EnvoyPlugin.panic(var2);
      }

   }

   public void saveConfig() {
      try {
         FileUtils.write(this.getConfigFile(false), GSON.toJson(this.config), StandardCharsets.UTF_8);
      } catch (Throwable var2) {
         EnvoyPlugin.panic(var2);
      }

   }

   private void saveDefault() {
      this.config = new Config();
      this.saveConfig();
   }

   public File getConfigFile(boolean defaultIfMissing) throws IOException {
      File folder = EnvoyPlugin.getInstance().getDataFolder();
      if (!folder.exists()) {
         folder.mkdirs();
      }

      File file;
      if (!(file = new File(folder, "config.json")).exists()) {
         try {
            file.createNewFile();
         } catch (IOException var5) {
            throw new RuntimeException(var5);
         }

         if (defaultIfMissing) {
            this.saveDefault();
         }
      }

      return file;
   }

   public Config getConfig() {
      return this.config;
   }
}
