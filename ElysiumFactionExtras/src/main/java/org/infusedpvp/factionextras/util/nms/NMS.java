package org.infusedpvp.factionextras.util.nms;

import org.bukkit.plugin.Plugin;
import org.infusedpvp.factionextras.FactionExtras;
import org.infusedpvp.factionextras.util.nms.access.NMSAccess;
import org.infusedpvp.factionextras.FactionExtras;
import org.infusedpvp.factionextras.util.nms.access.NMSAccess;

import java.lang.reflect.Constructor;

public class NMS {
    private static NMSAccess theNMS;

    public static NMSAccess getTheNMS() {
        return theNMS;
    }

    public static void initialize() {
        if (theNMS != null)
            throw new IllegalStateException("NMS is already initialized!");
        try {
            Class<?> mainClass = Class.forName("org.infusedpvp.factionextras.util.nms.ver.NMS");
            Constructor<?> cons = mainClass.getConstructor(Plugin.class);
            theNMS = (NMSAccess) cons.newInstance(new Object[]{FactionExtras.getInstance()});
        } catch (ClassNotFoundException | java.lang.reflect.InvocationTargetException | NoSuchMethodException | IllegalAccessException | InstantiationException e) {
            e.printStackTrace();
        }
    }
}