package org.infusedpvp.features.types.perk.data;

import com.google.common.collect.Lists;
import com.massivecraft.factions.zcore.nbtapi.NBTItem;

import java.util.List;

import org.bukkit.Material;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemFlag;
import org.bukkit.inventory.ItemStack;
import org.infusedpvp.commons.item.ItemBuilder;
import org.infusedpvp.commons.utils.inventory.InvUtil;
import org.infusedpvp.features.FeatureManager;
import org.infusedpvp.features.types.perk.PerkFeature;

public enum RankType {
    VELORUM("&3&lVelorum", Lists.newArrayList("&7This is the first rank on the", "&7ElysiumNetwork!", "", "&3&lRank Perks:", "&3&l • &fAccess to up to &b5&r Player Vaults", "&3&l • &fAccess to &b/kit Volerum&r &7(24h Cooldown)", "", "&3&lRank Inherits:", "&3&l • &7Peasant",
            "", "&a&l• &fUnlock this rank from our store @ &3store.elysiumnetwork.xyz&f!"), Material.INK_SACK, 6, 12),
    SPECTRUM("&b&lSpectrum", Lists.newArrayList("&7This is the second rank on the", "&7ElysiumNetwork!", "", "&b&lRank Perks:", "&b&l • &fAccess to up to &310&r Player Vaults", "&b&l • &fAccess to &3/kit Spectrum&r &7(24h Cooldown)", "", "&b&lRank Inherits:", "&b&l • &7Peasant",
            "&b&l • &3Velorum", "", "&b&l• &fUnlock this rank from our store @ &bstore.elysiumnetwork.xyz&f!"), Material.INK_SACK, 12, 13),
    VELOCITY("&d&lVelocity", Lists.newArrayList("&7This is the third rank on the", "&7ElysiumNetwork!", "", "&d&lRank Perks:", "&d&l • &fAccess to up to &515&r Player Vaults", "&d&l • &fAccess to &5/kit Velocity&r &7(24h Cooldown)", "&d&l • &fPermanent &51.5x&f Experience Multiplier", "&d&l • &55% &fChance to keep your &5Loot Bag&f on open", "&d&l • &fReceive no &5/coinflip Tax&f when you win", "",
            "&d&lRank Inherits:", "&d&l • &7Peasant", "&d&l • &3Velorum", "&d&l • &bSpectrum", "", "&d&l• &fUnlock this rank from our store @ &dstore.elysiumnetwork.xyz&f!"), Material.INK_SACK, 9, 14),
    GALACTIC("&5&lGalactic", Lists.newArrayList("&7This is the fifth rank on the", "&7ElysiumNetwork!", "", "&5&lRank Perks:", "&5&l • &fAccess to up to &d30&r Player Vaults", "&5&l • &fAccess to &d/kit Galactic&r &7(24h Cooldown)", "&5&l • &fAccess to &d/gkit Galactic&r &7(24h Cooldown)", "&5&l • &fPermanent &d2.5x&f Experience Multiplier", "&5&l • &d25% &fChance to negate enemy &dPet Collars", "&5&l • &fReduced Inventory Pet Cooldown by &d10%",
            "&5&l • &d15% &fChance to keep your &dLoot Bag&f on open", "", "&5&lRank Inherits:", "&5&l • &3Velorum", "&5&l • &bSpectrum", "&5&l • &dVelocity", "",
            "&5&l• &fUnlock this rank from our store @ &5store.elysiumnetwork.xyz&f!"), Material.INK_SACK, 5, 15),
    ELYSIUM("&c&lELYSIUM", Lists.newArrayList("&7This is the sixth rank on the", "&7ElysiumNetwork!", "", "&c&lRank Perks:", "&c&l • &fAccess to up to &c75&r Player Vaults", "&c&l • &fAccess to &c/kit elysium&r &7(24h Cooldown)", "&c&l • &fAccess to &c/gkit elysium&r &7(24h Cooldown)", "&c&l • &fPermanent &c3.0x&f Experience Multiplier", "&c&l • &c35% &fChance to negate enemy &cPet Collars",
            "&c&l • &fReduced Inventory Pet Cooldown by &c20%", "&c&l • &c25% &fChance to keep your &cLoot Bag&f on open", "&c&l • &fReceive up to &c2x &fExpedition Rewards", "", "&c&lRank Inherits:", "&c&l • &3Velorum", "&c&l • &bSpectrum", "&c&l • &dVelocity" , "&c&l • &5Galatic", "", "&2&l• &fUnlock this rank from our store @ &cstore.elysiumnetwork.xyz&f!"), Material.INK_SACK, 1, 16),
    ELYSIUMplus("&4&lELYSIUM+", Lists.newArrayList("&7This is the seventh rank on the", "&7ElysiumNetwork!", "", "&4&lRank Perks:", "&4&l • &fAccess to up to &4150&r Player Vaults", "&4&l • &fAccess to &4/kit Elysium+&r &7(24h Cooldown)", "&4&l • &450% &fChance to negate enemy &4Pet Collars", "&4&l • &f+10% Monopoly Luck", "&4&l • &41.5x &fSell Multiplier", "&4&l • &4Private &fexpedition world &7(PVE)",
            "&4&l • &fReduced Inventory Pet Cooldown by &425%", "&4&l • &433% &fChance to keep your &4Loot Bag&f on open", "&4&l • &fReceive up to &c2.5x &fExpedition Rewards", "", "&4&lRank Inherits:", "&4&l • &3Velorum", "&4&l • &bSpectrum", "&4&l • &dVelocity", "&4&l • &5Galatic", "&4&l • &cElysium", "", "&4&l• &fUnlock this rank from our store @ &4store.elysiumnetwork.xyz&f!"), Material.RED_ROSE, 4, 23);

