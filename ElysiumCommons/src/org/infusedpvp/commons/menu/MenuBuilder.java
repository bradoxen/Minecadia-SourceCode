
package org.infusedpvp.commons.menu;

import java.util.HashMap;
import java.util.Map;
import org.infusedpvp.commons.menu.button.Button;
import org.infusedpvp.commons.menu.callback.MenuCloseCallback;
import org.infusedpvp.commons.menu.mask.Mask;
import org.infusedpvp.commons.menu.type.chest.ChestMenu;

public class MenuBuilder {
    private String title;
    private int size;
    private MenuCloseCallback closeCallback;
    private Map<Integer, Button> buttons;
    private Mask mask;

    public MenuBuilder() {
    }

    public MenuBuilder title(String title) {
        this.title = title;
        return this;
    }

    public MenuBuilder size(int size) {
        this.size = size;
        return this;
    }

    public MenuBuilder setButton(int index, Button button) {
        if (this.buttons == null) {
            this.buttons = new HashMap();
        }

        this.buttons.put(index, button);
        return this;
    }

    public MenuBuilder mask(Mask mask) {
        this.mask = mask;
        return this;
    }

    public Menu build() {
        Menu menu = new ChestMenu(this.title, this.size, this.closeCallback);
        if (this.mask != null) {
            menu.apply(this.mask);
        }

        if (this.buttons != null && !this.buttons.isEmpty()) {
            this.buttons.forEach(menu::setButton);
        }

        return menu;
    }

    public MenuBuilder setTitle(String title) {
        this.title = title;
        return this;
    }

    public MenuBuilder setSize(int size) {
        this.size = size;
        return this;
    }

    public MenuBuilder setCloseCallback(MenuCloseCallback closeCallback) {
        this.closeCallback = closeCallback;
        return this;
    }

    public MenuBuilder setButtons(Map<Integer, Button> buttons) {
        this.buttons = buttons;
        return this;
    }

    public MenuBuilder setMask(Mask mask) {
        this.mask = mask;
        return this;
    }
}
