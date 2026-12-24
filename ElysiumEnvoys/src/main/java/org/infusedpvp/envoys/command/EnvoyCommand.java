package org.infusedpvp.envoys.command;

import co.aikar.commands.BaseCommand;
import co.aikar.commands.annotation.CommandAlias;
import co.aikar.commands.annotation.CommandCompletion;
import co.aikar.commands.annotation.CommandPermission;
import co.aikar.commands.annotation.Default;
import co.aikar.commands.annotation.Subcommand;
import java.util.Iterator;
import java.util.concurrent.atomic.AtomicLong;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.metadata.FixedMetadataValue;
import org.bukkit.metadata.MetadataValue;
import org.infusedpvp.commons.item.ItemBuilder;
import org.infusedpvp.commons.utils.Pair;
import org.infusedpvp.commons.utils.TimeUnits;
import org.infusedpvp.envoys.EnvoyPlugin;
import org.infusedpvp.envoys.autostart.AutoStart;
import org.infusedpvp.envoys.config.api.Envoy;
import org.infusedpvp.envoys.envoylogic.EnvoySpawnLogic;
import org.infusedpvp.envoys.envoylogic.EnvoySummonerLogic;
import org.infusedpvp.envoys.placemode.PlaceMode;

@CommandAlias("envoy")
@CommandPermission("command.envoy")
public class EnvoyCommand extends BaseCommand {
   @Default
   public void onDefault(CommandSender sender) {
      sender.sendMessage(EnvoyPlugin.prefix("Usage:"));
      sender.sendMessage(EnvoyPlugin.prefix("/envoy list"));
      sender.sendMessage(EnvoyPlugin.prefix("/envoy start <type>"));
      sender.sendMessage(EnvoyPlugin.prefix("/envoy stop <type>"));
      sender.sendMessage(EnvoyPlugin.prefix("/envoy give <user> <type>"));
      sender.sendMessage(EnvoyPlugin.prefix("/envoy place <type>"));
      sender.sendMessage(EnvoyPlugin.prefix("/envoy stopplace"));
      sender.sendMessage(EnvoyPlugin.prefix("/envoy loot <type> <iterations>"));
      sender.sendMessage(EnvoyPlugin.prefix("/envoy reload"));
      sender.sendMessage(EnvoyPlugin.prefix("/envoy clearlocs <type>"));
      sender.sendMessage(EnvoyPlugin.prefix("/envoy time <type>"));
   }

   @Subcommand("list")
   public void onList(CommandSender sender) {
      sender.sendMessage(EnvoyPlugin.prefix("Envoys:"));
      Iterator var2 = EnvoyPlugin.getInstance().getConfigService().getConfig().envoys.iterator();

      while(var2.hasNext()) {
         Envoy envoy = (Envoy)var2.next();
         sender.sendMessage(envoy.type_name + " -> display_name: " + envoy.display_name + " | locations: " + envoy.chest_locations.size());
      }

   }

   @Subcommand("place")
   @CommandCompletion("@envoys")
   public void onPlace(Player player, String envoyType) {
      String actualEnvoyType = (String)EnvoyPlugin.getInstance().getConfigService().getConfig().envoys.stream().map((envoy) -> {
         return envoy.type_name;
      }).filter((type_name) -> {
         return type_name.equals(envoyType.toLowerCase());
      }).findFirst().orElse((Object)null);
      if (actualEnvoyType == null) {
         player.sendMessage(EnvoyPlugin.prefix("&cUnable to find envoy type: " + envoyType));
      } else {
         player.getInventory().addItem(new ItemStack[]{(new ItemBuilder(Material.EMERALD_BLOCK)).name("&a&lEnvoy Placement")});
         player.setMetadata("envoy-place-mode", new FixedMetadataValue(EnvoyPlugin.getInstance(), actualEnvoyType));
         PlaceMode.showPlaceLocations(player, envoyType);
         player.sendMessage(EnvoyPlugin.prefix("Entered envoy placement mode for " + actualEnvoyType));
      }
   }

