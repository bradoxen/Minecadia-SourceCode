package org.infusedpvp.features.types.clickitems.items;

import java.util.List;
import java.util.stream.Collectors;

import org.bukkit.Material;
import org.bukkit.SkullType;
import org.bukkit.entity.Player;
import org.bukkit.event.block.Action;
import org.bukkit.inventory.ItemStack;
import org.infusedpvp.commons.item.ItemBuilder;
import org.infusedpvp.commons.item.ItemNames;
import org.infusedpvp.commons.utils.RandomUtil;
import org.infusedpvp.commons.utils.inventory.InvUtil;
import org.infusedpvp.features.types.clickitems.ClickItem;
import org.infusedpvp.inventorypets.PetsPlugin;
import org.infusedpvp.inventorypets.pets.InventoryPet;
import org.infusedpvp.inventorypets.struct.PetTier;

public class MysteryPetLevel100Item extends ClickItem {
    public String getName() {
        return "mystery_pet_level_100";
    }

    public ItemStack createItem() {
        return new ItemBuilder(Material.SKULL_ITEM, (byte) SkullType.PLAYER.ordinal()).texture("eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvNjM4YzUzZTY2ZjI4Y2YyYzdmYjE1MjNjOWU1ZGUxYWUwY2Y0ZDdhMWZhZjU1M2U3NTI0OTRhOGQ2ZDJlMzIifX19").name("&d&lMystery Pet &7[Level 100]").lore(" ", "&fLeft click to view all", "&fpossible pets.", "&fRight click me to receive", "&fa mystery pet.", " ");
    }

    public boolean onClick(Player player, ItemStack itemStack, Action action) {
        if (action.name().contains("LEFT")) {
            player.chat("/pets");
        } else if (action.name().contains("RIGHT")) {
            PetTier petTier = PetTier.COMMON;
            if (RandomUtil.getChance(5.0D)) {
                petTier = PetTier.SEASONAL;
            } else if (RandomUtil.getChance(10.0D)) {
                petTier = PetTier.MYTHIC;
            } else if (RandomUtil.getChance(20.0D)) {
                petTier = PetTier.RARE;
            }
            PetTier finalPetTier = petTier;
            List<InventoryPet> pets = PetsPlugin.getInstance().getPetRegistry().getPets().stream().filter(pet -> (pet.getPetTier() == finalPetTier)).collect(Collectors.toList());
            InventoryPet randomPet = pets.get(RandomUtil.getRandInt(0, pets.size() - 1));
            ItemStack item = randomPet.buildPet(100, randomPet.getExpForLevel(100), false, false, false);
            InvUtil.addItems(player, item);
            player.sendMessage(PetsPlugin.getInstance().getPetRegistry().prefix("You've received a {0}&7!", ItemNames.lookup(item)));
            return true;
        }
        return false;
    }
}


