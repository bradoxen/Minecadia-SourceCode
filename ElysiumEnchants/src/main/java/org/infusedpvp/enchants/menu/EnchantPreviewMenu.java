package org.infusedpvp.enchants.menu;

import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.function.Supplier;
import java.util.stream.Collectors;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.ClickType;
import org.bukkit.inventory.ItemFlag;
import org.bukkit.inventory.ItemStack;
import org.infusedpvp.commons.item.ItemBuilder;
import org.infusedpvp.commons.menu.Menu;
import org.infusedpvp.commons.menu.button.Button;
import org.infusedpvp.commons.menu.button.ClickInformation;
import org.infusedpvp.commons.menu.type.chest.ChestMenu;
import org.infusedpvp.commons.menu.type.paginated.PaginatedMenu;
import org.infusedpvp.commons.utils.StringUtil;
import org.infusedpvp.enchants.enchant.EnchantType;
import org.infusedpvp.enchants.enchant.InfusedEnchant;
import org.infusedpvp.enchants.item.books.EnchantBook;
import org.infusedpvp.enchants.struct.Rarity;
import org.infusedpvp.enchants.util.material.MaterialList;

public class EnchantPreviewMenu {
  private static final Map<MaterialList, Material> MATERIAL_ITEM = new TreeMap<>();
  
  static {
    MATERIAL_ITEM.put(MaterialList.HELMET, Material.DIAMOND_HELMET);
    MATERIAL_ITEM.put(MaterialList.CHESTPLATE, Material.DIAMOND_CHESTPLATE);
    MATERIAL_ITEM.put(MaterialList.LEGGINGS, Material.DIAMOND_LEGGINGS);
    MATERIAL_ITEM.put(MaterialList.BOOTS, Material.DIAMOND_BOOTS);
    MATERIAL_ITEM.put(MaterialList.SWORD, Material.DIAMOND_SWORD);
    MATERIAL_ITEM.put(MaterialList.AXE, Material.DIAMOND_AXE);
    MATERIAL_ITEM.put(MaterialList.TOOLS, Material.DIAMOND_PICKAXE);
    MATERIAL_ITEM.put(MaterialList.BOW, Material.BOW);
    MATERIAL_ITEM.put(MaterialList.ROD, Material.FISHING_ROD);
  }
  
  private static final Map<MaterialList, Integer> MATERIAL_SLOTS = new TreeMap<>();
  
  private Menu MATERIAL_MENU;
  
  private Menu RARITY_MENU;
  
  private Menu MAIN_MENU;
  
  static {
    MATERIAL_SLOTS.put(MaterialList.HELMET, 10);
    MATERIAL_SLOTS.put(MaterialList.CHESTPLATE, 12);
    MATERIAL_SLOTS.put(MaterialList.LEGGINGS, 14);
    MATERIAL_SLOTS.put(MaterialList.BOOTS, 16);
    MATERIAL_SLOTS.put(MaterialList.SWORD, 20);
    MATERIAL_SLOTS.put(MaterialList.AXE, 22);
    MATERIAL_SLOTS.put(MaterialList.TOOLS, 24);
    MATERIAL_SLOTS.put(MaterialList.BOW, 30);
    MATERIAL_SLOTS.put(MaterialList.ROD, 32);
  }
  
  public void openEnchants(Player player) {
    if (this.MAIN_MENU == null)
      buildMainMenu(); 
    if (this.RARITY_MENU == null)
      buildRarityMenu(); 
    if (this.MATERIAL_MENU == null)
      buildMaterialMenu(); 
    this.MAIN_MENU.show(player);
  }

    public void buildRarityMenu() {
        this.RARITY_MENU = new ChestMenu("Select a Rarity", 4);
        Arrays.stream(Rarity.values()).forEach(rarity -> this.RARITY_MENU.setButton(rarity.getSlotPosition2(), new Button(new ItemBuilder(Material.STAINED_GLASS_PANE).durability(rarity.getWool().getWoolData()).name(rarity.getColor() + rarity.getName() + " &7Enchants").lore(new String[]{"", "&fClick me to view all of the", rarity.getColor() + rarity.getName() + " &fenchants.", ""}), (player, clickInformation) -> {
            List<EnchantType> enchants = EnchantType.fromRarity(rarity);
            enchants.sort(Comparator.comparing(EnchantType::getName));
            PaginatedMenu menu = new PaginatedMenu(rarity.getDisplayName() + " &7Enchants (" + enchants.size() + ")", 6, 28);
            menu.fillSides(Button.PLACEHOLDER);
            menu.setButton(49, new Button(new ItemBuilder(Material.ARROW).name("&bGo Back").lore("&7Click me to go back", "&7to the main menu."), (player1, clickInformation1) -> this.RARITY_MENU.show(player)));
            enchants.forEach(enchantType -> {
                InfusedEnchant enchant = enchantType.getEnchant();
                String enchantColor = enchantType.getColor();
                ItemBuilder itemStack = new ItemBuilder(Material.PAPER).name(StringUtil.format("{0}&l&n{1}", enchantColor, enchant.name())).lore("&7Max Level: &f" + enchant.getInfo().maxLevel(), "&7Stackable: " + (enchant.canStack() ? "&aYes" : "&cNo"), " ").flag(ItemFlag.HIDE_ATTRIBUTES);
                itemStack.lore(StringUtil.formatLore(enchant.getInfo().description()));
                itemStack.lore(" ", StringUtil.format("&7&l{0} &7Enchantment", enchant.getMaterialList().getDisplayName()), " ");
                menu.addButton(new Button(itemStack, (plyer, information) -> {
                    if (plyer.isOp() && information.getClickType() == ClickType.SHIFT_RIGHT) {
                        plyer.getInventory().addItem(EnchantBook.get().getEnchantBook(enchant, enchant.getMaxLevel(), 100, 0, false));
                        plyer.updateInventory();
                    }
                }));
            });
            menu.buildInventory();
            menu.show(player);
        })));
        this.RARITY_MENU.setButton(31, new Button(new ItemBuilder(Material.ARROW).name("&bGo Back").lore(new String[]{"&7Click me to go back", "&7to the main menu."}), (player1, clickInformation1) -> this.MAIN_MENU.show(player1)));
        this.RARITY_MENU.buildInventory();
    }
  
