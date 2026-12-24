package org.infusedpvp.features.commands;

import co.aikar.commands.BaseCommand;
import co.aikar.commands.annotation.CommandAlias;
import co.aikar.commands.annotation.CommandPermission;
import co.aikar.commands.annotation.Default;

import java.text.DecimalFormat;

import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.OfflinePlayer;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.SkullMeta;
import org.infusedpvp.commons.CommonsPlugin;
import org.infusedpvp.commons.item.ItemBuilder;
import org.infusedpvp.commons.utils.StringUtil;
import org.infusedpvp.features.FeatureManager;
import org.infusedpvp.features.types.masks.MasksFeature;
import org.infusedpvp.inventorypets.PetsPlugin;

@CommandAlias("sellhead|sh")
@CommandPermission("command.sellhead")
public class SellHeadCommand extends BaseCommand {
    @Default
    public void onSellHead(Player player) {
        ItemStack stack = player.getItemInHand();
        if (stack == null || stack.getType() == Material.AIR || (stack.getType() != Material.SKULL_ITEM && stack.getDurability() != 3)) {
            player.sendMessage(StringUtil.colorFormat("&5&l[!] &cYou must be holding a player head to use this command."));
            return;
        }

        if (PetsPlugin.getInstance().getPetRegistry().isPet(stack)) {
            player.sendMessage(StringUtil.colorFormat("&5&l[!] &cYou cannot sell the heads of pets."));
            return;
        }

        if (FeatureManager.getInstance().getByClass(MasksFeature.class).getMaskRegistry().isMask(stack)) {
            player.sendMessage(StringUtil.colorFormat("&5&l[!] &cYou cannot sell masks."));
            return;
        }

        SkullMeta meta = (SkullMeta) stack.getItemMeta();
        String owner = meta.getOwner();
        if (owner.equals(player.getName())) {
            player.sendMessage(StringUtil.colorFormat("&5&l[!] &cYou cannot sell your own player head."));
            return;
        }

        Player target = Bukkit.getPlayerExact(owner);
        if (target == null || !target.isOnline()) {
            player.sendMessage(StringUtil.colorFormat("&5&l[!] &cYou can only sell the heads of online players!"));
            return;
        }

        if (target.hasPermission("group.infused")) {
            player.sendMessage(StringUtil.colorFormat("&5&l[!] &cThis player is Infused so his head cannot be sold!"));
            return;
        }

        double headBalance = Double.parseDouble(new DecimalFormat("0.00").format(CommonsPlugin.getInstance().getEconomy().getBalance(target) * 0.02D));
        if (headBalance < 50.0D) {
            player.sendMessage(StringUtil.colorFormat("&5&l[!] &7That head is worthless."));
            return;
        }

        CommonsPlugin.getInstance().getEconomy().depositPlayer(player, headBalance);
        CommonsPlugin.getInstance().getEconomy().withdrawPlayer(target, headBalance);

        if (stack.getAmount() > 1) {
            player.setItemInHand(new ItemBuilder(stack).amount(stack.getAmount() - 1));
        } else {
            player.setItemInHand(new ItemStack(Material.AIR));
        }

        player.updateInventory();
        player.sendMessage(StringUtil.colorFormat("&5&l[!] &7You sold &c{0}&7's head for &a{1}&7.", owner, StringUtil.formatMoney(headBalance)));

        if (target.isOnline())
            target.sendMessage(StringUtil.colorFormat("&5&l[!] &c{0} sold your head for &c{1} of your balance.", player.getName(), StringUtil.formatMoney(headBalance)));
    }
}