   @Subcommand("stopplace")
   public void onStopPlace(Player player) {
      if (player.hasMetadata("envoy-place-mode")) {
         String envoyType = ((MetadataValue)player.getMetadata("envoy-place-mode").get(0)).asString();
         player.removeMetadata("envoy-place-mode", EnvoyPlugin.getInstance());
         PlaceMode.hidePlaceLocations(player, envoyType);
         player.sendMessage(EnvoyPlugin.prefix("&aStopped envoy placement mode."));
      } else {
         player.sendMessage(EnvoyPlugin.prefix("&cYou are not in envoy placement mode."));
      }

   }

   @Subcommand("start")
   @CommandCompletion("@envoys")
   public void onStart(CommandSender sender, String envoyType) {
      if (EnvoySpawnLogic.start(envoyType)) {
         sender.sendMessage(EnvoyPlugin.prefix("&aStarted " + envoyType + " envoy"));
      } else {
         sender.sendMessage(EnvoyPlugin.prefix("&cUnable to start " + envoyType + " envoy"));
      }

   }

   @Subcommand("stop")
   @CommandCompletion("@envoys")
   public void onStop(CommandSender sender, String envoyType) {
      if (EnvoySpawnLogic.stop(envoyType)) {
         sender.sendMessage(EnvoyPlugin.prefix("&aStopped " + envoyType + " envoy"));
      } else {
         sender.sendMessage(EnvoyPlugin.prefix("&cUnable to stop " + envoyType + " envoy"));
      }

   }

   @Subcommand("give")
   @CommandCompletion("@players @envoys")
   public void onGive(CommandSender sender, String playerName, String envoyType) {
      Player target = Bukkit.getPlayerExact(playerName);
      if (target == null) {
         sender.sendMessage(EnvoyPlugin.prefix("&cInvalid player"));
      } else {
         Pair<ItemStack, Envoy> envoySummonerPair = EnvoySummonerLogic.makeEnvoySummoner(envoyType);
         if (envoySummonerPair == null) {
            sender.sendMessage(EnvoyPlugin.prefix("&cUnable to create summoner item with type: " + envoyType));
         } else {
            target.getInventory().addItem(new ItemStack[]{(ItemStack)envoySummonerPair.getKey()});
            target.sendMessage(EnvoyPlugin.prefix(EnvoyPlugin.getInstance().getConfigService().getConfig().summoner_receive_message_format.replace("{display_name}", ((Envoy)envoySummonerPair.getValue()).display_name)));
            sender.sendMessage(EnvoyPlugin.prefix("&aGave " + envoyType + " &asummoner to " + target.getName()));
         }
      }
   }

   @Subcommand("reload")
   public void onReload(CommandSender sender) {
      try {
         EnvoyPlugin.getInstance().getConfigService().loadConfig();
      } catch (Exception var3) {
         var3.printStackTrace();
      }

      sender.sendMessage(EnvoyPlugin.prefix("&aConfig reloaded!"));
   }

   @Subcommand("clearlocs")
   @CommandCompletion("@envoys")
   public void onClearLocs(CommandSender sender, String envoyType) {
      EnvoyPlugin.getInstance().getConfigService().getConfig().envoys.stream().filter((envoy) -> {
         return envoy.type_name.equals(envoyType);
      }).forEach((envoy) -> {
         envoy.chest_locations.clear();
         EnvoyPlugin.getInstance().getConfigService().saveConfig();
         sender.sendMessage(EnvoyPlugin.prefix("&aCleared chest locations for " + envoy.type_name));
      });
   }

   @Subcommand("time")
   @CommandCompletion("@envoys")
   public void onTime(CommandSender sender, String envoyType) {
      AtomicLong secondsLeft = (AtomicLong)AutoStart.secondsLeftMap.get(envoyType);
      if (secondsLeft != null) {
         sender.sendMessage(EnvoyPlugin.prefix("&aTime left until " + envoyType + ": " + TimeUnits.convertMillisToString(secondsLeft.get() * 1000L, true)));
      } else {
         sender.sendMessage(EnvoyPlugin.prefix("&c" + envoyType + " is not scheduled to auto start!"));
      }

   }
}
