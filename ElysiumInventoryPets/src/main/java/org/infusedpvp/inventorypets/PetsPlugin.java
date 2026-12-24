package org.infusedpvp.inventorypets;

import co.aikar.commands.InvalidCommandArgument;
import co.aikar.commands.PaperCommandManager;
import java.util.Arrays;
import java.util.stream.Collectors;
import org.bukkit.Material;
import org.bukkit.plugin.PluginManager;
import org.bukkit.plugin.java.JavaPlugin;
import org.infusedpvp.commons.runnable.RunnableBuilder;
import org.infusedpvp.features.commands.FounderItemsCommand;
import org.infusedpvp.inventorypets.commands.PetCommand;
import org.infusedpvp.inventorypets.commands.PetsMenuCommand;
import org.infusedpvp.inventorypets.data.FounderPetConfig;
import org.infusedpvp.inventorypets.items.FounderCollar;
import org.infusedpvp.inventorypets.listeners.PetEggListener;
import org.infusedpvp.inventorypets.listeners.PetHolsterListener;
import org.infusedpvp.inventorypets.listeners.PetListener;
import org.infusedpvp.inventorypets.listeners.PetSocketListener;
import org.infusedpvp.inventorypets.pets.FounderPet;
import org.infusedpvp.inventorypets.pets.InventoryPet;
import org.infusedpvp.inventorypets.pets.PetManager;
import org.infusedpvp.inventorypets.pets.type.common.ShieldPet;
import org.infusedpvp.inventorypets.pets.type.common.SilverfishPet;
import org.infusedpvp.inventorypets.pets.type.cursed.CagePet;
import org.infusedpvp.inventorypets.pets.type.cursed.HellHoundPet;
import org.infusedpvp.inventorypets.pets.type.cursed.MiragePet;
import org.infusedpvp.inventorypets.pets.type.cursed.ProteinPet;
import org.infusedpvp.inventorypets.pets.type.cursed.ShillingsPet;
import org.infusedpvp.inventorypets.pets.type.cursed.SpiderPet;
import org.infusedpvp.inventorypets.pets.type.cursed.SpiritPet;
import org.infusedpvp.inventorypets.pets.type.cursed.WizardPet;
import org.infusedpvp.inventorypets.pets.type.mythic.ChickenPet;
import org.infusedpvp.inventorypets.pets.type.mythic.ExperiencePet;
import org.infusedpvp.inventorypets.pets.type.mythic.IronGolemPet;
import org.infusedpvp.inventorypets.pets.type.mythic.KrakenPet;
import org.infusedpvp.inventorypets.pets.type.rare.CowPet;
import org.infusedpvp.inventorypets.pets.type.rare.CreeperPet;
import org.infusedpvp.inventorypets.pets.type.rare.DemonSlayerPet;
import org.infusedpvp.inventorypets.pets.type.rare.PigPet;
import org.infusedpvp.inventorypets.pets.type.seasonal.BeachBallPet;
import org.infusedpvp.inventorypets.pets.type.seasonal.LuckyCharmPet;
import org.infusedpvp.inventorypets.pets.type.seasonal.SlushyPet;
import org.infusedpvp.inventorypets.pets.type.seasonal.SnowGolemPet;
import org.infusedpvp.inventorypets.pets.type.seasonal.ThanksgivingPet;
import org.infusedpvp.inventorypets.pets.type.seasonal.TitanPet;
import org.infusedpvp.inventorypets.pets.type.seasonal.ValentinePet;
import org.infusedpvp.inventorypets.struct.PetTier;
import org.infusedpvp.inventorypets.tasks.PassivePetTask;
import org.infusedpvp.inventorypets.tasks.PetHatchCheckTask;
import org.infusedpvp.inventorypets.tasks.PetHatchTask;

public class PetsPlugin extends JavaPlugin {
  private PetManager petRegistry;
  
  private FounderPetConfig founderPetConfig;
  
  private PaperCommandManager paperCommandManager;
  
  public PetManager getPetRegistry() {
    return this.petRegistry;
  }
  
  public FounderPetConfig getFounderPetConfig() {
    return this.founderPetConfig;
  }
  
  public PaperCommandManager getPaperCommandManager() {
    return this.paperCommandManager;
  }
  
  public static PetsPlugin getInstance() {
    return getPlugin(PetsPlugin.class);
  }
  
  public void onEnable() {
    this.paperCommandManager = new PaperCommandManager(this);
    this.founderPetConfig = new FounderPetConfig();
    registerPets();
    registerCommands();
    registerListeners();
    registerTasks();

    FounderItemsCommand.getFounders().add(FounderCollar.getCollar());
  }
  
  private void registerPets() {
      this.petRegistry = new PetManager();
      Arrays.asList(new ShieldPet(), new ExperiencePet(), new ShillingsPet(), new ThanksgivingPet(), new ValentinePet(), new CowPet(), new IronGolemPet(), new CagePet(), new SpiderPet(), new WizardPet(), new CreeperPet(), new DemonSlayerPet(), new KrakenPet(), new ChickenPet(), new PigPet(), new SilverfishPet(), new HellHoundPet(), new BeachBallPet(), new ProteinPet(), new SnowGolemPet(), new TitanPet(), new SpiritPet(), new MiragePet(), new LuckyCharmPet()).forEach(pet -> this.petRegistry.registerPet(pet));
  }
  
  private void registerListeners() {
    PluginManager manager = getServer().getPluginManager();
    manager.registerEvents(new PetListener(this.petRegistry), this);
    manager.registerEvents(new PetEggListener(this.petRegistry), this);
    manager.registerEvents(new PetHolsterListener(), this);
    manager.registerEvents(new PetSocketListener(this), this);
  }
  
  private void registerCommands() {
    this.paperCommandManager.getCommandContexts().registerContext(InventoryPet.class, c -> {
          String arg = c.popFirstArg();
          InventoryPet pet = getPetRegistry().getByName(arg);
          if (pet != null)
            return pet; 
          throw new InvalidCommandArgument(getPetRegistry().prefix("&cThe pet '{0}' does not exist.", arg));
        });
    this.paperCommandManager.getCommandContexts().registerContext(PetTier.class, c -> {
          String arg = c.popFirstArg();
          PetTier petTier = PetTier.getByName(arg);
          if (petTier != null)
            return petTier; 
          throw new InvalidCommandArgument(getPetRegistry().prefix("&cThe pet tier '{0}' does not exist.", arg));
        });
    this.paperCommandManager.getCommandCompletions().registerCompletion("pets", c -> getPetRegistry().getPets().stream().map(InventoryPet::getInternalName).collect(Collectors.toList()));
    this.paperCommandManager.getCommandCompletions().registerStaticCompletion("petTiers", Arrays.stream(PetTier.values()).map(Enum::name).collect(Collectors.toList()));
    this.paperCommandManager.registerCommand(new PetCommand(this));
    this.paperCommandManager.registerCommand(new PetsMenuCommand());
  }
  
  private void registerTasks() {
    RunnableBuilder.bind(new PetHatchCheckTask(this.petRegistry)).runAsyncTimer(100L, 1200L);
    RunnableBuilder.bind(new PetHatchTask(this.petRegistry)).runAsyncTimer(300L, 1200L);
    RunnableBuilder.bind(new PassivePetTask(this.petRegistry)).runSyncTimer(200L, 120L);
  }
  
  public void onDisable() {
    CagePet.cages.values().forEach(CagePet::removeCage);
    SpiderPet.getWebs().forEach(b -> b.getBlock().setType(Material.AIR));
  }
}


/*
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.2.26
 */