// Decompiled with: FernFlower
// Class Version: 8
package org.infusedpvp.enchants.enchant;

import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;
import org.infusedpvp.enchants.enchant.armor.AngelicEnchant;
import org.infusedpvp.enchants.enchant.armor.ArmoredEnchant;
import org.infusedpvp.enchants.enchant.armor.DeathbringerEnchant;
import org.infusedpvp.enchants.enchant.armor.DemonicAuraEnchant;
import org.infusedpvp.enchants.enchant.armor.DivineEnlightedEnchant;
import org.infusedpvp.enchants.enchant.armor.DodgeEnchant;
import org.infusedpvp.enchants.enchant.armor.EnderShiftEnchant;
import org.infusedpvp.enchants.enchant.armor.EnlightedEnchant;
import org.infusedpvp.enchants.enchant.armor.EqualizerEnchant;
import org.infusedpvp.enchants.enchant.armor.ExplosiveImmunityEnchant;
import org.infusedpvp.enchants.enchant.armor.FearlessEnchant;
import org.infusedpvp.enchants.enchant.armor.FrozenEnchant;
import org.infusedpvp.enchants.enchant.armor.GodlyHealthBoostEnchant;
import org.infusedpvp.enchants.enchant.armor.GuardiansEnchant;
import org.infusedpvp.enchants.enchant.armor.HealthBoostEnchant;
import org.infusedpvp.enchants.enchant.armor.HeavyEnchant;
import org.infusedpvp.enchants.enchant.armor.HoarderEnchant;
import org.infusedpvp.enchants.enchant.armor.IcyVeinsEnchant;
import org.infusedpvp.enchants.enchant.armor.JudgementEnchant;
import org.infusedpvp.enchants.enchant.armor.LevelUpEnchant;
import org.infusedpvp.enchants.enchant.armor.LifeEssenceEnchant;
import org.infusedpvp.enchants.enchant.armor.LuckyEnchant;
import org.infusedpvp.enchants.enchant.armor.MirrorEnchant;
import org.infusedpvp.enchants.enchant.armor.ObsidianShieldEnchant;
import org.infusedpvp.enchants.enchant.armor.OmniJudgementEnchant;
import org.infusedpvp.enchants.enchant.armor.PlanetaryDeathbringerEnchant;
import org.infusedpvp.enchants.enchant.armor.PlatemailEnchant;
import org.infusedpvp.enchants.enchant.armor.ReinforcedEnchant;
import org.infusedpvp.enchants.enchant.armor.ReinforcedTankEnchant;
import org.infusedpvp.enchants.enchant.armor.RotAndDecayEnchant;
import org.infusedpvp.enchants.enchant.armor.SpectralEnchant;
import org.infusedpvp.enchants.enchant.armor.SpikedEnchant;
import org.infusedpvp.enchants.enchant.armor.TankEnchant;
import org.infusedpvp.enchants.enchant.armor.TimeHealEnchant;
import org.infusedpvp.enchants.enchant.armor.TitanForgedEnchant;
import org.infusedpvp.enchants.enchant.armor.UnholyEnchant;
import org.infusedpvp.enchants.enchant.armor.ValorEnchant;
import org.infusedpvp.enchants.enchant.armor.WildMarkEnchant;
import org.infusedpvp.enchants.enchant.armor.boots.AbyssEnchant;
import org.infusedpvp.enchants.enchant.armor.boots.AntiGravityEnchant;
import org.infusedpvp.enchants.enchant.armor.boots.JumpEnchant;
import org.infusedpvp.enchants.enchant.armor.boots.MetaphysicalEnchant;
import org.infusedpvp.enchants.enchant.armor.boots.PyromaniacEnchant;
import org.infusedpvp.enchants.enchant.armor.boots.RocketEscapeEnchant;
import org.infusedpvp.enchants.enchant.armor.boots.SpeedEnchant;
import org.infusedpvp.enchants.enchant.armor.chestplates.AegisEnchant;
import org.infusedpvp.enchants.enchant.armor.chestplates.BackboneEnchant;
import org.infusedpvp.enchants.enchant.armor.chestplates.BloodLustEnchant;
import org.infusedpvp.enchants.enchant.armor.chestplates.BombAuraEnchant;
import org.infusedpvp.enchants.enchant.armor.chestplates.DiminishEnchant;
import org.infusedpvp.enchants.enchant.armor.chestplates.FatEnchant;
import org.infusedpvp.enchants.enchant.armor.chestplates.VengefulDiminishEnchant;
import org.infusedpvp.enchants.enchant.armor.helmets.AntiLifeEnchant;
import org.infusedpvp.enchants.enchant.armor.helmets.AquaticEnchant;
import org.infusedpvp.enchants.enchant.armor.helmets.BatVisionEnchant;
import org.infusedpvp.enchants.enchant.armor.helmets.ClarityEnchant;
import org.infusedpvp.enchants.enchant.armor.helmets.CursedMarkEnchant;
import org.infusedpvp.enchants.enchant.armor.helmets.DrunkEnchant;
import org.infusedpvp.enchants.enchant.armor.helmets.ImplantsEnchant;
import org.infusedpvp.enchants.enchant.armor.leggings.LifebloomEnchant;
import org.infusedpvp.enchants.enchant.armor.leggings.NatureWrathEnchantment;
import org.infusedpvp.enchants.enchant.tools.AutoSmeltEnchant;
import org.infusedpvp.enchants.enchant.tools.DetonateEnchant;
import org.infusedpvp.enchants.enchant.tools.HasteEnchant;
import org.infusedpvp.enchants.enchant.tools.ObsidianBreakerEnchant;
import org.infusedpvp.enchants.enchant.tools.TrayEnchant;
import org.infusedpvp.enchants.enchant.weapons.BlindEnchant;
import org.infusedpvp.enchants.enchant.weapons.CrushingEnchant;
import org.infusedpvp.enchants.enchant.weapons.DazeEnchant;
import org.infusedpvp.enchants.enchant.weapons.EradicateEnchant;
import org.infusedpvp.enchants.enchant.weapons.ExecuteEnchant;
import org.infusedpvp.enchants.enchant.weapons.GhostbusterEnchant;
import org.infusedpvp.enchants.enchant.weapons.HellforgedEnchant;
import org.infusedpvp.enchants.enchant.weapons.KillstreakEnchant;
import org.infusedpvp.enchants.enchant.weapons.KingslayerEnchant;
import org.infusedpvp.enchants.enchant.weapons.RageEnchant;
import org.infusedpvp.enchants.enchant.weapons.ShackleEnchant;
import org.infusedpvp.enchants.enchant.weapons.ShockEnchant;
import org.infusedpvp.enchants.enchant.weapons.TitanTrapEnchant;
import org.infusedpvp.enchants.enchant.weapons.TrapEnchant;
import org.infusedpvp.enchants.enchant.weapons.TrickshotEnchant;
import org.infusedpvp.enchants.enchant.weapons.axes.BleedEnchant;
import org.infusedpvp.enchants.enchant.weapons.axes.BlessedEnchant;
import org.infusedpvp.enchants.enchant.weapons.axes.CleaveEnchant;
import org.infusedpvp.enchants.enchant.weapons.axes.CorruptionEnchant;
import org.infusedpvp.enchants.enchant.weapons.axes.DeepBleedEnchant;
import org.infusedpvp.enchants.enchant.weapons.axes.DualWieldEnchant;
import org.infusedpvp.enchants.enchant.weapons.axes.EnforcerEnchant;
import org.infusedpvp.enchants.enchant.weapons.axes.EnrageEnchant;
import org.infusedpvp.enchants.enchant.weapons.axes.InsanityEnchant;
import org.infusedpvp.enchants.enchant.weapons.axes.ObliterateEnchant;
import org.infusedpvp.enchants.enchant.weapons.axes.PetrifyEnchant;
import org.infusedpvp.enchants.enchant.weapons.axes.PummelEnchant;
import org.infusedpvp.enchants.enchant.weapons.bows.ArrowLifestealEnchant;
import org.infusedpvp.enchants.enchant.weapons.bows.CriticalShotEnchant;
import org.infusedpvp.enchants.enchant.weapons.bows.EntangleEnchant;
import org.infusedpvp.enchants.enchant.weapons.bows.HolySmiteEnchant;
import org.infusedpvp.enchants.enchant.weapons.bows.LethalShotEnchant;
import org.infusedpvp.enchants.enchant.weapons.bows.RicochetEnchant;
import org.infusedpvp.enchants.enchant.weapons.bows.SoulshotEnchant;
import org.infusedpvp.enchants.enchant.weapons.bows.TeleblockEnchant;
import org.infusedpvp.enchants.enchant.weapons.bows.TeleportationEnchant;
import org.infusedpvp.enchants.enchant.weapons.bows.ZeusEnchant;
import org.infusedpvp.enchants.enchant.weapons.rods.GrapplerEnchant;
import org.infusedpvp.enchants.enchant.weapons.rods.RodShotEnchant;
import org.infusedpvp.enchants.enchant.weapons.swords.AllergyEnchant;
import org.infusedpvp.enchants.enchant.weapons.swords.AssassinEnchant;
import org.infusedpvp.enchants.enchant.weapons.swords.ChefEnchant;
import org.infusedpvp.enchants.enchant.weapons.swords.DeathCurseEnchant;
import org.infusedpvp.enchants.enchant.weapons.swords.DecimateEnchant;
import org.infusedpvp.enchants.enchant.weapons.swords.DemonicLifestealEnchant;
import org.infusedpvp.enchants.enchant.weapons.swords.DivineImmolationEnchant;
import org.infusedpvp.enchants.enchant.weapons.swords.DoubleStrikeEnchant;
import org.infusedpvp.enchants.enchant.weapons.swords.FeatherweightEnchant;
import org.infusedpvp.enchants.enchant.weapons.swords.HalloweenifyEnchant;
import org.infusedpvp.enchants.enchant.weapons.swords.IceAspectEnchant;
import org.infusedpvp.enchants.enchant.weapons.swords.InquisitiveEnchant;
import org.infusedpvp.enchants.enchant.weapons.swords.InsomniaEnchant;
import org.infusedpvp.enchants.enchant.weapons.swords.InternalEnchant;
import org.infusedpvp.enchants.enchant.weapons.swords.InversionEnchant;
import org.infusedpvp.enchants.enchant.weapons.swords.JewelsEnchant;
import org.infusedpvp.enchants.enchant.weapons.swords.LifestealEnchant;
import org.infusedpvp.enchants.enchant.weapons.swords.LockdownEnchant;
import org.infusedpvp.enchants.enchant.weapons.swords.MasterInquisitiveEnchant;
import org.infusedpvp.enchants.enchant.weapons.swords.PlunderEnchant;
import org.infusedpvp.enchants.enchant.weapons.swords.PurgeEnchant;
import org.infusedpvp.enchants.enchant.weapons.swords.SabotageEnchant;
import org.infusedpvp.enchants.enchant.weapons.swords.ShadowAssassinEnchant;
import org.infusedpvp.enchants.enchant.weapons.swords.SilenceEnchantment;
import org.infusedpvp.enchants.enchant.weapons.swords.SpinfulTrickshotEnchant;
import org.infusedpvp.enchants.enchant.weapons.swords.ThunderstruckEnchant;
import org.infusedpvp.enchants.struct.Rarity;

