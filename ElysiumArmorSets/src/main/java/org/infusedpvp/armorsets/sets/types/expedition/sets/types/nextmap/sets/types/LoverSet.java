package org.infusedpvp.armorsets.sets.types.expedition.sets.types.nextmap.sets.types;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.infusedpvp.armorsets.ArmorSetPlugin;
import org.infusedpvp.armorsets.abilities.loversability.LoversManager;
import org.infusedpvp.armorsets.configuration.DefaultConfig;
import org.infusedpvp.armorsets.sets.types.expedition.sets.types.nextmap.sets.ArmorSet;
import org.infusedpvp.armorsets.struct.ArmorCrystal;
import org.infusedpvp.armorsets.struct.ArmorPiece;
import org.infusedpvp.armorsets.util.ChanceUtil;
import org.infusedpvp.commons.item.ItemBuilder;

import java.util.UUID;

@ArmorCrystal
public class LoverSet extends ArmorSet {

    private final DefaultConfig defaultConfig;

    private final ArmorSetPlugin plugin;

    public LoverSet(DefaultConfig defaultConfig, ArmorSetPlugin plugin) {
        super("Lovers", "&d&lL&f&lo&d&lv&f&le&d&lr", ChatColor.LIGHT_PURPLE, new ItemStack(Material.DOUBLE_PLANT, 1, (short)5), defaultConfig.getArmorOutgoing("lovers"), defaultConfig.getArmorIncoming("lovers"), 5.0D, 0.0D);

        this.defaultConfig = defaultConfig;
        this.plugin = plugin;
    }

    public ItemStack buildArmor(ArmorPiece armorPiece) {
        if (armorPiece == ArmorPiece.AXE || armorPiece == ArmorPiece.BOW)
            return null;
        if (armorPiece == ArmorPiece.SWORD)
            return addNBT(new ItemBuilder(armorPiece.getDefaultMaterial()).enchantment(Enchantment.DAMAGE_ALL, 5).enchantment(Enchantment.DURABILITY, 3).name(getPieceName(armorPiece)).lore("", "&d&lEffects", " &fEnjoy a 5% damage reduction.", ""), getInternalName());
        return addNBT(new ItemBuilder(armorPiece.getDefaultMaterial()).enchantment(Enchantment.PROTECTION_ENVIRONMENTAL, 4).enchantment(Enchantment.DURABILITY, 3).name(getPieceName(armorPiece)).lore(" ", "&7&oThis legendary armor set is the pinnacle of", "&7&oprotection, revered for its unmatched power", "&7&oand resilience, commanding respect and fear", "&7&oacross the cosmos.", "", "&d&lEffects", " &f• Deal an extra 27.5% more damage.", "&f • Enjoy a 10% damage reduction from all enemies.", "&f • Time Love Ability",
                "&f • Chance to disable opponents regen.", "", "&d&lAbility:", "&fTime Love ability &7&o(Chance to gain more hearts during combat)", ""), getInternalName());
    }

    public String getPieceName(ArmorPiece armorPiece) {
        switch (armorPiece) {
            case HELMET:
                return "&8» &d&lLover &f&lEyes &8«";
            case CHESTPLATE:
                return "&8» &d&lFull &f&lHearted &8«";
            case LEGGINGS:
                return "&8» &d&lHardened &f&lLover Legs &8«";
            case BOOTS:
                return "&8» &d&lValentine &f&lDunk &d&lLows &8«";
            case SWORD:
                return "&8» &d&lH&f&le&d&la&f&lr&d&lt&f&ll&d&le&f&ls&d&ls";
        }
        return super.getPieceName(armorPiece);
    }

    public void onDamaged(Player armorHolder, LivingEntity attacked, EntityDamageByEntityEvent event) {
        if(ChanceUtil.doChance(defaultConfig.getLoversActivationChance())) {
            LoversManager loversManager = plugin.getAbilityManager().getLoversManager();

            loversManager.activateLovers(armorHolder.getUniqueId());
        }

        if(!(attacked instanceof Player)) return;
        if(!ChanceUtil.doChance(50)) return;
        regenDisableAbility(armorHolder.getUniqueId(), attacked.getUniqueId());
    }

    private void regenDisableAbility(UUID playerUUID, UUID targetUUID) {
        if(Bukkit.getPlayer(targetUUID) == null || !Bukkit.getPlayer(targetUUID).isOnline()) return;
        Player targetPlayer = Bukkit.getPlayer(targetUUID);

        if(!targetPlayer.hasPotionEffect(PotionEffectType.REGENERATION)) return;

        int potionAmplifier = targetPlayer.getPotionEffect(PotionEffectType.REGENERATION).getAmplifier();
        int potionDuration = targetPlayer.getPotionEffect(PotionEffectType.REGENERATION).getDuration();

        targetPlayer.removePotionEffect(PotionEffectType.REGENERATION);

        if(Bukkit.getPlayer(playerUUID) != null && Bukkit.getPlayer(playerUUID).isOnline()) {
            Player player = Bukkit.getPlayer(playerUUID);
            player.sendMessage(ChatColor.translateAlternateColorCodes('&', "&f&l*&d&l*&f&l* &d&lREGEN DISABLED &f&l*&d&l*&f&l*"));
            player.playSound(player.getLocation(), Sound.ANVIL_LAND, 7, 9);
        }

        // Current issue: When a plugin that keeps returning regen after being disabled occurs
        // regen ability will keep proccing and creating more schedulars
        // even when a scheduler already exist. Make it so it overwrites
        // existing scheduler if one exist!
        Bukkit.getScheduler().runTaskLater(plugin, () -> {
            if(targetPlayer == null || !targetPlayer.isOnline()) return;
            targetPlayer.addPotionEffect(new PotionEffect(PotionEffectType.REGENERATION, potionDuration, potionAmplifier));
        }, 20L * 5);
    }
}
