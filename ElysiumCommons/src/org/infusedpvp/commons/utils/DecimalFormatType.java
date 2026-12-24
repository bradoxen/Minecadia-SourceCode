package org.infusedpvp.commons.utils;

import java.text.DecimalFormat;

public enum DecimalFormatType {
    MONEY(new DecimalFormat("#,###.##")),
    SECONDS(new DecimalFormat("#.#")),
    PERCENTAGE(new DecimalFormat("#.##")),
    LOCATION(new DecimalFormat("#.##"));

    private final DecimalFormat format;

    private DecimalFormatType(DecimalFormat format) {
        this.format = format;
    }

    public String format(Number value) {
        return this.format.format(value);
    }

    public DecimalFormat getFormat() {
        return this.format;
    }
}
