package org.infusedpvp.modules.menus;

import org.bukkit.DyeColor;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.entity.Player;
import org.infusedpvp.commons.item.ItemBuilder;
import org.infusedpvp.commons.utils.PlayerUtils;
import org.infusedpvp.commons.utils.StringUtil;
import org.infusedpvp.commons.utils.inventory.ClickableItem;
import org.infusedpvp.commons.utils.inventory.SmartInventory;
import org.infusedpvp.commons.utils.inventory.content.InventoryContents;
import org.infusedpvp.commons.utils.inventory.content.InventoryProvider;
import org.infusedpvp.modules.modules.Module;
import org.infusedpvp.modules.modules.ModuleInfo;
import org.infusedpvp.modules.modules.ModuleManager;
import org.infusedpvp.modules.ModulesPlugin;

public class ModuleMenu implements InventoryProvider {
  public static SmartInventory getInventory() {
    return inventory;
  }
  
  public static final SmartInventory inventory = SmartInventory.builder()
    .id("ModuleGUI")
    .provider(new ModuleMenu())
    .title(StringUtil.color("&8Module Builder"))
    .size(6, 9)
    .build();
  
  public void init(Player player, InventoryContents contents) {
    contents.fill(ClickableItem.empty(new ItemBuilder(Material.STAINED_GLASS_PANE).name(" ").durability(DyeColor.GRAY.getWoolData())));
    ModuleManager modules = ModulesPlugin.getInstance().getModuleManager();
    for (int i = 0; i < modules.getModules().size(); i++) {
      Module module = modules.getModules().get(i);
      String color = module.isEnabled() ? "&a" : "&c";
      ModuleInfo info = module.getModuleInfo();
      ItemBuilder moduleBuilder = new ItemBuilder(info.getItem());
      moduleBuilder.name(color + info.getInternalName());
      moduleBuilder.lore("&7" + info.getDescription());
      moduleBuilder.durability(module.isEnabled() ? DyeColor.LIME.getWoolData() : DyeColor.RED.getWoolData());
      contents.set(i, ClickableItem.of(moduleBuilder, event -> {
              if (module.isEnabled()) {
                ModulesPlugin.getInstance().getModuleManager().disableModule(module);
              } else {
                ModulesPlugin.getInstance().getModuleManager().enableModule(module);
              } 
              init(player, contents);
              PlayerUtils.playSound(player, Sound.GHAST_FIREBALL, 1.0F);
              player.sendMessage(ModulesPlugin.prefix("&7You have &f{0}&r &7the &b{1} &7module!", module.isEnabled() ? "&a&nenabled" : "&c&ndisabled", info.getInternalName()));
            }));
    } 
  }
}


/*
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.2.26
 */