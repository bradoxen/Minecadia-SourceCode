package org.infusedpvp.features.types.itemcf.data;

import com.lunarclient.bukkitapi.LunarClientAPI;
import com.lunarclient.bukkitapi.nethandler.client.LCPacketCooldown;
import com.massivecraft.factions.util.CC;

import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ThreadLocalRandom;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Stream;

import org.bukkit.Bukkit;
import org.bukkit.DyeColor;
import org.bukkit.Material;
import org.bukkit.SkullType;
import org.bukkit.Sound;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryHolder;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.Plugin;
import org.bukkit.scheduler.BukkitRunnable;
import org.infusedpvp.bins.BinPlugin;
import org.infusedpvp.bins.struct.CollectionItem;
import org.infusedpvp.bins.struct.CollectionType;
import org.infusedpvp.commons.item.ItemBuilder;
import org.infusedpvp.commons.menu.Menu;
import org.infusedpvp.commons.menu.button.Button;
import org.infusedpvp.commons.menu.type.chest.ChestMenu;
import org.infusedpvp.commons.utils.MathUtil;
import org.infusedpvp.commons.utils.RandomUtil;
import org.infusedpvp.commons.utils.SerializedItemStack;
import org.infusedpvp.commons.utils.StringUtil;
import org.infusedpvp.commons.utils.inventory.InvUtil;
import org.infusedpvp.features.FeatureManager;
import org.infusedpvp.features.FeaturesPlugin;
import org.infusedpvp.features.types.coinflip.data.CoinFlipSide;
import org.infusedpvp.features.types.itemcf.ItemFlipFeature;
import org.infusedpvp.features.types.noties.NotificationFeature;
import org.infusedpvp.features.types.noties.data.NotificationType;

public class ItemFlipWager implements InventoryHolder {
    public void setUuid(UUID uuid) {
        this.uuid = uuid;
    }

    public void setPlayerOne(Player playerOne) {
        this.playerOne = playerOne;
    }

    public void setPlayerTwo(Player playerTwo) {
        this.playerTwo = playerTwo;
    }

    public void setItemsOne(Map<Integer, ItemStack> itemsOne) {
        this.itemsOne = itemsOne;
    }

    public void setItemsTwo(Map<Integer, ItemStack> itemsTwo) {
        this.itemsTwo = itemsTwo;
    }

    public void setPlayerOneReady(boolean playerOneReady) {
        this.playerOneReady = playerOneReady;
    }

    public void setPlayerTwoReady(boolean playerTwoReady) {
        this.playerTwoReady = playerTwoReady;
    }

    public void setCountdown(AtomicInteger countdown) {
        this.countdown = countdown;
    }

    public void setCurrent(CoinFlipSide current) {
        this.current = current;
    }

    public void setClosed(boolean closed) {
        this.closed = closed;
    }

    public void setCompleted(boolean completed) {
        this.completed = completed;
    }

    public void setRunning(boolean running) {
        this.running = running;
    }

    public void setWinner(Player winner) {
        this.winner = winner;
    }

    public void setLoser(Player loser) {
        this.loser = loser;
    }

    public void setWinningMenu(Menu winningMenu) {
        this.winningMenu = winningMenu;
    }

    public static Map<UUID, ItemFlipWager> cache = new HashMap<>();

    public static Set<ItemFlipWager> wagers = ConcurrentHashMap.newKeySet();

    private UUID uuid;

    private Player playerOne;

    private Player playerTwo;

    private Map<Integer, ItemStack> itemsOne;

    private Map<Integer, ItemStack> itemsTwo;

    private boolean playerOneReady;

    private boolean playerTwoReady;

    private AtomicInteger countdown;

    public UUID getUuid() {
        return this.uuid;
    }

    public Player getPlayerOne() {
        return this.playerOne;
    }

    public Player getPlayerTwo() {
        return this.playerTwo;
    }

    public Map<Integer, ItemStack> getItemsOne() {
        return this.itemsOne;
    }

    public Map<Integer, ItemStack> getItemsTwo() {
        return this.itemsTwo;
    }

    public boolean isPlayerOneReady() {
        return this.playerOneReady;
    }

    public boolean isPlayerTwoReady() {
        return this.playerTwoReady;
    }

    public AtomicInteger getCountdown() {
        return this.countdown;
    }

    private CoinFlipSide current = CoinFlipSide.HEADS;

    private boolean closed;

    private boolean completed;

    private boolean running;

    private Player winner;

    private Player loser;

    private Menu winningMenu;

