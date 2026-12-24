package org.infusedpvp.rolls.struct;

import com.massivecraft.factions.zcore.nbtapi.NBTItem;
import java.util.List;

import lombok.Getter;
import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;
import org.infusedpvp.commons.item.ItemBuilder;
import org.infusedpvp.lootmanager.LootManagerPlugin;
import org.infusedpvp.lootmanager.struct.LootTable;
import org.infusedpvp.rolls.RollPlugin;

@Getter
public enum RollType {
   NORMAL(RollPlugin.getInstance().getConfig().getString("roll-ticket.normal.name"), RollPlugin.getInstance().getConfig().getStringList("roll-ticket.normal.lore")),
   HEROIC(RollPlugin.getInstance().getConfig().getString("roll-ticket.heroic.name"), RollPlugin.getInstance().getConfig().getStringList("roll-ticket.heroic.lore"));

   private final String displayName;
   private final List<String> lore;
   private final RollPlugin plugin;

   private RollType(String displayName, List<String> lore) {
      this.displayName = displayName;
      this.lore = lore;
      this.plugin = RollPlugin.getInstance();
   }

   public static RollType getRollType(ItemStack is) {
      if (is != null && is.getType().equals(Material.DOUBLE_PLANT)) {
         NBTItem item = new NBTItem(is);
         return valueOf(item.getString("rollType"));
      } else {
         return null;
      }
   }

   public static boolean isRollTicket(ItemStack is) {
      return getRollType(is) != null;
   }

   public String getInternalName() {
      return this.name();
   }

   public LootTable getLootTable() {
      return LootManagerPlugin.getInstance().getLootTableManager().findLootTable(this.getInternalName() + "_SLOT");
   }

   public ItemStack build(boolean expire, int amount) {
      ItemBuilder builder = (new ItemBuilder(Material.DOUBLE_PLANT)).amount(amount);
       return getItemStack(builder);
   }

    private ItemStack getItemStack(ItemBuilder builder) {
        builder.name(this.getDisplayName());
        builder.lore(this.lore);
        boolean isHeroic;
        if (this == HEROIC) isHeroic = true;
        else isHeroic = false;
        if (isHeroic) {
           builder.glow();
        }

        NBTItem item = new NBTItem(builder);
        item.setString("rollType", this.getInternalName());
        return item.getItem();
    }

    public ItemStack build(boolean expire) {
      ItemBuilder builder = new ItemBuilder(Material.DOUBLE_PLANT);
        return getItemStack(builder);
    }

}
