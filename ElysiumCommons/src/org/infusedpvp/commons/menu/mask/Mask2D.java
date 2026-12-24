
package org.infusedpvp.commons.menu.mask;

import java.beans.ConstructorProperties;
import java.util.Map;
import java.util.Optional;
import org.infusedpvp.commons.menu.Menu;
import org.infusedpvp.commons.menu.button.Button;

public class Mask2D implements org.infusedpvp.commons.menu.mask.Mask {
    private final String maskPattern;
    private final Map<Character, Button> buttons;

    public Optional<Button> getButton(char c) {
        return Optional.ofNullable(this.buttons.get(c));
    }

    public void apply(Menu menu) {
        for(int i = 0; i < this.maskPattern.length(); ++i) {
            int c = this.maskPattern.charAt(i);
            Optional<Button> button = this.getButton((char)c);
            if (button.isPresent()) {
                menu.setButton(i, (Button)button.get());
            }
        }

    }

    @ConstructorProperties({"maskPattern", "buttons"})
    public Mask2D(String maskPattern, Map<Character, Button> buttons) {
        this.maskPattern = maskPattern;
        this.buttons = buttons;
    }
}
