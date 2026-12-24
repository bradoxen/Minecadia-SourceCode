package org.infusedpvp.commons.configuration;

import java.io.File;
import java.io.IOException;
import java.util.Collections;
import java.util.List;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.plugin.java.JavaPlugin;
import org.infusedpvp.commons.CommonsPlugin;

public abstract class Configuration {
    private final File file;
    public YamlConfiguration config;

    public Configuration(String name, JavaPlugin plugin) {
        name = name + (name.endsWith(".yml") ? "" : ".yml");
        this.file = new File(plugin.getDataFolder(), name);
        if (!this.file.exists()) {
            try {
                plugin.getLogger().info(name + " doesn't exist, now creating...");
                this.file.getParentFile().mkdirs();
                if (plugin.getResource(name) != null) {
                    plugin.saveResource(name, false);
                    plugin.getLogger().info("Successfully created " + this.file + ".");
                } else if (this.file.createNewFile()) {
                    plugin.getLogger().info("Successfully created " + this.file + ".");
                }

                if (!this.file.exists()) {
                    throw new IOException("Unable to create " + name);
                }
            } catch (IOException var4) {
                plugin.getLogger().severe(name + " wasn't able to be created: " + var4.getMessage());
                var4.printStackTrace();
            }
        }

        this.config = YamlConfiguration.loadConfiguration(this.file);
    }

    public Configuration(String name) {
        this(name, CommonsPlugin.getInstance());
    }

    public File getFile() {
        return this.file;
    }

    public YamlConfiguration getConfig() {
        return this.config;
    }

    public boolean save() {
        try {
            this.getConfig().save(this.getFile());
            return true;
        } catch (IOException var2) {
            return false;
        }
    }

    public void reload() {
        this.config = YamlConfiguration.loadConfiguration(this.file);
    }

    public String getString(String path) {
        return this.getString(path, "");
    }

    public String getString(String path, String def) {
        return this.config.getString(path, def);
    }

    public boolean getBoolean(String path) {
        return this.getBoolean(path, false);
    }

    public boolean getBoolean(String path, boolean def) {
        return this.config.getBoolean(path, def);
    }

    public int getInt(String path) {
        return this.getInt(path, -1);
    }

    public int getInt(String path, int def) {
        return this.config.getInt(path, def);
    }

    public long getLong(String path) {
        return this.getLong(path, -1L);
    }

    public long getLong(String path, long def) {
        return this.config.getLong(path, def);
    }

    public double getDouble(String path) {
        return this.getDouble(path, -1.0);
    }

    public double getDouble(String path, double def) {
        return this.config.getDouble(path, def);
    }

    public List<String> getStringList(String path) {
        List<String> list = this.config.getStringList(path);
        return list != null ? list : Collections.emptyList();
    }
}
