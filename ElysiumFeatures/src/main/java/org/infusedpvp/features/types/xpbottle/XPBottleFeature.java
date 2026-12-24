package org.infusedpvp.features.types.xpbottle;

import com.massivecraft.factions.zcore.nbtapi.NBTItem;
import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;
import org.infusedpvp.commons.item.ItemBuilder;
import org.infusedpvp.commons.utils.StringUtil;
import org.infusedpvp.features.Feature;
import org.infusedpvp.features.FeaturesPlugin;

public class XPBottleFeature extends Feature {
    private final String itemDisplay;

    public XPBottleFeature() {
        super("Bottle", "&a&lXP Bottles &8➼ &7");
        this.itemDisplay = StringUtil.color("&8» &a&lXP Bottle &8«");
    }

    public void onEnable() {
        FeaturesPlugin.getInstance().getPaperCommandManager().registerCommand(new BottleCommand(this));
        FeaturesPlugin.getInstance().getPaperCommandManager().registerCommand(new GiveBottleCommand(this));
        registerListener(new BottleListener(this));
    }

    public ItemStack getBottle(int xpAmount, String enchanter) {
        NBTItem item = new NBTItem(new ItemBuilder(Material.EXP_BOTTLE).amount(1).name(this.itemDisplay).lore(" ", "&6Amount: " + xpAmount + " XP", "&6Enchanter: " + enchanter, " ", "&7Right click me to redeem", "&7all of the experience points.", " ").glow());
        item.setBoolean("xpbottle", true);
        return item.getItem();
    }

    public int getXpAmount(ItemStack item) {
        try {
            return Integer.parseInt(StringUtil.strip(item.getItemMeta().getLore().get(1).split(" ")[1].replace("XP", "").trim()));
        } catch (Exception err) {
            return -1;
        }
    }

    public String getItemDisplay() {
        return this.itemDisplay;
    }
}


 