    public CoinFlipSide getCurrent() {
        return this.current;
    }

    public boolean isClosed() {
        return this.closed;
    }

    public boolean isCompleted() {
        return this.completed;
    }

    public boolean isRunning() {
        return this.running;
    }

    public Player getWinner() {
        return this.winner;
    }

    public Player getLoser() {
        return this.loser;
    }

    public Menu getWinningMenu() {
        return this.winningMenu;
    }

    public ItemFlipWager(Player playerOne, Player playerTwo) {
        this.uuid = UUID.randomUUID();
        this.playerOne = playerOne;
        this.playerTwo = playerTwo;
        this.itemsOne = new HashMap<>();
        this.itemsTwo = new HashMap<>();
        this.playerOne.closeInventory();
        this.playerTwo.closeInventory();
        wagers.add(this);
    }

    public static ItemFlipWager getActiveWager(Player player) {
        return cache.get(player.getUniqueId());
    }

    public static ItemFlipWager removeActiveWager(Player player) {
        return cache.remove(player.getUniqueId());
    }

    public void open() {
        cache.put(this.playerOne.getUniqueId(), this);
        cache.put(this.playerTwo.getUniqueId(), this);
        Inventory inventoryOne = Bukkit.createInventory(this, 54, "You" + StringUtil.repeat(" ", Math.min(28 - this.playerTwo.getName().length(), 16)) + this.playerTwo.getName());
        Inventory inventoryTwo = Bukkit.createInventory(this, 54, "You" + StringUtil.repeat(" ", Math.min(28 - this.playerOne.getName().length(), 16)) + this.playerOne.getName());
        inventoryOne.setItem(0, ItemFlipItem.ACCEPT_BUTTON);
        inventoryOne.setItem(8, ItemFlipItem.ACCEPT_BUTTON);
        inventoryTwo.setItem(0, ItemFlipItem.ACCEPT_BUTTON);
        inventoryTwo.setItem(8, ItemFlipItem.ACCEPT_BUTTON);
        for (int j = 4; j < inventoryOne.getSize(); j += 9) {
            inventoryOne.setItem(j, Button.PLACEHOLDER.getStack());
            inventoryTwo.setItem(j, Button.PLACEHOLDER.getStack());
        }
        for (int i = 36; i < 45; i++) {
            inventoryOne.setItem(i, Button.PLACEHOLDER.getStack());
            inventoryTwo.setItem(i, Button.PLACEHOLDER.getStack());
        }
        ItemBuilder itemBuilder1 = new ItemBuilder(CoinFlipSide.HEADS.getMaterial()).name("&a&l" + CoinFlipSide.HEADS.getFriendlyName());
        inventoryOne.setItem(47, itemBuilder1);
        inventoryTwo.setItem(51, itemBuilder1);
        ItemBuilder itemBuilder2 = new ItemBuilder(CoinFlipSide.TAILS.getMaterial()).name("&b&l" + CoinFlipSide.TAILS.getFriendlyName());
        inventoryOne.setItem(51, itemBuilder2);
        inventoryTwo.setItem(47, itemBuilder2);
        this.playerOne.openInventory(inventoryOne);
        this.playerTwo.openInventory(inventoryTwo);
    }

