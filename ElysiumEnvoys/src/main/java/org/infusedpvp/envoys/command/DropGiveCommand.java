package org.infusedpvp.envoys.command;

import co.aikar.commands.BaseCommand;
import co.aikar.commands.annotation.CommandAlias;
import co.aikar.commands.annotation.CommandCompletion;
import co.aikar.commands.annotation.CommandPermission;
import co.aikar.commands.annotation.Default;
import java.util.Arrays;
import java.util.Objects;
import org.bukkit.Bukkit;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.PlayerInventory;
import org.infusedpvp.envoys.EnvoyPlugin;

@CommandAlias("dropgive")
@CommandPermission("command.dropgive")
public class DropGiveCommand extends BaseCommand {
   @Default
   @CommandCompletion("@players")
   public void onDefault(CommandSender sender, String playerName, String command) {
      Player target = Bukkit.getPlayerExact(playerName);
      if (target == null) {
         sender.sendMessage(EnvoyPlugin.prefix("&cUnable to find player: " + playerName));
      } else {
         PlayerInventory inventory = target.getInventory();
         ItemStack[] originalContents = inventory.getContents();
         ItemStack[] commandItems = null;

         try {
            this.clearContents(inventory);
            Bukkit.dispatchCommand(Bukkit.getConsoleSender(), command);
            commandItems = inventory.getContents();
         } catch (Throwable var9) {
            var9.printStackTrace();
         }

         inventory.setContents(originalContents);
         if (commandItems != null) {
            Player player = Bukkit.getPlayerExact(playerName);
            inventory.addItem((ItemStack[])Arrays.stream(commandItems).filter(Objects::nonNull).toArray((x$0) -> {
               return new ItemStack[x$0];
            })).values().forEach((itemStack) -> {
               player.getWorld().dropItem(player.getLocation(), itemStack);
            });
         }

         target.updateInventory();
      }
   }

   private void clearContents(PlayerInventory inventory) {
      for(int i = 0; i < inventory.getSize(); ++i) {
         inventory.setItem(i, (ItemStack)null);
      }

   }
}