  public void buildMaterialMenu() {
    this.MATERIAL_MENU = new ChestMenu("Select a Material", 5);
    this.MATERIAL_MENU.fillSides(Button.PLACEHOLDER);
    for (MaterialList materialList : MaterialList.values()) {
      Material material = MATERIAL_ITEM.get(materialList);
      if (material != null) {
        Set<EnchantType> enchants = Arrays.stream(EnchantType.values())
          .filter(enchantType -> enchantType.getEnchant().getMaterialList().hasMaterial(material))
          .sorted(Comparator.comparing(EnchantType::getName))
          .collect(Collectors.toCollection(java.util.LinkedHashSet::new));
        this.MATERIAL_MENU.setButton(MATERIAL_SLOTS.get(materialList), new Button(new ItemBuilder(material)
              
              .name("&5" + materialList.getDisplayName() + "&7 Enchants")
              .lore(" ", "&fClick me to view all of the", "&d" + materialList.getDisplayName() + "&f enchants.", " ").flag(ItemFlag.HIDE_ATTRIBUTES), (player, clickInformation) -> {
                PaginatedMenu paginatedMenu = new PaginatedMenu("&7" + materialList.getDisplayName() + " &7Enchants (" + enchants.size() + ")", 6, 28);
                paginatedMenu.fillSides(Button.PLACEHOLDER);
                paginatedMenu.setButton(49, new Button(new ItemBuilder(Material.ARROW).name("&bGo Back").lore("&7Go back to select", "&7a new material."), (ply, information) -> this.MATERIAL_MENU.show(player)));
                for (EnchantType enchantType : enchants) {
                  InfusedEnchant enchant = enchantType.getEnchant();
                  String enchantColor = enchantType.getColor();
                  ItemBuilder itemStack = new ItemBuilder(Material.PAPER)
                    .name(StringUtil.format("{0}&l&n{1}", enchantColor, enchant.name())).lore("&7Max Level: &f" + enchant.getInfo().maxLevel(), "&7Stackable: " + (
                        enchant.canStack() ? "&aYes" : "&cNo"), " ").flag(ItemFlag.HIDE_ATTRIBUTES);
                  itemStack.lore(StringUtil.formatLore(enchant.getInfo().description()));
                  itemStack.lore(" ",

                          StringUtil.format("&7&l{0} &7Enchantment", enchant.getMaterialList().getDisplayName()), " ");
                  paginatedMenu.addButton(new Button(itemStack, (plyer, information) -> {
                          if (plyer.isOp() && information.getClickType() == ClickType.SHIFT_RIGHT) {
                            plyer.getInventory().addItem(EnchantBook.get().getEnchantBook(enchant, enchant.getMaxLevel(), 100, 0, false));
                            plyer.updateInventory();
                          } 
                        }));
                } 
                paginatedMenu.buildInventory();
                paginatedMenu.show(player);
              }));
      } 
    } 
    this.MATERIAL_MENU.setButton(40, new Button(new ItemBuilder(Material.ARROW).name("&bGo Back").lore("&7Go back to select", "&7a new category."), (player, information) -> openEnchants(player)));
    this.MATERIAL_MENU.buildInventory();
  }
  
  public void buildMainMenu() {
    this.MAIN_MENU = new ChestMenu("Select a Category", 1);
    this.MAIN_MENU.fillSides(Button.PLACEHOLDER);
    this.MAIN_MENU.setButton(3, new Button(new ItemBuilder(Material.NETHER_STAR).name("&dView By Rarity").lore("", "&7Click me to view all the enchants", "&7sorted by their &5rarity&7.", ""), (player, clickInformation) -> this.RARITY_MENU.show(player)));
    this.MAIN_MENU.setButton(5, new Button(new ItemBuilder(Material.DIAMOND_HELMET).name("&bView by Material").lore(" ", "&7Click me to view all the enchants", "&7sorted by their respective &3materials&7.", " "), (player, information) -> this.MATERIAL_MENU.show(player)));
  }
}


/*
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.2.26
 */