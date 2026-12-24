package org.infusedpvp.features.types.disguise.data;

import java.util.Arrays;
import java.util.List;
import java.util.function.Function;

import net.minecraft.server.v1_8_R3.EntityLiving;
import net.minecraft.server.v1_8_R3.WorldServer;
import org.bukkit.potion.PotionType;
import org.infusedpvp.features.types.disguise.util.TimeFormatUtil;

public enum DisguisePotionType {
    COW("&cCow", net.minecraft.server.v1_8_R3.EntityCow::new, PotionType.INSTANT_DAMAGE, 25000, "&fPotion of &cCow", Arrays.asList("&7Cow I (" + TimeFormatUtil.getRemaining(300000L) + ")", "", "&5When Applied:", "&9Cow Disguise", "", "&7Expires when attacked"), 300),
    SHEEP("&fSheep", net.minecraft.server.v1_8_R3.EntitySheep::new, PotionType.SLOWNESS, 25000, "&fPotion of &fSheep", Arrays.asList("&7Sheep I (" + TimeFormatUtil.getRemaining(300000L) + ")", "", "&5When Applied:", "&9Sheep Disguise", "", "&7Expires when attacked"), 300),
    CHICKEN("&6Chicken", net.minecraft.server.v1_8_R3.EntityChicken::new, PotionType.FIRE_RESISTANCE, 150000, "&fPotion of &6Chicken", Arrays.asList("&7Chicken I (" + TimeFormatUtil.getRemaining(300000L) + ")", "", "&5When Applied:", "&9Chicken Disguise", "", "&7Expires when attacked"), 300),
    PIG("&dPig", net.minecraft.server.v1_8_R3.EntityPig::new, PotionType.REGEN, 25000, "&fPotion of &dPig", Arrays.asList("&7Pig I (" + TimeFormatUtil.getRemaining(300000L) + ")", "", "&5When Applied:", "&9Pig Disguise", "", "&7Expires when attacked"), 300),
    RABBIT("&bRabbit", net.minecraft.server.v1_8_R3.EntityRabbit::new, PotionType.SPEED, 150000, "&fPotion of &bRabbit", Arrays.asList("&7Rabbit I (" + TimeFormatUtil.getRemaining(300000L) + ")", "", "&5When Applied:", "&9Rabbit Disguise", "", "&7Expires when attacked"), 300),
    WOLF("&9Wolf", net.minecraft.server.v1_8_R3.EntityWolf::new, PotionType.JUMP, 25000, "&fPotion of &9Wolf", Arrays.asList("&7Wolf I (" + TimeFormatUtil.getRemaining(300000L) + ")", "", "&5When Applied:", "&9Wolf Disguise", "", "&7Expires when attacked"), 300),
    CREEPER("&aCreeper", net.minecraft.server.v1_8_R3.EntityCreeper::new, PotionType.POISON, 25000, "&fPotion of &aCreeper", Arrays.asList("&7Creeper I (" + TimeFormatUtil.getRemaining(300000L) + ")", "", "&5When Applied:", "&9Creeper Disguise", "", "&7Expires when attacked"), 300);

    DisguisePotionType(String displayName, Function<WorldServer, EntityLiving> entityTypeFunc, PotionType potionType, int price, String potionName, List<String> loreLines, int timeSeconds) {
        this.displayName = displayName;
        this.entityTypeFunc = entityTypeFunc;
        this.potionType = potionType;
        this.price = price;
        this.potionName = potionName;
        this.loreLines = loreLines;
        this.timeSeconds = timeSeconds;
    }

    private final String displayName;

    private final Function<WorldServer, EntityLiving> entityTypeFunc;

    private final PotionType potionType;

    private final int price;

    private final String potionName;

    private final List<String> loreLines;

    private final int timeSeconds;

    public String getDisplayName() {
        return this.displayName;
    }

    public Function<WorldServer, EntityLiving> getEntityTypeFunc() {
        return this.entityTypeFunc;
    }

    public PotionType getPotionType() {
        return this.potionType;
    }

    public int getPrice() {
        return this.price;
    }

    public String getPotionName() {
        return this.potionName;
    }

    public List<String> getLoreLines() {
        return this.loreLines;
    }

    public int getTimeSeconds() {
        return this.timeSeconds;
    }

    public int getTimeMillis() {
        return this.timeSeconds * 1000;
    }

    public String getTimeFormatted() {
        return TimeFormatUtil.getRemaining(getTimeMillis());
    }
}


 