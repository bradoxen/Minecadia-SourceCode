package org.infusedpvp.features.utils;

import com.massivecraft.factions.zcore.nbtapi.NBTItem;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.TimeZone;

import org.bukkit.inventory.ItemStack;

public class DateUtil {
    private static final SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");

    static {
        dateFormat.setTimeZone(TimeZone.getTimeZone("EST"));
    }

    public static boolean isExpired(ItemStack item) {
        if (item == null || !item.hasItemMeta())
            return false;
        NBTItem nbtItem = new NBTItem(item);
        if (nbtItem.hasKey("expiryDate")) {
            long expiryDate = nbtItem.getLong("expiryDate");
            long currentTime = System.currentTimeMillis();
            return (currentTime > expiryDate);
        }
        return false;
    }

    public static String formatMillisToDate(long millis) {
        return dateFormat.format(new Date(millis));
    }

    public static String formatCurrentDate() {
        return formatMillisToDate(System.currentTimeMillis());
    }
}


