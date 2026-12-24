package org.infusedpvp.commons.utils;

import java.io.ByteArrayOutputStream;
import org.bukkit.Bukkit;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryHolder;
import org.bukkit.inventory.ItemStack;
import org.bukkit.util.io.BukkitObjectOutputStream;
import org.yaml.snakeyaml.external.biz.base64Coder.Base64Coder;

public class SerializedItemStack {
    private final ItemStack item;

    public SerializedItemStack(ItemStack item) {
        this.item = item;
    }

    public String get() {
        return this.toBase64((ItemStack[])(new ItemStack[]{this.item}), 9);
    }

    private String toBase64(Inventory inventory, int size) {
        try {
            ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
            BukkitObjectOutputStream dataOutput = new BukkitObjectOutputStream(outputStream);
            dataOutput.writeInt(size);

            for(int i = 0; i < inventory.getSize(); ++i) {
                dataOutput.writeObject(inventory.getItem(i));
            }

            dataOutput.close();
            return Base64Coder.encodeLines(outputStream.toByteArray());
        } catch (Exception var6) {
            throw new IllegalStateException("Cannot into itemstacksz!", var6);
        }
    }

    private String toBase64(ItemStack[] is, int size) {
        Inventory inventory = Bukkit.createInventory((InventoryHolder)null, size);
        inventory.setContents(is);
        return this.toBase64(inventory, size);
    }
}
