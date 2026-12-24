package org.infusedpvp.features.commands;

import co.aikar.commands.BaseCommand;
import co.aikar.commands.annotation.CommandAlias;
import co.aikar.commands.annotation.CommandPermission;
import co.aikar.commands.annotation.Default;

import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

import org.bukkit.entity.Player;
import org.bukkit.potion.PotionEffectType;
import org.infusedpvp.commons.utils.Cooldown;
import org.infusedpvp.commons.utils.StringUtil;

@CommandAlias("bless")
@CommandPermission("command.bless")
public class BlessCommand extends BaseCommand {
    public static Map<UUID, Cooldown> cooldowns;

    private final PotionEffectType[] negativeEffects;

    public BlessCommand() {
        cooldowns = new HashMap<>();
        this.negativeEffects = new PotionEffectType[]{PotionEffectType.BLINDNESS, PotionEffectType.WITHER, PotionEffectType.POISON, PotionEffectType.SLOW, PotionEffectType.HARM, PotionEffectType.SLOW_DIGGING, PotionEffectType.CONFUSION, PotionEffectType.HUNGER, PotionEffectType.WEAKNESS};
    }

    @Default
    public void onBless(Player player) {
        Cooldown cooldown = cooldowns.get(player.getUniqueId());

        if (cooldown != null && !cooldown.isOver() && !player.isOp()) {
            player.sendMessage(StringUtil.colorFormat("&5&l[!] &7You are still on cooldown for &a{0}&7.", cooldown.getFormattedTime()));
            return;
        }

        Arrays.stream(this.negativeEffects).forEach(player::removePotionEffect);
        cooldowns.put(player.getUniqueId(), new Cooldown(60L));
        player.sendMessage(StringUtil.colorFormat("&5&l[!] &7You have been blessed!"));
    }
}


