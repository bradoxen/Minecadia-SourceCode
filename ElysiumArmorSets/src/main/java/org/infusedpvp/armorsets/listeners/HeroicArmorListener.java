package org.infusedpvp.armorsets.listeners;

import com.massivecraft.factions.zcore.nbtapi.NBTItem;

import java.util.List;

import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.player.PlayerItemDamageEvent;
import org.bukkit.event.player.PlayerKickEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.inventory.meta.LeatherArmorMeta;
import org.infusedpvp.armorsets.ArmorSetPlugin;
import org.infusedpvp.armorsets.events.PlayerArmorEquipEvent;
import org.infusedpvp.armorsets.events.PlayerArmorUnEquipEvent;
import org.infusedpvp.armorsets.sets.ArmorSet;
import org.infusedpvp.armorsets.sets.DiamondHook;
import org.infusedpvp.armorsets.struct.heroic.HeroicArmorColor;
import org.infusedpvp.armorsets.struct.heroic.HeroicArmorType;
import org.infusedpvp.armorsets.struct.heroic.HeroicWeaponType;
import org.infusedpvp.commons.runnable.RunnableBuilder;
import org.infusedpvp.commons.utils.MaterialList;
import org.infusedpvp.commons.utils.RandomUtil;

public class    HeroicArmorListener implements Listener {
    private final ChatColor[] RAINBOW_COLORS = new ChatColor[]{ChatColor.RED, ChatColor.GOLD, ChatColor.YELLOW, ChatColor.GREEN, ChatColor.BLUE, ChatColor.LIGHT_PURPLE, ChatColor.DARK_PURPLE};

    @EventHandler(priority = EventPriority.HIGH)
    public void onEquipmentSet(PlayerArmorEquipEvent event) {
        Player player = event.getPlayer();
        ItemStack itemStack = event.getItemStack();

        if (itemStack == null)
            return;

        if (!ArmorSetPlugin.getInstance().getApi().isRainbowArmor(itemStack))
            return;

        if (new NBTItem(itemStack).hasKey("starType"))
            return;

        ArmorSetPlugin.getInstance().getApi().addRainbowInfo(player, itemStack);
    }

    @EventHandler(priority = EventPriority.LOW)
    public void onEquipmentUnset(PlayerArmorUnEquipEvent event) {
        Player player = event.getPlayer();
        ItemStack itemStack = event.getItemStack();

        if (itemStack == null)
            return;

        if (!ArmorSetPlugin.getInstance().getApi().isRainbowArmor(itemStack))
            return;

        ArmorSetPlugin.getInstance().getApi().removeRainbowInfo(player, itemStack);
    }

    @EventHandler(priority = EventPriority.LOW)
    public void onQuit(PlayerQuitEvent event) {
        Player player = event.getPlayer();
        handleRemoval(player);
    }

    @EventHandler(priority = EventPriority.LOW)
    public void onKick(PlayerKickEvent event) {
        Player player = event.getPlayer();
        handleRemoval(player);
    }

    @EventHandler(priority = EventPriority.LOW)
    public void onDeath(PlayerDeathEvent event) {
        Player player = event.getEntity();
        handleRemoval(player);
    }

    private void handleRemoval(Player player) {
        ArmorSetPlugin.getInstance().getApi().getRainbowInfo().remove(player);
    }

