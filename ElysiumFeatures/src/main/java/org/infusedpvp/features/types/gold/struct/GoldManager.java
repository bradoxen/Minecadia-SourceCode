package org.infusedpvp.features.types.gold.struct;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.List;
import java.util.TimeZone;
import java.util.concurrent.TimeUnit;

import org.bukkit.DyeColor;
import org.bukkit.Material;
import org.bukkit.SkullType;
import org.bukkit.Sound;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.infusedpvp.commons.item.ItemBuilder;
import org.infusedpvp.commons.menu.Menu;
import org.infusedpvp.commons.menu.button.Button;
import org.infusedpvp.commons.menu.button.ClickInformation;
import org.infusedpvp.commons.menu.type.chest.ChestMenu;
import org.infusedpvp.commons.menu.type.paginated.PaginatedMenu;
import org.infusedpvp.features.types.adminitems.util.ItemSerializer;
import org.infusedpvp.features.types.gold.GoldShopFeature;
import org.infusedpvp.lootmanager.LootManagerPlugin;
import org.infusedpvp.lootmanager.struct.Reward;
import org.infusedpvp.modules.ModulesPlugin;
import org.infusedpvp.modules.profiles.Profile;

public class GoldManager {
    private GoldShopFeature feature;

    public void setFeature(GoldShopFeature feature) {
        this.feature = feature;
    }

    public void setFormat(SimpleDateFormat format) {
        this.format = format;
    }

    public void setDeal(LimitedTimeDeal deal) {
        this.deal = deal;
    }

    public GoldShopFeature getFeature() {
        return this.feature;
    }

    private SimpleDateFormat format = new SimpleDateFormat("MM/dd/yyyy");

    private LimitedTimeDeal deal;

    public SimpleDateFormat getFormat() {
        return this.format;
    }

    public LimitedTimeDeal getDeal() {
        return this.deal;
    }

    public GoldManager(GoldShopFeature feature) {
        this.feature = feature;
        this.format.setTimeZone(TimeZone.getTimeZone("EST"));
    }

    public void redeemDailyGold(Player player) {
        Profile profile = ModulesPlugin.getInstance().getProfileManager().getProfile(player.getUniqueId());
        if (!canRedeem(player)) {
            player.sendMessage(this.feature.prefix("&cSorry, you have redeemed your free gold for today."));
            return;
        }
        profile.setLastGoldRedeem(System.currentTimeMillis());
        int amount = getDailyAmount(player);
        profile.setGold(profile.getGold() + amount);
        player.sendMessage(this.feature.prefix("You have redeemed your free &3&l" + amount + "⛃ &7for today."));
        player.playSound(player.getLocation(), Sound.LEVEL_UP, 1.0F, 1.0F);
        profile.setGoldStreak(profile.getGoldStreak() + 1);
    }

    public int getDailyAmount(Player player) {
        Profile profile = ModulesPlugin.getInstance().getProfileManager().getProfile(player.getUniqueId());
        int streak = profile.getGoldStreak();
        return Math.min(streak * 5 + 5, 50);
    }

    public boolean canRedeem(Player player) {
        Profile profile = ModulesPlugin.getInstance().getProfileManager().getProfile(player.getUniqueId());
        return (profile.getLastGoldRedeem() + TimeUnit.DAYS.toMillis(1L) <= System.currentTimeMillis());
    }

    public String formatLastClaimed(Player player) {
        Profile profile = ModulesPlugin.getInstance().getProfileManager().getProfile(player.getUniqueId());
        SimpleDateFormat format = new SimpleDateFormat("MM/dd/yyyy, hh:mm aa");
        format.setTimeZone(TimeZone.getTimeZone("EST"));
        return format.format(profile.getLastGoldRedeem());
    }

