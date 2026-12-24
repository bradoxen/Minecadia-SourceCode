package org.infusedpvp.revives.menus;

import java.awt.Color;
import java.io.IOException;
import java.util.Collections;
import java.util.List;
import org.bukkit.DyeColor;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.infusedpvp.commons.item.ItemBuilder;
import org.infusedpvp.commons.utils.PlayerUtils;
import org.infusedpvp.commons.utils.StringUtil;
import org.infusedpvp.commons.utils.WebHookUtils;
import org.infusedpvp.commons.utils.WebHookUtils.EmbedObject;
import org.infusedpvp.commons.utils.inventory.ClickableItem;
import org.infusedpvp.commons.utils.inventory.SmartInventory;
import org.infusedpvp.commons.utils.inventory.content.InventoryContents;
import org.infusedpvp.commons.utils.inventory.content.InventoryProvider;
import org.infusedpvp.inventorypets.utils.SkullUtils;
import org.infusedpvp.inventorypets.utils.SkullUtils.Type;
import org.infusedpvp.lootmanager.utils.RetroUtils;
import org.infusedpvp.revives.RevivePlugin;
import org.infusedpvp.revives.struct.EnchantInfo;
import org.infusedpvp.revives.struct.PlayerDeath;
import org.infusedpvp.revives.util.TimeUtil;

public class ReviveMenu implements InventoryProvider {
   private static final ItemStack EMPTY_PANE;
   private static final ItemStack NEXT_PAGE;
   private static final ItemStack PREVIOUS_PAGE;
   private static final ItemStack DELETE_OPTION;
   private final Player revive;
   private final List<PlayerDeath> deaths;
   private final String reviveReason;
   private final SmartInventory inventory;
   private int currentPage = 0;
   private boolean confirm = false;

   public ReviveMenu(Player revive, List<PlayerDeath> deaths, String reviveReason) {
      this.revive = revive;
      this.inventory = SmartInventory.builder().id("revive").provider(this).title(StringUtil.color("&8Revive: " + revive.getName())).size(6, 9).build();
      this.deaths = deaths;
      this.reviveReason = reviveReason;
      Collections.reverse(deaths);
   }

   public void init(Player player, InventoryContents contents) {
      PlayerDeath death = (PlayerDeath)this.deaths.get(this.currentPage);
      contents.fillRow(4, ClickableItem.empty(EMPTY_PANE));
      contents.fillRow(5, ClickableItem.empty(EMPTY_PANE));

      int i;
      ItemStack item;
      for(i = 0; i < death.getInventory().size(); ++i) {
         item = (ItemStack)death.getInventory().get(i);
         contents.set(i, ClickableItem.empty(item));
      }

      for(i = 0; i < death.getArmor().size(); ++i) {
         item = (ItemStack)death.getArmor().get(i);
         if (item != null) {
            contents.set(4, i > 1 ? 3 + i : 2 + i, ClickableItem.empty(item));
         }
      }

      contents.set(5, 1, ClickableItem.of(PREVIOUS_PAGE, (event) -> {
         if (this.currentPage <= 0) {
            PlayerUtils.playSound(player, Sound.DIG_GRASS, 0.25F);
         } else {
            this.handleNavigation(player, -1);
         }
      }));
      contents.set(5, 7, ClickableItem.of(NEXT_PAGE, (event) -> {
         if (this.currentPage + 1 >= this.deaths.size()) {
            PlayerUtils.playSound(player, Sound.DIG_GRASS, 0.25F);
         } else {
            this.handleNavigation(player, 1);
         }
      }));
      contents.set(5, 3, ClickableItem.of(DELETE_OPTION, (event) -> {
         PlayerUtils.playSound(player, Sound.WITHER_IDLE, 1.25F);
         this.removePage(death);
         if (this.deaths.isEmpty()) {
            player.closeInventory();
            player.sendMessage(RevivePlugin.prefix("Removed Death. (Final Inventory)"));
         } else {
            player.sendMessage(RevivePlugin.prefix("Removed Death."));
            if (this.currentPage <= 0 && this.deaths.size() > 1) {
               this.handleNavigation(player, 1);
            } else {
               this.handleNavigation(player, -1);
            }
         }
      }));
      contents.set(5, 5, ClickableItem.of(this.deathInfo(death), (event) -> {
         if (this.revive != null && this.revive.isOnline()) {
            if (!this.confirm && !PlayerUtils.getContents(this.revive).isEmpty()) {
               player.sendMessage(RevivePlugin.prefix("&cPlayer Inventory Full (Click again to replace)."));
               this.confirm = true;
               PlayerUtils.playSound(player, Sound.NOTE_PLING, 0.5F);
            } else {
               this.removePage(death);
               PlayerUtils.clearInventory(this.revive);
               this.revive.getInventory().setArmorContents((ItemStack[])death.getArmor().toArray(new ItemStack[0]));
               this.revive.getInventory().setContents((ItemStack[])death.getInventory().toArray(new ItemStack[0]));
               this.revive.sendMessage(RevivePlugin.prefix("&aYou have been revived!"));
               player.sendMessage(RevivePlugin.prefix("&cRevived Player!"));
               player.sendMessage(RevivePlugin.prefix("Reason: &f'" + this.reviveReason + "'"));
               player.closeInventory();

               try {
                  WebHookUtils webhook = new WebHookUtils("REPLACE_WITH_WEBHOOK_URL");
                  webhook.addEmbed((new EmbedObject()).setTitle("Revive Log (User: " + this.revive.getName() + ")").setDescription(player.getName() + " revived " + this.revive.getName()).setColor(Color.CYAN).addField("Reason", this.reviveReason, true).addField("Player", player.getName(), true).addField("Executed At", TimeUtil.formatDate(System.currentTimeMillis()), true).setFooter(this.revive.getName(), "https://cravatar.eu/helmavatar/" + this.revive.getUniqueId() + "/100.png"));
                  webhook.execute();
               } catch (IOException var5) {
                  player.sendMessage(RevivePlugin.prefix("&cFailed to send webhook."));
                  var5.printStackTrace();
               }

            }
         } else {
            player.closeInventory();
            player.sendMessage(RevivePlugin.prefix("Player logged out."));
         }
      }));
   }

