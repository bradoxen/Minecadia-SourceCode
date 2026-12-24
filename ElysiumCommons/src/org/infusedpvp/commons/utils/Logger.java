package org.infusedpvp.commons.utils;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.plugin.java.JavaPlugin;

public class Logger {
    public Logger() {
    }

    public static void log(String message) {
        Bukkit.getConsoleSender().sendMessage(StringUtil.color("&d[I-LOGGER] &r" + message));
    }

    public static void log(JavaPlugin javaPlugin, String message) {
        Bukkit.getConsoleSender().sendMessage(StringUtil.color("&d[" + javaPlugin.getName() + "] &r" + message));
    }

    public static void log(String display, String message) {
        Bukkit.getConsoleSender().sendMessage(StringUtil.color("&d[" + display + "] &r" + message));
    }

    public static void info(String message, Object... arguments) {
        Bukkit.getConsoleSender().sendMessage(StringUtil.color("&d[I-LOGGER] " + format(message, arguments)));
    }

    public static void logSeverity(Level level, String message) {
        Bukkit.getConsoleSender().sendMessage(StringUtil.color("&d[I-LOGGER] &r" + level.getColor() + message));
    }

    public static void logSeverity(Level level, JavaPlugin javaPlugin, String message) {
        Bukkit.getConsoleSender().sendMessage(StringUtil.color("&d[" + javaPlugin.getName() + "] &r" + level.getColor() + message));
    }

    private static int getMaxLength(String... strings) {
        int len = Integer.MIN_VALUE;
        String[] var2 = strings;
        int var3 = strings.length;

        for(int var4 = 0; var4 < var3; ++var4) {
            String str = var2[var4];
            len = Math.max(str.length(), len);
        }

        return len;
    }

    private static String padString(String str, int len) {
        return str + fill(' ', len - str.length());
    }

    private static String fill(char ch, int len) {
        StringBuilder sb = new StringBuilder(len);

        for(int i = 0; i < len; ++i) {
            sb.append(ch);
        }

        return sb.toString();
    }

    public static void printBox(ChatColor color, String... strings) {
        int maxBoxWidth = getMaxLength(strings);
        String line = "+" + fill('-', maxBoxWidth + 2) + "+";
        Bukkit.getConsoleSender().sendMessage(color.toString() + line);
        String[] var4 = strings;
        int var5 = strings.length;

        for(int var6 = 0; var6 < var5; ++var6) {
            String str = var4[var6];
            Bukkit.getConsoleSender().sendMessage(color + String.format("| %s |", padString(str, maxBoxWidth) + ChatColor.RESET + color));
        }

        Bukkit.getConsoleSender().sendMessage(color + line);
    }

    public static String format(String string, Object... arguments) {
        if (arguments != null && arguments.length > 0) {
            for(int i = 0; i < arguments.length; ++i) {
                Object argument = arguments[i];
                string = string.replace(String.format("{%d}", i), argument == null ? "" : argument.toString());
            }
        }

        return string;
    }

    public static enum Level {
        LOW("&d"),
        MEDIUM("&e"),
        HIGH("&6");

        private final String color;

        private Level(String color) {
            this.color = color;
        }

        public String getColor() {
            return this.color;
        }
    }
}
