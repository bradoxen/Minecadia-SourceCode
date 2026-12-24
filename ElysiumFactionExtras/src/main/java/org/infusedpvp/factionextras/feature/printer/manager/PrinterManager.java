package org.infusedpvp.factionextras.feature.printer.manager;

import com.comphenix.protocol.PacketType;
import com.comphenix.protocol.ProtocolLibrary;
import com.comphenix.protocol.ProtocolManager;
import com.comphenix.protocol.events.ListenerPriority;
import com.comphenix.protocol.events.PacketAdapter;
import com.comphenix.protocol.events.PacketEvent;
import com.massivecraft.factions.Board;
import com.massivecraft.factions.FLocation;
import com.massivecraft.factions.FPlayers;
import com.massivecraft.factions.struct.Role;
import lombok.Getter;
import lombok.Setter;
import net.brcdev.shopgui.ShopGuiPlusApi;
import org.bukkit.Bukkit;
import org.bukkit.GameMode;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.metadata.FixedMetadataValue;
import org.infusedpvp.commons.CommonsPlugin;
import org.infusedpvp.commons.runnable.RunnableBuilder;
import org.infusedpvp.factionextras.FactionExtras;
import org.infusedpvp.factionextras.feature.printer.PrinterFeature;
import org.infusedpvp.factionextras.feature.printer.event.PlayerPrinterEnterEvent;
import org.infusedpvp.factionextras.feature.printer.event.PlayerPrinterExitEvent;
import org.infusedpvp.factionextras.feature.printer.struct.MaterialInfo;
import org.infusedpvp.factionextras.feature.printer.struct.PlayerPrinterInfo;
import org.infusedpvp.factionextras.util.Wait;
import org.infusedpvp.factionextras.util.nms.NMS;
import org.infusedpvp.factionextras.util.nms.packets.*;
import org.infusedpvp.factionextras.util.nms.struct.Position;
import org.infusedpvp.modules.utils.FactionUtils;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

@Getter
@Setter
public class PrinterManager {

    private Map<UUID, PlayerPrinterInfo> info;
    private PacketAdapter packetAdapter;
    private double exitThreshold = 5000;
    private ProtocolManager protocolManager;
    private boolean allowBreaking;
    private Map<Player, Integer> fallMap;
    private Map<MaterialInfo, Double> override;
    private Set<UUID> noDrops;
    private PrinterFeature feature;
    private List<String> blacklistedKeyWords;

    public PrinterManager(PrinterFeature feature) {
        this.feature = feature;
    }

    public void disable() {
        Collection<PlayerPrinterInfo> values = new HashSet<>(this.info.values());
        values.forEach(z -> serverPrinterDisable(z.getPlayer()));
    }

