package org.infusedpvp.features.types.wildpvp;

import com.massivecraft.factions.FPlayer;
import com.massivecraft.factions.FPlayers;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.LinkedList;
import java.util.List;
import java.util.stream.Collectors;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.DyeColor;
import org.bukkit.Material;
import org.bukkit.SkullType;
import org.bukkit.Sound;
import org.bukkit.Statistic;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.ClickType;
import org.bukkit.inventory.ItemFlag;
import org.bukkit.inventory.ItemStack;
import org.bukkit.metadata.FixedMetadataValue;
import org.bukkit.plugin.Plugin;
import org.bukkit.scheduler.BukkitRunnable;
import org.infusedpvp.commons.cooldown.Cooldown;
import org.infusedpvp.commons.item.ItemBuilder;
import org.infusedpvp.commons.menu.Menu;
import org.infusedpvp.commons.menu.button.Button;
import org.infusedpvp.commons.menu.button.ClickInformation;
import org.infusedpvp.commons.menu.type.chest.ChestMenu;
import org.infusedpvp.commons.runnable.RunnableBuilder;
import org.infusedpvp.commons.utils.StringUtil;
import org.infusedpvp.enchants.util.LocUtil;
import org.infusedpvp.features.Feature;
import org.infusedpvp.features.FeaturesPlugin;
import org.infusedpvp.features.types.wildpvp.data.PvpData;
import org.infusedpvp.modules.utils.FactionUtils;

public class WildPvPFeature extends Feature {
    private final List<PvpData> queue;

    private final Button[] menuButtons;

    private List<FPlayer> top;

    private ItemStack topUnknown;