    @EventHandler(ignoreCancelled = true, priority = EventPriority.LOW)
    public void onEntityDamageByEntity(EntityDamageByEntityEvent event) {
        if (event.getEntity() instanceof Player) {
            int pieces = 0;
            double damageReduction = 0.0D;

            Player player = (Player) event.getEntity();
            ItemStack[] armor = player.getInventory().getArmorContents();

            for (ItemStack itemStack : armor) {
                if (itemStack != null && ArmorSetPlugin.getInstance().getApi().isRainbowArmor(itemStack)) {
                    HeroicArmorType armorType = HeroicArmorType.fromType(itemStack.getType());
                    if (armorType != null)
                        pieces++;
                }
            }

            if (pieces > 0) {
                damageReduction = (pieces == 1) ? 0.4D : ((pieces == 2) ? 0.55D : ((pieces == 3) ? 0.6D : ((pieces == 4) ? 0.7D : 0.0D)));
                double totalReduction = event.getDamage() * damageReduction;
                event.setDamage(Math.max(0.0D, event.getDamage() - totalReduction));
            }
        }

        if (event.getDamager() instanceof Player) {
            Player player2 = (Player) event.getDamager();
            ItemStack itemStack2 = player2.getItemInHand();

            if (itemStack2 == null)
                return;

            if (DiamondHook.isHook(itemStack2)) {
                event.setDamage(event.getDamage() * 1.8D);
                return;
            }

            if (ArmorSetPlugin.getInstance().getApi().isHeroicHook(itemStack2)) {
                event.setDamage(event.getDamage() * 1.95D);
                return;
            }

            if (!ArmorSetPlugin.getInstance().getApi().isHeroicWeapon(itemStack2))
                return;

            if (event.getEntity() instanceof Player && event.getEntity().hasMetadata("midas"))
                event.setDamage(event.getDamage() - event.getDamage() * 0.05D);

            event.setDamage(event.getDamage() + event.getDamage() * 0.2D);
        }
    }

    @EventHandler(ignoreCancelled = true, priority = EventPriority.HIGH)
    public void onItemDamage(PlayerItemDamageEvent event) {
        ItemStack itemStack = event.getItem();
        if (itemStack == null)
            return;

        if (!ArmorSetPlugin.getInstance().getApi().isHeroicWeapon(itemStack))
            return;

        if(!ArmorSetPlugin.getInstance().getApi().isHeroicHook(itemStack))
            return;

        event.setCancelled(true);
        event.setDamage(0);

        RunnableBuilder.bind(event.getPlayer()::updateInventory).runAsync();
    }

    @EventHandler(ignoreCancelled = true, priority = EventPriority.HIGH)
    public void onClickArmor(InventoryClickEvent event) {
        ItemStack itemStack = event.getCurrentItem();
        if (itemStack == null || !MaterialList.ARMOR.hasMaterial(itemStack.getType()))
            return;

        HeroicArmorType armorType = HeroicArmorType.fromPossibleType(itemStack.getType());

        if (armorType == null)
            return;

        ItemStack cursor = event.getCursor();

        if (cursor == null || !ArmorSetPlugin.getInstance().getApi().isUpgrade(cursor))
            return;

        Player player = (Player) event.getWhoClicked();
        NBTItem test = new NBTItem(cursor);

        if (!test.hasKey("armorUpgrade") && !ArmorSetPlugin.getInstance().getApi().isRainbowUpgrade(cursor)) {
            player.sendMessage(ArmorSetPlugin.getPrefix("&cThis upgrade can only be applied to weapons.", true));
            return;
        }

        ArmorSet armorSet = ArmorSetPlugin.getInstance().getArmorSetRegistry().getByItem(itemStack);

        if (armorSet != null && !ArmorSetPlugin.getInstance().getApi().isRainbowUpgrade(cursor) && (!ArmorSetPlugin.getInstance().getApi().isArmorSetUpgrade(cursor) || ArmorSetPlugin.getInstance().getArmorSetRegistry().getByItem(cursor) != armorSet)) {
            player.sendMessage(ArmorSetPlugin.getPrefix("&cYou cannot apply this upgrade on this armor piece.", true));
            return;
        }

        boolean cancel = false;

        if (RandomUtil.getChance(ArmorSetPlugin.getInstance().getApi().getChance(cursor))) {
            if (ArmorSetPlugin.getInstance().getApi().isRainbowUpgrade(cursor)) {
                cancel = true;
                itemStack.setType(armorType.getLeatherType());

                ItemMeta itemMeta = itemStack.getItemMeta();
                ((LeatherArmorMeta) itemMeta).setColor(HeroicArmorColor.RED.getArmorColor());
                List<String> lore = itemMeta.getLore();

                String line = "This armor is stronger than diamond.";
                StringBuilder sb = new StringBuilder();

                int currentIndex = 0;

                for (char c : line.toCharArray()) {
                    sb.append(this.RAINBOW_COLORS[currentIndex++].toString()).append(c);
                    if (currentIndex >= this.RAINBOW_COLORS.length)
                        currentIndex = 0;
                }

                lore.add(sb.toString());

                itemMeta.setLore(lore);
                itemStack.setItemMeta(itemMeta);

                NBTItem item = new NBTItem(itemStack);
                item.setBoolean("rainbow", true);

                itemStack = item.getItem();
                player.playSound(player.getLocation(), Sound.NOTE_PLING, 0.7F, 1.0F);
            }
        } else {
            event.setCancelled(true);

            if (cursor.getAmount() > 1) {
                cursor.setAmount(cursor.getAmount() - 1);
                player.setItemOnCursor(cursor);
            } else {
                player.setItemOnCursor(null);
            }

            player.updateInventory();
            player.sendMessage(ArmorSetPlugin.getPrefix("&cThis &6&lHeroic Upgrade &7crystal was destroyed while attempting to upgrade your armor.", true));
            player.playSound(player.getLocation(), Sound.NOTE_BASS, 1.0F, 1.0F);
        }

        if (cancel) {
            event.setCancelled(true);
            NBTItem item = new NBTItem(itemStack);
            item.setBoolean("heroic", true);

            event.getClickedInventory().setItem(event.getSlot(), item.getItem());
            if (cursor.getAmount() > 1) {
                cursor.setAmount(cursor.getAmount() - 1);
                player.setItemOnCursor(cursor);
            } else {
                player.setItemOnCursor(null);
            }

            player.updateInventory();
        }
    }

