package org.infusedpvp.features.types.jackpot.data;

import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ThreadLocalRandom;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;
import java.util.stream.IntStream;

import org.bukkit.Bukkit;
import org.bukkit.OfflinePlayer;
import org.bukkit.entity.Player;
import org.infusedpvp.commons.CommonsPlugin;
import org.infusedpvp.commons.utils.StringUtil;
import org.infusedpvp.commons.utils.TimeUnits;
import org.infusedpvp.features.FeatureManager;
import org.infusedpvp.features.types.jackpot.JackpotFeature;
import org.infusedpvp.features.types.phases.MapPhaseManager;
import org.infusedpvp.features.types.phases.MapPhasesFeature;
import org.infusedpvp.features.types.phases.data.Phase;

public class Jackpot {
    private final Map<UUID, AtomicInteger> tickets;

    private final AtomicInteger zero;

    private final AtomicInteger ticketsSold;

    private final AtomicLong value;

    private final long drawTime;

    public Jackpot() {
        this.tickets = new HashMap<>();
        this.zero = new AtomicInteger();
        this.drawTime = System.currentTimeMillis() + TimeUnit.MINUTES.toMillis(20L);
        this.value = new AtomicLong(10000L);
        this.ticketsSold = new AtomicInteger();
    }

    public Jackpot(Map<UUID, AtomicInteger> tickets, long value, int ticketsSold) {
        this.tickets = tickets;
        this.zero = new AtomicInteger();
        this.drawTime = System.currentTimeMillis() + TimeUnit.MINUTES.toMillis(20L);
        this.value = new AtomicLong(value);
        this.ticketsSold = new AtomicInteger(ticketsSold);
    }

    public int getTaxCut() {
        MapPhaseManager mapPhaseManager = FeatureManager.getInstance().getByClass(MapPhasesFeature.class).getMapPhaseManager();
        Optional<Phase> currentPhaseOptional = mapPhaseManager.getCurrentPhase();
        if (currentPhaseOptional.isPresent() && currentPhaseOptional.get() == mapPhaseManager.getPhase("gambler"))
            return 1;
        return (int) (this.value.get() * 0.1D);
    }

    public long getFinalAmount() {
        return this.value.get() - getTaxCut();
    }

    public void sendInformation() {
        Bukkit.getOnlinePlayers().forEach(this::sendInformation);
    }

    public void sendInformation(Player player) {
        int tickets = this.tickets.getOrDefault(player.getUniqueId(), this.zero).get(), ticketsSold = this.ticketsSold.get();
        double percentage = (ticketsSold < 1) ? 0.0D : (tickets / ticketsSold);
        player.sendMessage(" ");
        player.sendMessage(StringUtil.center("&6&lJackpot Information"));
        player.sendMessage(StringUtil.center("&7Pot Value: &f" + StringUtil.formatMoney(this.value.get())));
        player.sendMessage(StringUtil.center("&7Tickets Sold: &f" + ticketsSold));
        player.sendMessage(StringUtil.center(String.format("&7Your Tickets: &f%d &7&o(%.2f%% of pot)", tickets, percentage * 100.0D)));
        player.sendMessage(StringUtil.center("&7Time Left: &f" + TimeUnits.getTimeUntil(new Timestamp(this.drawTime))));
        player.sendMessage(StringUtil.center("&7&o(Buy tickets using /jackpot buy)"));
        player.sendMessage(" ");
    }

    public void start() {
        JackpotFeature jackpotFeature = FeatureManager.getInstance().getByClass(JackpotFeature.class);
        Bukkit.broadcastMessage(" ");
        Bukkit.broadcastMessage(jackpotFeature.prefix("A new jackpot has opened! Buy tickets using /jackpot buy!"));
        Bukkit.broadcastMessage(" ");
    }

    public void chooseWinner() {
        JackpotFeature jackpotFeature = FeatureManager.getInstance().getByClass(JackpotFeature.class);
        if (this.ticketsSold.get() <= 0 || this.tickets.isEmpty()) {
            jackpotFeature.setJackpot(null);
            jackpotFeature.setNextJackpot(System.currentTimeMillis() + TimeUnit.HOURS.toMillis(2L));
            Bukkit.broadcastMessage(" ");
            Bukkit.broadcastMessage(jackpotFeature.prefix("&cNo one entered the jackpot this round so the ticket was not drawn."));
            Bukkit.broadcastMessage(" ");
            return;
        }
        ArrayList<UUID> uuids = new ArrayList<>();
        for (Map.Entry<UUID, AtomicInteger> entry : this.tickets.entrySet())
            IntStream.range(0, entry.getValue().get()).forEach(i -> uuids.add(entry.getKey()));
        Collections.shuffle(uuids);
        UUID winningUuid = uuids.get(ThreadLocalRandom.current().nextInt(uuids.size()));
        OfflinePlayer winner = Bukkit.getOfflinePlayer(winningUuid);
        int ticketsBought = this.tickets.get(winningUuid).get();
        double percentage = ticketsBought / this.ticketsSold.doubleValue() * 100.0D;
        Bukkit.broadcastMessage(" ");
        Bukkit.broadcastMessage(StringUtil.center("&6&lJackpot Winner"));
        Bukkit.broadcastMessage(StringUtil.center("&7Winner: &f" + winner.getName()));
        Bukkit.broadcastMessage(StringUtil.center("&7Earnings: &f" + StringUtil.formatMoney(getFinalAmount())));
        Bukkit.broadcastMessage(StringUtil.center(String.format("&7Tickets Bought: &f%d &7&o(%.2f%% of %d sold)", ticketsBought, percentage, this.ticketsSold.get())));
        Bukkit.broadcastMessage(" ");
        CommonsPlugin.getInstance().getEconomy().depositPlayer(winner, getFinalAmount());
        jackpotFeature.setJackpot(null);
        jackpotFeature.setNextJackpot(System.currentTimeMillis() + TimeUnit.HOURS.toMillis(1L));
    }

    public boolean buyTickets(Player player, int amount, int moneyAmount) {
        AtomicInteger tickets = this.tickets.computeIfAbsent(player.getUniqueId(), id -> new AtomicInteger());
        double currentPercentage = tickets.get() / this.ticketsSold.doubleValue();
        if (tickets.get() > 0 && currentPercentage >= 0.5D) {
            player.sendMessage(FeatureManager.getInstance().getByClass(JackpotFeature.class).prefix("&cYou cannot own more than 50% of the pot at a time. You currently own {0}% of the pot.", String.format("%.2f", currentPercentage * 100.0D)));
            return false;
        }
        this.value.getAndAdd(moneyAmount);
        this.ticketsSold.getAndAdd(amount);
        tickets.getAndAdd(amount);
        return true;
    }

    public Map<UUID, AtomicInteger> getTickets() {
        return this.tickets;
    }

    public AtomicInteger getZero() {
        return this.zero;
    }

    public AtomicInteger getTicketsSold() {
        return this.ticketsSold;
    }

    public AtomicLong getValue() {
        return this.value;
    }

    public long getDrawTime() {
        return this.drawTime;
    }
}


