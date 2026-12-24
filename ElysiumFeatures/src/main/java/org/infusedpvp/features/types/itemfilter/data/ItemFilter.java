package org.infusedpvp.features.types.itemfilter.data;

import com.earth2me.essentials.UserData;

import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemFlag;
import org.bukkit.inventory.ItemStack;
import org.infusedpvp.commons.item.ItemBuilder;
import org.infusedpvp.commons.item.ItemNames;
import org.infusedpvp.commons.menu.Menu;
import org.infusedpvp.commons.menu.button.Button;
import org.infusedpvp.commons.menu.type.chest.ChestMenu;
import org.infusedpvp.commons.menu.type.paginated.PaginatedMenu;
import org.infusedpvp.commons.utils.MaterialUtil;
import org.infusedpvp.features.FeaturesPlugin;

public class ItemFilter {
    private final Map<Integer, Set<Short>> filter;

    private final UserData userData;

    private boolean enabled;

    public ItemFilter(Player player) {
        this.enabled = false;
        this.filter = new ConcurrentHashMap<>();
        this.userData = FeaturesPlugin.getInstance().getEssentials().getUser(player);
    }

    public boolean isEnabled() {
        return this.enabled;
    }

    public void setEnabled(boolean enabled) {
        this.enabled = enabled;
    }

    public Map<Integer, Set<Short>> getFilter() {
        return this.filter;
    }

    public UserData getUserData() {
        return this.userData;
    }

    public void load() {
        if (this.userData.getConfig().contains("info.itemfilter.items")) {
            Object items = this.userData.getConfig().get("info.itemfilter.items");
            if (items instanceof ConfigurationSection) {
                Map<String, Object> info = ((ConfigurationSection) items).getValues(true);
                if (info != null)
                    info.forEach((string, object) -> {
                        try {
                            this.filter.put(Integer.valueOf(string), Arrays.stream(((String) object).split(":")).map(Short::valueOf).collect(Collectors.toSet()));
                        } catch (Exception ex) {
                            ex.printStackTrace();
                        }
                    });
            } else if (items instanceof Map) {
                Map<String, Object> info = (Map<String, Object>) items;
                if (info != null)
                    info.forEach((string, object) -> {
                        try {
                            this.filter.put(Integer.valueOf(string), Arrays.stream(((String) object).split(":")).map(Short::valueOf).collect(Collectors.toSet()));
                        } catch (Exception ex) {
                            ex.printStackTrace();
                        }
                    });
            }
        }
        this.enabled = this.userData.getConfig().getBoolean("info.itemfilter.enabled", false);
    }

    public void save() {
        if (!this.filter.isEmpty()) {
            Map<String, String> toString = this.filter.entrySet().stream().collect(Collectors.toMap(entry -> String.valueOf(entry.getKey()), entry -> (entry.getValue()).stream().map(String::valueOf).collect(Collectors.joining(":"))));
            toString.entrySet().removeIf(entry -> entry.getValue().isEmpty());
            this.userData.getConfig().set("info.itemfilter.items", toString);
            this.userData.save();
        }
        this.userData.getConfig().set("info.itemfilter.enabled", this.enabled);
        this.userData.save();
    }

    public boolean add(ItemStack itemStack) {
        Set<Short> filter = getListForId(itemStack.getTypeId());
        return filter.add(itemStack.getDurability());
    }

    public boolean remove(ItemStack itemStack) {
        Set<Short> filter = getListForId(itemStack.getTypeId());
        return filter.remove(itemStack.getDurability());
    }

    public boolean isFiltered(ItemStack itemStack) {
        Set<Short> filter = this.filter.get(itemStack.getTypeId());
        if (filter == null || filter.isEmpty())
            return false;
        Material type = itemStack.getType();
        return (filter.contains(itemStack.getDurability()) ||
                MaterialUtil.isEquipment(type) || type == Material.MOB_SPAWNER || type == Material.POTION || type == Material.MONSTER_EGG);
    }

    private Set<Short> getListForId(int id) {
        return this.filter.computeIfAbsent(id, ignored -> new HashSet());
    }

    private Map<ItemFilterCategory, Set<ItemStack>> getAllFiltered() {
        Map<ItemFilterCategory, Set<ItemStack>> filtered = new HashMap<>();
        this.filter.forEach((id, durabilities) -> durabilities.forEach(durability -> {
            ItemStack itemStack = new ItemStack(Material.getMaterial(id), 1, durability);
            ItemFilterCategory category = ItemFilterCategory.getByItem(itemStack);
            if (category != null) {
                Set<ItemStack> itemStacks = filtered.computeIfAbsent(category, ignored -> new HashSet());
                itemStacks.add(itemStack);
            }
        }));
        return filtered;
    }

