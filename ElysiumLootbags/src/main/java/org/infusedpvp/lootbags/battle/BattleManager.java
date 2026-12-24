package org.infusedpvp.lootbags.battle;

import java.util.ArrayList;
import java.util.List;
import org.bukkit.inventory.ItemStack;
import org.infusedpvp.inventorypets.utils.SkullUtils;
import org.infusedpvp.lootbags.LootBagPlugin;

public class BattleManager {
  private final List<BattleInfo> activeBattles = new ArrayList<>();
  
  public List<BattleInfo> getActiveBattles() {
    return this.activeBattles;
  }
  
  private final ItemStack botHead = SkullUtils.fromUrl(SkullUtils.Type.ITEM, "http://textures.minecraft.net/texture/739481c453bda4f9f594521c50569b0585a6edbb2182475a5e3e23a582a7a13");
  
  public ItemStack getBotHead() {
    return this.botHead;
  }
  
  public static BattleManager getInstance() {
    return LootBagPlugin.getInstance().getBattleManager();
  }
}


/*
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.2.26
 */