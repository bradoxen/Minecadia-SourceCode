package org.infusedpvp.features.types.partneritems.data;

import com.lunarclient.bukkitapi.LunarClientAPI;
import com.lunarclient.bukkitapi.nethandler.client.LCPacketCooldown;
import com.massivecraft.factions.zcore.nbtapi.NBTItem;

import java.beans.ConstructorProperties;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.Event;
import org.bukkit.event.block.Action;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.ItemStack;
import org.infusedpvp.commons.utils.Cooldown;
import org.infusedpvp.features.FeatureManager;
import org.infusedpvp.features.types.partneritems.PartnerItemFeature;
import org.infusedpvp.features.types.partneritems.event.PartnerItemUseEvent;

public abstract class PartnerItem {
    private final ChatColor color;

    public String name;

    public String fullDescription;

    private Map<UUID, Cooldown> cooldowns;

    @ConstructorProperties({"name", "color"})
    public PartnerItem(String name, ChatColor color) {
        this.name = name;
        this.color = color;
    }

    public String getName() {
        return this.name.replace("_", " ");
    }

    public String getDisplayName() {
        return this.color + ChatColor.BOLD.toString() + getName();
    }

    public int getCooldown() {
        return -1;
    }

    public String getCooldownDisplay() {
        return null;
    }

    public Map<UUID, Cooldown> getCooldowns() {
        if (this.cooldowns == null)
            this.cooldowns = new HashMap<>();
        return this.cooldowns;
    }

    public void setCooldowns(Map<UUID, Cooldown> cooldowns) {
        this.cooldowns = cooldowns;
    }

    public Cooldown getCooldown(Player player) {
        return (getCooldown() > 0) ? getCooldowns().get(player.getUniqueId()) : null;
    }

    public boolean hasCooldown(Player player) {
        Cooldown cooldown = getCooldown(player);
        return (!player.hasPermission("cooldown.abilityitem.bypass") && cooldown != null && !cooldown.isOver());
    }

    public void applyCooldown(Player player) {
        int cooldown = getCooldown();
        if (cooldown > 0) {
            getCooldowns().put(player.getUniqueId(), new Cooldown(cooldown));
            if (!(this instanceof org.infusedpvp.features.types.partneritems.items.GrapplerItem))
                LunarClientAPI.getInstance().sendPacket(player, new LCPacketCooldown(getName(), TimeUnit.SECONDS.toMillis(cooldown), getItem().getType().getId()));
        }
        PartnerItemUseEvent event = new PartnerItemUseEvent(player, this);
        Bukkit.getPluginManager().callEvent(event);
        if (event.isCancelled())
            return;
        PartnerItemFeature partnerItemFeature = FeatureManager.getInstance().getByClass(PartnerItemFeature.class);
        partnerItemFeature.getManager().getGlobalCooldowns().put(player.getUniqueId(), new Cooldown(10L));
        LunarClientAPI.getInstance().sendPacket(player, new LCPacketCooldown("Global Partner Item", TimeUnit.SECONDS.toMillis(10L), Material.BEDROCK.getId()));
    }

    public boolean tryCooldown(Player player) {
        PartnerItemFeature partnerItemFeature = FeatureManager.getInstance().getByClass(PartnerItemFeature.class);
        if (!player.hasPermission("cooldown.abilityitem.bypass")) {
            Cooldown globalCooldown = partnerItemFeature.getManager().getGlobalCooldowns().get(player.getUniqueId());
            if (globalCooldown != null && !globalCooldown.isOver()) {
                player.sendMessage(partnerItemFeature.prefix("&cYou cannot use another partner item for {0}.", globalCooldown.getFormattedTime()));
                return false;
            }
        }
        if (hasCooldown(player)) {
            player.sendMessage(partnerItemFeature.prefix("&cYou are still on {0} &ccooldown for {1}.", getDisplayName(), getCooldown(player).getFormattedTime()));
            return false;
        }
        return true;
    }

    public List<Action> getValidActions() {
        return Arrays.asList(Action.RIGHT_CLICK_AIR, Action.RIGHT_CLICK_BLOCK);
    }

    public boolean isValidAction(Action action) {
        return getValidActions().contains(action);
    }

    public ItemStack getItem() {
        NBTItem item = new NBTItem(createItem());
        item.setString("partnerItem", this.name);
        return item.getItem();
    }

    public ItemStack getItem(int amount) {
        ItemStack itemStack = getItem();
        itemStack.setAmount(amount);
        return itemStack;
    }

    public abstract ItemStack createItem();

    public abstract boolean isItem(ItemStack paramItemStack);

    public abstract boolean removeItem();

    public abstract String getDescription();

    public abstract boolean performAbility(Player paramPlayer, PlayerInteractEvent paramPlayerInteractEvent);

    public ChatColor getColor() {
        return this.color;
    }

    public String getFullDescription() {
        return this.fullDescription;
    }

    public void setFullDescription(String fullDescription) {
        this.fullDescription = fullDescription;
    }
}


