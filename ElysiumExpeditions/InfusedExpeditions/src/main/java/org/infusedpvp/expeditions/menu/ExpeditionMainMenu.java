package org.infusedpvp.expeditions.menu;

import org.bukkit.DyeColor;
import org.bukkit.Material;
import org.bukkit.SkullType;
import org.bukkit.entity.Player;
import org.infusedpvp.commons.item.ItemBuilder;
import org.infusedpvp.commons.menu.button.Button;
import org.infusedpvp.commons.menu.button.ClickInformation;
import org.infusedpvp.commons.menu.type.chest.ChestMenu;
import org.infusedpvp.expeditions.struct.ExpeditionType;
import org.infusedpvp.modules.ModulesPlugin;
import org.infusedpvp.modules.profiles.Profile;

public class ExpeditionMainMenu {
  public void show(Player player) {
    Profile profile = ModulesPlugin.getInstance().getProfileManager().getProfile(player.getUniqueId());
    ChestMenu mainMenu = new ChestMenu("All Available Expeditions", 3);
    mainMenu.fillSides(Button.PLACEHOLDER);
    mainMenu.setButton(2, new Button(new ItemBuilder(Material.SKULL_ITEM, (byte)SkullType.PLAYER.ordinal()).owner(player.getName()).name(player.getDisplayName() + "&6&l's Expedition Statistics").lore("", "&bLevel: &3" + profile.getExpeditionLevels(), "&bXP: &3" + profile.getExpeditionXP(), "&bMob Kills: &3" + profile.getExpeditionKills(), "", "&7Click me to see your level information.", ""), (player1, clickInformation) -> new ExpeditionStatisticMenu().show(player1)));
    mainMenu.setButton(4, new ItemBuilder(Material.STAINED_GLASS_PANE).durability(DyeColor.WHITE.getWoolData()).name("&6&lInformation").lore("", "&7&oSlay the worst of creatures and receive more", "&7&otreasure than any of the pirates out in the", "&7&oopen seas!", "", "&7&oTo get started, slay as many of your ", "&7&ofoes as you can.", ""));
    mainMenu.setButton(10, new Button(ExpeditionType.UNCHARTED_ISLES.buildDisplayStack(), (player1, clickInformation) -> {
            if (clickInformation.getClickType().isLeftClick()) {
              new ExpeditionWorldMenu().show(player1);
            } else {
              new ExpeditionIslandMenu().show(player1);
            } 
          }));
    mainMenu.setButton(12, new ItemBuilder(Material.STAINED_GLASS_PANE).name("&c&lComing Soon").lore("", "&7&oThis expedition is currently", "&7&onot accepting any adventurers.", "").durability(DyeColor.RED.getWoolData()));
    mainMenu.setButton(14, new ItemBuilder(Material.STAINED_GLASS_PANE).name("&c&lComing Soon").lore("", "&7&oThis expedition is currently", "&7&onot accepting any adventurers.", "").durability(DyeColor.RED.getWoolData()));
    mainMenu.setButton(16, new ItemBuilder(Material.STAINED_GLASS_PANE).name("&c&lComing Soon").lore("", "&7&oThis expedition is currently", "&7&onot accepting any adventurers.", "").durability(DyeColor.RED.getWoolData()));
    mainMenu.setButton(22, new Button(new ItemBuilder(Material.STAINED_GLASS_PANE).durability(DyeColor.ORANGE.getWoolData()).name("&b&lBonuses").lore("", "&7Throughout each season, there will", "&7be a special bonus every weekend to", "&7that provide you with special advantages", "&7that help you level up and defeat creatures.", "", "&7Click me to see all available bonuses.", ""), (player1, clickInformation) -> 
          
          new ExpeditionBonusMenu().show(player1)));
    mainMenu.setRefresh(true);
    mainMenu.show(player);
  }
}


/*
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.2.26
 */