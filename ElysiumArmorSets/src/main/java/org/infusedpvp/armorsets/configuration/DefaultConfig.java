package org.infusedpvp.armorsets.configuration;

import lombok.Getter;
import org.bukkit.configuration.file.FileConfiguration;
import org.infusedpvp.armorsets.ArmorSetPlugin;

public class DefaultConfig {

    private final ArmorSetPlugin plugin;

    @Getter
    private int loversActivationChance;

    @Getter
    private double loversMaxHearts;

    @Getter
    private double loversHeartsPerProc;

    @Getter
    private int loversHeartProcChance;

    @Getter
    private int loversAbilityTime;

    public DefaultConfig(ArmorSetPlugin plugin) {
        this.plugin = plugin;

        loversActivationChance = plugin.getConfig().getInt("ability-settings.lovers-ability.lovers-activation-chance");
        loversMaxHearts = plugin.getConfig().getDouble("ability-settings.lovers-ability.max-extra-hearts");
        loversHeartsPerProc = plugin.getConfig().getDouble("ability-settings.lovers-ability.hearts-per-proc");
        loversHeartProcChance = plugin.getConfig().getInt("ability-settings.lovers-ability.proc-chance");
        loversAbilityTime = plugin.getConfig().getInt("ability-settings.lovers-ability.lovers-time");
    }

    public double getArmorOutgoing(String armorName) {
        FileConfiguration config = plugin.getConfig();

        String armorSet = armorName.toLowerCase();
        String armorSection = "armorset-settings.";

        return config.getDouble(armorSection + armorSet + ".outgoing", 0.0);
    }

    public double getArmorIncoming(String armorName) {
        FileConfiguration config = plugin.getConfig();

        String armorSet = armorName.toLowerCase();
        String armorSection = "armorset-settings.";

        return config.getDouble(armorSection + armorSet + ".incoming", 0.0);
    }
}
