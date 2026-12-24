package org.infusedpvp.features.types.coinflip;

import co.aikar.commands.BukkitCommandCompletionContext;
import co.aikar.commands.BukkitCommandExecutionContext;
import co.aikar.commands.InvalidCommandArgument;
import com.massivecraft.factions.FPlayers;
import com.massivecraft.factions.iface.RelationParticipator;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

import lombok.Getter;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.OfflinePlayer;
import org.bukkit.SkullType;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemFlag;
import org.bukkit.inventory.ItemStack;
import org.infusedpvp.commons.CommonsPlugin;
import org.infusedpvp.commons.item.ItemBuilder;
import org.infusedpvp.commons.menu.Menu;
import org.infusedpvp.commons.menu.button.Button;
import org.infusedpvp.commons.menu.button.ClickInformation;
import org.infusedpvp.commons.menu.type.chest.ChestMenu;
import org.infusedpvp.commons.utils.Cooldown;
import org.infusedpvp.commons.utils.StringUtil;
import org.infusedpvp.features.Feature;
import org.infusedpvp.features.FeaturesPlugin;
import org.infusedpvp.features.types.coinflip.data.CoinFlipEntry;
import org.infusedpvp.features.types.coinflip.data.CoinFlipType;
import org.infusedpvp.features.types.coinflip.data.CoinFlipWager;
import org.infusedpvp.modules.ModulesPlugin;
import org.infusedpvp.modules.profiles.Profile;

public class CoinFlipFeature extends Feature {
    @Getter
    private final List<CoinFlipEntry> queue;

    @Getter
    private final List<CoinFlipWager> activeWagers;

    @Getter
    private final static Map<UUID, Cooldown> cooldowns = new HashMap<>();

    @Getter
    private Menu entryMenu;

    public CoinFlipFeature() {
        super("Coin_Flip", "&a&lCoin Flip &8➼ &7");
        this.queue = new ArrayList<>(8);
        this.activeWagers = new ArrayList<>();
    }

    public void onEnable() {
        loadMenu();
        FeaturesPlugin.getInstance().getPaperCommandManager().getCommandContexts().registerContext(CoinFlipType.class, c -> {
            String arg = c.popFirstArg().toUpperCase();
            try {
                CoinFlipType type = CoinFlipType.valueOf(arg);
                return type;
            } catch (Exception e) {
                throw new InvalidCommandArgument(prefix("&cThe CoinFlip Type '{0}' does not exist.", arg));
            }
        });
        FeaturesPlugin.getInstance().getPaperCommandManager().getCommandCompletions().registerCompletion("coinFlipType", c ->

                Arrays.stream(CoinFlipType.values())
                        .map(Enum::name)
                        .collect(Collectors.toList()));
        FeaturesPlugin.getInstance().getPaperCommandManager().registerCommand(new CoinFlipCommand(this));
        registerListener(new CoinFlipListener(this));
    }

    public void onDisable() {
        for (CoinFlipEntry entry : this.queue) {
            Player player = entry.getCreator();
            if (player == null)
                return;
            if (entry.getType() != CoinFlipType.GOLD) {
                CommonsPlugin.getInstance().getEconomy().depositPlayer(player, entry.getAmount());
                return;
            }
            Profile profile = ModulesPlugin.getInstance().getProfileManager().getProfile(player.getUniqueId());
            profile.setGold((int) (profile.getGold() + entry.getAmount()));
        }
    }

