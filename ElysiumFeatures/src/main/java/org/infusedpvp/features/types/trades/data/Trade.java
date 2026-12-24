package org.infusedpvp.features.types.trades.data;


import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;

import com.massivecraft.factions.util.CC;
import lombok.Getter;
import lombok.Setter;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryHolder;
import org.bukkit.inventory.ItemStack;
import org.infusedpvp.commons.menu.Menu;
import org.infusedpvp.commons.menu.button.Button;
import org.infusedpvp.commons.utils.StringUtil;
import org.infusedpvp.commons.utils.inventory.InvUtil;
import org.infusedpvp.features.FeatureManager;
import org.infusedpvp.features.FeaturesPlugin;
import org.infusedpvp.features.types.trades.TradeFeature;

public class Trade implements InventoryHolder {

    public static Map<UUID, Trade> cache = new HashMap<>();
    public static Set<Trade> trades = ConcurrentHashMap.newKeySet();

    @Getter
    @Setter
    private UUID uuid;

    @Getter
    private Player playerOne;
    @Getter
    private Player playerTwo;

    @Getter
    private Map<Integer, ItemStack> itemsOne;
    @Getter
    private Map<Integer, ItemStack> itemsTwo;

    @Setter
    private boolean playerOneReady;
    @Setter
    private boolean playerTwoReady;


    @Getter
    private boolean closed;
    @Setter
    @Getter
    private boolean running;
    @Getter
    private Menu winningMenu;

    public Trade(Player playerOne, Player playerTwo) {
        this.uuid = UUID.randomUUID();

        this.playerOne = playerOne;
        this.playerTwo = playerTwo;

        this.itemsOne = new HashMap<>();
        this.itemsTwo = new HashMap<>();

        this.playerOne.closeInventory();
        this.playerTwo.closeInventory();

        trades.add(this);
    }

    public static Trade getActiveTrade(Player player) {
        return cache.get(player.getUniqueId());
    }

    public static Trade removeActiveWager(Player player) {
        return cache.remove(player.getUniqueId());
    }

    public void open() {
        cache.put(this.playerOne.getUniqueId(), this);
        cache.put(this.playerTwo.getUniqueId(), this);

        Inventory inventoryOne = Bukkit.createInventory(this, 54, "You" + StringUtil.repeat(" ", Math.min(28 - this.playerTwo.getName().length(), 16)) + this.playerTwo.getName());
        Inventory inventoryTwo = Bukkit.createInventory(this, 54, "You" + StringUtil.repeat(" ", Math.min(28 - this.playerOne.getName().length(), 16)) + this.playerOne.getName());

        inventoryOne.setItem(0, TradeItem.ACCEPT_BUTTON);
        inventoryOne.setItem(8, TradeItem.ACCEPT_BUTTON);
        inventoryTwo.setItem(0, TradeItem.ACCEPT_BUTTON);
        inventoryTwo.setItem(8, TradeItem.ACCEPT_BUTTON);

        for (int j = 4; j < inventoryOne.getSize(); j += 9) {
            inventoryOne.setItem(j, Button.PLACEHOLDER.getStack());
            inventoryTwo.setItem(j, Button.PLACEHOLDER.getStack());


        }
        for (int i = 45; i < 54; i++) {
            inventoryOne.setItem(i, Button.PLACEHOLDER.getStack());
            inventoryTwo.setItem(i, Button.PLACEHOLDER.getStack());
        }

        this.playerOne.openInventory(inventoryOne);
        this.playerTwo.openInventory(inventoryTwo);
    }

    public void completeTrade() {
        this.closed = true;
        trades.remove(this);

        this.playerOne.closeInventory();
        this.playerTwo.closeInventory();

        itemsOne.values().forEach(stack -> playerTwo.getInventory().addItem(stack));
        itemsTwo.values().forEach(stack -> playerOne.getInventory().addItem(stack));

        playerOne.sendMessage(FeaturesPlugin.getInstance().getFeatureManager().getByClass(TradeFeature.class).prefix("&7Trade completed"));
        playerTwo.sendMessage(FeaturesPlugin.getInstance().getFeatureManager().getByClass(TradeFeature.class).prefix("&7Trade completed"));

        removeActiveWager(this.playerOne);
        removeActiveWager(this.playerTwo);
    }