    public WildPvPFeature() {
        super("WildPvP", "&a&lWildPvP &8➼ &7");
        this.queue = new ArrayList<>(8);
        this.menuButtons = new Button[8];
        for (int i = 0; i < 8; i++) {
            int finalI = i;
            this.menuButtons[i] = new Button(() -> {
                if (finalI + 1 > this.queue.size())
                    return null;
                PvpData pvpData = this.queue.get(finalI);
                if (pvpData == null)
                    return null;
                final Player opponent = pvpData.getPlayer();
                if (!opponent.isOnline())
                    return null;
                List<Entity> nearby = opponent.getNearbyEntities(10.0D, 10.0D, 10.0D).stream().filter(Player.class::isInstance).collect(Collectors.toList());
                int kills = opponent.getStatistic(Statistic.PLAYER_KILLS);
                int deaths = opponent.getStatistic(Statistic.DEATHS);
                return new ItemBuilder(Material.SKULL_ITEM, (byte) SkullType.PLAYER.ordinal()).name("&f&l" + opponent.getName()).owner(opponent.getName()).lore(" ", "&a&lPlayer HP: " + (Math.round(opponent.getHealth() * 2.0D) / 2.0D), " ", "&a&lFaction", " " + pvpData.getFaction().getTag(), " ", "&a&lNearby", " &f" + nearby.size() + " player" + ((nearby.size() == 1) ? "" : "s"), " ", "&a&lKill-Death Ratio",
                        String.format(" &f%.2f (&a%d&7:&c%d&7)", (deaths > 0) ? (kills / deaths) : 0.0D, kills, deaths), " ", "&fLeft-Click &7to accept this Wild PvP request.", "&fRight-Click &7to view their inventory.").flag(ItemFlag.HIDE_ATTRIBUTES);
            }, (player, clickInformation) -> {
                ItemStack itemStack = clickInformation.getButton().getStack();
                if (itemStack == null || itemStack.getType() == Material.AIR)
                    return;
                final Player opponent = Bukkit.getPlayer(StringUtil.strip(itemStack.getItemMeta().getDisplayName()));
                if (opponent == null || !opponent.isOnline())
                    return;
                if (clickInformation.getClickType() == ClickType.LEFT) {
                    if (!LocUtil.isWilderness(opponent.getLocation())) {
                        player.sendMessage(prefix("&cThis player is no longer in a &2Wilderness &cclaim."));
                        return;
                    }
                    PvpData data = getData(opponent);
                    if (data == null) {
                        player.sendMessage(prefix("&cThis request has expired."));
                        return;
                    }
                    if (data.getPlayer().getUniqueId().equals(player.getUniqueId())) {
                        player.sendMessage(prefix("&cYou cannot duel yourself."));
                        return;
                    }
                    if (FactionUtils.isAtleastTruce(player, opponent)) {
                        player.sendMessage(prefix("&cYou cannot duel your allies."));
                        return;
                    }
                    this.queue.remove(data);
                    player.closeInventory();
                    player.teleport(data.getPlayer());
                    player.sendMessage(prefix("You have accepted &c{0}&7's Wild PvP request!", opponent.getName()));
                    opponent.sendMessage(prefix("&c{0} &7has accepted your Wild PvP request!", player.getName()));
                    opponent.playSound(opponent.getLocation(), Sound.LEVEL_UP, 1.0F, 1.0F);
                    player.setMetadata("wildDuel", new FixedMetadataValue(FeaturesPlugin.getInstance(), opponent.getUniqueId()));
                    opponent.setMetadata("wildDuel", new FixedMetadataValue(FeaturesPlugin.getInstance(), player.getUniqueId()));
                    new BukkitRunnable() {
                        int count = 7;

                        public void run() {
                            if (!opponent.isOnline()) {
                                player.removeMetadata("wildDuel", FeaturesPlugin.getInstance());
                                player.sendMessage(WildPvPFeature.this.prefix("Your opponent has left the game so the countdown was cancelled."));
                                cancel();
                                return;
                            }
                            if (!player.isOnline()) {
                                opponent.removeMetadata("wildDuel", FeaturesPlugin.getInstance());
                                opponent.sendMessage(WildPvPFeature.this.prefix("Your opponent has left the game so the countdown was cancelled."));
                                cancel();
                                return;
                            }
                            if (this.count <= 0) {
                                player.removeMetadata("wildDuel", FeaturesPlugin.getInstance());
                                opponent.removeMetadata("wildDuel", FeaturesPlugin.getInstance());
                                player.playSound(player.getLocation(), Sound.NOTE_PLING, 3.0F, 2.0F);
                                opponent.playSound(opponent.getLocation(), Sound.NOTE_PLING, 3.0F, 2.0F);
                                player.sendMessage(WildPvPFeature.this.prefix("Immunity is now gone! Fight!"));
                                opponent.sendMessage(WildPvPFeature.this.prefix("Immunity is now gone! Fight!"));
                                cancel();
                                return;
                            }
                            player.playSound(player.getLocation(), Sound.NOTE_PLING, 1.0F, 1.0F);
                            opponent.playSound(opponent.getLocation(), Sound.NOTE_PLING, 1.0F, 1.0F);
                            player.sendMessage(WildPvPFeature.this.prefix("Immunity will be lost in {0} second{1}.", this.count, (this.count == 1) ? "" : "s"));
                            opponent.sendMessage(WildPvPFeature.this.prefix("Immunity will be lost in {0} seconds{1}.", this.count, (this.count-- == 1) ? "" : "s"));
                        }
                    }.runTaskTimer(FeaturesPlugin.getInstance(), 10L, 20L);
                } else if (clickInformation.getClickType() == ClickType.RIGHT) {
                    ChestMenu chestMenu = new ChestMenu(opponent.getName() + "'s Inventory", 6, (menuw, plyr) -> openPvpQueue(plyr));
                    for (int j = 0; j < (opponent.getInventory().getContents()).length; j++) {
                        int finalJ = j;
                        chestMenu.setButton(j, new Button(() -> opponent.getInventory().getItem(finalJ), null));
                    }
                    chestMenu.setButton(47, new Button(() -> opponent.getInventory().getHelmet(), null));
                    chestMenu.setButton(48, new Button(() -> opponent.getInventory().getChestplate(), null));
                    chestMenu.setButton(50, new Button(() -> opponent.getInventory().getLeggings(), null));
                    chestMenu.setButton(51, new Button(() -> opponent.getInventory().getBoots(), null));
                    chestMenu.setButton(45, new Button(new ItemBuilder(Material.BARRIER).name("&c&lGo Back").lore(ChatColor.GRAY + "Click here to return"), (plyr, clickInfo) -> openPvpQueue(plyr)));
                    chestMenu.setRefresh(true);
                    chestMenu.show(player);
                }
            });
        }
    }

    public void onEnable() {
        this.top = new LinkedList<>();
        this.topUnknown = new ItemBuilder(Material.SKULL_ITEM, (byte) SkullType.PLAYER.ordinal()).name("&f&l???").texture("eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvYmFkYzA0OGE3Y2U3OGY3ZGFkNzJhMDdkYTI3ZDg1YzA5MTY4ODFlNTUyMmVlZWQxZTNkYWYyMTdhMzhjMWEifX19").flag(ItemFlag.HIDE_ATTRIBUTES);
        FeaturesPlugin.getInstance().getPaperCommandManager().registerCommand(new WildPvpCommand(this));
        registerListener(new WildPvpListener(this));
        RunnableBuilder.bind(() -> {
            Iterator<PvpData> it = this.queue.iterator();
            while (it.hasNext()) {
                PvpData pvpData = it.next();
                if (!pvpData.getPlayer().isOnline()) {
                    it.remove();
                    continue;
                }
                Cooldown cooldown = pvpData.getExpiry();
                if (!cooldown.isOver())
                    continue;
                it.remove();
                pvpData.getPlayer().sendMessage(prefix("&cYour Wild PvP request has expired because no one has accepted it."));
            }
        }).runAsyncTimer(100L, 100L);
    }

