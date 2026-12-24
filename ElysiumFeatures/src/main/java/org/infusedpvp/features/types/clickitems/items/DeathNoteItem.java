package org.infusedpvp.features.types.clickitems.items;

import com.massivecraft.factions.zcore.nbtapi.NBTItem;

import java.util.concurrent.TimeUnit;

import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.player.AsyncPlayerChatEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.event.player.PlayerRespawnEvent;
import org.bukkit.inventory.ItemFlag;
import org.bukkit.inventory.ItemStack;
import org.bukkit.metadata.FixedMetadataValue;
import org.bukkit.plugin.Plugin;
import org.infusedpvp.commons.item.ItemBuilder;
import org.infusedpvp.commons.nbt.NBTEditor;
import org.infusedpvp.commons.utils.PlayerUtils;
import org.infusedpvp.commons.utils.StringUtil;
import org.infusedpvp.features.FeaturesPlugin;
import org.infusedpvp.features.types.clickitems.ClickItem;
import org.infusedpvp.features.types.clickitems.items.runnable.DeathNoteRunnable;
import org.infusedpvp.features.utils.DateUtil;

public class DeathNoteItem extends ClickItem implements Listener {
    public String getName() {
        return "death_note";
    }

    public ItemStack createItem() {
        long expiryTime = System.currentTimeMillis() + TimeUnit.DAYS.toMillis(3L);
        return NBTEditor.<ItemStack>set(new ItemBuilder(Material.BOOK).name("&8» &8&lDeath Note &8«").lore(" ", "&7Right click me to sentence &7&nany", "&7player to an untimely death.", " ", "&7Expires: " + DateUtil.formatMillisToDate(expiryTime)).flag(ItemFlag.HIDE_ATTRIBUTES), expiryTime, "expiryDate");
    }

    public boolean onClick(Player player, ItemStack itemStack, Action action) {
        if (itemStack.getAmount() > 1) {
            player.sendMessage(StringUtil.color("&8&lDeath Note &8➼ &7This death note has is stacked, unstack it!"));
            return false;
        }
        if (DateUtil.isExpired(itemStack)) {
            player.sendMessage(StringUtil.color("&8&lDeath Note &8➼ &7This death note has expired and has been removed!"));
            player.setItemInHand(null);
            return false;
        }
        player.setMetadata("deathnote_pending", new FixedMetadataValue(FeaturesPlugin.getInstance(), true));
        player.sendMessage(StringUtil.color("&8&lDeath Note &8➼ &7Please type the name of the player you wish to sentence to death!"));
        return true;
    }

    @EventHandler
    public void onChat(AsyncPlayerChatEvent event) {
        Player player = event.getPlayer();
        if (player.hasMetadata("deathnote_pending")) {
            Player target = Bukkit.getPlayerExact(event.getMessage());
            if (target == null) {
                event.setCancelled(true);
                player.sendMessage(StringUtil.color("&8&lDeath Note &8➼ &7You may not sentence that player to death as they are not online."));
                player.removeMetadata("deathnote_pending", FeaturesPlugin.getInstance());
                Bukkit.getServer().dispatchCommand(Bukkit.getConsoleSender(), "clickitem death_note " + player.getName());
                return;
            }
            if (target.isOp()) {
                event.setCancelled(true);
                player.sendMessage(StringUtil.color("&8&lDeath Note &8➼ &7You may not sentence that player to death."));
                player.removeMetadata("deathnote_pending", FeaturesPlugin.getInstance());
                Bukkit.getServer().dispatchCommand(Bukkit.getConsoleSender(), "clickitem death_note " + player.getName());
                return;
            }
            event.setCancelled(true);
            player.removeMetadata("deathnote_pending", FeaturesPlugin.getInstance());
            player.sendMessage(StringUtil.color("&8&lDeath Note &8➼ &7You have started the countdown to sentence " + target.getName() + " to death."));
            target.setMetadata("sentenced", new FixedMetadataValue(FeaturesPlugin.getInstance(), player.getName()));
            new DeathNoteRunnable(player, target).runTaskTimer(FeaturesPlugin.getInstance(), 0L, 20L);
        }
    }

    @EventHandler
    public void onRespawn(PlayerRespawnEvent event) {
        if (event.getPlayer().hasMetadata("sentenced"))
            event.getPlayer().removeMetadata("sentenced", FeaturesPlugin.getInstance());
    }

    @EventHandler
    public void onInventoryClick(InventoryClickEvent event) {
        if (!(event.getWhoClicked() instanceof Player))
            return;
        if (!(event.getClickedInventory() instanceof org.bukkit.inventory.PlayerInventory))
            return;
        Player player = (Player) event.getWhoClicked();
        ItemStack clickedItem = event.getCurrentItem();
        if (clickedItem == null || !clickedItem.hasItemMeta() || !clickedItem.getItemMeta().hasDisplayName())
            return;
        NBTItem nbtItem = new NBTItem(clickedItem);
        if (isDeathNoteItem(nbtItem))
            if (DateUtil.isExpired(nbtItem.getItem())) {
                player.getInventory().remove(clickedItem);
                player.sendMessage(StringUtil.color("&8&lDeath Note &8➼ &7Your Death Note has expired and has been removed."));
                event.setCancelled(true);
            } else if (!nbtItem.hasKey("expiryDate")) {
                ItemStack newDeathNote = createItem();
                for (int i = 0; i < clickedItem.getAmount(); i++)
                    PlayerUtils.giveOrDropProtectedItem(player, newDeathNote, 100);
                player.sendMessage(StringUtil.color("&8&lDeath Note &8➼ &7Your Death Note has been updated with a new expiry date."));
                event.setCancelled(true);
            }
    }

    @EventHandler
    public void onPlayerInteract(PlayerInteractEvent event) {
        Player player = event.getPlayer();
        ItemStack item = event.getItem();
        if (item == null || !item.hasItemMeta() || !item.getItemMeta().hasDisplayName())
            return;
        NBTItem nbtItem = new NBTItem(item);
        if (isDeathNoteItem(nbtItem) &&
                DateUtil.isExpired(nbtItem.getItem())) {
            player.getInventory().remove(item);
            player.sendMessage(StringUtil.color("&8&lDeath Note &8➼ &7Your Death Note has expired and has been removed."));
            event.setCancelled(true);
        }
    }

    private boolean isDeathNoteItem(NBTItem nbtItem) {
        return nbtItem.getString("clickItem").equals("death_note");
    }
}


