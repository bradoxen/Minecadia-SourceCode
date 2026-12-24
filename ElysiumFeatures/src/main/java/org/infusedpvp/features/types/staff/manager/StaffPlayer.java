package org.infusedpvp.features.types.staff.manager;

import java.util.UUID;

import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

public class StaffPlayer {
    private UUID uuid;

    private ItemStack[] inventoryContents;

    private ItemStack[] armorContents;

    private Player following;

    public void setUuid(UUID uuid) {
        this.uuid = uuid;
    }

    public void setInventoryContents(ItemStack[] inventoryContents) {
        this.inventoryContents = inventoryContents;
    }

    public void setArmorContents(ItemStack[] armorContents) {
        this.armorContents = armorContents;
    }

    public void setFollowing(Player following) {
        this.following = following;
    }

    public UUID getUuid() {
        return this.uuid;
    }

    public ItemStack[] getInventoryContents() {
        return this.inventoryContents;
    }

    public ItemStack[] getArmorContents() {
        return this.armorContents;
    }

    public Player getFollowing() {
        return this.following;
    }

    public StaffPlayer(UUID uuid, ItemStack[] inventoryContents, ItemStack[] armorContents) {
        this.uuid = uuid;
        this.inventoryContents = inventoryContents;
        this.armorContents = armorContents;
        this.following = null;
    }

    public void restorePlayer() {
        Bukkit.getPlayer(this.uuid).getInventory().setContents(this.inventoryContents);
        Bukkit.getPlayer(this.uuid).getInventory().setArmorContents(this.armorContents);
    }
}


