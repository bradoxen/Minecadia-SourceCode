
package org.infusedpvp.commons.menu.type.paginated;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.IntStream;
import org.bukkit.entity.Player;
import org.infusedpvp.commons.menu.Menu;
import org.infusedpvp.commons.menu.MenuType;
import org.infusedpvp.commons.menu.button.Button;
import org.infusedpvp.commons.menu.callback.MenuCloseCallback;
import org.infusedpvp.commons.menu.callback.MenuOpenCallback;
import org.infusedpvp.commons.menu.mask.Mask;
import org.infusedpvp.commons.menu.type.chest.ChestMenu;

public class PaginatedMenu implements Menu {
    private final String title;
    private final int size;
    private final int itemsPerPage;
    private final Button[] setButtons;
    private final List<Button> allButtons;
    private Menu[] pages;
    private int currentPage;
    private boolean refresh;
    private MenuOpenCallback openCallback;

    public PaginatedMenu(String title, int size, int itemsPerPage) {
        this.title = title;
        this.size = size *= size % 9 == 0 ? 1 : 9;
        this.currentPage = 1;
        this.itemsPerPage = itemsPerPage;
        this.setButtons = new Button[size];
        this.allButtons = new ArrayList();
    }

    public String getTitle(int page) {
        return String.format("%s - %d/%d", this.title, page, this.getPages());
    }

    public int getPages() {
        int buttons = this.allButtons.isEmpty() ? 1 : this.allButtons.size();
        return (int)Math.ceil((double)((float)buttons / (float)this.itemsPerPage));
    }

    public void switchPage(Player player, int id) {
        if ((this.currentPage += id) <= 0) {
            this.currentPage = this.getPages();
        } else if (this.currentPage > this.getPages()) {
            this.currentPage = 1;
        }

        this.show(player);
    }

    public MenuType getType() {
        return MenuType.CHEST;
    }

    public String getTitle() {
        return this.getTitle(this.currentPage);
    }

    public int getSize() {
        return this.size;
    }

    public void show(Player player) {
        Menu page = this.pages[this.currentPage - 1];
        page.buildInventory();
        page.show(player);
    }

    public void close(Player player) {
        this.pages[this.currentPage - 1].close(player);
    }

    public boolean isRefresh() {
        return this.refresh;
    }

    public void setRefresh(boolean refresh) {
        this.refresh = refresh;
    }

    public void buildInventory() {
        this.pages = new Menu[this.getPages()];
        IntStream.range(0, this.pages.length).forEach((i) -> {
            Menu page = this.pages[i] = new ChestMenu(this.getTitle(i + 1), this.getSize());
            page.setRefresh(this.isRefresh());

            int startIndex;
            for(startIndex = 0; startIndex < this.setButtons.length; ++startIndex) {
                page.setButton(startIndex, this.setButtons[startIndex]);
            }

            startIndex = Math.max(i * this.itemsPerPage, 0);
            int stopIndex = Math.min(startIndex + this.itemsPerPage, this.allButtons.size());

            for(int j = startIndex; j < stopIndex; ++j) {
                Button button = (Button)this.allButtons.get(j);
                if (button == null) {
                    break;
                }

                page.addButton(button);
            }

            page.setButton(this.size - 9, new org.infusedpvp.commons.menu.type.paginated.PageButton(-1, this));
            page.setButton(this.size - 1, new org.infusedpvp.commons.menu.type.paginated.PageButton(1, this));
        });
    }

    public void buildInventory(Player player) {
        this.buildInventory();
    }

    public void fill(Button button) {
        for(int i = 0; i < this.setButtons.length; ++i) {
            if (this.setButtons[i] == null) {
                this.setButton(i, button);
            }
        }

    }

    public void fillSides(Button button) {
        int size = this.getSize();
        int rows = size / 9;
        if (rows >= 3) {
            int lr;
            for(lr = 0; lr <= 8; ++lr) {
                this.setButton(lr, button);
            }

            for(lr = 8; lr < size - 9; lr += 9) {
                int lastSlot = lr + 1;
                this.setButton(lr, button);
                this.setButton(lastSlot, button);
            }

            for(lr = size - 9; lr < size; ++lr) {
                this.setButton(lr, button);
            }
        }

    }

    public Optional<Button> getButton(int index) {
        return Optional.ofNullable(this.setButtons[index]);
    }

    public Menu addButton(Button button) {
        this.allButtons.add(button);
        return this;
    }

    public Menu setButton(int index, Button button) {
        this.setButtons[index] = button;
        return this;
    }

    public Optional<MenuCloseCallback> getCloseCallback() {
        return Optional.empty();
    }

    public Menu setCloseCallback(MenuCloseCallback closeCallback) {
        return this;
    }

    public Optional<MenuOpenCallback> getOpenCallback() {
        return Optional.ofNullable(this.openCallback);
    }

    public Menu setOpenCallback(MenuOpenCallback openCallback) {
        this.openCallback = openCallback;
        return this;
    }

    public Menu apply(Mask mask) {
        mask.apply(this);
        return this;
    }

    public void clear() {
        this.allButtons.clear();
        IntStream.range(0, this.setButtons.length).forEach((i) -> {
            this.setButtons[i] = null;
        });
    }

    public int getItemsPerPage() {
        return this.itemsPerPage;
    }

    public Button[] getSetButtons() {
        return this.setButtons;
    }

    public List<Button> getAllButtons() {
        return this.allButtons;
    }

    public int getCurrentPage() {
        return this.currentPage;
    }
}
