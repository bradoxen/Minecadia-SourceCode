package org.infusedpvp.features.types.coinflip;

import java.beans.ConstructorProperties;

import org.bukkit.OfflinePlayer;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerEvent;
import org.bukkit.event.player.PlayerKickEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.infusedpvp.commons.CommonsPlugin;
import org.infusedpvp.features.types.coinflip.data.CoinFlipEntry;
import org.infusedpvp.features.types.coinflip.data.CoinFlipType;
import org.infusedpvp.modules.ModulesPlugin;
import org.infusedpvp.modules.profiles.Profile;

public class CoinFlipListener implements Listener {
    private final CoinFlipFeature coinFlipFeature;

    @ConstructorProperties({"coinFlipFeature"})
    public CoinFlipListener(CoinFlipFeature coinFlipFeature) {
        this.coinFlipFeature = coinFlipFeature;
    }

    @EventHandler(priority = EventPriority.LOWEST)
    public void onKick(PlayerKickEvent event) {
        handleLeave(event);
    }

    @EventHandler(priority = EventPriority.LOWEST)
    public void onLeave(PlayerQuitEvent event) {
        handleLeave(event);
    }

    private void handleLeave(PlayerEvent event) {
        Player player = event.getPlayer();
        CoinFlipFeature.getCooldowns().remove(player.getUniqueId());
        CoinFlipEntry entry = this.coinFlipFeature.removeEntry(player);
        if (entry == null)
            return;
        if (entry.getType() == CoinFlipType.GOLD) {
            Profile profile = ModulesPlugin.getInstance().getProfileManager().getProfile(player.getUniqueId());
            profile.setGold((int) (profile.getGold() + entry.getAmount()));
        } else {
            CommonsPlugin.getInstance().getEconomy().depositPlayer(player, entry.getAmount());
        }
    }
}