    public void onEnable() {
        this.noDrops = new HashSet<>();
        this.override = new ConcurrentHashMap<>();
        this.fallMap = new HashMap<>();
        this.info = new ConcurrentHashMap<>();
        this.allowBreaking = true;
        this.blacklistedKeyWords = new ArrayList<>();
        blacklistedKeyWords.addAll(this.feature.getFile().getStringList("feature.blacklistedKeyWords"));
        ProtocolLibrary.getProtocolManager().addPacketListener(new PacketAdapter(FactionExtras.getInstance(), ListenerPriority.HIGHEST, Arrays.asList(PacketType.Play.Client.SET_CREATIVE_SLOT, PacketType.Play.Client.ENCHANT_ITEM, PacketType.Play.Client.UPDATE_SIGN, PacketType.Play.Client.BLOCK_PLACE, PacketType.Play.Client.WINDOW_CLICK, PacketType.Play.Client.USE_ENTITY)) {
            public void onPacketReceiving(PacketEvent event) {
                double price;
                if (!isInPrinter(event.getPlayer()))
                    return;
                if (event.getPacketType() == PacketType.Play.Client.USE_ENTITY && isInPrinter(event.getPlayer())) {
                    NMSPacket nmsPacket = NMS.getTheNMS().wrapPacket(event.getPacket().getHandle());
                    Wait.wait(() -> {
                        Entity interactedEntity = ((NMSInUseEntity) nmsPacket).getInteractedEntity(event.getPlayer().getWorld());
                        if (interactedEntity == null)
                            return;
                        if (!(interactedEntity instanceof Player))
                            return;
                        Player interactedPlayer = (Player) interactedEntity;
                        if (isInPrinter(interactedPlayer) && FPlayers.getInstance().getByPlayer(interactedPlayer).getRole().isAtLeast(Role.RECRUIT))
                            printerDisable(interactedPlayer);
                    });
                    return;
                }
                if (event.getPlayer() == null)
                    return;
                if (event.getPacketType() == PacketType.Play.Client.BLOCK_PLACE && isInPrinter(event.getPlayer())) {
                    NMSInBlockPlace blockPlacePacket = (NMSInBlockPlace) NMS.getTheNMS().wrapPacket(event.getPacket().getHandle());
                    ItemStack stack = blockPlacePacket.getItemStack(event.getPlayer());
                    if (stack == null)
                        return;
                    if (stack.hasItemMeta() && !stack.getType().toString().contains("BANNER")) {
                        event.setCancelled(true);
                        event.getPlayer().getInventory().clear();
                        event.getPlayer().updateInventory();
                        Position position = blockPlacePacket.getPosition();
                        NMS.getTheNMS().getWorld(event.getPlayer().getWorld()).refreshBlockAt(event.getPlayer(), position.shift(blockPlacePacket.getFace()));
                        event.getPlayer().sendMessage(feature.prefix("&cYou cannot place this item."));
                    }
                    return;
                }
                if (event.getPacketType() == PacketType.Play.Client.ENCHANT_ITEM || event.getPacketType() == PacketType.Play.Client.UPDATE_SIGN) {
                    event.setCancelled(true);
                    event.getPlayer().sendMessage(feature.prefix("&cYou cannot use this item."));
                    return;
                }
                if (event.getPacketType() == PacketType.Play.Client.WINDOW_CLICK) {
                    NMSInWindowClick nMSInWindowClick = (NMSInWindowClick) NMS.getTheNMS().wrapPacket(event.getPacket().getHandle());
                    if (nMSInWindowClick.getSlot() >= 0 && nMSInWindowClick.getSlot() <= 35 && isInPrinter(event.getPlayer())) {
                        event.getPlayer().sendMessage(feature.prefix("&cYou can only use your hotbar for printer."));
                        event.setCancelled(true);
                        try {
                            event.getPlayer().updateInventory();
                        } catch (ArrayIndexOutOfBoundsException arrayIndexOutOfBoundsException) {
                        }
                        return;
                    }
                    return;
                }
                Player player = event.getPlayer();
                Object packetPlayInSetCreativeSlot = event.getPacket().getHandle();
                NMSInSetCreativeSlot packet = (NMSInSetCreativeSlot) NMS.getTheNMS().wrapPacket(packetPlayInSetCreativeSlot);
                ItemStack itemStack = packet.getItemStack();
                if (itemStack == null) {
                    event.setCancelled(true);
                    return;
                }
                if (itemStack.getType() == Material.AIR) {
                    event.setCancelled(true);
                    return;
                }
                if (itemStack.hasItemMeta() && !itemStack.getType().toString().contains("BANNER")) {
                    player.sendMessage(feature.prefix("&cYou cannot use that item."));
                    event.setCancelled(true);
                    return;
                }
                itemStack.setAmount(1);
                int rawSlot = packet.getSlot();
                int slot = convert(rawSlot);
                if (slot < 0 || slot > 8) {
                    player.sendMessage(feature.prefix("&cYou may only use your hotbar for printer."));
                    event.setCancelled(true);
                    if (slot != -1)
                        try {
                            player.getInventory().setItem(slot, null);
                        } catch (ArrayIndexOutOfBoundsException arrayIndexOutOfBoundsException) {
                        }
                    return;
                }
                MaterialInfo materialInfo = MaterialInfo.fromStack(itemStack);
                PlayerPrinterInfo playerPrinterInfo = info.get(player.getUniqueId());
                Map<MaterialInfo, Double> common = playerPrinterInfo.getCachedPrices();
                if (override.containsKey(materialInfo)) {
                    price = (override.get(materialInfo));
                } else if (common.containsKey(materialInfo)) {
                    price = (common.get(materialInfo));
                } else {
                    price = ShopGuiPlusApi.getItemStackPriceBuy(itemStack);
                    playerPrinterInfo.addCachedPrice(materialInfo, price);
                }
                if (price == -1.0D) {
                    player.sendMessage(feature.prefix("&cYou are not allowed to place this in printer."));
                    event.setCancelled(true);
                    player.getInventory().setItem(slot, null);
                } else if (checkBlacklist(itemStack.getType())) {
                    player.sendMessage(feature.prefix("&cYou are not allowed to place this in printer."));
                    event.setCancelled(true);
                    player.getInventory().setItem(slot, null);
                }
            }
        });
        runCheck();
    }

