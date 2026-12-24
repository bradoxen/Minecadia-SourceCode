package org.infusedpvp.features.types.disguise;

import co.aikar.commands.BaseCommand;
import co.aikar.commands.annotation.CommandAlias;
import co.aikar.commands.annotation.CommandCompletion;
import co.aikar.commands.annotation.CommandPermission;
import co.aikar.commands.annotation.Default;
import co.aikar.commands.annotation.Subcommand;
import com.massivecraft.factions.zcore.nbtapi.NBTItem;

import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.TimeUnit;

import net.milkbowl.vault.economy.Economy;
import net.minecraft.server.v1_8_R3.EntityInsentient;
import net.minecraft.server.v1_8_R3.EntityLiving;
import net.minecraft.server.v1_8_R3.World;
import net.minecraft.server.v1_8_R3.WorldServer;
import org.bukkit.Bukkit;
import org.bukkit.OfflinePlayer;
import org.bukkit.command.CommandSender;
import org.bukkit.craftbukkit.v1_8_R3.CraftWorld;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemFlag;
import org.bukkit.inventory.ItemStack;
import org.bukkit.potion.Potion;
import org.infusedpvp.commons.CommonsPlugin;
import org.infusedpvp.commons.item.ItemBuilder;
import org.infusedpvp.commons.menu.Menu;
import org.infusedpvp.commons.menu.button.Button;
import org.infusedpvp.commons.menu.button.ClickInformation;
import org.infusedpvp.commons.menu.type.chest.ChestMenu;
import org.infusedpvp.commons.utils.StringUtil;
import org.infusedpvp.commons.utils.TimeUnits;
import org.infusedpvp.features.types.disguise.data.DisguisePotionType;
import org.infusedpvp.features.types.disguise.service.DisguiseService;

@CommandAlias("disguisepotion|dpotion|dp|disguise")
public class DisguisePotionCommand extends BaseCommand {
    private final DisguisesFeature feature;

    Map<String, Long> currentCooldowns = new HashMap<>();

    private static final Set<String> SUPPORTED_ENTITIES = new HashSet<>(Arrays.asList("Bat", "Blaze", "CaveSpider", "Chicken", "Cow", "Creeper", "Enderman", "Endermite", "Ghast", "Guardian", "Horse", "IronGolem", "MagmaCube", "Mooshroom", "Ocelot", "Pig", "Rabbit", "Sheep", "Silverfish", "Skeleton", "Slime", "Snowman", "Spider", "Squid", "Villager", "Witch", "Wither", "Wolf", "Zombie", "PigZombie"));

    public DisguisePotionCommand(DisguisesFeature feature) {
        this.feature = feature;
    }

    @Default
    public void onDisguisePotion(Player player) {
        Menu menu = new ChestMenu("&8Disguise Potions", 3);
        for (int i = 10, start = i; i < (DisguisePotionType.values()).length + start; i++) {
            DisguisePotionType disguisePotionType = DisguisePotionType.values()[i - start];
            Potion potion = new Potion(disguisePotionType.getPotionType());
            ItemStack potionItem = new ItemBuilder(potion.toItemStack(1)).flag(ItemFlag.HIDE_POTION_EFFECTS).name(disguisePotionType.getPotionName()).lore("").lore("&aPrice: &f" + StringUtil.formatMoney(disguisePotionType.getPrice())).lore("").lore(disguisePotionType.getLoreLines());
            menu.setButton(i, new Button(potionItem, (player1, information) -> {
                long remaining = this.currentCooldowns.getOrDefault(player1.getName(), 0L) - System.currentTimeMillis();
                if (remaining > 0L) {
                    player1.sendMessage(this.feature.prefix("&7You need to wait &b{0} &7to buy another {1}&7.", TimeUnits.convertMillisToString(remaining), disguisePotionType.getPotionName()));
                    player1.closeInventory();
                    return;
                }
                Economy economy = CommonsPlugin.getInstance().getEconomy();
                if (economy.has(player1, disguisePotionType.getPrice())) {
                    economy.withdrawPlayer(player1, disguisePotionType.getPrice());
                    givePotion(player1, disguisePotionType);
                    player1.sendMessage(this.feature.prefix("&7Purchased " + disguisePotionType.getPotionName()));
                } else {
                    player1.sendMessage(this.feature.prefix("&cYou don't have enough money for this!"));
                    return;
                }
                this.currentCooldowns.put(player1.getName(), System.currentTimeMillis() + TimeUnit.SECONDS.toMillis(900L));
            }));
        }
        menu.show(player);
    }

