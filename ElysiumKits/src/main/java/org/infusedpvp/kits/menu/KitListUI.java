package org.infusedpvp.kits.menu;

import com.earth2me.essentials.utils.DateUtil;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.infusedpvp.commons.item.ItemBuilder;
import org.infusedpvp.commons.menu.button.Button;
import org.infusedpvp.commons.menu.button.ClickInformation;
import org.infusedpvp.commons.menu.type.chest.ChestMenu;
import org.infusedpvp.commons.utils.StringUtil;
import org.infusedpvp.features.FeaturesPlugin;
import org.infusedpvp.kits.manager.KitManager;
import org.infusedpvp.kits.struct.KitData;
import org.infusedpvp.kits.struct.KitType;

public class KitListUI {
  private final ChestMenu menu;
  
  private final KitType type;
  
  public KitListUI(KitType type) {
    String title = "All Available Rank Kits";
    if (type == KitType.GKIT)
      title = "All Available God Kits"; 
    if (type == KitType.VKIT)
      title = "All Available VKits"; 
    this.menu = new ChestMenu(title, 6);
    this.type = type;
  }
  
  public void show(Player player) {
    this.menu.fillSides(Button.PLACEHOLDER);
    for (KitData data : KitManager.getInstance().getRegisteredKits()) {
      if (this.type != data.getKitType())
        continue; 
      this.menu.setButton(data.getSlot(), new Button(buildViewableStackItem(data, player), (player1, clickInformation) -> {
              if (clickInformation.getClickType().isRightClick()) {
                new KitRewardViewUI(data).showUI(player1);
                return;
              } 
              player1.chat("/ekit " + data.getInternalName());
              player1.closeInventory();
            }));
    } 
    this.menu.setButton(49, new Button(new ItemBuilder(Material.ARROW).name("&bGo Back").lore("&7Click me to go back", "&7and select a kit."), (player1, clickInformation) -> new KitTypeUI().show(player1)));
    this.menu.buildInventory();
    this.menu.show(player);
  }
  
  public ItemBuilder buildViewableStackItem(KitData data, Player user) {
    ItemBuilder builder = new ItemBuilder(data.getIcon()).name(data.getDisplayName());
    long timeTillNextUse = data.getNextUse(FeaturesPlugin.getInstance().getEssentials().getUser(user));

    for (String s : data.getLore())
      builder.lore(s); 
    builder.lore("");
    if (!data.isAllowCDShards()) {
      builder.lore("&7&oCooldown shards cannot be used on this Kit.");
      builder.lore("");
    } 
    if (!user.hasPermission(data.getPermission())) {
      builder.lore("&7You do not have access to the");
      builder.lore(StringUtil.format("{0} &7Kit.", data.getDisplayName()));
      builder.lore("");
      builder.lore("&7Win this kit in a crate or you can donate");
      builder.lore("&7at &D&nstore.infusedpvp.org&7 for access.");
      builder.lore("");
      return builder;
    } 
    if (timeTillNextUse != 0L) {
      String time = DateUtil.formatDateDiff(timeTillNextUse);
      builder.lore("&5&lKit Information:", " &d&l│ &dCooldown: &f" + time, "");
      builder.lore("&a&lAVAILABLE");
      builder.lore("");
      builder.lore(" &7(( Tip: &fRight click to &7view kit contents. ))", "");
      return builder;
    } 
    builder.lore("&a&lAVALIABLE", "", " &7(( Tip: &fRight click &7to &7view kit contents. ))", " &7(( &7Tip: &fLeft click &7to use the kit. ))", "");
    return builder;
  }
}


/*
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.2.26
 */