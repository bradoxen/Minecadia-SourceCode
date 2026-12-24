
package org.infusedpvp.commons.menu.button;

import java.beans.ConstructorProperties;
import org.bukkit.event.inventory.ClickType;
import org.infusedpvp.commons.menu.Menu;

public class ClickInformation {
    private Menu menu;
    private org.infusedpvp.commons.menu.button.Button button;
    private ClickType clickType;

    public Menu getMenu() {
        return this.menu;
    }

    public org.infusedpvp.commons.menu.button.Button getButton() {
        return this.button;
    }

    public ClickType getClickType() {
        return this.clickType;
    }

    public void setMenu(Menu menu) {
        this.menu = menu;
    }

    public void setButton(org.infusedpvp.commons.menu.button.Button button) {
        this.button = button;
    }

    public void setClickType(ClickType clickType) {
        this.clickType = clickType;
    }

    @ConstructorProperties({"menu", "button", "clickType"})
    public ClickInformation(Menu menu, org.infusedpvp.commons.menu.button.Button button, ClickType clickType) {
        this.menu = menu;
        this.button = button;
        this.clickType = clickType;
    }
}