public enum EnchantType {
  AUTO_SMELT(new AutoSmeltEnchant(), Rarity.COMMON),
  AQUATIC(new AquaticEnchant(), Rarity.COMMON),
  BAT_VISION(new BatVisionEnchant(), Rarity.COMMON),
  OBLITERATE(new ObliterateEnchant(), Rarity.COMMON),
  ZEUS(new ZeusEnchant(), Rarity.COMMON),
  FEATHERWEIGHT(new FeatherweightEnchant(), Rarity.COMMON),
  ENDER_SHIFT(new EnderShiftEnchant(), Rarity.COMMON),
  EXPLOSIVE_IMMUNITY(new ExplosiveImmunityEnchant(), Rarity.COMMON),
  SHACKLE(new ShackleEnchant(), Rarity.COMMON),
  TRAY(new TrayEnchant(), Rarity.COMMON),
  DEMONIC_AURA(new DemonicAuraEnchant(), Rarity.RARE),
  DEATH_CURSE(new DeathCurseEnchant(), Rarity.RARE),
  REINFORCED(new ReinforcedEnchant(), Rarity.RARE),
  HEAVY(new HeavyEnchant(), Rarity.RARE),
  FROZEN(new FrozenEnchant(), Rarity.RARE),
  JUMP(new JumpEnchant(), Rarity.RARE),
  WILD_MARK(new WildMarkEnchant(), Rarity.RARE),
  ARROW_LIFESTEAL(new ArrowLifestealEnchant(), Rarity.RARE),
  SPIKED(new SpikedEnchant(), Rarity.RARE),
  SPEED(new SpeedEnchant(), Rarity.RARE),
  BLIND(new BlindEnchant(), Rarity.RARE),
  ANTI_GRAVITY(new AntiGravityEnchant(), Rarity.RARE),
  IMPLANTS(new ImplantsEnchant(), Rarity.RARE),
  FEARLESS(new FearlessEnchant(), Rarity.RARE),
  CORRUPTION(new CorruptionEnchant(), Rarity.RARE),
  CLEAVE(new CleaveEnchant(), Rarity.RARE),
  HELLFORGED(new HellforgedEnchant(), Rarity.RARE),
  HASTE(new HasteEnchant(), Rarity.RARE),
  TELEPORTATION(new TeleportationEnchant(), Rarity.RARE),
  PLUNDER(new PlunderEnchant(), Rarity.RARE),
  BLESSED(new BlessedEnchant(), Rarity.RARE),
  ROCKET_ESCAPE(new RocketEscapeEnchant(), Rarity.RARE),
  ENTANGLE(new EntangleEnchant(), Rarity.RARE),
  BLEED(new BleedEnchant(), Rarity.RARE),
  ICE_ASPECT(new IceAspectEnchant(), Rarity.RARE),
  LIFEBLOOM(new LifebloomEnchant(), Rarity.RARE),
  TRAP(new TrapEnchant(), Rarity.RARE),
  HOLY_SMITE(new HolySmiteEnchant(), Rarity.MYTHIC),
  TANK(new TankEnchant(), Rarity.MYTHIC),
  BOMB_AURA(new BombAuraEnchant(), Rarity.MYTHIC),
  ERADICATE(new EradicateEnchant(), Rarity.MYTHIC),
  SOUL_SHOT(new SoulshotEnchant(), Rarity.MYTHIC),
  ANGELIC(new AngelicEnchant(), Rarity.MYTHIC),
  PURGE(new PurgeEnchant(), Rarity.MYTHIC),
  OBSIDIAN_SHIELD(new ObsidianShieldEnchant(), Rarity.MYTHIC),
  OBSIDIAN_BREAKER(new ObsidianBreakerEnchant(), Rarity.MYTHIC),
  DODGE(new DodgeEnchant(), Rarity.MYTHIC),
  PETRIFY(new PetrifyEnchant(), Rarity.MYTHIC),
  ASSASSIN(new AssassinEnchant(), Rarity.MYTHIC),
  AEGIS(new AegisEnchant(), Rarity.MYTHIC),
  VALOR(new ValorEnchant(), Rarity.MYTHIC),
  CRITICAL_SHOT(new CriticalShotEnchant(), Rarity.MYTHIC),
  BACKBONE(new BackboneEnchant(), Rarity.MYTHIC),
  DOUBLE_STRIKE(new DoubleStrikeEnchant(), Rarity.MYTHIC),
  METAPHYSICAL(new MetaphysicalEnchant(), Rarity.MYTHIC),
  DUAL_WIELD(new DualWieldEnchant(), Rarity.MYTHIC),
  GUARDIANS(new GuardiansEnchant(), Rarity.MYTHIC),
  UNHOLY(new UnholyEnchant(), Rarity.MYTHIC),
  PUMMEL(new PummelEnchant(), Rarity.MYTHIC),
  DRUNK(new DrunkEnchant(), Rarity.LEGENDARY),
  INQUISITIVE(new InquisitiveEnchant(), Rarity.LEGENDARY),
  DIMINISH(new DiminishEnchant(), Rarity.LEGENDARY),
  RAGE(new RageEnchant(), Rarity.LEGENDARY),
  ARMORED(new ArmoredEnchant(), Rarity.LEGENDARY),
  INSANITY(new InsanityEnchant(), Rarity.LEGENDARY),
  DEATHBRINGER(new DeathbringerEnchant(), Rarity.LEGENDARY),
  HEALTH_BOOST(new HealthBoostEnchant(), Rarity.LEGENDARY),
  JUDGEMENT(new JudgementEnchant(), Rarity.LEGENDARY),
  DETONATE(new DetonateEnchant(), Rarity.LEGENDARY),
  CRUSHING(new CrushingEnchant(), Rarity.LEGENDARY),
  LIFE_ESSENCE(new LifeEssenceEnchant(), Rarity.LEGENDARY),
  ENLIGHTED(new EnlightedEnchant(), Rarity.LEGENDARY),
  EXECUTE(new ExecuteEnchant(), Rarity.LEGENDARY),
  SILENCE(new SilenceEnchantment(), Rarity.LEGENDARY),
  PLATEMAIL(new PlatemailEnchant(), Rarity.LEGENDARY),
  BLOOD_LUST(new BloodLustEnchant(), Rarity.LEGENDARY),
  LIFESTEAL(new LifestealEnchant(), Rarity.LEGENDARY),
  ICY_VEINS(new IcyVeinsEnchant(), Rarity.LEGENDARY),
  CLARITY(new ClarityEnchant(), Rarity.LEGENDARY),
  TIME_HEAL(new TimeHealEnchant(), Rarity.LEGENDARY),
  TITAN_FORGED(new TitanForgedEnchant(), Rarity.LEGENDARY),
  INVERSION(new InversionEnchant(), Rarity.LEGENDARY),
  TRICKSHOT(new TrickshotEnchant(), Rarity.LEGENDARY),
  ROD_SHOT(new RodShotEnchant(), Rarity.LEGENDARY),
  DIVINE_IMMOLATION(new DivineImmolationEnchant(), Rarity.SOUL),
  LOCKDOWN(new LockdownEnchant(), Rarity.SOUL),
  SHOCK(new ShockEnchant(), Rarity.SOUL),
  SABOTAGE(new SabotageEnchant(), Rarity.SOUL),
  TELEBLOCK(new TeleblockEnchant(), Rarity.SOUL),
  NATURES_WRATH(new NatureWrathEnchantment(), Rarity.SOUL),
  PLANETARY_DEATHBRINGER(new PlanetaryDeathbringerEnchant(), Rarity.HEROIC),
  DIVINE_ENLIGHTED(new DivineEnlightedEnchant(), Rarity.HEROIC),
  MASTER_INQUISITIVE(new MasterInquisitiveEnchant(), Rarity.HEROIC),
  LETHAL_SHOT(new LethalShotEnchant(), Rarity.HEROIC),
  DEEP_BLEED(new DeepBleedEnchant(), Rarity.HEROIC),
  SHADOW_ASSASSIN(new ShadowAssassinEnchant(), Rarity.HEROIC),
  OMNI_JUDGEMENT(new OmniJudgementEnchant(), Rarity.HEROIC),
  SPINFUL_TRICKSHOT(new SpinfulTrickshotEnchant(), Rarity.HEROIC),
  GODLY_HEALTH_BOOST(new GodlyHealthBoostEnchant(), Rarity.HEROIC),
  VENGEFUL_DIMINISH(new VengefulDiminishEnchant(), Rarity.HEROIC),
  KILLSTREAK(new KillstreakEnchant(), Rarity.HEROIC),
  REINFORCED_TANK(new ReinforcedTankEnchant(), Rarity.HEROIC),
  DEMONIC_LIFESTEAL(new DemonicLifestealEnchant(), Rarity.HEROIC),
  TITAN_TRAP(new TitanTrapEnchant(), Rarity.HEROIC),
  DECIMATE(new DecimateEnchant(), Rarity.EXPEDITION),
  HOARDER(new HoarderEnchant(), Rarity.EXPEDITION),
  LEVEL_UP(new LevelUpEnchant(), Rarity.EXPEDITION),
  THUNDERSTRUCK(new ThunderstruckEnchant(), Rarity.EXPEDITION),
  ABYSS(new AbyssEnchant(), Rarity.CURSED),
  SPECTRAL(new SpectralEnchant(), Rarity.CURSED),
  FAT(new FatEnchant(), Rarity.CURSED),
  INTERNAL(new InternalEnchant(), Rarity.CURSED),
  JEWELS(new JewelsEnchant(), Rarity.CURSED),
  CURSED_MARK(new CursedMarkEnchant(), Rarity.CURSED),
  ENRAGE(new EnrageEnchant(), Rarity.CURSED),
  HALLOWEENIFY(new HalloweenifyEnchant(), Rarity.CURSED),
  EQUALIZER(new EqualizerEnchant(), Rarity.CURSED),
  ENFORCER(new EnforcerEnchant(), Rarity.CURSED),
  MIRROR(new MirrorEnchant(), Rarity.CURSED),
  LUCKY(new LuckyEnchant(), Rarity.CURSED),
  ANTI_LIFE(new AntiLifeEnchant(), Rarity.CURSED),
  INSOMNIA(new InsomniaEnchant(), Rarity.CURSED),
  GRAPPLER(new GrapplerEnchant(), Rarity.CURSED),
  RICOCHET(new RicochetEnchant(), Rarity.CURSED),
  CHEF(new ChefEnchant(), Rarity.CURSED),
  ALLERGY(new AllergyEnchant(), Rarity.CURSED),
  KINGSLAYER(new KingslayerEnchant(), Rarity.CURSED),
  ROT_AND_DECAY(new RotAndDecayEnchant(), Rarity.CURSED),
  PYROMANIAC(new PyromaniacEnchant(), Rarity.CURSED),
  GHOSTBUSTER(new GhostbusterEnchant(), Rarity.CURSED),
  DAZE(new DazeEnchant(), Rarity.CURSED);