    public boolean checkBlacklist(Material material) {
        for (String string : blacklistedKeyWords) {
            if (material.toString().toLowerCase().contains(string.toLowerCase()))
                return true;
        }
        return false;
    }

    private int convert(int in) {
        if (in == -1)
            return in;
        if (in > 44)
            return in;
        if (in >= 36)
            return in - 36;
        if (in < 9)
            switch (in) {
                case 5:
                    return 39;
                case 6:
                    return 38;
                case 7:
                    return 37;
                case 8:
                    return 36;
            }
        return in;
    }

    public boolean isInPrinter(Player player) {
        return this.info.containsKey(player.getUniqueId());
    }

    public boolean canUsePrinterThere(Player player, Location location) {
        return (Board.getInstance().getFactionAt(new FLocation(location)).equals(FPlayers.getInstance().getByPlayer(player).getFaction()) && FPlayers.getInstance().getByPlayer(player).hasFaction());
    }

    public void printerEnable(Player player) {
        PlayerPrinterEnterEvent event = new PlayerPrinterEnterEvent(player);
        Bukkit.getPluginManager().callEvent(event);
        if (event.isCancelled())
            return;
        boolean was = false;
        if (player.getGameMode() == GameMode.SPECTATOR) {
            player.sendMessage(feature.prefix("&cYou may not use this in spectator mode."));
            return;
        }
        if (player.getGameMode() == GameMode.CREATIVE)
            was = true;
        if (CommonsPlugin.getInstance().getEconomy().getBalance(player) < this.exitThreshold) {
            player.sendMessage(feature.prefix("&cYou do not have enough money to enter printer mode."));
            return;
        }
        String playerFaction = FPlayers.getInstance().getByPlayer(player).getFactionId();
        List<Player> players = player.getNearbyEntities(16, 16, 16).stream().filter(Player.class::isInstance).map(Player.class::cast).collect(Collectors.toList());
        for (Player p : players) {
            if (!p.hasMetadata("NPC") && !p.hasMetadata("vanish")) {
                if (p.getGameMode() == GameMode.SPECTATOR)
                    continue;
                if (p.hasPermission("factionskore.printer.stealth"))
                    continue;
                String theirFaction = FPlayers.getInstance().getByPlayer(p).getFactionId();
                if (playerFaction.equals(theirFaction))
                    continue;
                if (!FactionUtils.isAtleastTruce(player, p) && player.canSee(p) && !p.hasMetadata("vanish")) {
                    player.sendMessage(feature.prefix("&cCannot enable printer while enemies are nearby."));
                    return;
                }
            }
        }
        player.setGameMode(GameMode.CREATIVE);
        player.closeInventory();
        if (!isInPrinter(player))
            this.info.put(player.getUniqueId(), new PlayerPrinterInfo(player, was, this.exitThreshold, feature));
        player.getInventory().clear();
        player.getInventory().setArmorContents(null);
        player.setAllowFlight(true);
        player.sendMessage(feature.prefix("You have now entered your printer mode."));
        player.setMetadata("printerMode", new FixedMetadataValue(FactionExtras.getInstance(), true));
    }

