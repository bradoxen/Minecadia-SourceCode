package org.infusedpvp.factionextras.feature.printer;

import lombok.Getter;
import lombok.Setter;
import org.bukkit.Bukkit;
import org.infusedpvp.factionextras.FactionExtras;
import org.infusedpvp.factionextras.feature.printer.command.PrinterCommand;
import org.infusedpvp.factionextras.feature.printer.data.PrinterFile;
import org.infusedpvp.factionextras.feature.printer.listener.PrinterListener;
import org.infusedpvp.factionextras.feature.printer.manager.PrinterManager;
import org.infusedpvp.features.Feature;

@Getter
@Setter
public class PrinterFeature extends Feature {

    private PrinterManager manager;
    private PrinterFile file;

    public PrinterFeature() {
        super("Printer", "&b&lPrinter &8➼ &7");
    }

    @Override
    public void onEnable() {
        this.manager = new PrinterManager(this);
        file = new PrinterFile();
        manager.onEnable();
        FactionExtras.getInstance().getPaperCommandManager().registerCommand(new PrinterCommand(this));
        Bukkit.getPluginManager().registerEvents(new PrinterListener(this), FactionExtras.getInstance());
    }

    @Override
    public void onDisable() {
        manager.disable();
    }
}