  private final String name;
  private final InfusedEnchant enchant;
  private final Rarity rarity;
  private final boolean enchantDisabled;

  EnchantType(InfusedEnchant enchant, Rarity rarity) {
    this(enchant, rarity, false);
  }

  EnchantType(InfusedEnchant enchant, Rarity rarity, boolean enchantDisabled) {
    this.name = enchant.name();
    this.enchant = enchant;
    this.rarity = rarity;
    this.enchantDisabled = enchantDisabled;
  }

  public static EnchantType fromName(String name) {
    return Arrays.stream(values()).filter((enchantType) -> enchantType.name.equalsIgnoreCase(name)).findFirst().orElse(null);
  }

  public static EnchantType fromRequirement(InfusedEnchant enchant) {
    return Arrays.stream(values()).filter((enchantType) -> enchantType.getEnchant().getRequirement() != null && enchantType.getEnchant().getRequirement() == enchant).findFirst().orElse(null);
  }

  public static List<EnchantType> fromRarity(Rarity rarity) {
    return Arrays.stream(values()).filter((enchantType) -> enchantType.rarity == rarity).collect(Collectors.toList());
  }

  public String getColor() {
    return this.rarity.getColor().toString();
  }

  public String getDisplay() {
    return this.getColor() + this.getName();
  }

  public String getName() {
    return this.name;
  }

  public InfusedEnchant getEnchant() {
    return this.enchant;
  }

  public Rarity getRarity() {
    return this.rarity;
  }

  public boolean isEnchantDisabled() {
    return this.enchantDisabled;
  }
}
 