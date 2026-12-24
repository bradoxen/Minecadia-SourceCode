package org.infusedpvp.modules.menus;

import java.util.Arrays;
import java.util.Iterator;
import java.util.UUID;
import net.luckperms.api.LuckPerms;
import net.luckperms.api.model.group.Group;
import net.luckperms.api.model.group.GroupManager;
import org.bukkit.DyeColor;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.infusedpvp.modules.utils.LuckPermsUtils;
import org.infusedpvp.commons.item.ItemBuilder;
import org.infusedpvp.commons.utils.StringUtil;
import org.infusedpvp.commons.utils.inventory.ClickableItem;
import org.infusedpvp.commons.utils.inventory.SmartInventory;
import org.infusedpvp.commons.utils.inventory.content.InventoryContents;
import org.infusedpvp.commons.utils.inventory.content.InventoryProvider;
import org.infusedpvp.features.FeatureManager;
import org.infusedpvp.features.types.crew.CrewFeature;
import org.infusedpvp.features.types.crew.manager.CrewManager;
import org.infusedpvp.inventorypets.utils.SkullUtils;
import org.infusedpvp.modules.ModulesPlugin;

public class InvseeMenu implements InventoryProvider {
  private final Player target;
  
  private final SmartInventory inventory;
  
  public Player getTarget() {
    return this.target;
  }
  
  public SmartInventory getInventory() {
    return this.inventory;
  }
  
  public InvseeMenu(Player target) {
    this.target = target;
    this.inventory = SmartInventory.builder().title(StringUtil.color("&8" + target.getName() + "'s Inventory")).size(5, 9).id(target.getName() + UUID.randomUUID()).provider(this).build();
  }
  
  public void init(Player player, InventoryContents contents) {
    ItemBuilder glass = new ItemBuilder(Material.STAINED_GLASS_PANE).durability(DyeColor.GRAY.getWoolData()).name("&8&l???");
    ItemStack[] items = this.target.getInventory().getContents();
    for (ItemStack itemStack : items) {
      ItemStack item = itemStack;
      if (item != null && item.getType() != Material.AIR)
        item = item.clone(); 
      contents.add(ClickableItem.empty(item));
    } 
    for (Iterator<Integer> iterator = Arrays.asList(0, 1, 7, 8).iterator(); iterator.hasNext(); ) {
      int i = iterator.next();
      contents.set(4, i, ClickableItem.empty(glass));
    } 
    contents.set(4, 2, ClickableItem.empty(builder(this.target.getInventory().getBoots(), "Boots")));
    contents.set(4, 3, ClickableItem.empty(builder(this.target.getInventory().getLeggings(), "Leggings")));
    contents.set(4, 5, ClickableItem.empty(builder(this.target.getInventory().getChestplate(), "Chestplate")));
    contents.set(4, 6, ClickableItem.empty(builder(this.target.getInventory().getHelmet(), "Helmet")));
    CrewManager crewManager = FeatureManager.getInstance().getByClass(CrewFeature.class).getManager();
    ItemBuilder skullOwner = new ItemBuilder(SkullUtils.fromName(SkullUtils.Type.ITEM, this.target.getName()));
    if (crewManager.getCrew(player) != null) {
      skullOwner.name("&a&l" + this.target.getName() + "&7's Stats");
      skullOwner.lore("", "&aStatistics:", " &f• Rank: " + 
          
          rankDisplay(this.target), " &f• Sector: " + 
          crewManager.getCrew(this.target).getColor() + crewManager.getCrew(this.target).getFriendlyName(), " &f• Kills: &c" + 
          ModulesPlugin.getInstance().getProfileManager().getProfile(this.target.getUniqueId()).getKills(), " &f• Deaths: &c" + 
          ModulesPlugin.getInstance().getProfileManager().getProfile(this.target.getUniqueId()).getDeaths(), "");
      contents.set(4, 4, ClickableItem.empty(skullOwner));
    } 
  }
  
  private ItemStack builder(ItemStack armor, String piece) {
    ItemBuilder builder = new ItemBuilder(Material.STAINED_GLASS_PANE).durability(DyeColor.PINK.getWoolData());
    if (armor == null || armor.getType() == Material.AIR)
      return builder; 
    return armor;
  }
  
  private String rankDisplay(Player player) {
    String rankDisplay = "None";
    LuckPerms luckPermsApi = LuckPermsUtils.getAPI();
    if (luckPermsApi == null)
      return rankDisplay; 
    GroupManager groupManager = luckPermsApi.getGroupManager();
    Group group = groupManager.getGroup(LuckPermsUtils.getGroupOfUser(player));
    if (group == null)
      return rankDisplay; 
    String displayName = group.getDisplayName();
    if (displayName != null)
      rankDisplay = displayName; 
    return rankDisplay;
  }
}


/*
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.2.26
 */