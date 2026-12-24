package org.infusedpvp.expeditions.menu;

import org.bukkit.Bukkit;
import org.bukkit.DyeColor;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.entity.Player;
import org.infusedpvp.commons.item.ItemBuilder;
import org.infusedpvp.commons.menu.button.Button;
import org.infusedpvp.commons.menu.button.ClickInformation;
import org.infusedpvp.commons.menu.type.chest.ChestMenu;
import org.infusedpvp.commons.utils.StringUtil;
import org.infusedpvp.expeditions.ExpeditionPlugin;
import org.infusedpvp.expeditions.struct.ExpeditionType;

public class ExpeditionWorldMenu {
  public void show(Player player) {
    ChestMenu worldMenu = new ChestMenu("All Available Worlds", 3);
    worldMenu.fillSides(Button.PLACEHOLDER);
    worldMenu.setButton(4, new ItemBuilder(Material.STAINED_GLASS_PANE).durability(DyeColor.WHITE.getWoolData()).name(ExpeditionType.UNCHARTED_ISLES.getDisplayName()).lore("").lore(StringUtil.formatLore(ExpeditionType.UNCHARTED_ISLES.getLore())).lore(""));
    int index = 10;
    for (int i = 1; i < 5; i++) {
      World expoWorld = Bukkit.getWorld("exp_uncharted_isles_" + i);
      boolean isCloseToFull = (expoWorld.getPlayers().size() > 30);
      worldMenu.setButton(index, new Button(new ItemBuilder(Material.STAINED_GLASS_PANE).durability(isCloseToFull ? DyeColor.RED.getWoolData() : DyeColor.GREEN.getWoolData()).name("&a&lUncharted Isles #" + i).lore("", "&7&lSlots:", "&7&l<&a" + expoWorld.getPlayers().size() + "&7&l/&a75&7&l>", "", "&f&n&oLeft click&7&o to teleport to this world.", ""), (player2, clickInformation1) -> {
              if (expoWorld.getPlayers().size() > 75) {
                player.getOpenInventory().close();
                player.sendMessage(ExpeditionPlugin.prefix("&cThe current expedition world is full."));
                return;
              } 
              player.getOpenInventory().close();
              Location forPlayer = ExpeditionType.UNCHARTED_ISLES.getHub();
              if (forPlayer == null) {
                System.out.println("Location hub for expeditions is null!!!");
                player.getOpenInventory().close();
                return;
              } 
              ExpeditionPlugin.getInstance().getExpeditionManager().queueTeleport(player, forPlayer);
              ExpeditionPlugin.getInstance().getExpeditionManager().addPlayerToExpeditions(player, expoWorld);
            }));
      index += 2;
    } 
    worldMenu.setButton(22, new Button(new ItemBuilder(Material.ARROW).name("&bGo Back").lore("&7Go back to select", "&7a different expedition."), (player2, clickInformation1) -> new ExpeditionMainMenu().show(player2)));
    worldMenu.buildInventory();
    worldMenu.show(player);
  }
}


/*
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.2.26
 */