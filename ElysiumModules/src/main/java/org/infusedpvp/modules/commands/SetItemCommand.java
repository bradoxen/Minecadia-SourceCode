package org.infusedpvp.modules.commands;

import co.aikar.commands.BaseCommand;
import co.aikar.commands.annotation.CommandAlias;
import co.aikar.commands.annotation.CommandPermission;
import co.aikar.commands.annotation.Default;
import co.aikar.commands.annotation.Description;
import co.aikar.commands.annotation.Syntax;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.infusedpvp.commons.item.ItemBuilder;

@CommandAlias("setitem")
@CommandPermission("infused.admin")
public class SetItemCommand extends BaseCommand {
  @Default
  @Syntax("<material>")
  @Description("Sets the item in your hand to the specified material")
  public void onSetItem(Player player, String materialName) {
    try {
      Material material = Material.valueOf(materialName.toUpperCase());
      ItemBuilder itemBuilder = new ItemBuilder(player.getItemInHand());
      itemBuilder.setType(material);
      player.setItemInHand(itemBuilder);
      player.updateInventory();
      player.sendMessage("Item in hand has been set to " + materialName.toUpperCase());
    } catch (IllegalArgumentException e) {
      player.sendMessage("Invalid material: " + materialName);
    } 
  }
}


/*
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.2.26
 */