    @Subcommand("give")
    @CommandCompletion("@disguisePotionTypes @players")
    @CommandPermission("commands.disguisepotion.admin")
    public void onGive(CommandSender sender, DisguisePotionType disguisePotionType, String targetName) {
        Player target = Bukkit.getPlayerExact(targetName);
        if (target != null) {
            givePotion(target, disguisePotionType);
            sender.sendMessage(this.feature.prefix("&aGave " + disguisePotionType.getPotionName() + " to " + targetName + "!"));
        } else {
            sender.sendMessage(this.feature.prefix("&cInvalid player!"));
        }
    }

    @Subcommand("disguise")
    @CommandPermission("commands.disguisepotion.admin")
    public void onDisguise(Player player, String entityType) {
        int entityID = player.getEntityId();
        DisguiseService disguiseService = this.feature.getDisguiseService();
        entityType = convertEntityType(entityType);
        EntityInsentient entity = createEntityFromType(entityType, player);
        if (entity == null) {
            player.sendMessage(this.feature.prefix("Invalid or unsupported entity type: " + entityType));
            return;
        }
        if (disguiseService.getDisguisedPlayers().put(entityID, player) == null) {
            disguiseService.disguisePlayer(player, true, entity);
            player.sendMessage(this.feature.prefix("Disguised as " + entityType));
        } else {
            disguiseService.getDisguisedPlayers().remove(entityID);
            disguiseService.undisguisePlayer(player);
            player.sendMessage(this.feature.prefix("Undisguised"));
        }
    }

    private EntityInsentient createEntityFromType(String entityType, Player player) {
        WorldServer world = ((CraftWorld) player.getWorld()).getHandle();
        try {
            if (!SUPPORTED_ENTITIES.contains(entityType)) {
                Bukkit.getLogger().warning("Unsupported entity type: " + entityType);
                return null;
            }
            Class<? extends EntityInsentient> entityClass = (Class) Class.forName("net.minecraft.server.v1_8_R3.Entity" + entityType);
            return entityClass.getConstructor(World.class).newInstance(world);
        } catch (ClassNotFoundException e) {
            Bukkit.getLogger().warning("Invalid entity type: " + entityType);
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }

    private String convertEntityType(String entityType) {
        String normalized = entityType.toLowerCase();
        switch (normalized) {
            case "irongolem":
                return "IronGolem";
            case "snowman":
                return "Snowman";
            case "pigzombie":
                return "PigZombie";
            case "cavespider":
                return "CaveSpider";
            case "magmacube":
                return "MagmaCube";
            case "mooshroom":
                return "MushroomCow";
        }
        return Character.toUpperCase(normalized.charAt(0)) + normalized.substring(1);
    }

    private void givePotion(Player player, DisguisePotionType disguisePotionType) {
        Potion potion = new Potion(disguisePotionType.getPotionType());
        ItemStack potionItem = new ItemBuilder(potion.toItemStack(1)).flag(ItemFlag.HIDE_POTION_EFFECTS).name(disguisePotionType.getPotionName()).lore(disguisePotionType.getLoreLines());
        NBTItem item = new NBTItem(potionItem);
        item.setString("disguise_potion", disguisePotionType.name());
        player.getInventory().addItem(item.getItem());
        player.updateInventory();
    }
}


