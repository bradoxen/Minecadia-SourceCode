package org.infusedpvp.features.types.gold.struct;

import com.massivecraft.factions.zcore.nbtapi.NBTItem;
import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;
import org.infusedpvp.commons.item.ItemBuilder;

public class GoldVoucher {
    public static ItemStack buildItem(int amount) {
        ItemBuilder builder = new ItemBuilder(Material.GOLD_INGOT).name("&8» &e&lGold Voucher &8«").lore("", "&6Amount: " + amount + "&6⛃", "", "&7Right click me to redeem", "&7all of the gold attached to this note.", "");
        NBTItem item = new NBTItem(builder);
        item.setInteger("goldAmount", amount);
        return item.getItem();
    }

    public static boolean isItem(ItemStack itemStack) {
        if (itemStack == null || itemStack.getType() == Material.AIR)
            return false;
        NBTItem item = new NBTItem(itemStack);
        return item.hasKey("goldAmount");
    }
}