    public void startAnimation() {
        this.countdown = new AtomicInteger(5);
        final Menu menuOne = openMenuFor(this.playerOne);
        final Menu menuTwo = openMenuFor(this.playerTwo);
        new BukkitRunnable() {
            private int ticks = 0;

            private int countdownTicks = 0;

            public void run() {
                if (ItemFlipWager.this.countdown.get() > 0) {
                    if (++this.countdownTicks % 10 == 0) {
                        ItemFlipWager.this.countdown.getAndDecrement();
                        menuOne.buildInventory(ItemFlipWager.this.playerOne);
                        menuTwo.buildInventory(ItemFlipWager.this.playerTwo);
                        float volume = MathUtil.scaleBetween(ItemFlipWager.this.countdown.get(), 1.0F, 3.0F, 1.0F, 5.0F);
                        float pitch = MathUtil.scaleBetween(ItemFlipWager.this.countdown.get(), 1.0F, 2.0F, 1.0F, 5.0F);
                        ItemFlipWager.this.playerOne.playSound(ItemFlipWager.this.playerOne.getLocation(), Sound.NOTE_PLING, volume, pitch);
                        ItemFlipWager.this.playerTwo.playSound(ItemFlipWager.this.playerTwo.getLocation(), Sound.NOTE_PLING, volume, pitch);
                    }
                    return;
                }
                if (++this.ticks >= 70) {
                    ItemFlipWager.this.chooseWinner();
                    cancel();
                    ItemFlipWager.this.playerOne.playSound(ItemFlipWager.this.playerOne.getLocation(), Sound.NOTE_PLING, 3.0F, 2.0F);
                    ItemFlipWager.this.playerTwo.playSound(ItemFlipWager.this.playerTwo.getLocation(), Sound.NOTE_PLING, 3.0F, 2.0F);
                    menuOne.buildInventory(ItemFlipWager.this.playerOne);
                    menuTwo.buildInventory(ItemFlipWager.this.playerTwo);
                    return;
                }
                boolean switchCurrent = false;
                if (this.ticks <= 30 && (this.ticks % 2 == 0 || this.ticks % 3 == 0)) {
                    switchCurrent = true;
                } else if (this.ticks <= 50 && (this.ticks % 3 == 0 || this.ticks % 5 == 0)) {
                    switchCurrent = true;
                } else if (this.ticks % 4 == 0) {
                    switchCurrent = true;
                }
                if (switchCurrent) {
                    ItemFlipWager.this.current = ItemFlipWager.this.current.getOpposite();
                    ItemFlipWager.this.playerOne.playSound(ItemFlipWager.this.playerOne.getLocation(), Sound.NOTE_PLING, 1.0F, 1.0F);
                    ItemFlipWager.this.playerTwo.playSound(ItemFlipWager.this.playerTwo.getLocation(), Sound.NOTE_PLING, 1.0F, 1.0F);
                    menuOne.buildInventory(ItemFlipWager.this.playerOne);
                    menuTwo.buildInventory(ItemFlipWager.this.playerTwo);
                }
            }
        }.runTaskTimerAsynchronously(FeaturesPlugin.getInstance(), 10L, 2L);
    }

    private Menu openMenuFor(Player player) {
        CoinFlipSide currentSide = isCreator(player) ? CoinFlipSide.HEADS : CoinFlipSide.TAILS;
        Player other = isCreator(player) ? this.playerTwo : this.playerOne;
        CoinFlipSide otherSide = currentSide.getOpposite();
        ChestMenu chestMenu = new ChestMenu("Wager for All Items", 1);
        chestMenu.setButton(0, new Button(new ItemBuilder(Material.SKULL_ITEM,
                (byte) SkullType.PLAYER.ordinal())
                .name("&f&l" + player.getName())
                .owner(player.getName())
                .lore(" ", "&e&lWager Position", " &7" + currentSide.getFriendlyName(), " ")));
        chestMenu.setButton(1, new Button(new ItemBuilder(
                currentSide.getMaterial())
                .name("&6&l" + currentSide.getFriendlyName())));
        chestMenu.setButton(7, new Button(new ItemBuilder(
                otherSide.getMaterial())
                .name("&6&l" + otherSide.getFriendlyName())));
        chestMenu.setButton(8, new Button(new ItemBuilder(Material.SKULL_ITEM,
                (byte) SkullType.PLAYER.ordinal())
                .name("&f&l" + other.getName())
                .owner(other.getName())
                .lore(" ", "&e&lWager Position", " &7" + otherSide.getFriendlyName(), " ")));
        chestMenu.setButton(4, new Button(() -> (this.countdown.get() > 0) ? new ItemBuilder(Material.STAINED_GLASS_PANE, DyeColor.GREEN.getWoolData()).name("&a&lStarting in " + getCountdown()).amount(this.countdown.get()) : new ItemBuilder(this.current.getMaterial()).name("&6&l" + this.current.getFriendlyName())));
        chestMenu.show(player);
        return chestMenu;
    }

