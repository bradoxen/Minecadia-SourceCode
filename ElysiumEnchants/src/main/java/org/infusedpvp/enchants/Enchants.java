package org.infusedpvp.enchants;

import co.aikar.commands.InvalidCommandArgument;
import co.aikar.commands.PaperCommandManager;
import java.util.Arrays;
import java.util.stream.Collectors;

import org.bukkit.plugin.java.JavaPlugin;
import org.infusedpvp.commons.utils.StringUtil;
import org.infusedpvp.enchants.command.*;
import org.infusedpvp.enchants.enchant.EnchantManager;
import org.infusedpvp.enchants.enchant.EnchantType;
import org.infusedpvp.enchants.enchant.InfusedEnchant;
import org.infusedpvp.enchants.item.ItemManager;
import org.infusedpvp.enchants.listener.*;
import org.infusedpvp.enchants.struct.Rarity;

public class Enchants extends JavaPlugin {
  private static final String prefix = StringUtil.color("&d&lEnchants &8⤖ &7");
  
  private ArmorSpecialistListener specialistListener;
  
  public static String prefix(String message, Object... arguments) {
    return prefix + StringUtil.colorFormat(message, arguments);
  }
  
  public static Enchants getInstance() {
    return getPlugin(Enchants.class);
  }
  
  public void onEnable() {
    registerCommands();
    registerListeners();

    ItemManager.registerItems();
    EnchantManager.registerEnchants();
  }
  
  public void onDisable() {
    EnchantManager.unregisterEnchants();
  }
  
  private void registerCommands() {
    PaperCommandManager commandManager = new PaperCommandManager(this);
    commandManager.getCommandContexts().registerContext(EnchantType.class, c -> {
          String arg = c.popFirstArg();
          EnchantType enchantType = EnchantType.fromName(arg);
          if (enchantType != null)
            return enchantType; 
          throw new InvalidCommandArgument(prefix("The enchant type '{0}' does not exist.", arg));
        });
    commandManager.getCommandContexts().registerContext(InfusedEnchant.class, c -> {
          String arg = c.popFirstArg();
          EnchantType enchantType = EnchantType.fromName(arg.replace("_", " "));
          if (enchantType != null)
            return enchantType.getEnchant(); 
          throw new InvalidCommandArgument(prefix("The enchant '{0}' does not exist.", arg));
        });
    commandManager.getCommandContexts().registerContext(Rarity.class, c -> {
          String arg = c.popFirstArg();
          Rarity rarity = Rarity.getByName(arg);
          if (rarity != null)
            return rarity; 
          throw new InvalidCommandArgument(prefix("The rarity '{0}' does not exist.", arg));
        });

    commandManager.getCommandCompletions().registerStaticCompletion("enchants", Arrays.stream(EnchantType.values()).map(enchantType -> enchantType.getEnchant().name().replace(" ", "_")).collect(Collectors.toList()));
    commandManager.getCommandCompletions().registerStaticCompletion("rarities", Arrays.stream(Rarity.values()).map(Rarity::getName).collect(Collectors.toList()));

    commandManager.registerCommand(new BlenderCommand(), true);
    commandManager.registerCommand(new OrbCommand(), true);
    commandManager.registerCommand(new RandomEnchantCommand(), true);
    commandManager.registerCommand(new EnchantBookCommand(), true);
    commandManager.registerCommand(new EnchantPouchCommand(), true);
    commandManager.registerCommand(new ScrollCommand(), true);
    commandManager.registerCommand(new ShardCommand(), true);
    commandManager.registerCommand(new SoulCommand(), true);
    commandManager.registerCommand(new SplitSoulsCommand(), true);
    commandManager.registerCommand(new WithdrawSoulsCommand(), true);
    commandManager.registerCommand(new EnchantsCommand(), true);
    commandManager.registerCommand(new EnchanterCommand(), true);
    commandManager.registerCommand(new DupeCommand(), true);
    commandManager.registerCommand(new EnchantPasteCommand(), true);
    commandManager.registerCommand(new RefreshCommand());
      commandManager.registerCommand(new BlackSmithCommand(this));
    commandManager.registerCommand(new EnchantDebugCommand());
  }
  
  private void registerListeners() {
    Arrays.asList(new BlenderListener(), new EnchantListener(), new ItemListener(), new RenameListener(), new SlotListener(), new SoulListener(), new StarExtractListener(), new DamageIndicatorListener(), new DamageBuffListener(),
      this.specialistListener = new ArmorSpecialistListener(this))
      
      .forEach(listener -> getServer().getPluginManager().registerEvents(listener, this));
  }
  
  public ArmorSpecialistListener getSpecialistListener() {
    return this.specialistListener;
  }
}


/*
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.2.26
 */