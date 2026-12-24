package org.infusedpvp.armorsets.items;

import org.infusedpvp.features.FeatureManager;
import org.infusedpvp.features.types.clickitems.ClickItemFeature;

public class ItemsFeature {
  public void setup() {
    FeatureManager.getInstance().getByClass(ClickItemFeature.class).registerItem(new MysteryArmorSet());
    FeatureManager.getInstance().getByClass(ClickItemFeature.class).registerItem(new MysteryHeroicUpgradeItem());
    FeatureManager.getInstance().getByClass(ClickItemFeature.class).registerItem(new MysteryHookItem());
    FeatureManager.getInstance().getByClass(ClickItemFeature.class).registerItem(new MysteryHookExtraDamageItem());
    FeatureManager.getInstance().getByClass(ClickItemFeature.class).registerItem(new MysteryHookExtraSharpnessItem());
  }
}


/*
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.2.26
 */