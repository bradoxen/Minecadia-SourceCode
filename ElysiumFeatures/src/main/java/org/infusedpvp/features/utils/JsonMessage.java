package org.infusedpvp.features.utils;

import java.util.Locale;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.entity.Player;
import org.json.simple.JSONObject;

public class JsonMessage {
    private String msg = "[{\"text\":\"\",\"extra\":[{\"text\": \"\"}";

    private static Class<?> getNmsClass(String nmsClassName) throws ClassNotFoundException {
        return Class.forName("net.minecraft.server." + getServerVersion() + "." + nmsClassName);
    }

    private static String getServerVersion() {
        return Bukkit.getServer().getClass().getPackage().getName().substring(23);
    }

    public void send() {
        send(Bukkit.getOnlinePlayers().toArray(new Player[Bukkit.getOnlinePlayers().size()]));
    }

    public void send(Player... player) {
        sendRawJson(this.msg + "]}]", player);
    }

    public static void sendRawJson(String json, Player... player) {
        String nmsClass = (!getServerVersion().startsWith("v1_7_R") ? "IChatBaseComponent$" : "") + "ChatSerializer";
        for (Player p : player) {
            try {
                Object comp = getNmsClass(nmsClass).getMethod("a", String.class).invoke(null, json);
                Object packet = getNmsClass("PacketPlayOutChat").getConstructor(getNmsClass("IChatBaseComponent")).newInstance(comp);
                Object handle = p.getClass().getMethod("getHandle").invoke(p);
                Object playerConnection = handle.getClass().getField("playerConnection").get(handle);
                playerConnection.getClass().getMethod("sendPacket", getNmsClass("Packet")).invoke(playerConnection, packet);
            } catch (IllegalAccessException | IllegalArgumentException | java.lang.reflect.InvocationTargetException |
                     NoSuchMethodException | SecurityException | ClassNotFoundException | NoSuchFieldException |
                     InstantiationException e) {
                e.printStackTrace();
            }
        }
    }

    public JsonStringBuilder append(String text) {
        return new JsonStringBuilder(this, esc(text));
    }

    private static String esc(String s) {
        return JSONObject.escape(s);
    }

    public static class JsonStringBuilder {
        private final JsonMessage message;

        private final String[] strings;

        private String hover = "", click = "";

        private JsonStringBuilder(JsonMessage jsonMessage, String text) {
            this.message = jsonMessage;
            String[] colors = text.split(String.valueOf('§'));
            for (int i = 0; i < colors.length; i++) {
                if (i == 0 && !text.startsWith(String.valueOf('§'))) {
                    colors[i] = "{\"text\":\"" + colors[i] + "\"}";
                } else if (colors[i].length() < 1) {
                    colors[i] = "{\"text\":\"\"}";
                } else {
                    ChatColor color = ChatColor.getByChar(colors[i].substring(0, 1));
                    colors[i] = "{\"text\":\"" + colors[i].substring(1) + "\",\"color\":\"" + color.name().toLowerCase(Locale.US) + "\"}";
                }
                if (i + 1 != colors.length)
                    colors[i] = colors[i] + ",";
            }
            this.strings = colors;
        }

        public JsonStringBuilder setHoverAsTooltip(String... lore) {
            StringBuilder builder = new StringBuilder();
            for (int i = 0; i < lore.length; i++) {
                if (i + 1 == lore.length) {
                    builder.append(lore[i]);
                } else {
                    builder.append(lore[i] + "\n");
                }
            }
            this.hover = ",\"hoverEvent\":{\"action\":\"show_text\",\"value\":\"" + JsonMessage.esc(builder.toString()) + "\"}";
            return this;
        }

        @Deprecated
        public JsonStringBuilder setHoverAsAchievement(String ach) {
            if (JsonMessage.getServerVersion().startsWith("v1_12")) {
                this.hover = ",\"hoverEvent\":{\"action\":\"show_text\",\"value\":\"" + JsonMessage.esc(ach) + "\"}";
            } else {
                this.hover = ",\"hoverEvent\":{\"action\":\"show_achievement\",\"value\":\"achievement." + JsonMessage.esc(ach) + "\"}";
            }
            return this;
        }

        public JsonStringBuilder setClickAsURL(String link) {
            this.click = ",\"clickEvent\":{\"action\":\"open_url\",\"value\":\"" + JsonMessage.esc(link) + "\"}";
            return this;
        }

        public JsonStringBuilder setClickAsSuggestCmd(String cmd) {
            this.click = ",\"clickEvent\":{\"action\":\"suggest_command\",\"value\":\"" + JsonMessage.esc(cmd) + "\"}";
            return this;
        }

        public JsonStringBuilder setClickAsExecuteCmd(String cmd) {
            this.click = ",\"clickEvent\":{\"action\":\"run_command\",\"value\":\"" + JsonMessage.esc(cmd) + "\"}";
            return this;
        }

        public JsonMessage save() {
            String string1 = ",{\"text\":\"\",\"extra\":[";
            StringBuilder builder = new StringBuilder(this.message.msg + string1);
            for (String string : this.strings)
                builder.append(string);
            builder.append("]").append(this.hover).append(this.click).append("}");
            this.message.msg = builder.toString();
            return this.message;
        }
    }
}