    RankType(String displayName, List<String> lore, Material material, int data, int slot) {
        this.displayName = displayName;
        this.lore = lore;
        this.material = material;
        this.data = data;
        this.slot = slot;
    }

    private final String displayName;

    private final List<String> lore;

    private final Material material;

    private final int data;

    private final int slot;

    public String getDisplayName() {
        return this.displayName;
    }

    public List<String> getLore() {
        return this.lore;
    }

    public Material getMaterial() {
        return this.material;
    }

    public int getData() {
        return this.data;
    }

    public int getSlot() {
        return this.slot;
    }

    public String getInternalName() {
        return name();
    }

    public ItemStack build() {
        ItemBuilder itemStack = new ItemBuilder(this.material);
        itemStack.durability(this.data);
        itemStack.name("&8» " + this.displayName + "&7 Rank Voucher &8«");
        itemStack.lore(this.lore);
        NBTItem item = new NBTItem(itemStack);
        item.setString("rankType", getInternalName());
        return item.getItem();
    }

    public void giveItemToPlayer(CommandSender sender, Player player) {
        ItemBuilder itemStack = new ItemBuilder(this.material);
        itemStack.durability(this.data);
        itemStack.name("&8» " + this.displayName + "&7 Rank Voucher &8«");
        itemStack.lore(this.lore);
        itemStack.flag(ItemFlag.HIDE_POTION_EFFECTS);
        itemStack.flag(ItemFlag.HIDE_ATTRIBUTES);
        itemStack.flag(ItemFlag.HIDE_ENCHANTS);
        NBTItem item = new NBTItem(itemStack);
        item.setString("rankType", getInternalName());
        InvUtil.addItems(player, item.getItem());
        PerkFeature perkFeature = FeatureManager.getInstance().getByClass(PerkFeature.class);
        player.sendMessage(perkFeature.prefixRank("You've received a {0} &7Rank item. Click it to gain access to the Rank.", getDisplayName()));
        if (sender != null)
            sender.sendMessage(perkFeature.prefixRank("You gave &b{0} &7a {1} &7Rank item.", player.getName(), getDisplayName()));
    }
}