    public void buildGoldMainMenu(Player player) {
        Profile profile = ModulesPlugin.getInstance().getProfileManager().getProfile(player.getUniqueId());
        ChestMenu mainMenu = new ChestMenu("Select a Category", 5);
        mainMenu.fillSides(Button.PLACEHOLDER);
        mainMenu.setButton(2, new ItemBuilder(Material.STAINED_GLASS_PANE).durability(DyeColor.ORANGE.getWoolData()).name("&e&lGold Tips").lore("", "&fGold can be obtained through simply playing", "&fthe server or through the online store. Below", "&fare ways in which you can obtain gold ingame:", "", "&f • Bosses &7(/bosses)", "&f • Crates &7(/crates)", "&f • Conquest &7(/conquest)", "&f • Events &7(/events)", "&f • Lootbags &7(/lootbags)", "&f • Challenges &7(/challenges)", "&f • Quest Scrolls &7(/questscrolls)", "", "&cOne gold is received, it cannot be traded.", "&cOnce gold is spent, it cannot be refunded.", ""));
        mainMenu.setButton(4, new Button(new ItemBuilder(Material.SKULL_ITEM, (byte) SkullType.PLAYER.ordinal()).owner(player.getName()).name(player.getDisplayName() + "&6&l's Statistics").lore("", "&bBalance: &3" + profile.getGold() + "⛃", "", "&7Click me to view your purchase history."), (player1, clickInformation) ->
                buildPurchaseHistory(player1)));
        mainMenu.setButton(6, new Button(new ItemBuilder(Material.STAINED_GLASS_PANE).name("&c&lFree Daily Gold").durability(this.feature.getManager().canRedeem(player) ? DyeColor.GREEN.getWoolData() : DyeColor.RED.getWoolData()).lore("", "&7Click me for a free &3&l" + getDailyAmount(player) + "⛃ &7for", "&7logging in on the day of " + this.format.format(System.currentTimeMillis()) + ".", "&7Reach a high streak for more gold (and rewards)!", "", "&7Last Claim: &f" + formatLastClaimed(player), "&7Claim Streak: &a" + profile.getGoldStreak(), "", canRedeem(player) ? "&a&lCLAIM" : "&c&lCLAIMED"), (player1, clickInformation) -> {
            redeemDailyGold(player1);
            buildGoldMainMenu(player1);
        }));
        for (GoldShopCategory category : GoldShopCategory.values()) {
            mainMenu.setButton(category.getSlot(), new Button(category.buildDisplayStack(), (player1, clickInformation) -> {
                ChestMenu categoryMenu = new ChestMenu("Select a Package", 6);
                categoryMenu.fillSides(Button.PLACEHOLDER);
                categoryMenu.setButton(49, new Button(new ItemBuilder(Material.ARROW).name("&bGo Back").lore("&7Go back to select", "&7a new category."), (player2, clickInformation1) ->
                        mainMenu.show(player2)));
                for (Reward reward : LootManagerPlugin.getInstance().getLootTableManager().findLootTable(category.getName()).getActiveTable().getRewards()) {
                    if (category == GoldShopCategory.DAILY_DEALS) {
                        doButtonLogic(this.deal.getRewards().get(0), categoryMenu, 22, 0);
                        doButtonLogic(this.deal.getRewards().get(1), categoryMenu, 30, 1);
                        doButtonLogic(this.deal.getRewards().get(2), categoryMenu, 32, 2);
                        categoryMenu.buildInventory();
                        categoryMenu.show(player1);
                        return;
                    }
                    categoryMenu.addButton(new Button(new ItemBuilder(reward.getItemStack()).lore("&6&lPRICE &f" + reward.getCost() + "⛃", "&6&lCLICK TO PURCHASE"), (player2, clickInformation1) -> {
                        if (profile.getGold() < reward.getCost()) {
                            player2.sendMessage(this.feature.prefix("&cYou only have &3{0}⛃&c. You need &3{1}⛃&c more to buy this package.", profile.getGold(), reward.getCost() - profile.getGold()));
                            return;
                        }
                        ChestMenu confirmationMenu = new ChestMenu("Are you sure?", 3);
                        confirmationMenu.setButton(10, new Button(new ItemBuilder(Material.EMERALD_BLOCK).name("&a[Click to Accept]").lore("", "&7Click me to accept this transaction.", ""), (player3, clickInformation2) -> {
                            player3.sendMessage(this.feature.prefix("Your transaction is being processed..."));
                            player3.sendMessage(this.feature.prefix("Your transaction has been processed and your package has been delivered!"));
                            profile.setGold(profile.getGold() - reward.getCost());
                            reward.handleGive(player3);
                            saveGoldPurchase(player3, reward.getItemStack(), reward.getCost());
                            categoryMenu.show(player3);
                        }));
                        confirmationMenu.setButton(13, new Button(new ItemBuilder(reward.getItemStack()).lore("&6&lPrice: &f" + reward.getCost() + "⛃", "&6&lCLICK TO PURCHASE")));
                        confirmationMenu.setButton(16, new Button(new ItemBuilder(Material.REDSTONE_BLOCK).name("&c[Click to Decline]").lore("", "&7Click me to decline this transaction.", ""), (player3, clickInformation2) ->
                                categoryMenu.show(player3)));
                        confirmationMenu.buildInventory();
                        confirmationMenu.show(player2);
                    }));
                }
                categoryMenu.setRefresh(true);
                categoryMenu.buildInventory();
                categoryMenu.show(player1);
            }));
        }
        mainMenu.setRefresh(true);
        mainMenu.buildInventory();
        mainMenu.show(player);
    }

