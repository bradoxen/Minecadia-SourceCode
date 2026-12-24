package org.infusedpvp.features.types.partneritems;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.ClickType;
import org.bukkit.inventory.ItemFlag;
import org.bukkit.inventory.ItemStack;
import org.infusedpvp.commons.item.ItemBuilder;
import org.infusedpvp.commons.menu.button.Button;
import org.infusedpvp.commons.menu.type.chest.ChestMenu;
import org.infusedpvp.commons.utils.Cooldown;
import org.infusedpvp.commons.utils.RandomUtil;
import org.infusedpvp.commons.utils.inventory.InvUtil;
import org.infusedpvp.features.FeaturesPlugin;
import org.infusedpvp.features.types.partneritems.data.PartnerItem;
import org.infusedpvp.features.types.partneritems.items.AggressivePearl;
import org.infusedpvp.features.types.partneritems.items.CandyItem;
import org.infusedpvp.features.types.partneritems.items.DuelistItem;
import org.infusedpvp.features.types.partneritems.items.ExoticBoneItem;
import org.infusedpvp.features.types.partneritems.items.GrapplerItem;
import org.infusedpvp.features.types.partneritems.items.RottenEggItem;
import org.infusedpvp.features.types.partneritems.items.SuperPearlItem;
import org.infusedpvp.features.types.partneritems.items.SwitcherSnowballItem;
import org.infusedpvp.features.types.partneritems.items.SwitcherStickItem;
import org.infusedpvp.features.types.partneritems.items.VoidPhaseItem;
import org.infusedpvp.features.types.partneritems.items.WebGunItem;

public class PartnerItemManager {
    private final Map<String, PartnerItem> partnerItems;

    private final Map<UUID, Cooldown> globalCooldowns;

    private ChestMenu menu;

    public Map<String, PartnerItem> getPartnerItems() {
        return this.partnerItems;
    }

    public Map<UUID, Cooldown> getGlobalCooldowns() {
        return this.globalCooldowns;
    }

    public ChestMenu getMenu() {
        return this.menu;
    }

    public PartnerItemManager() {
        this.partnerItems = new HashMap<>();
        this.globalCooldowns = new HashMap<>();
        postEnable();
        loadMainMenu();
    }

    private void registerItem(PartnerItem partnerItem) {
        this.partnerItems.put(partnerItem.name.toLowerCase(), partnerItem);
        if (partnerItem instanceof Listener)
            Bukkit.getPluginManager().registerEvents((Listener) partnerItem, FeaturesPlugin.getInstance());
    }

    public PartnerItem getByName(String name) {
        return this.partnerItems.values().stream().filter(partnerItem -> partnerItem.name.equals(name)).findFirst().orElse(null);
    }

    public PartnerItem getByClass(Class<? extends PartnerItem> clazz) {
        return this.partnerItems.values().stream()
                .filter(partnerItem -> (partnerItem.getClass() == clazz))
                .findFirst()
                .orElse(null);
    }

    public PartnerItem getByItem(ItemStack itemStack) {
        return this.partnerItems.values().stream().filter(partnerItem -> partnerItem.isItem(itemStack)).findFirst().orElse(null);
    }

    public PartnerItem getRandomItem() {
        List<PartnerItem> allItems = new ArrayList<>(this.partnerItems.values());
        allItems.removeIf(partnerItem -> partnerItem instanceof GrapplerItem);
        return allItems.get(RandomUtil.getRandInt(0, allItems.size() - 1));
    }

    public ItemStack getRandomItemItem() {
        return new ItemBuilder(Material.NETHER_STAR)
                .name("&5&lRandom Partner Item")
                .lore("&7Feelin' lucky? With this mystery", "&7skull, you could get any partner item.", " ", "&7Left click me to see all", "&7items you can revieve.", "&7Right click me to receive", "&7a random &5partner item&7.", "").flag(ItemFlag.HIDE_ATTRIBUTES);
    }

    public boolean isRandomItem(ItemStack itemStack) {
        return (itemStack.getType() == Material.NETHER_STAR && itemStack.hasItemMeta() &&
                itemStack.getItemMeta().hasDisplayName() && itemStack.getItemMeta().getDisplayName().contains("Random Partner Item") &&
                itemStack.getItemMeta().hasLore() && itemStack.getItemMeta().getLore().get(3).endsWith("me to see all"));
    }

    private void loadMainMenu() {
        this.menu = new ChestMenu("All Partner Items", 2);
        Set<PartnerItem> partnerItems = this.partnerItems.values().stream().sorted(Comparator.comparing(PartnerItem::getName)).collect(Collectors.toCollection(java.util.LinkedHashSet::new));
        for (PartnerItem partnerItem : partnerItems) {
            if (partnerItem instanceof GrapplerItem)
                continue;

            this.menu.addButton(new Button(partnerItem.getItem(), (player, information) -> {
                if (player.isOp() && information.getClickType() == ClickType.SHIFT_RIGHT)
                    InvUtil.addItems(player, partnerItem.getItem());
            }));
        }
        this.menu.buildInventory();
    }

    public void postEnable() {
        registerItem(new CandyItem());
        registerItem(new ExoticBoneItem());
        registerItem(new GrapplerItem());
        registerItem(new SwitcherSnowballItem());
        registerItem(new SwitcherStickItem());
        registerItem(new VoidPhaseItem());
        registerItem(new DuelistItem());
        registerItem(new WebGunItem());
        registerItem(new AggressivePearl());
        registerItem(new RottenEggItem());
        registerItem(new SuperPearlItem());
    }
}


