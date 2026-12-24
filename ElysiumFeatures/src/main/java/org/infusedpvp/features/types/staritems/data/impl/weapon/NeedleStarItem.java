package org.infusedpvp.features.types.staritems.data.impl.weapon;

import java.util.Arrays;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

import net.jodah.expiringmap.ExpiringMap;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.infusedpvp.commons.item.ItemBuilder;
import org.infusedpvp.commons.utils.LocUtil;
import org.infusedpvp.commons.utils.MaterialList;
import org.infusedpvp.commons.utils.RandomUtil;
import org.infusedpvp.features.FeatureManager;
import org.infusedpvp.features.types.balloons.BalloonFeature;
import org.infusedpvp.features.types.balloons.data.Balloon;
import org.infusedpvp.features.types.staritems.StarItemFeature;
import org.infusedpvp.features.types.staritems.data.StarItem;

public class NeedleStarItem extends StarItem {
    private static final ExpiringMap<UUID, Balloon> disabled;

    public static ExpiringMap<UUID, Balloon> getDisabled() {
        return disabled;
    }

    static {
        disabled = ExpiringMap.builder().expiration(20L, TimeUnit.SECONDS).expirationListener((key, value) -> {
            UUID uuid = (UUID) key;
            Player player = Bukkit.getPlayer(uuid);
            if (player != null && player.isOnline()) {
                Balloon balloon = (Balloon) value;
                FeatureManager.getInstance().getByClass(BalloonFeature.class).getManager().handleBalloonEquip(player, balloon);
            }
        }).build();
    }

    public NeedleStarItem() {
        super("Needle");
        setViewable(false);
        this.attatched = "Iron";
    }

    public List<String> getBuffLore() {
        return Arrays.asList("Chance to pop your opponents' balloons temporarily.", "+5% outgoing damage to all enemies.", "Negate your opponents' Protection V.");
    }

    public String getLore() {
        return "Afraid of needles? Well fuse your fear into power to destroy your opponents!";
    }

    public ItemStack getDisplayMaterial() {
        return new ItemBuilder(Material.ARROW);
    }

    public MaterialList getApplyable() {
        return MaterialList.WEAPONS;
    }

    public String getDisplayName() {
        return "&7&lN&f&lE&7&lE&f&lD&7&lL&f&lE";
    }

    public void applyAttackEffect(Player user, LivingEntity target, EntityDamageByEntityEvent event) {
        event.setDamage(event.getDamage() * 1.05D);
        int prot = getProtectionLevel((Player) target);
        if (prot == 5)
            event.setDamage(event.getDamage() * 1.05D);
        Balloon balloon = FeatureManager.getInstance().getByClass(BalloonFeature.class).getManager().fetch((Player) target);
        if (balloon == null)
            return;
        if (!LocUtil.canPvp((Player) target, target.getLocation()))
            return;
        UUID toPut = target.getUniqueId();
        if (!disabled.containsKey(toPut) && RandomUtil.getChance(5.0D)) {
            disabled.put(toPut, balloon);
            user.sendMessage(FeatureManager.getInstance().getByClass(StarItemFeature.class).prefix("You have popped &c{0}&7's balloon temporarily.", target.getName()));
            target.sendMessage(FeatureManager.getInstance().getByClass(StarItemFeature.class).prefix("Your balloon was popped by &c{0}&7.", user.getName()));
            FeatureManager.getInstance().getByClass(BalloonFeature.class).getManager().handleBalloonUnEquip((Player) target, balloon);
        }
    }

    private int getProtectionLevel(Player player) {
        int protectionLevel = 0;
        ItemStack[] armorContents = player.getInventory().getArmorContents();
        for (ItemStack armor : armorContents) {
            if (armor != null && armor.hasItemMeta()) {
                ItemMeta meta = armor.getItemMeta();
                if (meta.hasEnchant(Enchantment.PROTECTION_ENVIRONMENTAL)) {
                    int level = meta.getEnchantLevel(Enchantment.PROTECTION_ENVIRONMENTAL);
                    protectionLevel = Math.max(protectionLevel, level);
                }
            }
        }
        return protectionLevel;
    }
}


