package org.infusedpvp.enchants.enchant;

import com.rit.sucy.CustomEnchantment;
import com.rit.sucy.EnchantmentAPI;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import org.bukkit.entity.Player;
import org.bukkit.event.Listener;
import org.bukkit.plugin.Plugin;
import org.infusedpvp.enchants.Enchants;
import org.infusedpvp.enchants.util.LogUtil;

public class EnchantManager {
  private static final List<Player> debugging = new ArrayList<>();
  
  private static final HashMap<String, InfusedEnchant> infusedEnchants = new HashMap<>();
  
  public static void registerEnchants() {
    LogUtil.info("Attempting to register {0} enchants...", (EnchantType.values()).length);
    for (EnchantType enchantType : EnchantType.values()) {
      infusedEnchants.put(enchantType.getEnchant().name(), enchantType.getEnchant());
      CustomEnchantment enchant = enchantType.getEnchant();
      EnchantmentAPI.registerCustomEnchantment(enchant);
      if (enchant instanceof Listener)
        Enchants.getInstance().getServer().getPluginManager().registerEvents((Listener)enchant, Enchants.getInstance());
    } 
    LogUtil.info("Successfully registered {0} enchants.", (EnchantType.values()).length);
  }
  
  public static void unregisterEnchants() {
    for (EnchantType enchantType : EnchantType.values()) {
      CustomEnchantment enchant = enchantType.getEnchant();
      EnchantmentAPI.unregisterCustomEnchantment(enchant.name());
    } 
  }
  
  public static List<Player> getDebugging() {
    return debugging;
  }
  
  public static HashMap<String, InfusedEnchant> getInfusedEnchants() {
    return infusedEnchants;
  }
}


/*
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.2.26
 */