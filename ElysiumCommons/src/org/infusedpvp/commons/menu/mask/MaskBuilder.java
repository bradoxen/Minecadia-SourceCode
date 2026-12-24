
package org.infusedpvp.commons.menu.mask;

import java.util.HashMap;
import java.util.Map;
import org.infusedpvp.commons.menu.button.Button;

public class MaskBuilder {
    private String maskPattern;
    private Map<Character, Button> buttons;

    public MaskBuilder() {
    }

    public MaskBuilder pattern(String... pattern) {
        this.maskPattern = String.join("", pattern);
        return this;
    }

    public MaskBuilder button(char c, Button button) {
        if (this.buttons == null) {
            this.buttons = new HashMap();
        }

        this.buttons.put(c, button);
        return this;
    }

    public org.infusedpvp.commons.menu.mask.Mask build() {
        return new org.infusedpvp.commons.menu.mask.Mask2D(this.maskPattern, this.buttons);
    }
}
