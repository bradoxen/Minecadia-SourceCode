package org.infusedpvp.factionextras.feature.printer.struct;

import lombok.Getter;
import lombok.Setter;
import net.brcdev.shopgui.ShopGuiPlusApi;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.scheduler.BukkitRunnable;
import org.infusedpvp.commons.CommonsPlugin;
import org.infusedpvp.factionextras.FactionExtras;
import org.infusedpvp.factionextras.feature.printer.PrinterFeature;
import org.infusedpvp.factionextras.feature.printer.event.PlayerPrinterChargeEvent;
import org.jetbrains.annotations.NotNull;

import java.math.BigDecimal;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
@Getter
public class PlayerPrinterInfo {
    private final double exitThreshold;
    private final UUID playerUUID;
    private final Player player;
    private final Map<MaterialInfo, Double> cachedPrices;
    private final Map<MaterialInfo, BlockRecord> printedBlocks;
    private final Set<MaterialInfo> deniedPlacements;
    private final Set<Location> placedBlocks;
    private final ItemStack[] inventory;
    private final ItemStack[] armor;
    private final boolean wasCreative;
    private final PrinterFeature printerFeature;
    private int blocksPlaced;
    private BigDecimal moneySpent;
    private final int secondsPrinting;

    public PlayerPrinterInfo(Player player, boolean wasCreative, double exitThreshold, PrinterFeature printerFeature) {
        this.blocksPlaced = 0;
        this.moneySpent = BigDecimal.ZERO;
        this.playerUUID = player.getUniqueId();
        this.player = player;
        this.exitThreshold = exitThreshold;
        this.secondsPrinting = 0;
        this.wasCreative = wasCreative;
        this.inventory = player.getInventory().getContents();
        this.armor = player.getInventory().getArmorContents();
        this.printerFeature = printerFeature;
        this.deniedPlacements = new HashSet<>();
        this.placedBlocks = new HashSet<>();
        this.printedBlocks = new ConcurrentHashMap<>();
        this.cachedPrices = new ConcurrentHashMap<>();
    }

    public void addCachedPrice(MaterialInfo materialInfo, Double dub) {
        this.cachedPrices.put(materialInfo, dub);
    }

    public void finalExit() {
        (new BukkitRunnable() {
            public void run() {
                if (PlayerPrinterInfo.this.printedBlocks.size() == 0)
                    return;
                player.sendMessage(printerFeature.prefix("&7You have left printer mode."));
            }
        }).runTaskAsynchronously(FactionExtras.getInstance());
    }

    public boolean placeBlock(Block block, ItemStack itemStack, double priceOverride) {
        double price;
        MaterialInfo materialInfo = MaterialInfo.fromStack(itemStack);
        if (this.deniedPlacements.contains(materialInfo)) {
            this.printerFeature.prefix("&cYou may not place that block while in printer mode.");
            return false;
        }
        if (priceOverride == -1.0D) {
            if (this.cachedPrices.containsKey(materialInfo)) {
                price = this.cachedPrices.get(materialInfo);
            } else {
                price = ShopGuiPlusApi.getItemStackPriceBuy(itemStack);
            }
            if (price == -1.0D) {
                player.sendMessage(printerFeature.prefix("&cYou may not place that block while in printer mode."));
                this.deniedPlacements.add(materialInfo);
                return false;
            }
        } else {
            price = priceOverride;
        }
        this.cachedPrices.put(materialInfo, price);
        PlayerPrinterChargeEvent event = new PlayerPrinterChargeEvent(this.player, price);
        Bukkit.getPluginManager().callEvent(event);
        if (event.isCancelled())
            return false;
        if (!CommonsPlugin.getInstance().getEconomy().has(this.player, event.getAmountCharged())) {
            player.sendMessage(printerFeature.prefix("&cYou don't have enough money to place this block."));
            return false;
        }
        if (event.getAmountCharged() > 0.0D)
            CommonsPlugin.getInstance().getEconomy().withdrawPlayer(this.player, event.getAmountCharged());
        BlockRecord record = this.printedBlocks.computeIfAbsent(materialInfo, k -> new BlockRecord());
        record.setPrinted(record.getPrinted() + 1);
        record.setPaid(record.getPaid() + event.getAmountCharged());
        this.moneySpent = this.moneySpent.add(BigDecimal.valueOf(event.getAmountCharged()));
        this.blocksPlaced++;
        this.placedBlocks.add(block.getLocation());
        if (CommonsPlugin.getInstance().getEconomy().getBalance(this.player) <= this.exitThreshold) {
            player.sendMessage(printerFeature.prefix("&cYou have run out of money to stay in printer mode."));
            this.printerFeature.getManager().printerDisable(this.player);
        }
        return true;
    }

    @Getter
    @Setter
    public static class BlockRecord implements Comparable<BlockRecord> {
        private int printed;

        private double paid;


        public int compareTo(@NotNull BlockRecord o) {
            return Integer.compare(o.printed, this.printed);
        }
    }
}
