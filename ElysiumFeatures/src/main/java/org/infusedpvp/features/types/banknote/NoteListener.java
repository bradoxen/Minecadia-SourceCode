package org.infusedpvp.features.types.banknote;

import java.beans.ConstructorProperties;
import java.util.regex.Pattern;

import org.bukkit.OfflinePlayer;
import org.bukkit.Sound;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.infusedpvp.commons.CommonsPlugin;
import org.infusedpvp.commons.utils.PlayerUtils;
import org.infusedpvp.commons.utils.StringUtil;

public class NoteListener implements Listener {
    private final BankNoteFeature bankNoteFeature;

    @ConstructorProperties({"noteSystem"})
    public NoteListener(BankNoteFeature bankNoteFeature) {
        this.bankNoteFeature = bankNoteFeature;
    }

    @EventHandler(priority = EventPriority.LOWEST)
    public void onInteract(PlayerInteractEvent event) {
        if (!event.getAction().name().contains("RIGHT"))
            return;
        Player player = event.getPlayer();
        ItemStack itemStack = event.getPlayer().getItemInHand();
        if (itemStack == null || itemStack.getType() != this.bankNoteFeature.getItemMaterial())
            return;
        ItemMeta itemMeta = itemStack.getItemMeta();
        if (itemMeta == null || !itemMeta.hasDisplayName())
            return;
        if (!itemMeta.getDisplayName().equals(this.bankNoteFeature.getItemDisplay()))
            return;
        double amount = getBanknoteAmount(itemStack);
        if (amount <= 0.0D)
            return;
        if (itemStack.getAmount() <= 1) {
            player.getInventory().removeItem(itemStack);
        } else {
            itemStack.setAmount(itemStack.getAmount() - 1);
        }
        player.updateInventory();
        CommonsPlugin.getInstance().getEconomy().depositPlayer(player, amount);
        player.sendMessage(this.bankNoteFeature.prefix("You have used a Bank Note for a total of &a{0}&f.", StringUtil.formatMoney(amount)));
        PlayerUtils.playSound(player, Sound.ORB_PICKUP, 1.0F);
    }

    public double getBanknoteAmount(ItemStack stack) {
        for (String string : stack.getItemMeta().getLore()) {
            if (string.contains("$")) {
                String[] split = StringUtil.strip(string).split(Pattern.quote("$"));
                return Double.parseDouble(split[1].replace(",", ""));
            }
        }
        return -1.0D;
    }
}


