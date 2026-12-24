package org.infusedpvp.features.types.coinflip.data;

import com.lunarclient.bukkitapi.LunarClientAPI;
import com.lunarclient.bukkitapi.nethandler.client.LCPacketCooldown;
import com.massivecraft.factions.util.CC;

import java.util.concurrent.ThreadLocalRandom;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

import org.bukkit.DyeColor;
import org.bukkit.Material;
import org.bukkit.OfflinePlayer;
import org.bukkit.SkullType;
import org.bukkit.Sound;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.Plugin;
import org.bukkit.scheduler.BukkitRunnable;
import org.infusedpvp.commons.CommonsPlugin;
import org.infusedpvp.commons.item.ItemBuilder;
import org.infusedpvp.commons.menu.Menu;
import org.infusedpvp.commons.menu.button.Button;
import org.infusedpvp.commons.menu.type.chest.ChestMenu;
import org.infusedpvp.commons.utils.Cooldown;
import org.infusedpvp.commons.utils.MathUtil;
import org.infusedpvp.commons.utils.StringUtil;
import org.infusedpvp.features.FeatureManager;
import org.infusedpvp.features.FeaturesPlugin;
import org.infusedpvp.features.types.coinflip.CoinFlipFeature;
import org.infusedpvp.features.types.noties.NotificationFeature;
import org.infusedpvp.features.types.noties.data.NotificationType;
import org.infusedpvp.modules.ModulesPlugin;
import org.infusedpvp.modules.profiles.Profile;

public class CoinFlipWager {
    private final long amount;

    private final long taxCut;

    private final Player creator;

    private final Player opponent;

    private final CoinFlipSide creatorSide;

    private final CoinFlipSide opponentSide;

    private CoinFlipType type;

    private AtomicInteger countdown;

    private CoinFlipSide current;

    public void setType(CoinFlipType type) {
        this.type = type;
    }

    public void setCountdown(AtomicInteger countdown) {
        this.countdown = countdown;
    }

    public void setCurrent(CoinFlipSide current) {
        this.current = current;
    }

    public long getAmount() {
        return this.amount;
    }

    public long getTaxCut() {
        return this.taxCut;
    }

    public Player getCreator() {
        return this.creator;
    }

    public Player getOpponent() {
        return this.opponent;
    }

    public CoinFlipSide getCreatorSide() {
        return this.creatorSide;
    }

    public CoinFlipSide getOpponentSide() {
        return this.opponentSide;
    }

    public CoinFlipType getType() {
        return this.type;
    }

    public AtomicInteger getCountdown() {
        return this.countdown;
    }

    public CoinFlipSide getCurrent() {
        return this.current;
    }

    public CoinFlipWager(CoinFlipType type, long amount, long taxCut, Player creator, Player opponent, CoinFlipSide creatorSide, CoinFlipSide opponentSide) {
        this.type = type;
        this.current = CoinFlipSide.HEADS;
        this.amount = amount;
        this.taxCut = taxCut;
        this.creator = creator;
        this.opponent = opponent;
        this.creatorSide = creatorSide;
        this.opponentSide = opponentSide;
    }

    public void start() {
        this.countdown = new AtomicInteger(5);
        final Menu menuOne = openMenuFor(this.creator);
        final Menu menuTwo = openMenuFor(this.opponent);
        new BukkitRunnable() {
            private int ticks = 0;

            private int countdownTicks = 0;

            public void run() {
                if (CoinFlipWager.this.countdown.get() > 0) {
                    if (++this.countdownTicks % 10 == 0) {
                        CoinFlipWager.this.countdown.getAndDecrement();
                        menuOne.buildInventory(CoinFlipWager.this.creator);
                        menuTwo.buildInventory(CoinFlipWager.this.opponent);
                        float volume = MathUtil.scaleBetween(CoinFlipWager.this.countdown.get(), 1.0F, 3.0F, 1.0F, 5.0F);
                        float pitch = MathUtil.scaleBetween(CoinFlipWager.this.countdown.get(), 1.0F, 2.0F, 1.0F, 5.0F);
                        CoinFlipWager.this.creator.playSound(CoinFlipWager.this.creator.getLocation(), Sound.NOTE_PLING, volume, pitch);
                        CoinFlipWager.this.opponent.playSound(CoinFlipWager.this.opponent.getLocation(), Sound.NOTE_PLING, volume, pitch);
                    }
                    return;
                }
                if (++this.ticks >= 70) {
                    CoinFlipWager.this.chooseWinner();
                    cancel();
                    CoinFlipWager.this.creator.playSound(CoinFlipWager.this.creator.getLocation(), Sound.NOTE_PLING, 3.0F, 2.0F);
                    CoinFlipWager.this.opponent.playSound(CoinFlipWager.this.opponent.getLocation(), Sound.NOTE_PLING, 3.0F, 2.0F);
                    CoinFlipFeature CoinFlipFeature = FeatureManager.getInstance().getByClass(CoinFlipFeature.class);
                    CoinFlipFeature.getActiveWagers().remove(CoinFlipWager.this);
                    menuOne.buildInventory(CoinFlipWager.this.creator);
                    menuTwo.buildInventory(CoinFlipWager.this.opponent);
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
                    CoinFlipWager.this.current = CoinFlipWager.this.current.getOpposite();
                    CoinFlipWager.this.creator.playSound(CoinFlipWager.this.creator.getLocation(), Sound.NOTE_PLING, 1.0F, 1.0F);
                    CoinFlipWager.this.opponent.playSound(CoinFlipWager.this.opponent.getLocation(), Sound.NOTE_PLING, 1.0F, 1.0F);
                    menuOne.buildInventory(CoinFlipWager.this.creator);
                    menuTwo.buildInventory(CoinFlipWager.this.opponent);
                }
            }
        }.runTaskTimerAsynchronously(FeaturesPlugin.getInstance(), 0L, 2L);
    }

