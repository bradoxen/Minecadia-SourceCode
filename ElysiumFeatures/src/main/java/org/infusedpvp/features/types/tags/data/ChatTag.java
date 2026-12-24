package org.infusedpvp.features.types.tags.data;

import com.massivecraft.factions.zcore.nbtapi.NBTItem;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemFlag;
import org.bukkit.inventory.ItemStack;
import org.infusedpvp.commons.item.ItemBuilder;
import org.infusedpvp.commons.utils.StringUtil;
import org.infusedpvp.features.FeatureManager;
import org.infusedpvp.features.types.tags.ChatTagsFeature;

public class ChatTag {
    private String internalName;

    private String displayName;

    private String permission;

    private String lore;

    public void setInternalName(String internalName) {
        this.internalName = internalName;
    }

    public void setDisplayName(String displayName) {
        this.displayName = displayName;
    }

    public void setPermission(String permission) {
        this.permission = permission;
    }

    public void setLore(String lore) {
        this.lore = lore;
    }

    public String getInternalName() {
        return this.internalName;
    }

    public String getDisplayName() {
        return this.displayName;
    }

    public String getPermission() {
        return this.permission;
    }

    public String getLore() {
        return this.lore;
    }

    public ChatTag(String internal, String displayName) {
        this.internalName = internal;
        this.displayName = StringUtil.color(displayName);
        this.permission = "infused.chattag." + this.internalName;
        FeatureManager.getInstance().getByClass(ChatTagsFeature.class).getManager().getRegisteredChatTags().add(this);
    }

    public boolean canUse(Player player) {
        return player.hasPermission(this.permission);
    }

    public void redeem(Player player) {
        if (canUse(player)) {
            player.sendMessage(FeatureManager.getInstance().getByClass(ChatTagsFeature.class).prefix("&cYou already have access to this tag."));
            return;
        }
        Bukkit.getServer().dispatchCommand(Bukkit.getConsoleSender(), "lp user " + player.getName() + " permission set " + this.permission);
        if (player.getItemInHand().getAmount() > 1) {
            player.getItemInHand().setAmount(player.getItemInHand().getAmount() - 1);
        } else {
            player.setItemInHand(null);
        }
        player.updateInventory();
        player.sendMessage(FeatureManager.getInstance().getByClass(ChatTagsFeature.class).prefix("&7You have gained access to the " + getDisplayName() + " &7tag!"));
        player.playSound(player.getLocation(), Sound.LEVEL_UP, 1.0F, 1.0F);
    }

    public ItemStack getRedeemableVoucher() {
        ItemBuilder builder = new ItemBuilder(Material.NAME_TAG)
                .name("&b&lTag \"" + this.displayName + "&b&l\"")
                .lore(StringUtil.formatLore(this.lore)).lore(" ", "&7Right click me to redeem", "&7access to the &b" + this.internalName + "&7 tag.")

                .flag(ItemFlag.HIDE_ATTRIBUTES);
        NBTItem item = new NBTItem(builder);
        item.setString("chatTag", this.internalName);
        return item.getItem();
    }
}


 