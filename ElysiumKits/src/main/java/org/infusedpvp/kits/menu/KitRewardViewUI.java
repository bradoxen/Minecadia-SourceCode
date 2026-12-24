package org.infusedpvp.kits.menu;

import com.rit.sucy.CustomEnchantment;
import com.rit.sucy.service.ERomanNumeral;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.infusedpvp.commons.item.ItemBuilder;
import org.infusedpvp.commons.menu.button.Button;
import org.infusedpvp.commons.menu.button.ClickInformation;
import org.infusedpvp.commons.menu.type.paginated.PaginatedMenu;
import org.infusedpvp.enchants.enchant.EnchantType;
import org.infusedpvp.enchants.enchant.InfusedEnchant;
import org.infusedpvp.kits.struct.KitData;
import org.infusedpvp.kits.struct.KitEnchant;
import org.infusedpvp.kits.struct.KitReward;

public class KitRewardViewUI {
  public static Comparator<CustomEnchantment> ENCHANTMENT_COMPARATOR;
  
  private final KitData data;
  
  private final PaginatedMenu menu;
  
  static {
    ENCHANTMENT_COMPARATOR = ((o2, o1) -> {
        if (!(o1 instanceof InfusedEnchant) || !(o2 instanceof InfusedEnchant))
          return 0; 
        InfusedEnchant enchantOne = (InfusedEnchant)o1;
        InfusedEnchant enchantTwo = (InfusedEnchant)o2;
        EnchantType typeOne = EnchantType.fromName(enchantOne.name());
        EnchantType typeTwo = EnchantType.fromName(enchantTwo.name());
        int rarityComparison = Integer.compare(typeTwo.getRarity().ordinal(), typeOne.getRarity().ordinal());
        return (rarityComparison == 0) ? -enchantTwo.name().compareTo(enchantOne.name()) : rarityComparison;
      });
  }
  
  public KitRewardViewUI(KitData data) {
    this.data = data;
    this.menu = new PaginatedMenu(data.getDisplayName() + " &7Rewards", 6, 28);
  }
  
  public void showUI(Player player) {
    this.menu.fillSides(Button.PLACEHOLDER);
    for (KitReward reward : this.data.getInventory())
      this.menu.addButton(getRewardLore(reward));
    this.menu.setButton(49, new Button(new ItemBuilder(Material.ARROW).name("&bGo Back").lore("&7Go back to view", "&7all available kits."), (player1, clickInformation) -> new KitListUI(this.data.getKitType()).show(player1)));
    this.menu.buildInventory();
    this.menu.show(player);
  }
  
  public ItemBuilder getRewardLore(KitReward reward) {
    ItemBuilder builder = new ItemBuilder(reward.getItemStack().clone()).clearLore();
    List<KitEnchant> enchants = new ArrayList<>(reward.getEnchants());
    enchants.sort((e1, e2) -> {
          EnchantType typeOne = EnchantType.fromName(e1.getEnchant());
          EnchantType typeTwo = EnchantType.fromName(e2.getEnchant());
          int rarityComparison = Integer.compare(typeTwo.getRarity().ordinal(), typeOne.getRarity().ordinal());
          if (rarityComparison != 0)
            return rarityComparison; 
          return typeTwo.getName().compareTo(typeOne.getName());
        });
    for (KitEnchant enchant : enchants) {
      EnchantType type = EnchantType.fromName(enchant.getEnchant());
      if (enchant.getMin() != enchant.getMax()) {
        builder.lore(type.getColor() + type.getName() + " " + ERomanNumeral.numeralOf(enchant.getMin()) + "-" + ERomanNumeral.numeralOf(enchant.getMax()) + ((enchant.getChance() <= 0.99D) ? (" &d(" + (enchant.getChance() * 100.0D) + "% chance)") : ""));
        continue;
      } 
      builder.lore(type.getColor() + type.getName() + " " + ERomanNumeral.numeralOf(enchant.getMax()) + ((enchant.getChance() <= 0.99D) ? (" &d(" + (enchant.getChance() * 100.0D) + "% chance)") : ""));
    } 
    if (!enchants.isEmpty())
      builder.lore(""); 
    if (reward.getItemStack().getItemMeta().getLore() != null) {
      List<String> lore = reward.getItemStack().getItemMeta().getLore();
      if (lore != null && !lore.isEmpty()) {
        if (lore.get(lore.size() - 1).isEmpty())
          lore.remove(lore.size() - 1); 
        builder.lore(lore);
      } 
    } 
    double chance = reward.getChance() * 100.0D;
    builder.lore("", "&fAmount: &b" + reward.getMin() + "&f-&b" + reward.getMax(), "&fChance: &b" + chance + "%", "");
    return builder;
  }
}


/*
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.2.26
 */