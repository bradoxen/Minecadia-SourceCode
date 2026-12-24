package org.infusedpvp.features.types.perk.data;

import com.massivecraft.factions.zcore.nbtapi.NBTItem;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemFlag;
import org.bukkit.inventory.ItemStack;
import org.infusedpvp.commons.item.ItemBuilder;
import org.infusedpvp.commons.utils.inventory.InvUtil;
import org.infusedpvp.features.FeatureManager;
import org.infusedpvp.features.types.perk.PerkFeature;

public enum PerkType {
    BLESS("Bless", "command.bless", "Gain access to /bless.", ChatColor.GREEN, Collections.emptyList()),
    FLY("Fly", "essentials.fly", "Gain access to /fly.", ChatColor.RED, Collections.emptyList()),
    SMITE("Smite", "essentials.smite", "Gain access to /smite.", ChatColor.RED, Collections.emptyList()),
    FIX_ALL("FixAll", "essentials.repair.all", "Gain access to /fix all.", ChatColor.DARK_AQUA, Arrays.asList("essentials.repair", "essentials.repair.armor")),
    INVSEE("Invsee", "essentials.invsee", "Gain access to /invsee.", ChatColor.DARK_AQUA, Collections.emptyList());

    PerkType(String name, String node, String description, ChatColor color, List<String> extraNodes) {
        this.name = name;
        this.node = node;
        this.description = description;
        this.color = color;
        this.extraNodes = extraNodes;
    }

    private final String name;

    private final String node;

    private final String description;

    private final ChatColor color;

    private final List<String> extraNodes;

    public String getName() {
        return this.name;
    }

    public String getNode() {
        return this.node;
    }

    public String getDescription() {
        return this.description;
    }

    public ChatColor getColor() {
        return this.color;
    }

    public List<String> getExtraNodes() {
        return this.extraNodes;
    }

    public static PerkType getByName(String name) {
        return Arrays.stream(values()).filter(perk -> perk.name.equalsIgnoreCase(name)).findFirst().orElse(null);
    }

    public String getDisplayName() {
        return this.color + this.name;
    }

    public ItemStack getRedeemItem() {
        ItemBuilder builder = new ItemBuilder(Material.FEATHER).name("&f&lPerk \"" + this.color + ChatColor.BOLD + this.name + "&f&l\"").lore(ChatColor.WHITE + this.description, "", "&7Right click me to redeem", "&7access to the &f" + this.name + " &7perk.", "").flag(ItemFlag.HIDE_ATTRIBUTES);
        NBTItem item = new NBTItem(builder);
        item.setString("perk", this.name);
        return item.getItem();
    }

    public void giveItemToPlayer(CommandSender sender, Player player) {
        ItemStack itemStack = getRedeemItem();
        InvUtil.addItems(player, itemStack);
        PerkFeature perkFeature = FeatureManager.getInstance().getByClass(PerkFeature.class);
        player.sendMessage(perkFeature.prefix("You've received a {0} &7perk item. Click it to gain access to the perk.", getDisplayName()));
        if (sender != null)
            sender.sendMessage(perkFeature.prefix("You gave &b{0} &7a {1} &7perk item.", player.getName(), getDisplayName()));
    }

    public boolean givePermissionToPlayer(CommandSender sender, Player player, boolean sendFailure) {
        PerkFeature perkFeature = FeatureManager.getInstance().getByClass(PerkFeature.class);
        if (player.hasPermission(getNode())) {
            if (sendFailure)
                player.sendMessage(perkFeature.prefix("You already have access to the {0} &7perk!", getDisplayName()));
            if (sender != null)
                sender.sendMessage(perkFeature.prefix("&c{0} already had the {1} &7perk!", player.getName(), getDisplayName()));
            return false;
        }
        Bukkit.dispatchCommand(Bukkit.getConsoleSender(), "lp user " + player.getName() + " permission set " + getNode() + " true");
        this.extraNodes.forEach(extraNode -> Bukkit.dispatchCommand(Bukkit.getConsoleSender(), "lp user " + player.getName() + " permission set " + extraNode + " true"));
        player.sendMessage(perkFeature.prefix("You've received access to the {0} &7perk!", getDisplayName()));
        player.playSound(player.getLocation(), Sound.ITEM_BREAK, 1.0F, 1.0F);
        if (sender != null)
            sender.sendMessage(perkFeature.prefix("You gave {0} the {1} &7perk!", player.getName(), getDisplayName()));
        return true;
    }
}