    @EventHandler(ignoreCancelled = true, priority = EventPriority.HIGH)
    public void onClickWeapon(InventoryClickEvent event) {
        ItemStack itemStack = event.getCurrentItem();
        if (itemStack == null || !MaterialList.MELEE_WEAPONS.hasMaterial(itemStack.getType()))
            return;

        if (itemStack.getType().name().endsWith("_HOE"))
            return;

        HeroicWeaponType weaponType = HeroicWeaponType.fromPossibleType(itemStack.getType());
        if (weaponType == null)
            return;

        ItemStack cursor = event.getCursor();
        if (cursor == null || !ArmorSetPlugin.getInstance().getApi().isUpgrade(cursor))
            return;

        Player player = (Player) event.getWhoClicked();
        NBTItem test = new NBTItem(cursor);
        if (ArmorSetPlugin.getInstance().getApi().isRainbowUpgrade(cursor) || test.hasKey("armorUpgrade")) {
            player.sendMessage(ArmorSetPlugin.getPrefix("&cYou cannot apply this upgrade on this weapon.", true));
            return;
        }

        ArmorSet armorSet = ArmorSetPlugin.getInstance().getArmorSetRegistry().getByItem(itemStack);
        ArmorSet upgradingSet = null;

        if (armorSet != null && (!ArmorSetPlugin.getInstance().getApi().isArmorSetUpgrade(cursor) || (upgradingSet = ArmorSetPlugin.getInstance().getArmorSetRegistry().getByItem(cursor)) != armorSet)) {
            player.sendMessage(ArmorSetPlugin.getPrefix("&cYou cannot apply this upgrade on this weapon.", true));
            return;
        }

        boolean cancel = false;

        if (RandomUtil.getChance(ArmorSetPlugin.getInstance().getApi().getChance(cursor))) {
            if (upgradingSet != null && ArmorSetPlugin.getInstance().getApi().isArmorSetUpgrade(cursor)) {
                cancel = true;
                HeroicArmorColor armorColor = ArmorSetPlugin.getInstance().getApi().getArmorColor(itemStack);
                ItemMeta itemMeta = itemStack.getItemMeta();
                List<String> lore = itemMeta.getLore();
                lore.add(armorColor.getChatColor() + "This weapon is stronger than diamond.");
                itemMeta.setLore(lore);
                itemStack.setItemMeta(itemMeta);
                player.playSound(player.getLocation(), Sound.NOTE_PLING, 0.7F, 1.0F);
            } else if (ArmorSetPlugin.getInstance().getApi().isNormalUpgrade(cursor)) {
                cancel = true;
                HeroicArmorColor armorColor = ArmorSetPlugin.getInstance().getApi().getArmorColor(itemStack);
                ItemMeta itemMeta = itemStack.getItemMeta();
                List<String> lore = itemMeta.getLore();
                lore.add(armorColor.getChatColor() + "This weapon is stronger than diamond.");
                itemMeta.setLore(lore);
                itemStack.setItemMeta(itemMeta);
                player.playSound(player.getLocation(), Sound.NOTE_PLING, 0.7F, 1.0F);
            }
        } else {
            event.setCancelled(true);
            if (cursor.getAmount() > 1) {
                cursor.setAmount(cursor.getAmount() - 1);
                player.setItemOnCursor(cursor);
            } else {
                player.setItemOnCursor(null);
            }
            player.updateInventory();
            player.sendMessage(ArmorSetPlugin.getPrefix("&cThis &6&lHeroic Upgrade &7crystal was destroyed while attempting to upgrade your armor.", true));
            player.playSound(player.getLocation(), Sound.NOTE_BASS, 1.0F, 1.0F);
        }

        if (cancel) {
            event.setCancelled(true);
            NBTItem item = new NBTItem(itemStack);
            item.setBoolean("heroic", true);

            event.getClickedInventory().setItem(event.getSlot(), item.getItem());
            if (cursor.getAmount() > 1) {
                cursor.setAmount(cursor.getAmount() - 1);
                player.setItemOnCursor(cursor);
            } else {
                player.setItemOnCursor(null);
            }

            player.updateInventory();
        }
    }