    public void accept() {
        close(true);
    }

    public void cancel() {
        close(false);
    }

    public void close(boolean accepted) {
        if (this.closed)
            return;

        this.closed = true;

        for (ItemStack itemStack : (accepted ? this.itemsTwo : this.itemsOne).values())
            InvUtil.addItems(this.playerOne, itemStack);

        for (ItemStack itemStack : (accepted ? this.itemsOne : this.itemsTwo).values())
            InvUtil.addItems(this.playerTwo, itemStack);

        cache.remove(this.playerOne.getUniqueId());
        cache.remove(this.playerTwo.getUniqueId());

        this.playerOne.closeInventory();
        this.playerTwo.closeInventory();
    }

    public void update() {
        ItemStack air = new ItemStack(Material.AIR);
        Inventory inventoryOne = this.playerOne.getOpenInventory().getTopInventory(), inventoryTwo = this.playerTwo.getOpenInventory().getTopInventory();

        if (inventoryOne == null || !(inventoryOne.getHolder() instanceof Trade))
            return;

        if (inventoryTwo == null || !(inventoryTwo.getHolder() instanceof Trade))
            return;

        for (int i = 0; i < 31; i++) {
            if (isOnSelfSide(i) || isOnOtherSide(i)) {
                inventoryOne.setItem(i, air);
                inventoryTwo.setItem(i, air);
            }
        }

        for (Iterator<Integer> iterator = this.itemsOne.keySet().iterator(); iterator.hasNext(); ) {
            int j = iterator.next();
            ItemStack is = this.itemsOne.get(j);

            inventoryOne.setItem(j, is);
            inventoryTwo.setItem(getOpposite(j), is);
        }

        for (Iterator<Integer> iterator1 = this.itemsTwo.keySet().iterator(); iterator1.hasNext(); ) {
            int j = iterator1.next();
            ItemStack itemStack = this.itemsTwo.get(j);

            inventoryTwo.setItem(j, itemStack);
            inventoryOne.setItem(getOpposite(j), itemStack);
        }

        this.playerOne.updateInventory();
        this.playerTwo.updateInventory();
    }

    public void sendMessage(String message, Object... arguments) {
        message = FeatureManager.getInstance().getByClass(TradeFeature.class).prefix(message, arguments);

        this.playerOne.sendMessage(message);
        this.playerTwo.sendMessage(message);
    }

    public void setOneReady(boolean ready) {
        this.playerOneReady = ready;
    }

    public void setTwoReady(boolean ready) {
        this.playerTwoReady = ready;
    }

    public boolean isReady() {
        return (this.playerOneReady && this.playerTwoReady);
    }

    public boolean isOnSelfSide(int slot) {
        return ((slot >= 1 && slot <= 3) || (slot >= 9 && slot <= 12) || (slot >= 18 && slot <= 21) || (slot >= 27 && slot <= 30));
    }

    public boolean isOnOtherSide(int slot) {
        return ((slot >= 5 && slot <= 7) || (slot >= 14 && slot <= 17) || (slot >= 23 && slot <= 26) || (slot >= 32 && slot <= 35));
    }

    private int getOpposite(int slot) {
        return (slot <= 3) ? (slot + 4) : ((slot >= 5 && slot <= 8) ? (slot - 4) : (isOnSelfSide(slot) ? (slot + 5) : (slot - 5)));
    }

    public int getNextEmptySlot(Player player) {
        Inventory top = player.getOpenInventory().getTopInventory();
        for (int i = 0; i <= 48; i++) {
            if (isOnSelfSide(i) && (top.getItem(i) == null || top.getItem(i).getType() == Material.AIR))
                return i;
        }
        return -1;
    }

    public Inventory getInventory() {
        return null;
    }
}


 