    public void openPvpQueue(Player player) {
        ChestMenu chestMenu = new ChestMenu("Wild PvP Queue", 1);
        chestMenu.setButton(8, new Button(() -> {
            ItemBuilder itemBuilder = new ItemBuilder(Material.STAINED_GLASS_PANE);
            PvpData pvpData = getData(player);
            if (pvpData == null) {
                itemBuilder.name("&a&lEnter Wild PvP Queue").durability(DyeColor.GREEN.getWoolData()).lore(" ", "&fClick to create a &nWild PvP", "&fmatch at your current location.");
            } else {
                itemBuilder.name("&c&lLeave Wild PvP Queue").durability(DyeColor.RED.getWoolData()).lore(" ", "&fClick to leave the &nWild PvP", "&fmatch queue.");
            }
            itemBuilder.lore(" ", "&a&lWhat is Wild PvP?", "&fWild PvP is when a player or", "&fplayers fight inside Wilderness", "&fchunks (unclaimed land) to", "&fensure the most fair fight.", " ", "&fOnce an opponent accepts your Wild PvP", "&fmatch, they will be teleported to your", "&flocation and you will each receive", "&f7 seconds of immunity - then, you fight!", " ");
            return itemBuilder.flag(ItemFlag.HIDE_ATTRIBUTES);
        }, (plyer, clickInformation) -> {
            if (clickInformation.getClickType() != ClickType.LEFT)
                return;
            if (!LocUtil.isWilderness(player.getLocation())) {
                player.sendMessage(prefix("&cYou must be standing in a &2Wilderness &cclaim to join the queue."));
                return;
            }
            if (removeData(player)) {
                player.sendMessage(prefix("You've left the queue."));
                player.playSound(player.getLocation(), Sound.NOTE_BASS, 1.0F, 1.0F);
            } else {
                if (this.queue.size() >= 8) {
                    player.sendMessage(prefix("The queue is currently full. Please try again soon."));
                    return;
                }
                player.sendMessage(prefix("You've entered the queue."));
                player.playSound(player.getLocation(), Sound.NOTE_PLING, 1.0F, 1.0F);
                this.queue.add(new PvpData(player));
            }
            chestMenu.buildInventory(player);
            player.updateInventory();
        }));
        for (int i = 0; i < 8; i++)
            chestMenu.setButton(i, this.menuButtons[i]);
        chestMenu.setRefresh(true);
        chestMenu.show(player);
    }

    public void openTopMenu(Player player) {
        ChestMenu chestMenu = new ChestMenu("&8&lTOP &8&l&n16&r &8&lPLAYERS", 5);
        for (int k = 0; k < 9; k++)
            chestMenu.setButton(k, Button.PLACEHOLDER);
        chestMenu.setButton(18, Button.PLACEHOLDER);
        chestMenu.setButton(26, Button.PLACEHOLDER);
        for (int j = 27; j < 45; j++)
            chestMenu.setButton(j, Button.PLACEHOLDER);
        for (int i = 0; i < 16; i++) {
            int finalI = i;
            chestMenu.addButton(new Button(() -> {
                if (finalI + 1 >= this.top.size())
                    return this.topUnknown;
                FPlayer topPlayer = this.top.get(finalI);
                int kills = topPlayer.getKills();
                int deaths = topPlayer.getDeaths();
                return new ItemBuilder(Material.SKULL_ITEM, (byte) SkullType.PLAYER.ordinal()).name("&f&l" + topPlayer.getName() + " &7(#" + (finalI + 1) + ")").owner(topPlayer.getName()).lore(" ", "&a&lFaction", " " + (!topPlayer.hasFaction() ? "None" : topPlayer.getFaction().getTag()), " ", "&a&lKill-Death Ratio", String.format(" &f%.2f (&a%d&7:&c%d&7)", (deaths > 0) ? (kills / deaths) : 0.0D, kills, deaths), " ").flag(ItemFlag.HIDE_ATTRIBUTES);
            }));
        }
        chestMenu.setButton(40, new Button(() -> {
            FPlayer fPlayer = FPlayers.getInstance().getByPlayer(player);
            int kills = fPlayer.getKills();
            int deaths = fPlayer.getDeaths();
            int index = this.top.indexOf(fPlayer);
            return new ItemBuilder(Material.SKULL_ITEM, (byte) SkullType.PLAYER.ordinal()).name("&f&l" + player.getName() + ((index == -1) ? " &7(N/A)" : (" &7(" + (index + 1) + ")"))).owner(player.getName()).lore(" ", "&a&lFaction", " " + (!fPlayer.hasFaction() ? "None" : fPlayer.getFaction().getTag()), " ", "&a&lKill-Death Ratio", String.format(" &f%.2f (&a%d&7:&c%d&7)", (deaths > 0) ? (kills / deaths) : 0.0D, kills, deaths), " ").flag(ItemFlag.HIDE_ATTRIBUTES);
        }));
        chestMenu.buildInventory();
        chestMenu.show(player);
    }

    public PvpData getData(Player player) {
        return this.queue.stream()
                .filter(pvpData -> pvpData.getPlayer().getUniqueId().equals(player.getUniqueId()))
                .findFirst()
                .orElse(null);
    }

    public boolean removeData(Player player) {
        PvpData pvpData = getData(player);
        if (pvpData == null)
            return false;
        return this.queue.remove(pvpData);
    }
}