    @EventHandler(ignoreCancelled = true, priority = EventPriority.HIGH)
    public void onClickHook(InventoryClickEvent event) {
        ItemStack itemStack = event.getCurrentItem();
        if (itemStack == null || itemStack.getType() != Material.DIAMOND_HOE)
            return;

        HeroicWeaponType weaponType = HeroicWeaponType.fromPossibleType(itemStack.getType());
        if (weaponType == null)
            return;

        if (ArmorSetPlugin.getInstance().getApi().isHeroicHook(itemStack))
            return;

        ItemStack cursor = event.getCursor();
        if (cursor == null || !ArmorSetPlugin.getInstance().getApi().isHookUpgrade(cursor))
            return;

        Player player = (Player) event.getWhoClicked();
        NBTItem test = new NBTItem(cursor);

        if (ArmorSetPlugin.getInstance().getApi().isRainbowUpgrade(cursor) || test.hasKey("armorUpgrade")) {
            player.sendMessage(ArmorSetPlugin.getPrefix("&cYou cannot apply this upgrade on this weapon.", true));
            return;
        }

        ArmorSet armorSet = ArmorSetPlugin.getInstance().getArmorSetRegistry().getByItem(itemStack);
        if (armorSet != null && (!ArmorSetPlugin.getInstance().getApi().isArmorSetUpgrade(cursor) || ArmorSetPlugin.getInstance().getArmorSetRegistry().getByItem(cursor) != armorSet)) {
            player.sendMessage(ArmorSetPlugin.getPrefix("&cYou cannot apply this upgrade on this weapon.", true));
            return;
        }

        boolean cancel = false;
        if (RandomUtil.getChance(ArmorSetPlugin.getInstance().getApi().getChance(cursor))) {
            if (ArmorSetPlugin.getInstance().getApi().isHookUpgrade(cursor)) {
                cancel = true;
                player.playSound(player.getLocation(), Sound.NOTE_PLING, 0.7F, 1.0F);
            }
        } else {
            event.setCancelled(true);
            if (cursor.getAmount() > 1) {
                cursor.setAmount(cursor.getAmount() - 1);
                player.setItemOnCursor(cursor);
            } else {
                player.setItemOnCursor(null);
            }
            player.updateInventory();
            player.sendMessage(ArmorSetPlugin.getPrefix("&cThis &6&lHeroic Upgrade &7crystal was destroyed while attempting to upgrade your armor.", true));
            player.playSound(player.getLocation(), Sound.NOTE_BASS, 1.0F, 1.0F);
        }

        if (cancel) {
            event.setCancelled(true);
            event.getClickedInventory().setItem(event.getSlot(), ArmorSetPlugin.getInstance().getApi().makeHookHeroic(itemStack));
            if (cursor.getAmount() > 1) {
                cursor.setAmount(cursor.getAmount() - 1);
                player.setItemOnCursor(cursor);
            } else {
                player.setItemOnCursor(null);
            }
            player.updateInventory();
        }
    }
}


/*
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.2.26
 */