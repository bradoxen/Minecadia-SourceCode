package org.infusedpvp.features.types.jackpot;

import java.io.File;
import java.io.IOException;
import java.util.concurrent.TimeUnit;

import org.bukkit.Material;
import org.bukkit.OfflinePlayer;
import org.bukkit.entity.Player;
import org.infusedpvp.commons.CommonsPlugin;
import org.infusedpvp.commons.item.ItemBuilder;
import org.infusedpvp.commons.menu.Menu;
import org.infusedpvp.commons.menu.button.Button;
import org.infusedpvp.commons.menu.button.ClickInformation;
import org.infusedpvp.commons.menu.type.chest.ChestMenu;
import org.infusedpvp.commons.runnable.RunnableBuilder;
import org.infusedpvp.commons.utils.StringUtil;
import org.infusedpvp.features.Feature;
import org.infusedpvp.features.FeaturesPlugin;
import org.infusedpvp.features.types.jackpot.data.Jackpot;

public class JackpotFeature extends Feature {
    private File file;

    private Jackpot jackpot;

    private long nextJackpot;

    private Menu buyMenu;

    private int[] costs;

    public JackpotFeature() {
        super("Jackpot", "&6&lJackpot &8➼ &7");
        (this.costs = new int[5])[0] = 5000;
        this.costs[1] = 25000;
        this.costs[2] = 50000;
        this.costs[3] = 75000;
        this.costs[4] = 100000;
    }

    public void onEnable() {
        try {
            this.file = new File(FeaturesPlugin.getInstance().getDataFolder(), "data" + File.separator + "jackpot.json");
            if (!this.file.exists()) {
                new File(FeaturesPlugin.getInstance().getDataFolder(), "data").mkdirs();
                try {
                    this.file.createNewFile();
                } catch (IOException ex2) {
                    throw new Exception("Unabled to create jackpot data file.");
                }
            }
            loadJackpot();
        } catch (Exception ex) {
            ex.printStackTrace();
        }
        FeaturesPlugin.getInstance().getPaperCommandManager().registerCommand(new JackpotCommand(this));
        RunnableBuilder.bind(() -> {
            if (this.jackpot != null && this.jackpot.getDrawTime() <= System.currentTimeMillis()) {
                this.jackpot.chooseWinner();
            } else if (this.jackpot == null && this.nextJackpot <= System.currentTimeMillis()) {
                (this.jackpot = new Jackpot()).start();
            }
        }).runAsyncTimer(450L, 20L);
        RunnableBuilder.bind(() -> {
            if (this.jackpot != null)
                this.jackpot.sendInformation();
        }).runAsyncTimer(500L, 20L * TimeUnit.MINUTES.toSeconds(15L));
        this.nextJackpot = System.currentTimeMillis() + TimeUnit.HOURS.toMillis(1L);
        loadBuyMenu();
    }

    public void onDisable() {
        if (this.jackpot != null)
            saveJackpot();
    }

    private void loadBuyMenu() {
        this.buyMenu = new ChestMenu("Buy Tickets", 1);
        this.buyMenu.setButton(1, Button.PLACEHOLDER);
        this.buyMenu.setButton(3, Button.PLACEHOLDER);
        this.buyMenu.setButton(5, Button.PLACEHOLDER);
        this.buyMenu.setButton(7, Button.PLACEHOLDER);
        for (int i = 0; i < 5; i++) {
            int cost = this.costs[i];
            int ticketAmount = (i == 0) ? 1 : (i * 5);
            this.buyMenu.addButton(new Button(new ItemBuilder(Material.PAPER).name(ticketAmount + "x Tickets").lore("&7Buy tickets in order to", "&7enter the jackpot.", " ", "&6&fCost: " + StringUtil.formatMoney(cost).replace("$", "&2$&a"), " ", "&aClick to buy " + ticketAmount + "x Tickets."), (player, clickInformation) -> {
                if (this.jackpot == null) {
                    player.sendMessage(prefix("&cThere is no active jackpot right now."));
                    return;
                }
                if (!CommonsPlugin.getInstance().getEconomy().has(player, cost)) {
                    player.sendMessage(prefix(StringUtil.insufficientBalanceMessage(player, cost, "to buy these tickets")));
                    return;
                }
                if (this.jackpot.buyTickets(player, ticketAmount, cost)) {
                    CommonsPlugin.getInstance().getEconomy().withdrawPlayer(player, cost);
                    player.sendMessage(prefix("You bought " + ticketAmount + "x ticket(s) for {0}.", StringUtil.formatMoney(cost)));
                }
            }));
        }
        this.buyMenu.buildInventory();
    }

    private void loadJackpot() throws IOException {
    }

    private void saveJackpot() {
        this.jackpot.chooseWinner();
    }

    public File getFile() {
        return this.file;
    }

    public void setFile(File file) {
        this.file = file;
    }

    public Jackpot getJackpot() {
        return this.jackpot;
    }

    public void setJackpot(Jackpot jackpot) {
        this.jackpot = jackpot;
    }

    public long getNextJackpot() {
        return this.nextJackpot;
    }

    public void setNextJackpot(long nextJackpot) {
        this.nextJackpot = nextJackpot;
    }

    public Menu getBuyMenu() {
        return this.buyMenu;
    }

    public void setBuyMenu(Menu buyMenu) {
        this.buyMenu = buyMenu;
    }

    public int[] getCosts() {
        return this.costs;
    }

    public void setCosts(int[] costs) {
        this.costs = costs;
    }
}


