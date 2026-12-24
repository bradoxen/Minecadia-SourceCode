package org.infusedpvp.features.types.deadmanchest;

import org.bukkit.Material;
import org.infusedpvp.features.Feature;
import org.infusedpvp.features.FeaturesPlugin;
import org.infusedpvp.features.types.deadmanchest.autostart.AutoStartService;
import org.infusedpvp.features.types.deadmanchest.game.DeadmanChestGame;
import org.infusedpvp.features.types.deadmanchest.service.WarzoneClaimService;
import org.infusedpvp.lootmanager.LootManagerPlugin;
import org.infusedpvp.lootmanager.manager.LootManager;

public class DeadmanChestFeature extends Feature {
    private WarzoneClaimService warzoneClaimService;

    private AutoStartService autoStartService;

    private DeadmanChestGame conquestGame;

    private LootManager lootManager;

    public WarzoneClaimService getWarzoneClaimService() {
        return this.warzoneClaimService;
    }

    public AutoStartService getAutoStartService() {
        return this.autoStartService;
    }

    public DeadmanChestGame getConquestGame() {
        return this.conquestGame;
    }

    public LootManager getLootManager() {
        return this.lootManager;
    }

    public DeadmanChestFeature() {
        super("DMC", "&3&lDead Man Chest &8➼ &7");
    }

    public void onEnable() {
        this.warzoneClaimService = new WarzoneClaimService(FeaturesPlugin.getInstance());
        this.autoStartService = new AutoStartService(FeaturesPlugin.getInstance());
        this.conquestGame = new DeadmanChestGame(FeaturesPlugin.getInstance());
        this.lootManager = LootManagerPlugin.getInstance().getLootTableManager();
        this.lootManager.addTable("Dead_Mans_Chest", Material.CHEST);
        FeaturesPlugin.getInstance().getPaperCommandManager().registerCommand(new DeadmanChestCommand(this));
    }

    public void onDisable() {
        this.warzoneClaimService.onDisable();
        this.conquestGame.stop(false);
    }
}


