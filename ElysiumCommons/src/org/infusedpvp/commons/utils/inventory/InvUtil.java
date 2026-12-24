
package org.infusedpvp.commons.utils.inventory;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryHolder;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.util.io.BukkitObjectInputStream;
import org.bukkit.util.io.BukkitObjectOutputStream;
import org.yaml.snakeyaml.external.biz.base64Coder.Base64Coder;

public class InvUtil {
    public InvUtil() {
    }

    public static String invToString(PlayerInv inv) {
        if (inv == null) {
            return "null";
        } else {
            StringBuilder builder = new StringBuilder();
            ItemStack[] armor = inv.getArmor();

            int i;
            for(i = 0; i < armor.length; ++i) {
                if (i == 3) {
                    if (armor[i] == null) {
                        builder.append(itemStackToString(new ItemStack(Material.AIR)));
                    } else {
                        builder.append(itemStackToString(armor[3]));
                    }
                } else if (armor[i] == null) {
                    builder.append(itemStackToString(new ItemStack(Material.AIR))).append(";");
                } else {
                    builder.append(itemStackToString(armor[i])).append(";");
                }
            }

            builder.append("|");

            for(i = 0; i < inv.getItems().length; ++i) {
                builder.append(i).append("#").append(itemStackToString(inv.getItems()[i])).append(i == inv.getItems().length - 1 ? "" : ";");
            }

            return builder.toString();
        }
    }

    public static PlayerInv invFromString(String in) {
        if (in != null && !in.equals("unset") && !in.equals("null") && !in.equals("'null'")) {
            PlayerInv inv = new PlayerInv();
            String[] data = in.split("\\|");
            ItemStack[] armor = new ItemStack[data[0].split(";").length];

            for(int i = 0; i < data[0].split(";").length; ++i) {
                armor[i] = itemStackFromString(data[0].split(";")[i]);
            }

            inv.setArmor(armor);
            ItemStack[] contents = new ItemStack[data[1].split(";").length];
            String[] var5 = data[1].split(";");
            int var6 = var5.length;

            for(int var7 = 0; var7 < var6; ++var7) {
                String s = var5[var7];
                int slot = Integer.parseInt(s.split("#")[0]);
                if (s.split("#").length == 1) {
                    contents[slot] = null;
                } else {
                    contents[slot] = itemStackFromString(s.split("#")[1]);
                }
            }

            inv.setItems(contents);
            return inv;
        } else {
            return null;
        }
    }

    public static String itemStackToString(ItemStack item) {
        StringBuilder builder = new StringBuilder();
        if (item != null) {
            String isType = String.valueOf(item.getType().getId());
            builder.append("t@").append(isType);
            String isAmount;
            if (item.getDurability() != 0) {
                isAmount = String.valueOf(item.getDurability());
                builder.append(":d@").append(isAmount);
            }

            if (item.getAmount() != 1) {
                isAmount = String.valueOf(item.getAmount());
                builder.append(":a@").append(isAmount);
            }

            Map<Enchantment, Integer> isEnch = item.getEnchantments();
            if (isEnch.size() > 0) {
                Iterator var4 = isEnch.entrySet().iterator();

                while(var4.hasNext()) {
                    Map.Entry<Enchantment, Integer> ench = (Map.Entry)var4.next();
                    builder.append(":e@").append(((Enchantment)ench.getKey()).getId()).append("@").append(ench.getValue());
                }
            }

            if (item.hasItemMeta()) {
                ItemMeta imeta = item.getItemMeta();
                if (imeta.hasDisplayName()) {
                    builder.append(":dn@").append(imeta.getDisplayName());
                }

                if (imeta.hasLore()) {
                    builder.append(":l@").append(imeta.getLore());
                }
            }
        }

        return builder.toString();
    }

    public static ItemStack itemStackFromString(String in) {
        ItemStack item = null;
        ItemMeta meta = null;
        if (in.equals("null")) {
            return new ItemStack(Material.AIR);
        } else {
            String[] split = in.split(":");
            String[] var4 = split;
            int var5 = split.length;

            for(int var6 = 0; var6 < var5; ++var6) {
                String itemInfo = var4[var6];
                String[] itemAttribute = itemInfo.split("@");
                switch (itemAttribute[0]) {
                    case "t":
                        item = new ItemStack(Material.getMaterial(Integer.valueOf(itemAttribute[1])));
                        meta = item.getItemMeta();
                        break;
                    case "d":
                        if (item != null) {
                            item.setDurability(Short.valueOf(itemAttribute[1]));
                        }
                        break;
                    case "a":
                        if (item != null) {
                            item.setAmount(Integer.valueOf(itemAttribute[1]));
                        }
                        break;
                    case "e":
                        if (meta == null && item != null) {
                            meta = item.getItemMeta();
                        }

                        if (meta != null) {
                            meta.addEnchant(Enchantment.getById(Integer.valueOf(itemAttribute[1])), Integer.valueOf(itemAttribute[2]), true);
                        }
                        break;
                    case "dn":
                        if (meta != null) {
                            meta.setDisplayName(itemAttribute[1]);
                        }
                        break;
                    case "l":
                        itemAttribute[1] = itemAttribute[1].replace("[", "");
                        itemAttribute[1] = itemAttribute[1].replace("]", "");
                        List<String> lore = Arrays.asList(itemAttribute[1].split(","));
                        int x = 0;

                        for(; x < lore.size(); ++x) {
                            String s = (String)lore.get(x);
                            if (s != null && s.toCharArray().length != 0) {
                                if (s.charAt(0) == ' ') {
                                    s = s.replaceFirst(" ", "");
                                }

                                lore.set(x, s);
                            }
                        }

                        if (meta != null) {
                            meta.setLore(lore);
                        }
                }
            }

            if (meta != null) {
                item.setItemMeta(meta);
            }

            return item;
        }
    }

