package org.infusedpvp.kits.items;

import org.infusedpvp.features.FeatureManager;
import org.infusedpvp.features.types.clickitems.ClickItemFeature;
import org.infusedpvp.kits.items.impl.CooldownShard;

public class ItemManager {
  public ItemManager() {
    register();
  }
  
  private void register() {
    ClickItemFeature feature = FeatureManager.getInstance().getByClass(ClickItemFeature.class);
    feature.registerItem(new CooldownShard());
  }
}


/*
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.2.26
 */