    public void doButtonLogic(Reward reward, Menu categoryMenu, int slot, int index) {
        categoryMenu.setButton(slot, new Button(new ItemBuilder(reward.getItemStack()).lore("&6&lPRICE &f&m" + reward.getCost() + "&f " + this.deal.getCost(index) + "⛃", "&6&lCLICK TO PURCHASE"), (player2, clickInformation1) -> {
            Profile profile = ModulesPlugin.getInstance().getProfileManager().getProfile(player2.getUniqueId());
            if (profile.getGold() < reward.getCost()) {
                player2.sendMessage(this.feature.prefix("&cYou only have &3{0}⛃&c. You need &3{1}⛃&c more to buy this package.", profile.getGold(), this.deal.getCost(index) - profile.getGold()));
                return;
            }
            ChestMenu confirmationMenu = new ChestMenu("Are you sure?", 3);
            confirmationMenu.setButton(10, new Button(new ItemBuilder(Material.EMERALD_BLOCK).name("&a[Click to Accept]").lore("", "&7Click me to accept this transaction.", ""), (player3, clickInformation2) -> {
                player3.sendMessage(this.feature.prefix("Your transaction is being processed..."));
                profile.setGold(profile.getGold() - this.deal.getCost(index));
                player3.sendMessage(this.feature.prefix("Your transaction has been processed and your package has been delivered!"));
                reward.handleGive(player3);
                saveGoldPurchase(player3, reward.getItemStack(), reward.getCost());
                categoryMenu.show(player3);
            }));
            confirmationMenu.setButton(13, new Button(new ItemBuilder(reward.getItemStack()).lore("&6&lPRICE &f&m" + reward.getCost() + "&f " + this.deal.getCost(index) + "⛃", "&6&lCLICK TO PURCHASE")));
            confirmationMenu.setButton(16, new Button(new ItemBuilder(Material.REDSTONE_BLOCK).name("&c[Click to Decline]").lore("", "&7Click me to decline this transaction.", ""), (player3, clickInformation2) ->
                    categoryMenu.show(player3)));
            confirmationMenu.buildInventory();
            confirmationMenu.show(player2);
        }));
    }

    public void buildPurchaseHistory(Player player) {
        PaginatedMenu mainMenu = new PaginatedMenu("Purchase History", 6, 28);
        mainMenu.fillSides(Button.PLACEHOLDER);
        for (ItemStack itemStack : getPlayerPurchases(player))
            mainMenu.addButton(new Button(itemStack));
        mainMenu.setRefresh(true);
        mainMenu.buildInventory();
        mainMenu.show(player);
    }

    public void saveGoldPurchase(Player player, ItemStack itemStack, int cost) {
        GoldFile goldFile = this.feature.getGoldFile();
        YamlConfiguration yamlConfiguration = goldFile.getConfig();
        String uuid = player.getUniqueId().toString();
        String itemStackString = ItemSerializer.write(itemStack);
        String path = "purchases." + uuid;
        if (!yamlConfiguration.contains(path))
            yamlConfiguration.createSection(path);
        List<String> purchases = yamlConfiguration.getStringList(path);
        String purchaseEntry = itemStackString + " " + cost + " " + System.currentTimeMillis();
        purchases.add(purchaseEntry);
        yamlConfiguration.set(path, purchases);
        goldFile.save();
    }

    public List<ItemStack> getPlayerPurchases(Player player) {
        GoldFile goldFile = this.feature.getGoldFile();
        YamlConfiguration yamlConfiguration = goldFile.getConfig();
        String uuid = player.getUniqueId().toString();
        String path = "purchases." + uuid;
        if (!yamlConfiguration.contains(path))
            return Collections.emptyList();
        List<String> purchases = yamlConfiguration.getStringList(path);
        List<ItemStack> itemStacks = new ArrayList<>();
        for (String purchase : purchases) {
            String[] parts = purchase.split(" ");
            if (parts.length > 1) {
                String itemStackString = parts[0];
                ItemStack itemStack = ItemSerializer.read(itemStackString)[0];
                ItemBuilder itemBuilder = new ItemBuilder(itemStack);
                itemBuilder.lore("", "&6Information:", "&6 • &fPrice: &3⛃" + parts[1], "&6 • &fPurchased On: &e" +

                        convertMillisToDate(Long.parseLong(parts[2])), "", "&cThis gold purchase is non refundable!");
                itemStacks.add(itemBuilder);
            }
        }
        return itemStacks;
    }

    public static String convertMillisToDate(long millis) {
        Date date = new Date(millis);
        SimpleDateFormat dateFormat = new SimpleDateFormat("MM/dd/yyyy HH:mm:ss");
        dateFormat.setTimeZone(TimeZone.getTimeZone("EST"));
        return dateFormat.format(date);
    }
}