    public boolean printerDisable(Player player) {
        return printerDisable(player, player.getLocation(), PlayerPrinterExitEvent.ExitReason.DEFAULT);
    }

    public boolean printerDisable(Player player, PlayerPrinterExitEvent.ExitReason exitReason) {
        return printerDisable(player, player.getLocation(), exitReason);
    }

    public boolean printerDisable(Player player, Location playerLocation, PlayerPrinterExitEvent.ExitReason exitReason) {
        PlayerPrinterExitEvent event = new PlayerPrinterExitEvent(player, exitReason);
        Bukkit.getPluginManager().callEvent(event);
        if (event.isCancelled())
            return false;
        player.getInventory().clear();
        player.closeInventory();
        if (isInPrinter(player)) {
            PlayerPrinterInfo playerPrinterInfo = this.info.get(player.getUniqueId());
            player.setGameMode(GameMode.SURVIVAL);
            player.getInventory().clear();
            player.getInventory().setArmorContents(null);
            player.getInventory().setContents(playerPrinterInfo.getInventory());
            player.getInventory().setArmorContents(playerPrinterInfo.getArmor());
            this.noDrops.add(player.getUniqueId());
            RunnableBuilder.bind(() -> noDrops.remove(player.getUniqueId())).runSyncLater(2L);
            playerPrinterInfo.finalExit();
            this.info.remove(player.getUniqueId());
        }
        player.sendMessage(feature.prefix("&cYour printer has been disabled."));
        player.removeMetadata("printerMode", FactionExtras.getInstance());
        return true;
    }

    public void serverPrinterDisable(Player player) {
        player.closeInventory();
        player.getInventory().clear();
        player.getInventory().setArmorContents(null);
        if (isInPrinter(player)) {
            PlayerPrinterInfo playerPrinterInfo = this.info.get(player.getUniqueId());
            player.getInventory().setContents(playerPrinterInfo.getInventory());
            player.getInventory().setArmorContents(playerPrinterInfo.getArmor());
            player.setGameMode(GameMode.SURVIVAL);
            this.info.remove(player.getUniqueId());
        }
        player.sendMessage(feature.prefix("&cSince the server has recently shut down, your printer has been disabled."));
        player.removeMetadata("printerMode", FactionExtras.getInstance());
    }

    private void runCheck() {
        RunnableBuilder.bind(() -> {
            for (PlayerPrinterInfo playerPrinterInfo : new ArrayList<>(info.values())) {
                Player player = playerPrinterInfo.getPlayer();
                String playerFaction = FPlayers.getInstance().getByPlayer(player).getFactionId();
                for (Entity entity : player.getNearbyEntities(16, 16, 16)) {
                    if (entity instanceof Player && !entity.hasMetadata("NPC")) {
                        Player player2 = (Player) entity;
                        if (player2.getGameMode() == GameMode.SPECTATOR)
                            continue;
                        if (player2.hasPermission("factionskore.printer.stealth"))
                            continue;
                        if (FPlayers.getInstance().getByPlayer(player2).isAlt())
                            continue;
                        String theirFaction = FPlayers.getInstance().getByPlayer(player2).getFactionId();
                        if (playerFaction.equals(theirFaction))
                            continue;
                        if (!FactionUtils.isAtleastTruce(player, player2)) {
                            if (player.canSee(player2))
                                if (isInPrinter(player)) {
                                    player.setFlying(false);
                                    player.setAllowFlight(false);
                                    player.sendMessage(feature.prefix("&cYour printer has been disabled because of nearby enemies."));
                                    printerDisable(player, PlayerPrinterExitEvent.ExitReason.ENEMY_NEAR);
                                }
                            if (player2.canSee(player) && isInPrinter(player2)) {
                                printerDisable(player2);
                                player2.sendMessage(feature.prefix("&cYour printer has been disabled because of nearby enemies."));
                            }
                        }
                    }
                }
            }
        }).runSyncTimer(0L, (5 * 20));
    }

    public double getExitThreshold() {
        return this.exitThreshold;
    }

}
