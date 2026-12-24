
package org.infusedpvp.commons.menu.button;

import java.util.Optional;
import java.util.function.Supplier;
import org.bukkit.Material;
import org.bukkit.inventory.ItemFlag;
import org.bukkit.inventory.ItemStack;
import org.infusedpvp.commons.item.ItemBuilder;

public class Button {
    public static final Button PLACEHOLDER;
    private Supplier<ItemStack> stackSupplier;
    private boolean movable;
    private boolean update;
    private ButtonCallback callback;

    public Button() {
        this((ItemStack)null);
    }

    public Button(ItemStack stack) {
        this((ItemStack)stack, (ButtonCallback)null);
    }

    public Button(Supplier<ItemStack> stackSupplier) {
        this((Supplier)stackSupplier, (ButtonCallback)null);
    }

    public Button(ItemStack stack, ButtonCallback callback) {
        this(() -> {
            return stack;
        }, callback);
    }

    public Button(Supplier<ItemStack> stackSupplier, ButtonCallback callback) {
        this.stackSupplier = stackSupplier;
        this.callback = callback;
    }

    public static Button from(ItemStack stack) {
        return new Button(stack, (ButtonCallback)null);
    }

    public ItemStack getStack() {
        return (ItemStack)this.stackSupplier.get();
    }

    public Optional<ButtonCallback> getCallback() {
        return Optional.ofNullable(this.callback);
    }

    public Supplier<ItemStack> getStackSupplier() {
        return this.stackSupplier;
    }

    public boolean isMovable() {
        return this.movable;
    }

    public boolean isUpdate() {
        return this.update;
    }

    public Button setStackSupplier(Supplier<ItemStack> stackSupplier) {
        this.stackSupplier = stackSupplier;
        return this;
    }

    public Button setMovable(boolean movable) {
        this.movable = movable;
        return this;
    }

    public Button setUpdate(boolean update) {
        this.update = update;
        return this;
    }

    public Button setCallback(ButtonCallback callback) {
        this.callback = callback;
        return this;
    }

    static {
        PLACEHOLDER = from((new ItemBuilder(Material.STAINED_GLASS_PANE, (byte)7)).name(" ").flag(ItemFlag.HIDE_ATTRIBUTES));
    }
}