    private Menu openMenuFor(Player player) {
        CoinFlipSide currentSide = isCreator(player) ? this.creatorSide : this.opponentSide;
        Player other = isCreator(player) ? this.opponent : this.creator;
        CoinFlipSide otherSide = currentSide.getOpposite();
        Menu menu = new ChestMenu("Wager for " + StringUtil.formatMoney(getAmount()), 1);
        menu.setButton(0, new Button(new ItemBuilder(Material.SKULL_ITEM, (byte) SkullType.PLAYER.ordinal()).name("&f&l" + player.getName()).owner(player.getName()).lore(" ", "&e&lWager Position", " &7" + currentSide.getFriendlyName(), " ")));
        menu.setButton(1, new Button(new ItemBuilder(currentSide.getMaterial()).name("&6&l" + currentSide.getFriendlyName())));
        menu.setButton(7, new Button(new ItemBuilder(otherSide.getMaterial()).name("&6&l" + otherSide.getFriendlyName())));
        menu.setButton(8, new Button(new ItemBuilder(Material.SKULL_ITEM, (byte) SkullType.PLAYER.ordinal()).name("&f&l" + other.getName()).owner(other.getName()).lore(" ", "&e&lWager Position", " &7" + otherSide.getFriendlyName(), " ")));
        menu.setButton(4, new Button(() -> {
            if (this.countdown.get() > 0)
                return new ItemBuilder(Material.STAINED_GLASS_PANE, DyeColor.GREEN.getWoolData()).name("&a&lStarting in " + getCountdown()).amount(this.countdown.get());
            return new ItemBuilder(this.current.getMaterial()).name("&6&l" + this.current.getFriendlyName());
        }, null));
        menu.show(player);
        return menu;
    }

    private void chooseWinner() {
        this.current = ThreadLocalRandom.current().nextBoolean() ? CoinFlipSide.HEADS : CoinFlipSide.TAILS;
        Player winner = (this.current == this.creatorSide) ? this.creator : this.opponent;
        Player loser = isCreator(winner) ? this.opponent : this.creator;

        if (this.type != CoinFlipType.GOLD) {
            CommonsPlugin.getInstance().getEconomy().depositPlayer(winner, getAmount());
        } else {
            Profile profile = ModulesPlugin.getInstance().getProfileManager().getProfile(winner.getUniqueId());
            profile.setGold((int) (profile.getGold() + getAmount()));
        }
        CoinFlipFeature coinFlipFeature = FeatureManager.getInstance().getByClass(CoinFlipFeature.class);
        Player finalWinner = winner;
        FeatureManager.getInstance().getByClass(NotificationFeature.class).performIfEnabled(NotificationType.COIN_FLIP, player -> {
            player.sendMessage(" ");
            player.sendMessage(coinFlipFeature.prefix("&a{0}&7 ({1}) has defeated &c{2}&7 ({3}) in a wager for an amount of &a{4}&7.", finalWinner.getDisplayName(), this.current.getAbbreviation(), loser.getDisplayName(), ((finalWinner == this.creator) ? this.opponentSide : this.creatorSide).getAbbreviation(), (this.type != CoinFlipType.GOLD) ? StringUtil.formatMoney(this.amount) : (CC.Yellow + StringUtil.formatMoney(this.amount).replace("$", "") + " &6⛃")));
            player.sendMessage(" ");
        });
        CoinFlipFeature.getCooldowns().put(winner.getUniqueId(), new Cooldown(45L));
        CoinFlipFeature.getCooldowns().put(loser.getUniqueId(), new Cooldown(45L));
        LunarClientAPI.getInstance().sendPacket(this.creator, new LCPacketCooldown("Coinflip", TimeUnit.SECONDS.toMillis(45L), this.creatorSide.getMaterial().getId()));
        LunarClientAPI.getInstance().sendPacket(this.opponent, new LCPacketCooldown("Coinflip", TimeUnit.SECONDS.toMillis(45L), this.opponentSide.getMaterial().getId()));
    }

    private boolean isCreator(Player player) {
        return this.creator.getUniqueId().equals(player.getUniqueId());
    }
}


