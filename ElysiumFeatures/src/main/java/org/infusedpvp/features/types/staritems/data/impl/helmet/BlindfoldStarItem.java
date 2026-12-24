package org.infusedpvp.features.types.staritems.data.impl.helmet;

import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ThreadLocalRandom;
import java.util.stream.Collectors;

import org.bukkit.Material;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.metadata.FixedMetadataValue;
import org.bukkit.plugin.Plugin;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.infusedpvp.commons.item.ItemBuilder;
import org.infusedpvp.commons.runnable.RunnableBuilder;
import org.infusedpvp.commons.utils.Cooldown;
import org.infusedpvp.commons.utils.FactionUtil;
import org.infusedpvp.commons.utils.LocUtil;
import org.infusedpvp.commons.utils.MaterialList;
import org.infusedpvp.commons.utils.RandomUtil;
import org.infusedpvp.enchants.Enchants;
import org.infusedpvp.features.FeatureManager;
import org.infusedpvp.features.FeaturesPlugin;
import org.infusedpvp.features.types.staritems.StarItemFeature;
import org.infusedpvp.features.types.staritems.data.StarItem;

public class BlindfoldStarItem extends StarItem {
    private final Map<UUID, Cooldown> curseCooldowns = new HashMap<>();

    private final Map<UUID, Cooldown> illusionCooldowns = new HashMap<>();

    public BlindfoldStarItem() {
        super("Blindfold");
        setViewable(false);
        setUpdate(true);
        setUpdating(Arrays.asList(new ItemBuilder(Material.IRON_PLATE), new ItemBuilder(Material.GOLD_PLATE)));
    }

    public List<String> getBuffLore() {
        return Arrays.asList("Immune to and reflects all freezes.", "25% reduced enderpearl cooldown.", "Cursed Mark ability.", "Blind Illusion ability.", "Immune to Smoke Bomb, Dimensional Rift and Mirage Pet ");
    }

    public String getLore() {
        return "Feeling sleepy? Use this blindfold to harness the true power of your conscience during battle.";
    }

    public ItemStack getDisplayMaterial() {
        return new ItemBuilder(Material.GOLD_PLATE);
    }

    public MaterialList getApplyable() {
        return MaterialList.HELMET;
    }

    public String getDisplayName() {
        return "&e&lBlindfold";
    }

    public void applyEquipEffect(Player user) {
        user.setMetadata("blindfoldStarItem", new FixedMetadataValue(FeaturesPlugin.getInstance(), true));
    }

    public void applyUnequipEffect(Player user) {
        user.removeMetadata("blindfoldStarItem", FeaturesPlugin.getInstance());
    }

    public void applyAttackEffect(Player user, LivingEntity target, EntityDamageByEntityEvent event) {
        if (!RandomUtil.getChance(1.0D))
            return;

        Cooldown cooldown = this.curseCooldowns.get(user.getUniqueId());
        if (cooldown != null && !cooldown.isOver())
            return;

        if (target.hasMetadata("cursedMark"))
            return;

        target.setMetadata("cursedMark", new FixedMetadataValue(Enchants.getInstance(), true));

        RunnableBuilder.forPlugin(Enchants.getInstance()).with(() -> {
            if (target.hasMetadata("cursedMark"))
                target.removeMetadata("cursedMark", Enchants.getInstance());

        }).runSyncLater(60L);

        user.getNearbyEntities(25.0D, 25.0D, 25.0D).stream().filter(Player.class::isInstance).forEach(entity -> entity.sendMessage(FeatureManager.getInstance().getByClass(StarItemFeature.class).prefix("&6&l* " + getName() + " &6&lCursed Mark &7{0} ", user.getName())));
        user.sendMessage(FeatureManager.getInstance().getByClass(StarItemFeature.class).prefix("&6&l* " + getName() + " &6&lCursed Mark &7{0} ", user.getName()));
        this.curseCooldowns.put(user.getUniqueId(), new Cooldown(RandomUtil.getRandInt(45, 60)));
    }

    public void applyDefenseEffect(Player user, LivingEntity attacker, EntityDamageByEntityEvent event) {
        if (!RandomUtil.getChance(1.0D))
            return;

        Cooldown cooldown = this.illusionCooldowns.get(user.getUniqueId());
        if (cooldown != null && !cooldown.isOver())
            return;

        List<Player> players = user.getNearbyEntities(25.0D, 25.0D, 25.0D).stream().filter(Player.class::isInstance).map(Player.class::cast).filter(player -> !FactionUtil.isAlly(player, user)).filter(player -> LocUtil.canPvp(player, player.getLocation())).collect(Collectors.toList());
        players.forEach(player -> player.sendMessage(FeatureManager.getInstance().getByClass(StarItemFeature.class).prefix("&6&l* " + getName() + "&6&l's Blind Illusion &7{0} ", user.getName())));

        user.sendMessage(FeatureManager.getInstance().getByClass(StarItemFeature.class).prefix("&6&l* " + getName() + "&6&l's Blind Illusion &7{0} ", user.getName()));

        players.forEach(player -> {
            if (!FactionUtil.isAlly(player, user) && user.canSee(player)) {
                player.addPotionEffect(new PotionEffect(PotionEffectType.BLINDNESS, 140, 2));
                player.addPotionEffect(new PotionEffect(PotionEffectType.SLOW, 140, 2));
                player.addPotionEffect(new PotionEffect(PotionEffectType.SLOW_DIGGING, 140, 2));
            }
        });

        this.illusionCooldowns.put(user.getUniqueId(), new Cooldown(RandomUtil.getRandInt(20, 30)));
    }
}