    private Set<ItemStack> getAllFiltered(ItemFilterCategory category) {
        Set<ItemStack> filtered = new HashSet<>();
        this.filter.forEach((id, durabilities) -> durabilities.forEach(durability -> {
            ItemStack itemStack = new ItemStack(Material.getMaterial(id), 1, durability);
            if (ItemFilterCategory.getByItem(itemStack) == category)
                filtered.add(itemStack);
        }));
        return filtered;
    }

    public Menu getTypesMenu() {
        ChestMenu chestMenu = new ChestMenu("Select a Type", 3);
        chestMenu.fillSides(Button.PLACEHOLDER);

        ItemStack builder = new ItemBuilder(Material.VINE).name("&6&lExpeditions Filter").lore("", "&fYou can modify which items you want", "&fto receive from expeditions here.", "", "&7&o(( &f&oClick &7&oto modify filtered items ))").flag(ItemFlag.HIDE_ATTRIBUTES);
        chestMenu.setButton(12, new Button(builder, (player, information) -> {
            player.closeInventory();
            player.chat("/expedition filter");
        }));

        ItemStack builder2 = new ItemBuilder(Material.DIAMOND).name("&b&lPickup Filter").lore("", "&fYou can modify which items you want", "&fto receive from item drops here.", "", "&7&o(( &f&oClick &7&oto modify filtered items ))").flag(ItemFlag.HIDE_ATTRIBUTES);
        chestMenu.setButton(14, new Button(builder2, (player, information) -> {
            player.closeInventory();

            Menu categoryMenu = getMainMenu();
            categoryMenu.show(player);
        }));

        chestMenu.buildInventory();
        return chestMenu;
    }

    public Menu getMainMenu() {
        ChestMenu chestMenu = new ChestMenu("Select a Category", 3);
        chestMenu.fillSides(Button.PLACEHOLDER);
        Map<ItemFilterCategory, Set<ItemStack>> allFiltered = getAllFiltered();
        for (ItemFilterCategory category : ItemFilterCategory.values()) {
            Set<ItemStack> itemStacks = allFiltered.get(category);
            ItemBuilder builder = new ItemBuilder(category.getDisplayMat()).name(category.getDisplayName()).lore(" ", category.getColor() + "Filtered Items:");
            if (itemStacks != null && !itemStacks.isEmpty()) {
                itemStacks.forEach(itemStack -> builder.lore(" &f* " + category.getColor() + itemName(itemStack)));
            } else {
                builder.lore(" &c&oNone");
            }
            if (category == ItemFilterCategory.OTHER)
                builder.lore(" ", "&7&oAdd items here through", "&7&o/filter add <item>");
            builder.lore(" ");
            chestMenu.setButton(category.getDisplaySlot(), new Button(
                    builder.flag(ItemFlag.HIDE_ATTRIBUTES), (player, information) -> {
                player.closeInventory();
                Menu categoryMenu = getCategoryMenu(category);
                categoryMenu.show(player);
            }));
        }
        chestMenu.buildInventory();
        return chestMenu;
    }

    private Menu getCategoryMenu(ItemFilterCategory category) {
        Set<ItemStack> categoryItems = category.getItems();
        if (category == ItemFilterCategory.OTHER)
            categoryItems = getAllFiltered(category);
        Menu menu = new PaginatedMenu("Select an Item", 4, 14);
        menu.fillSides(Button.PLACEHOLDER);
        categoryItems.forEach(itemStack -> {
            String itemName = itemName(itemStack);
            menu.addButton(new Button(() -> {
                ItemBuilder builder = new ItemBuilder(itemStack).name(category.getColor() + ChatColor.BOLD.toString() + itemName).lore(" ");
                if (!isFiltered(itemStack)) {
                    builder.lore("&c&lWILL NOT &7be picked up when", "&7item filter is enabled.", " ");
                } else {
                    builder.lore("&a&lWILL &7be picked up when", "&7item filter is enabled.", " ");
                }
                return builder.flag(ItemFlag.HIDE_ATTRIBUTES);
            }, (player, information) -> {
                if (isFiltered(itemStack)) {
                    remove(itemStack);
                    player.playSound(player.getLocation(), Sound.NOTE_BASS, 1.0F, 1.0F);
                } else {
                    add(itemStack);
                    player.playSound(player.getLocation(), Sound.NOTE_PLING, 1.0F, 1.0F);
                }
                menu.show(player);
            }));
        });
        menu.setButton(31, new Button(new ItemBuilder(Material.ARROW).name("&c&lGo Back").lore(ChatColor.GRAY + "Click here to return"), (player, clickInformation) -> {
            Menu mainMenu = getMainMenu();
            mainMenu.show(player);
        }));
        menu.buildInventory();
        return menu;
    }

    private String itemName(ItemStack itemStack) {
        return ItemNames.lookup(itemStack);
    }
}


