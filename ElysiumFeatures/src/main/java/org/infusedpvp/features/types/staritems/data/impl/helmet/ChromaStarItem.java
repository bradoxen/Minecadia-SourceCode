package org.infusedpvp.features.types.staritems.data.impl.helmet;

import com.lunarclient.bukkitapi.LunarClientAPI;
import com.lunarclient.bukkitapi.nethandler.client.LCPacketCooldown;
import com.massivecraft.factions.zcore.nbtapi.NBTItem;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import org.bukkit.EntityEffect;
import org.bukkit.Material;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.metadata.FixedMetadataValue;
import org.bukkit.plugin.Plugin;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.infusedpvp.commons.item.ItemBuilder;
import org.infusedpvp.commons.particle.ParticleEffect;
import org.infusedpvp.commons.runnable.RunnableBuilder;
import org.infusedpvp.commons.utils.Cooldown;
import org.infusedpvp.commons.utils.MaterialList;
import org.infusedpvp.commons.utils.RandomUtil;
import org.infusedpvp.enchants.Enchants;
import org.infusedpvp.enchants.enchant.armor.SpectralEnchant;
import org.infusedpvp.features.FeatureManager;
import org.infusedpvp.features.FeaturesPlugin;
import org.infusedpvp.features.types.staritems.StarItemFeature;
import org.infusedpvp.features.types.staritems.data.StarItem;

public class ChromaStarItem extends StarItem implements Listener {
    private final Map<UUID, Cooldown> cooldowns;

    public ChromaStarItem() {
        super("Chroma");
        setViewable(false);
        setUpdate(true);
        this.cooldowns = new HashMap<>();
    }

    public List<String> getBuffLore() {
        return Arrays.asList("100% Holy White Scroll Negation.", "Spectral Ability", "Chroma Phoenix Ability");
    }

    public String getLore() {
        return "Turns your helmet into Gaming Helmet.";
    }

    public ItemStack getDisplayMaterial() {
        return new ItemBuilder(Material.NETHER_STAR);
    }

    public MaterialList getApplyable() {
        return MaterialList.HELMET;
    }

    public String getDisplayName() {
        return "&c&lC&6&lH&e&lR&a&lO&b&lM&d&lA";
    }

    public void applyEquipEffect(Player user) {
        user.setMetadata("chromaStarItem", new FixedMetadataValue(FeaturesPlugin.getInstance(), true));
    }

    public void applyUnequipEffect(Player user) {
        user.removeMetadata("chromaStarItem", FeaturesPlugin.getInstance());
    }

    public void applyDefenseEffect(Player user, LivingEntity target, EntityDamageByEntityEvent event) {
        if (!RandomUtil.getChance(1.5D))
            return;

        Cooldown cooldown = SpectralEnchant.cooldowns.get(user.getUniqueId());

        if (cooldown != null && !cooldown.isOver())
            return;

        user.addPotionEffect(new PotionEffect(PotionEffectType.INVISIBILITY, 60, 0));
        user.setMetadata("spectral", new FixedMetadataValue(Enchants.getInstance(), true));

        ParticleEffect.SPELL_INSTANT.display(user.getLocation(), 0.0F, 0.0F, 0.0F, 1.0F, 10);
        RunnableBuilder.forPlugin(Enchants.getInstance()).with(() -> {
            if (user.hasMetadata("spectral"))
                user.removeMetadata("spectral", Enchants.getInstance());
        }).runSyncLater(58L);

        SpectralEnchant.cooldowns.put(user.getUniqueId(), new Cooldown(120L));

        if (LunarClientAPI.getInstance().isRunningLunarClient(user))
            LunarClientAPI.getInstance().sendPacket(user, new LCPacketCooldown("&3Spectral", 120000L, 373));
    }

    public List<ItemStack> getUpdating() {
        List<ItemStack> items = new ArrayList<>();

        for (int i = 0; i < 15; i++) {
            ItemBuilder builder = new ItemBuilder(Material.STAINED_GLASS).durability(i);
            items.add(builder);
        }

        return items;
    }

    @EventHandler(ignoreCancelled = true, priority = EventPriority.LOWEST)
    public void onEntityDamageByEntity(EntityDamageByEntityEvent event) {
        if (!(event.getEntity() instanceof Player))
            return;

        Player player = (Player) event.getEntity();
        if (!(event.getDamager() instanceof Player))
            return;

        Player damager = (Player) event.getDamager();
        if (!player.hasMetadata("chromaStarItem"))
            return;

        if (!RandomUtil.getChance(50.0D))
            return;

        double finalDamage = event.getFinalDamage();
        if (player.getHealth() - finalDamage > 0.0D)
            return;

        Cooldown cooldown = this.cooldowns.get(player.getUniqueId());
        if (cooldown != null && !cooldown.isOver())
            return;

        ItemStack itemStack = damager.getItemInHand();
        boolean crimsonMask = (damager.hasMetadata("crimson_phoenix") && RandomUtil.getChance(25.0D));
        boolean roverSword = (itemStack != null && itemStack.getType() != Material.AIR && new NBTItem(itemStack).getString("armorSet").equalsIgnoreCase("rover") && damager.hasMetadata("rover_set"));
        boolean amethystSet = damager.hasMetadata("soulReaper");
        boolean gravityBalloon = (damager.hasMetadata("gravityBalloon") && RandomUtil.getChance(25.0D));

        if (gravityBalloon) {
            player.sendMessage(FeatureManager.getInstance().getByClass(StarItemFeature.class).prefix("&cDue to {0}'s &9&lGravity &7Balloon&c, Your phoenix was blocked.", damager.getName()));
            return;
        }

        if (crimsonMask) {
            player.sendMessage(FeatureManager.getInstance().getByClass(StarItemFeature.class).prefix("&cDue to {0}'s &d&lGalaxy Mask&c, Your phoenix was blocked.", damager.getName()));
            return;
        }

        if (roverSword) {
            player.sendMessage(FeatureManager.getInstance().getByClass(StarItemFeature.class).prefix("&cDue to {0}'s &f&lRover Weapon&c, Your phoenix was blocked.", damager.getName()));
            return;
        }

        if (amethystSet) {
            player.sendMessage(FeatureManager.getInstance().getByClass(StarItemFeature.class).prefix("&cDue to {0}'s &8&lSoul Reaper&c, Your phoenix was blocked.", damager.getName()));
            return;
        }

        event.setCancelled(true);

        player.setHealth(player.getMaxHealth());
        player.sendMessage(FeatureManager.getInstance().getByClass(StarItemFeature.class).prefix("&c&l* " + getDisplayName() + " &c&lPhoenix &7{0} ", player.getName()));
        player.playEffect(EntityEffect.WOLF_HEARTS);

        player.getNearbyEntities(25.0D, 25.0D, 25.0D).stream()
                .filter(entity -> entity instanceof Player)
                .forEach(entity -> entity.sendMessage(FeatureManager.getInstance().getByClass(StarItemFeature.class).prefix("&c&l* " + getDisplayName() + " &c&lPhoenix &7{0} ", player.getName())));

        this.cooldowns.put(player.getUniqueId(), new Cooldown(RandomUtil.getRandInt(150, 180)));
    }
}