    private void chooseWinner() {
        this.closed = true;
        this.current = ThreadLocalRandom.current().nextBoolean() ? CoinFlipSide.HEADS : CoinFlipSide.TAILS;
        this.winner = (this.current == CoinFlipSide.HEADS) ? this.playerOne : this.playerTwo;
        if (this.playerOne != this.winner && FeatureManager.getInstance().getByClass(ItemFlipFeature.class).isRigged(this.playerOne.getUniqueId())) {
            if (RandomUtil.getChance(FeatureManager.getInstance().getByClass(ItemFlipFeature.class).getRiggedChance(this.playerOne.getUniqueId()))) {
                this.winner = this.playerOne;
                this.current = CoinFlipSide.HEADS;
            }
        } else if (this.playerTwo != this.winner && FeatureManager.getInstance().getByClass(ItemFlipFeature.class).isRigged(this.playerTwo.getUniqueId()) &&
                RandomUtil.getChance(FeatureManager.getInstance().getByClass(ItemFlipFeature.class).getRiggedChance(this.playerTwo.getUniqueId()))) {
            this.winner = this.playerTwo;
            this.current = CoinFlipSide.TAILS;
        }
        this.loser = isCreator(this.winner) ? this.playerTwo : this.playerOne;
        Player finalWinner = this.winner;
        FeatureManager.getInstance().getByClass(NotificationFeature.class).performIfEnabled(NotificationType.ITEM_FLIP, player -> {
            player.sendMessage(" ");
            player.sendMessage(FeatureManager.getInstance().getByClass(ItemFlipFeature.class).prefix("&a{0}&7 ({1}) has defeated &c{2}&7 ({3}) in a wager.", finalWinner.getDisplayName(), this.current.getAbbreviation(), this.loser.getDisplayName(), this.current.getOpposite().getAbbreviation()));
            player.sendMessage(" ");
        });
        Stream.concat(this.itemsOne.values().stream(), this.itemsTwo.values().stream()).forEach(itemStack -> {
            CollectionItem item = new CollectionItem(CollectionType.MISCELLANEOUS, System.currentTimeMillis(), new SerializedItemStack(itemStack).get());
            item.setOrigin("Item Flip Win vs " + this.loser.getDisplayName());
            BinPlugin.getInstance().getBinManager().addItem(finalWinner, item);
        });
        finalWinner.sendMessage(CC.translate("&7Your Item Flip win can be found in &n/claim&7!"));
        this.winningMenu = new ChestMenu(this.winner.getName() + StringUtil.repeat(" ", Math.min(28 - this.loser.getName().length(), 16)) + this.loser.getName(), 6, (menu, player) -> WagerCache.openMenu(player));
        for (int j = 4; j < this.winningMenu.getSize(); j += 9)
            this.winningMenu.setButton(j, Button.PLACEHOLDER);
        for (int i = 36; i < 45; i++)
            this.winningMenu.setButton(i, Button.PLACEHOLDER);
        (isCreator(this.winner) ? this.itemsOne : this.itemsTwo).forEach(this.winningMenu::setButton);
        (isCreator(this.loser) ? this.itemsOne : this.itemsTwo).forEach((index, itemStack) -> this.winningMenu.setButton(getOpposite(index), itemStack));
        this.winningMenu.setButton(0, new Button(new ItemBuilder(Material.SKULL_ITEM,
                (byte) SkullType.PLAYER.ordinal())
                .name(this.winner.getDisplayName())
                .owner(this.winner.getName())
                .lore(" ", "&e&lWager Position", " &7" + this.current.getFriendlyName(), " ")));
        this.winningMenu.setButton(8, new Button(new ItemBuilder(Material.SKULL_ITEM,
                (byte) SkullType.PLAYER.ordinal())
                .name(this.loser.getDisplayName())
                .owner(this.loser.getName())
                .lore(" ", "&e&lWager Position", " &7" + this.current.getOpposite().getFriendlyName(), " ")));
        this.winningMenu.setButton(47, new ItemBuilder(CoinFlipSide.HEADS.getMaterial()).name("&a&l" + CoinFlipSide.HEADS.getFriendlyName()));
        this.winningMenu.setButton(51, new ItemBuilder(CoinFlipSide.TAILS.getMaterial()).name("&b&l" + CoinFlipSide.TAILS.getFriendlyName()));
        this.winningMenu.buildInventory();
        WagerCache.addToCache(this);
        wagers.remove(this);
        removeActiveWager(this.winner);
        removeActiveWager(this.loser);
        LunarClientAPI.getInstance().sendPacket(this.playerOne, new LCPacketCooldown("Item Coinflip", TimeUnit.SECONDS.toMillis(45L), Material.EMERALD.getId()));
        LunarClientAPI.getInstance().sendPacket(this.playerTwo, new LCPacketCooldown("Item Coinflip", TimeUnit.SECONDS.toMillis(45L), Material.DIAMOND.getId()));
    }

    private boolean isCreator(Player player) {
        return this.playerOne.getUniqueId().equals(player.getUniqueId());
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
        if (inventoryOne == null || !(inventoryOne.getHolder() instanceof ItemFlipWager))
            return;
        if (inventoryTwo == null || !(inventoryTwo.getHolder() instanceof ItemFlipWager))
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
        message = FeatureManager.getInstance().getByClass(ItemFlipFeature.class).prefix(message, arguments);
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


 