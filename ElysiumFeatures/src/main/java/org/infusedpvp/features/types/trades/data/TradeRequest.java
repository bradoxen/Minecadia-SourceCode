package org.infusedpvp.features.types.trades.data;

import java.util.Iterator;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

import org.bukkit.entity.Player;
import org.infusedpvp.commons.utils.Cooldown;
import org.infusedpvp.commons.utils.LocUtil;
import org.infusedpvp.commons.utils.StringUtil;
import org.infusedpvp.features.FeatureManager;
import org.infusedpvp.features.types.trades.TradeFeature;
import org.infusedpvp.features.utils.JsonMessage;

public class TradeRequest {
    private static final Set<TradeRequest> requests = ConcurrentHashMap.newKeySet();

    private final Player playerOne;
    private final Player playerTwo;

    private final Cooldown expiry;

    public TradeRequest(Player playerOne, Player playerTwo) {
        this.playerOne = playerOne;
        this.playerTwo = playerTwo;

        this.expiry = new Cooldown(60L);

        requests.add(this);
    }

    public static TradeRequest getRequest(Player player) {
        return requests.stream().filter(request -> (request.getPlayerOne().getUniqueId().equals(player.getUniqueId()) || request.getPlayerTwo().getUniqueId().equals(player.getUniqueId()))).findFirst().orElse(null);
    }

    public static Iterator<TradeRequest> iterator() {
        return requests.iterator();
    }

    public void send() {
        this.playerTwo.sendMessage(" ");
        this.playerTwo.sendMessage(StringUtil.center("&a&lTrade Request"));
        this.playerTwo.sendMessage(StringUtil.center("&7Player: &f" + this.playerOne.getName()));
        new JsonMessage().append(StringUtil.repeat(" ", StringUtil.center("&a&lACCEPT &for &c&lDECLINE").length() / 2)).save().append(StringUtil.color("&a&lACCEPT")).setHoverAsTooltip(StringUtil.color("&7Click to accept the trade request from " + this.playerOne.getName() + ".")).setClickAsExecuteCmd("/trade accept " + this.playerOne.getName()).save().append(StringUtil.color(" &for ")).save().append(StringUtil.color("&c&lDECLINE")).setHoverAsTooltip(StringUtil.color("&7Click to decline the trade request from " + this.playerOne.getName() + ".")).setClickAsExecuteCmd("/trade deny " + this.playerOne.getName()).save().send(this.playerTwo);
        this.playerTwo.sendMessage(" ");
    }

    public void accept() {
        TradeFeature feature = FeatureManager.getInstance().getByClass(TradeFeature.class);
        requests.remove(this);

        this.playerOne.sendMessage(feature.prefix("{0} has accepted your trade request.", this.playerTwo.getName()));
        this.playerTwo.sendMessage(feature.prefix("You have accepted a trade request from {0}.", this.playerOne.getName()));

        new Trade(this.playerOne, this.playerTwo).open();
    }

    public void decline() {
        requests.remove(this);
        TradeFeature feature = FeatureManager.getInstance().getByClass(TradeFeature.class);
        this.playerTwo.sendMessage(feature.prefix("You have declined a trade request from {0}.", this.playerOne.getName()));
    }

    public boolean isExpired() {
        return this.expiry.isOver();
    }

    public boolean isInvalid() {
        return (!this.playerOne.isValid() || !this.playerTwo.isValid() || this.playerOne.getWorld() != this.playerTwo.getWorld() || this.playerOne.getLocation().distanceSquared(this.playerTwo.getLocation()) > 100.0D || LocUtil.canPvp(this.playerOne, this.playerOne.getLocation()) || LocUtil.canPvp(this.playerTwo, this.playerTwo.getLocation()));
    }

    public Player getPlayerOne() {
        return this.playerOne;
    }

    public Player getPlayerTwo() {
        return this.playerTwo;
    }

    public Cooldown getExpiry() {
        return this.expiry;
    }
}


