
package org.infusedpvp.commons.utils.inventory;

import com.rit.sucy.enchanting.EEquip;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.PlayerInventory;
import org.infusedpvp.commons.CommonsPlugin;

public class PlayerInv {
    private ItemStack[] items;
    private ItemStack[] armor;

    public PlayerInv() {
    }

    public PlayerInv(ItemStack[] items, ItemStack[] armor) {
        this.items = items;
        this.armor = armor;
    }

    public static PlayerInv fromString(String string) {
        return org.infusedpvp.commons.utils.inventory.InvUtil.invFromString(string);
    }

    public static PlayerInv fromPlayer(Player player) {
        return fromPlayer(player.getInventory());
    }

    public static PlayerInv fromPlayer(PlayerInventory inv) {
        return new PlayerInv(inv.getContents(), inv.getArmorContents());
    }

    public ItemStack getHelmet() {
        return this.armor[0];
    }

    public ItemStack getChestPlate() {
        return this.armor[1];
    }

    public ItemStack getLeggings() {
        return this.armor[2];
    }

    public ItemStack getBoots() {
        return this.armor[3];
    }

    public ItemStack getSword() {
        return this.items[0];
    }

    public void load(Player player) {
        player.getInventory().clear();
        player.getInventory().setContents(this.items);
        player.getInventory().setArmorContents(this.armor);
        player.updateInventory();
        (new EEquip(player)).runTaskLater(CommonsPlugin.getInstance(), 1L);
    }

    public String toString() {
        return org.infusedpvp.commons.utils.inventory.InvUtil.invToString(this);
    }

    public ItemStack[] getItems() {
        return this.items;
    }

    public ItemStack[] getArmor() {
        return this.armor;
    }

    public void setItems(ItemStack[] items) {
        this.items = items;
    }

    public void setArmor(ItemStack[] armor) {
        this.armor = armor;
    }
}
