package org.infusedpvp.features.types.balloons.data;

import com.massivecraft.factions.zcore.nbtapi.NBTItem;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

import org.bukkit.ChatColor;
import org.bukkit.Sound;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.infusedpvp.commons.item.ItemBuilder;
import org.infusedpvp.commons.utils.Cooldown;
import org.infusedpvp.commons.utils.FactionUtil;
import org.infusedpvp.commons.utils.LocUtil;
import org.infusedpvp.commons.utils.MaterialList;
import org.infusedpvp.commons.utils.StringUtil;
import org.infusedpvp.features.FeatureManager;
import org.infusedpvp.features.types.balloons.BalloonFeature;

public abstract class Balloon {
    public void setCooldowns(Map<UUID, Cooldown> cooldowns) {
        this.cooldowns = cooldowns;
    }

    public void setName(String name) {
        this.name = name;
    }

    public void setDisplayColor(ChatColor displayColor) {
        this.displayColor = displayColor;
    }

    public void setBalloons(Map<UUID, NMSBalloon> balloons) {
        this.balloons = balloons;
    }

    public void setLastTarget(Player lastTarget) {
        this.lastTarget = lastTarget;
    }

    private Map<UUID, Cooldown> cooldowns = new HashMap<>();

    private String name;

    private ChatColor displayColor;

    private Map<UUID, NMSBalloon> balloons;

    private Player lastTarget;

    public Map<UUID, Cooldown> getCooldowns() {
        return this.cooldowns;
    }

    public String getName() {
        return this.name;
    }

    public ChatColor getDisplayColor() {
        return this.displayColor;
    }

    public Map<UUID, NMSBalloon> getBalloons() {
        return this.balloons;
    }

    public Player getLastTarget() {
        return this.lastTarget;
    }

    public Balloon(String name, ChatColor displayColor) {
        this.name = name;
        this.displayColor = displayColor;
        this.balloons = new ConcurrentHashMap<>();
    }

    public ItemStack getBalloonItemAsItem() {
        ItemBuilder builder = new ItemBuilder(getDisplayItem()).name("&8» " + getDisplayName() + " &8«");
        builder.lore(formatLore(getLore()));
        builder.lore("");
        builder.lore(this.displayColor + "Abilities: ");
        for (String s1 : getBuffLore())
            builder.lore("&f • " + s1);
        if (this instanceof org.infusedpvp.features.types.balloons.data.impl.FounderBalloon)
            builder.lore("&7&o(Shift Right-Click to select balloons)");
        builder.lore("");
        builder.lore("&7&oAttach this to any " + MaterialList.WEAPONS.getDisplayName() + " to be");
        builder.lore("&7&oaccompanied by a balloon!");
        builder.lore("");
        builder.lore("&7To attach, place this on a " + MaterialList.WEAPONS.getDisplayName() + ".");
        builder.lore("&7To unattach, right-click weapon while attached.");
        NBTItem item = new NBTItem(builder);
        item.setString("balloonItem", this.name);
        return item.getItem();
    }

    public ItemStack applyToItem(ItemStack item) {
        ItemMeta itemMeta = item.getItemMeta();
        List<String> lore = itemMeta.hasLore() ? itemMeta.getLore() : new ArrayList<>();
        lore.add(StringUtil.color("&f&lBALLOON: " + getDisplayName()));
        itemMeta.setLore(lore);
        item.setItemMeta(itemMeta);
        NBTItem item2 = new NBTItem(item);
        item2.setString("balloonType", this.name);
        return item2.getItem();
    }

    public ItemStack removeFromItem(ItemStack item) {
        ItemMeta itemMeta = item.getItemMeta();
        List<String> lore = itemMeta.hasLore() ? itemMeta.getLore() : new ArrayList<>();
        lore.removeIf(line -> line.contains("BALLOON: "));
        itemMeta.setLore(lore);
        item.setItemMeta(itemMeta);
        NBTItem nbtItem = new NBTItem(item);
        nbtItem.removeKey("balloonType");
        return nbtItem.getItem();
    }

    public void applyEquipEffect(Player user) {
    }

    public void applyUnequipEffect(Player user) {
    }

    public void applyAttackEffect(Player user, LivingEntity target, EntityDamageByEntityEvent event) {
    }

    public void applyDefenseEffect(Player user, LivingEntity attacker, EntityDamageByEntityEvent event) {
    }

    public void activate(Player user) {
        Cooldown cooldown = this.cooldowns.get(user.getUniqueId());

        if (cooldown != null && !cooldown.isOver()) {
            user.sendMessage(FeatureManager.getInstance().getByClass(BalloonFeature.class).prefix("&cYou are currently on a cooldown for {0}.", cooldown.getFormattedTime()));
            return;
        }

        user.sendMessage(FeatureManager.getInstance().getByClass(BalloonFeature.class).prefix("You have activated your {0} &7ability.", getDisplayName()));
        user.playSound(user.getLocation(), Sound.NOTE_PLING, 0.7F, 1.0F);
        procAbility(user);
        this.cooldowns.put(user.getUniqueId(), new Cooldown(user.hasMetadata("jokerMask") ? 150L : 300L));
    }

    public void sendMessage(Player user, String ability) {
        String finalMessage = FeatureManager.getInstance().getByClass(BalloonFeature.class).prefix(getDisplayColor() + "&l* " + ability + " &7{0}", user.getName());
        user.getNearbyEntities(32.0D, 32.0D, 32.0D).stream().filter(entity -> entity instanceof Player).forEach(entity -> entity.sendMessage(finalMessage));
        user.sendMessage(finalMessage);
    }

    public void spawnVisual(Player player) {
        NMSBalloon balloon = new NMSBalloon(player, this);
        getBalloons().put(player.getUniqueId(), balloon);
        balloon.create();
    }

    public void killVisual(Player player) {
        if (this.balloons == null)
            return;
        if (!this.balloons.containsKey(player.getUniqueId()))
            return;
        NMSBalloon balloon = this.balloons.get(player.getUniqueId());
        if (balloon != null) {
            this.balloons.remove(player.getUniqueId());
            balloon.destroy();
        }
    }

    public Player getTarget(Player user) {
        return user.getNearbyEntities(16.0D, 16.0D, 16.0D).isEmpty() ? null : user.getNearbyEntities(16.0D, 16.0D, 16.0D).stream().filter(Player.class::isInstance).map(Player.class::cast).filter(player -> LocUtil.canPvp(player, player.getLocation())).filter(player -> !FactionUtil.isAlly(player, user)).collect(Collectors.toList()).get(0);
    }

    public static List<String> formatLore(String lore) {
        List<String> messages = new ArrayList<>();
        StringBuilder nextString = new StringBuilder(ChatColor.WHITE.toString());
        for (String string : lore.split(" ")) {
            if (string.length() <= 40)
                if (nextString.length() + string.length() > 40) {
                    messages.add(nextString.toString());
                    nextString = new StringBuilder(ChatColor.WHITE + string + " ");
                } else {
                    nextString.append(ChatColor.WHITE).append(string).append(" ");
                }
        }
        messages.add(nextString.toString());
        return messages;
    }

    public abstract List<String> getBuffLore();

    public abstract String getLore();

    public abstract ItemStack getDisplayItem();

    public abstract String getDisplayName();

    public abstract void procAbility(Player paramPlayer);
}


 