   private ItemStack deathInfo(PlayerDeath revive) {
      String date = RevivePlugin.getInstance().getFormat().format(revive.getTimeOfDeath());
      int secondsAgo = (int)(System.currentTimeMillis() - revive.getTimeOfDeath()) / 1000;
      String ago = org.infusedpvp.commons.utils.TimeUtil.formatSeconds((long)secondsAgo);
      EnchantInfo info = revive.getInfo();
      ItemBuilder builder = new ItemBuilder(SkullUtils.fromName(Type.ITEM, this.revive.getName()));
      builder.name("&c&lPlayer Death #" + this.deaths.indexOf(revive) + 1);
      builder.lore("&7&m----------------------------------");
      builder.lore("&c&lDeath Info");
      builder.lore("&4 • &fDeath: &c" + date + " &7&o(" + ago + " ago)");
      builder.lore("&4 • &fKiller: &c" + revive.getKillerName());
      builder.lore("&4 • &fTotal Items: &4(Armor) &c" + revive.getArmor().size() + " &4(Inventory) &c" + revive.getInventory().size());
      builder.lore("");
      builder.lore("&c&lEnchant Info");
      builder.lore("&4 • &fSilenced: &c" + RetroUtils.formatBoolean(info.isSilenced()));
      builder.lore("&4 • &fCursed Marked: &c" + RetroUtils.formatBoolean(info.isCursedMarked()));
      builder.lore("&7&m----------------------------------");
      builder.lore("");
      builder.lore("&7Click to revive this player.");
      return builder;
   }

   private void removePage(PlayerDeath death) {
      this.deaths.remove(death);
      ((List)RevivePlugin.getInstance().getReviveManager().getPlayerDeaths().get(this.revive.getUniqueId())).remove(death);
   }

   private void handleNavigation(Player player, int increment) {
      this.currentPage = Math.max(0, Math.min(this.currentPage + increment, this.deaths.size() - 1));
      this.inventory.open(player, this.currentPage);
      PlayerUtils.playSound(player, Sound.NOTE_PLING, 0.25F);
   }

   public SmartInventory getInventory() {
      return this.inventory;
   }

   static {
      EMPTY_PANE = (new ItemBuilder(Material.STAINED_GLASS_PANE)).name(" ").durability(DyeColor.GRAY.getWoolData());
      NEXT_PAGE = (new ItemBuilder(Material.ARROW)).name("&aNext Page").lore("&7Click me to go to the next page.");
      PREVIOUS_PAGE = (new ItemBuilder(Material.ARROW)).name("&cPrevious Page").lore("&7Click me to go to the previous page.");
      DELETE_OPTION = (new ItemBuilder(Material.STAINED_GLASS_PANE)).durability(DyeColor.RED.getWoolData()).name("&4&lDELETE").lore("&7Click here to delete this page.");
   }
}