    public static void addItems(Player player, ItemStack... itemStacks) {
        Map<Integer, ItemStack> itemMap = player.getInventory().addItem(itemStacks);
        if (!itemMap.isEmpty()) {
            itemMap.values().forEach((itemStack) -> {
                player.getWorld().dropItem(player.getLocation(), itemStack);
            });
        }

    }

    public static Integer getAmount(Player player, Material material) {
        int amount = 0;
        ItemStack[] itemStacks = player.getInventory().getContents();
        ItemStack[] var4 = itemStacks;
        int var5 = itemStacks.length;

        for(int var6 = 0; var6 < var5; ++var6) {
            ItemStack itemStack = var4[var6];
            if (itemStack != null && itemStack.getType() != Material.AIR && itemStack.getType() == material) {
                amount += itemStack.getAmount();
            }
        }

        return amount;
    }

    public static List<ItemStack> getAllFromMaterial(Player player, Material material) {
        List<ItemStack> items = new ArrayList();
        ItemStack[] itemStacks = player.getInventory().getContents();
        ItemStack[] var4 = itemStacks;
        int var5 = itemStacks.length;

        for(int var6 = 0; var6 < var5; ++var6) {
            ItemStack itemStack = var4[var6];
            if (itemStack != null && itemStack.getType() != Material.AIR && itemStack.getType() == material) {
                items.add(itemStack);
            }
        }

        return items;
    }

    public static Integer getAmount(Player player, ItemStack item) {
        int amount = 0;
        ItemStack[] itemStacks = player.getInventory().getContents();
        ItemStack[] var4 = itemStacks;
        int var5 = itemStacks.length;

        for(int var6 = 0; var6 < var5; ++var6) {
            ItemStack itemStack = var4[var6];
            if (itemStack != null && itemStack.getType() != Material.AIR && itemStack.isSimilar(item)) {
                amount += itemStack.getAmount();
            }
        }

        return amount;
    }

    public static List<ItemStack> getAllFromStack(Player player, ItemStack item) {
        List<ItemStack> items = new ArrayList();
        ItemStack[] itemStacks = player.getInventory().getContents();
        ItemStack[] var4 = itemStacks;
        int var5 = itemStacks.length;

        for(int var6 = 0; var6 < var5; ++var6) {
            ItemStack itemStack = var4[var6];
            if (itemStack != null && itemStack.getType() != Material.AIR && itemStack.isSimilar(item)) {
                items.add(itemStack);
            }
        }

        return items;
    }

    public static String itemStackArrayToBase64(ItemStack[] items) throws IllegalStateException {
        try {
            ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
            BukkitObjectOutputStream dataOutput = new BukkitObjectOutputStream(outputStream);
            dataOutput.writeInt(items.length);
            ItemStack[] var3 = items;
            int var4 = items.length;

            for(int var5 = 0; var5 < var4; ++var5) {
                ItemStack item = var3[var5];
                dataOutput.writeObject(item);
            }

            dataOutput.close();
            return Base64Coder.encodeLines(outputStream.toByteArray());
        } catch (Exception var7) {
            throw new IllegalStateException("Unable to save item stacks.", var7);
        }
    }

    public static ItemStack[] itemStackArrayFromBase64(String data) {
        try {
            ByteArrayInputStream inputStream = new ByteArrayInputStream(Base64Coder.decodeLines(data));
            BukkitObjectInputStream dataInput = new BukkitObjectInputStream(inputStream);
            ItemStack[] items = new ItemStack[dataInput.readInt()];

            for(int i = 0; i < items.length; ++i) {
                items[i] = (ItemStack)dataInput.readObject();
            }

            dataInput.close();
            return items;
        } catch (ClassNotFoundException | IOException var5) {
            var5.printStackTrace();
            return null;
        }
    }

    public static String inventoryToBase64(Inventory inventory) throws IllegalStateException {
        try {
            ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
            BukkitObjectOutputStream dataOutput = new BukkitObjectOutputStream(outputStream);
            dataOutput.writeInt(inventory.getSize());

            for(int i = 0; i < inventory.getSize(); ++i) {
                dataOutput.writeObject(inventory.getItem(i));
            }

            dataOutput.close();
            return Base64Coder.encodeLines(outputStream.toByteArray());
        } catch (Exception var4) {
            throw new IllegalStateException("Unable to save item stacks.", var4);
        }
    }

    public static Inventory inventoryFromBase64(String data) {
        try {
            ByteArrayInputStream inputStream = new ByteArrayInputStream(Base64Coder.decodeLines(data));
            BukkitObjectInputStream dataInput = new BukkitObjectInputStream(inputStream);
            Inventory inventory = Bukkit.getServer().createInventory((InventoryHolder)null, dataInput.readInt());

            for(int i = 0; i < inventory.getSize(); ++i) {
                inventory.setItem(i, (ItemStack)dataInput.readObject());
            }

            dataInput.close();
            return inventory;
        } catch (ClassNotFoundException | IOException var5) {
            var5.printStackTrace();
            return null;
        }
    }
}
