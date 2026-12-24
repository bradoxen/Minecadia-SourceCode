package org.infusedpvp.factionextras.feature.printer.data;

import org.infusedpvp.commons.configuration.Configuration;
import org.infusedpvp.factionextras.FactionExtras;

public class PrinterFile extends Configuration {

    public PrinterFile() {
        super("printerdata", FactionExtras.getInstance());
    }

}