    private void loadMenu() {
        this.entryMenu = new ChestMenu("Coin Flip Queue", 1);
        this.entryMenu.setRefresh(true);
        for (int i = 0; i < 8; i++) {
            int I = i;
            this.entryMenu.setButton(I, new Button(() -> {
                if (I + 1 > this.queue.size())
                    return null;
                CoinFlipEntry entry = this.queue.get(I);
                if (entry == null)
                    return null;
                Player creator = entry.getCreator();
                boolean taxCut = (entry.getTaxCut() != 0L);
                ItemBuilder builder = new ItemBuilder(Material.SKULL_ITEM, (byte) SkullType.PLAYER.ordinal())
                        .name("&f&l" + creator.getName()).owner(creator.getName())

                        .lore(" ", "&e&lWager Type", "&f " +

                                entry.getType().getDisplayName(), "", "&e&lWager Amount", "&f " +

                                entry.getType().getIcon() + StringUtil.formatMoney(entry.getAmount()).replace("$", ""), "&f " + (taxCut ? (" &7&o-5% tax cut ($" +
                                StringUtil.formatMoney(entry.getTaxCut()) + "&7&o)") : " &7&o0% tax cut"), "");
                return builder.lore("&e&lChosen Side", "&f •  &7" + entry.getChosenSide().getFriendlyName(), " ", "&7Click to accept this coin flip wager.", "").flag(ItemFlag.HIDE_ATTRIBUTES);
            }, (player, clickInformation) -> {
                ItemStack itemStack = clickInformation.getButton().getStack();
                if (itemStack == null || itemStack.getType() == Material.AIR)
                    return;
                Player opponent = Bukkit.getPlayerExact(StringUtil.strip(itemStack.getItemMeta().getDisplayName()));
                if (opponent == null || !opponent.isOnline())
                    return;
                if (opponent.getUniqueId().equals(player.getUniqueId())) {
                    player.sendMessage(prefix("&cYou cannot make a wager against yourself."));
                    return;
                }
                CoinFlipEntry entry = getEntry(opponent);
                if (entry == null || entry.isStarted()) {
                    player.sendMessage(prefix("&cThis wager is no longer available."));
                    return;
                }
                CoinFlipType type = entry.getType();
                long amount = entry.getAmount();
                Profile profile = ModulesPlugin.getInstance().getProfileManager().getProfile(player.getUniqueId());
                if (type != CoinFlipType.GOLD) {
                    if (!CommonsPlugin.getInstance().getEconomy().has(player, amount)) {
                        player.sendMessage(prefix(StringUtil.insufficientBalanceMessage(player, amount, "to accept this wager")));
                        return;
                    }
                    CommonsPlugin.getInstance().getEconomy().withdrawPlayer(player, amount);
                } else {
                    if (amount > profile.getGold()) {
                        player.sendMessage(StringUtil.colorFormat("&cSadly, you need {0} gold to create this coin flip!", amount - profile.getGold()));
                        return;
                    }
                    profile.setGold((int) (profile.getGold() - amount));
                }
                this.queue.remove(entry);
                entry.setStarted(true);
                ChatColor relationColor = FPlayers.getInstance().getByPlayer(entry.getCreator()).getRelationTo(FPlayers.getInstance().getByPlayer(player)).getColor();
                entry.getCreator().sendMessage(prefix("{0}&7 has accepted your wager!", relationColor + player.getName()));
                player.sendMessage(prefix("You have accepted {0}&7's wager!", relationColor + entry.getCreator().getName()));
                CoinFlipWager wager = new CoinFlipWager(entry.getType(), entry.getAmount() * 2L, entry.getTaxCut(), entry.getCreator(), player, entry.getChosenSide(), entry.getChosenSide().getOpposite());
                wager.start();
                this.activeWagers.add(wager);
            }));
        }
        this.entryMenu.setButton(8, new Button(() -> {
            ItemBuilder itemBuilder = new ItemBuilder(Material.STAINED_GLASS_PANE).name("&a&lCoin Flip");
            itemBuilder.lore("", "&7Type &f/cf <amount> &7to enter", "&7the coin flip queue.", "&7Type &f/cf cancel&7 to cancel", "&7your current entry in the queue.", "", "&a&lWhat is Coin Flip?", "&fCoin flips are essentially", "&ffriendly wagers where you", "&fflip a coin, and if the coin", "&flands on your side, you win.", "");
            return itemBuilder.flag(ItemFlag.HIDE_ATTRIBUTES);
        }));
        this.entryMenu.buildInventory();
    }

    public CoinFlipEntry getEntry(Player player) {
        return this.queue.stream().filter(entry -> entry.getCreator().getUniqueId().equals(player.getUniqueId())).findFirst().orElse(null);
    }

    public CoinFlipWager getActiveWager(Player player) {
        return this.activeWagers.stream().filter(wager -> (wager.getCreator().getUniqueId().equals(player.getUniqueId()) || wager.getOpponent().getUniqueId().equals(player.getUniqueId()))).findFirst().orElse(null);
    }

    public CoinFlipEntry removeEntry(Player player) {
        CoinFlipEntry entry = getEntry(player);
        if (entry == null)
            return null;
        this.queue.remove(entry);
        return entry;
    }
}


