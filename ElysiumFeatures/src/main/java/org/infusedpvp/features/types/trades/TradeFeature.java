package org.infusedpvp.features.types.trades;


import org.infusedpvp.commons.runnable.RunnableBuilder;
import org.infusedpvp.features.Feature;
import org.infusedpvp.features.FeaturesPlugin;
import org.infusedpvp.features.types.trades.data.Trade;
import org.infusedpvp.features.types.trades.task.TradeRequestTask;
import org.infusedpvp.features.types.trades.task.TradeTask;

public class TradeFeature extends Feature {
    public TradeFeature() {
        super("Trades", "&a&lTrade &8➼ &7");
    }

    public void onEnable() {
        FeaturesPlugin.getInstance().getPaperCommandManager().registerCommand(new TradeCommand(this));
        registerListener(new TradeListener());

        RunnableBuilder.bind(new TradeTask()).runSyncTimer(100L, 20L);
        RunnableBuilder.bind(new TradeRequestTask()).runAsyncTimer(1200L, 20L);
    }

    public void onDisable() {
        for (Trade wager : Trade.trades) {
            if (wager.isClosed()) ;
        }
    }
}


