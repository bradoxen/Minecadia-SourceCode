// Decompiled with: FernFlower
// Class Version: 8
package org.infusedpvp.enchants.menu;

import com.rit.sucy.EnchantmentAPI;
import java.util.List;
import org.bukkit.DyeColor;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.InventoryCloseEvent;
import org.bukkit.inventory.ItemStack;
import org.infusedpvp.commons.item.ItemBuilder;
import org.infusedpvp.commons.utils.PlayerUtils;
import org.infusedpvp.commons.utils.inventory.ClickableItem;
import org.infusedpvp.commons.utils.inventory.InventoryListener;
import org.infusedpvp.commons.utils.inventory.SmartInventory;
import org.infusedpvp.commons.utils.inventory.content.InventoryContents;
import org.infusedpvp.commons.utils.inventory.content.InventoryProvider;
import org.infusedpvp.enchants.Enchants;
import org.infusedpvp.enchants.item.scroll.MysteryRuneScroll;
import org.infusedpvp.enchants.listener.ArmorSpecialistListener;

public class ArmorSpecialMenu implements InventoryProvider {
    private boolean completedTransaction = false;
    private boolean refresh = false;

    private final SmartInventory inventory = SmartInventory.builder().title("Your Armor Specialist").size(3, 9).provider(this).listener(new InventoryListener<>(InventoryCloseEvent.class, this::onInventoryClose)).build();


    private static final ItemStack CONFIRM_ITEM = (new ItemBuilder(Material.STAINED_GLASS_PANE)).name("&aReady To Confirm").lore("&7Click me to confirm.").durability(DyeColor.GREEN.getData());
    private static final ItemStack CLICK_ITEM = (new ItemBuilder(Material.STAINED_GLASS_PANE)).name("&cClick To Confirm").lore("&7Click me to confirm.").durability(DyeColor.RED.getData());
    private static final ItemStack GLASS_ITEM = (new ItemBuilder(Material.STAINED_GLASS_PANE)).name(" ").durability(7);
    private static final int[] playerArray = new int[]{1, 2, 3, 9, 10, 11, 12, 18, 19, 20, 21};
    private static final int[] enchantArray = new int[]{5, 6, 7, 14, 15, 16, 17, 23, 24, 25, 26};

    public SmartInventory getInventory() {
        return this.inventory;
    }

    public void init(Player player, InventoryContents contents) {
        for(int i = 0; i < 3; ++i) {
            contents.set(i, 4, ClickableItem.empty(GLASS_ITEM));
        }

        if (!ArmorSpecialistListener.getStoredItems().isEmpty()) {
            for(int i = 0; i < ArmorSpecialistListener.getStoredItems().get(player.getUniqueId()).size(); ++i) {
                ItemStack itemStack = (ItemStack)((List)ArmorSpecialistListener.getStoredItems().get(player.getUniqueId())).get(i);
                contents.set(playerArray[i], ClickableItem.of(itemStack, (event) -> {
                    this.refresh = true;
                    Enchants.getInstance().getSpecialistListener().remove(player, itemStack);
                    PlayerUtils.giveOrDropProtectedItem(player, itemStack, -1);
                    PlayerUtils.playSound(player, Sound.NOTE_PLING, 1.25F);
                    this.inventory.open(player);
                }));
                contents.set(enchantArray[i], ClickableItem.empty(MysteryRuneScroll.createItem(EnchantmentAPI.getEnchantments(itemStack), 10, 40, 10, 40)));
            }
        }

        contents.set(0, ClickableItem.of(CLICK_ITEM, (event) -> {
            if (Enchants.getInstance().getSpecialistListener().isEmpty(player)) {
                player.sendMessage(Enchants.prefix("You must add an item."));
                PlayerUtils.playSound(player, Sound.VILLAGER_NO, 1.25F);
            } else {
                this.completedTransaction = true;
                PlayerUtils.playSound(player, Sound.BLAZE_HIT, 10.0F);
                player.closeInventory();
            }
        }));
        contents.set(8, ClickableItem.empty(ArmorSpecialistListener.getStoredItems().get(player.getUniqueId()) != null && !ArmorSpecialistListener.getStoredItems().get(player.getUniqueId()).isEmpty() ? CONFIRM_ITEM : CLICK_ITEM));
    }

    private void onInventoryClose(InventoryCloseEvent event) {
        if (this.refresh) {
            this.refresh = false;
        } else {
            Player player = (Player)event.getPlayer();
            player.removeMetadata("armorStuff", Enchants.getInstance());
            if (!Enchants.getInstance().getSpecialistListener().isEmpty(player)) {
                if (this.completedTransaction) {
                    for(ItemStack itemStack : ArmorSpecialistListener.getStoredItems().get(player.getUniqueId())) {
                        PlayerUtils.giveOrDropProtectedItem(player, MysteryRuneScroll.createItem(EnchantmentAPI.getEnchantments(itemStack), 10, 40, 10, 40), -1);
                    }

                    player.sendMessage(Enchants.prefix("Armor Specialist process completed."));
                } else {
                    for(ItemStack itemStack : ArmorSpecialistListener.getStoredItems().get(player.getUniqueId())) {
                        PlayerUtils.giveOrDropProtectedItem(player, itemStack, -1);
                    }

                    player.sendMessage(Enchants.prefix("Armor Specialist process cancelled."));
                }

                ArmorSpecialistListener.getStoredItems().remove(player.getUniqueId());
            }

        }
    }
}
 