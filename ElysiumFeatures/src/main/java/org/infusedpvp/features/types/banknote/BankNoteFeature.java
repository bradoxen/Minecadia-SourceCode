package org.infusedpvp.features.types.banknote;

import com.massivecraft.factions.util.CC;
import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;
import org.infusedpvp.commons.item.ItemBuilder;
import org.infusedpvp.commons.utils.NumberUtils;
import org.infusedpvp.commons.utils.StringUtil;
import org.infusedpvp.features.Feature;
import org.infusedpvp.features.FeaturesPlugin;

public class BankNoteFeature extends Feature {
    private final String itemDisplay;

    private final Material itemMaterial;

    public BankNoteFeature() {
        super("Notes", "&9&lBank Notes &8➼ &7");
        this.itemDisplay = StringUtil.color("&8» &a&lBank Note &8«");
        this.itemMaterial = Material.PAPER;
    }

    public static int getMoneyValue(String value) {
        String numb_val = CC.strip(value.replaceAll(",", "").replace("$", "")).toLowerCase();
        numb_val = numb_val.replace("k", "000");
        numb_val = numb_val.replace("million", "000000");
        numb_val = numb_val.replace("billion", "000000000");
        numb_val = numb_val.replace("trillion", "000000000000");
        numb_val = numb_val.replace("mil", "000000");
        numb_val = numb_val.replace("bil", "000000000");
        numb_val = numb_val.replace("tril", "000000000000");
        numb_val = numb_val.replace("m", "000000");
        numb_val = numb_val.replace("b", "000000000");
        numb_val = numb_val.replace("t", "000000000000");
        return NumberUtils.parseIntOrNull(numb_val);
    }

    public void onEnable() {
        FeaturesPlugin.getInstance().getPaperCommandManager().registerCommand(new NoteCommand(this));
        FeaturesPlugin.getInstance().getPaperCommandManager().registerCommand(new GiveNoteCommand(this));
        registerListener(new NoteListener(this));
    }

    public ItemStack getNote(double amount) {
        return new ItemBuilder(this.itemMaterial).name(this.itemDisplay).lore(" ", "&fAmount: &a" + StringUtil.formatMoney(amount), " ", "&7Right Click me to deposit", "&7the money into your balance.", " ").glow();
    }

    public String getItemDisplay() {
        return this.itemDisplay;
    }

    public Material getItemMaterial() {
        return this.itemMaterial;
    }
}


 