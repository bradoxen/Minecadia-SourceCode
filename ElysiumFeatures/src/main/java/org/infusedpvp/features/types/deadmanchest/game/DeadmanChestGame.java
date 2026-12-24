package org.infusedpvp.features.types.deadmanchest.game;

import com.lunarclient.bukkitapi.LunarClientAPI;
import com.lunarclient.bukkitapi.object.LCWaypoint;
import com.massivecraft.factions.FPlayer;
import com.massivecraft.factions.FPlayers;
import com.massivecraft.factions.Faction;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Collectors;

import org.bukkit.Bukkit;
import org.bukkit.Chunk;
import org.bukkit.Color;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.World;
import org.bukkit.block.Biome;
import org.bukkit.block.Block;
import org.bukkit.craftbukkit.v1_8_R3.entity.CraftEntity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.block.BlockExplodeEvent;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityDeathEvent;
import org.bukkit.event.entity.EntityExplodeEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.plugin.Plugin;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.scheduler.BukkitTask;
import org.bukkit.util.Vector;
import org.infusedpvp.commons.item.ItemBuilder;
import org.infusedpvp.commons.particle.ParticleEffect;
import org.infusedpvp.commons.utils.RandomUtil;
import org.infusedpvp.commons.utils.StringUtil;
import org.infusedpvp.factionextras.feature.pvptop.PvPTopFeature;
import org.infusedpvp.factionextras.feature.pvptop.struct.PointsSource;
import org.infusedpvp.features.FeatureManager;
import org.infusedpvp.features.FeaturesPlugin;
import org.infusedpvp.features.types.deadmanchest.DeadmanChestFeature;
import org.infusedpvp.features.types.deadmanchest.boss.Boss;
import org.infusedpvp.features.types.deadmanchest.boss.WitherSkeletonBoss;
import org.infusedpvp.features.types.deadmanchest.boss.ZombiePigmanBoss;
import org.infusedpvp.features.types.deadmanchest.service.WildArea;
import org.infusedpvp.features.types.deadmanchest.service.WildAreaFinder;
import org.infusedpvp.inventorypets.events.PetPreApplyEvent;
import org.infusedpvp.lootmanager.LootManagerPlugin;
import org.infusedpvp.lootmanager.struct.Reward;
import org.infusedpvp.lootmanager.utils.RewardUtils;

public class DeadmanChestGame implements Listener {
    private final AtomicInteger chestDurability;

    private final Map<Player, AtomicInteger> damageMap;

    private final JavaPlugin plugin;

    private boolean running;

    private Location chestLocation;

    private volatile boolean hasChestBeenHit;

    private BukkitTask timeoutTask;

    private List<Boss> bossList;

    private LCWaypoint lcWaypoint;

    public DeadmanChestGame(JavaPlugin plugin) {
        this.plugin = plugin;
        this.chestDurability = new AtomicInteger();
        this.bossList = new ArrayList<>();
        this.damageMap = new ConcurrentHashMap<>();
        plugin.getServer().getPluginManager().registerEvents(this, plugin);
        new BukkitRunnable() {
            public void run() {
                if (DeadmanChestGame.this.chestLocation != null) {
                    if (DeadmanChestGame.this.chestLocation.getBlock().getType() != Material.CHEST)
                        DeadmanChestGame.this.chestLocation.getBlock().setType(Material.CHEST);
                    for (Boss boss : DeadmanChestGame.this.bossList) {
                        LivingEntity bukkitEntity = boss.getBukkitEntity();
                        if (bukkitEntity.getLocation().distanceSquared(DeadmanChestGame.this.chestLocation) > 225.0D)
                            bukkitEntity.teleport(DeadmanChestGame.this.chestLocation.clone().add(0.0D, 1.0D, 0.0D));
                        if (bukkitEntity.isDead() && !boss.isDead())
                            boss.respawn(DeadmanChestGame.this.chestLocation.clone().add(0.0D, 1.0D, 0.0D));
                        if (boss.isDead() || !bukkitEntity.isDead()) ;
                        if (System.currentTimeMillis() - boss.getLastAttackTime() >= 8000L) {
                            bukkitEntity.teleport(DeadmanChestGame.this.chestLocation.clone().add(0.0D, 1.0D, 0.0D));
                            boss.setLastAttackTime(System.currentTimeMillis());
                        }
                    }
                }
            }
        }.runTaskTimer(plugin, 5L, 5L);
    }

    public void start() {
        if (!this.running) {
            int safety = 50000;
            while (true) {
                WildArea wildArea = WildAreaFinder.findWildArea(9);
                if (wildArea == null) {
                    this.plugin.getLogger().severe("Failed to start because unable to find a wild area!");
                    return;
                }
                double x = wildArea.centerX;
                double z = wildArea.centerZ;
                World world = Bukkit.getWorld(wildArea.worldName);
                Biome biome = world.getBiome((int) x, (int) z);
                if (biome != Biome.RIVER && biome != Biome.OCEAN && biome != Biome.DEEP_OCEAN && trySpawnChest(x, z, world)) {
                    FeatureManager.getInstance().getByClass(DeadmanChestFeature.class).getWarzoneClaimService().tempClaimWarzone(wildArea.chunks);
                    this.chestDurability.set(500);
                    if (this.chestLocation != null) {
                        this.bossList = Arrays.asList(new ZombiePigmanBoss(this.chestLocation.clone().add(0.0D, 1.0D, 0.0D)), new ZombiePigmanBoss(this.chestLocation.clone().add(0.0D, 1.0D, 0.0D)), new ZombiePigmanBoss(this.chestLocation.clone().add(0.0D, 1.0D, 0.0D)), new ZombiePigmanBoss(this.chestLocation.clone().add(0.0D, 1.0D, 0.0D)), new ZombiePigmanBoss(this.chestLocation.clone().add(0.0D, 1.0D, 0.0D)), new ZombiePigmanBoss(this.chestLocation.clone().add(0.0D, 1.0D, 0.0D)), new WitherSkeletonBoss(this.chestLocation.clone().add(0.0D, 1.0D, 0.0D)), new WitherSkeletonBoss(this.chestLocation.clone().add(0.0D, 1.0D, 0.0D)), new WitherSkeletonBoss(this.chestLocation.clone().add(0.0D, 1.0D, 0.0D)));
                        this.lcWaypoint = new LCWaypoint("Dead Man Chest", this.chestLocation.clone().add(0.5D, 7.0D, 0.5D), Color.WHITE.asRGB(), true);
                        for (Player online : Bukkit.getOnlinePlayers())
                            LunarClientAPI.getInstance().sendWaypoint(online, this.lcWaypoint);
                    }
                    createChestHologram();
                    this.hasChestBeenHit = false;
                    this

                            .timeoutTask = new BukkitRunnable() {
                        public void run() {
                            if (!DeadmanChestGame.this.hasChestBeenHit)
                                DeadmanChestGame.this.stop(false);
                        }
                    }.runTaskLater(FeaturesPlugin.getInstance(), 24000L);
                    Bukkit.broadcastMessage("");
                    Bukkit.broadcastMessage(StringUtil.center(StringUtil.format("&3&lDead Man Chest &7has begun at &8(&7{0}&7, &7{1}&8)", wildArea.centerX, wildArea.centerZ)));
                    Bukkit.broadcastMessage("");
                    this.running = true;
                    break;
                }
                if (--safety < 0)
                    FeaturesPlugin.getInstance().getLogger().severe("Failed to start because hit safety limit!");
            }
        }
    }

    public void stop(boolean winner) {
        if (this.running) {
            this.running = false;
            if (this.timeoutTask != null)
                this.timeoutTask.cancel();
            try {
                FeatureManager.getInstance().getByClass(DeadmanChestFeature.class).getWarzoneClaimService().unclaimAll();
            } catch (Throwable t) {
                t.printStackTrace();
            }
            try {
                if (this.lcWaypoint != null)
                    for (Player online : Bukkit.getOnlinePlayers())
                        LunarClientAPI.getInstance().removeWaypoint(online, this.lcWaypoint);
            } catch (Throwable t) {
                t.printStackTrace();
            }
            if (this.chestLocation != null) {
                this.chestLocation.getBlock().setType(Material.AIR);
                this.chestLocation = null;
            }
            for (Boss boss : this.bossList)
                boss.remove();
            this.bossList = null;
            Bukkit.broadcastMessage("");
            Bukkit.broadcastMessage(StringUtil.center("&7The &3&lDead Man Chest &7has Ended!"));
            if (winner) {
                Bukkit.broadcastMessage("");
                Bukkit.broadcastMessage(StringUtil.center("&7Top Damagers:"));
                AtomicInteger place = new AtomicInteger();
                this.damageMap.entrySet().stream()
                        .filter(entry -> (entry.getKey() != null && entry.getKey().isOnline()))
                        .sorted(Map.Entry.comparingByValue(Comparator.comparingInt(AtomicInteger::get).reversed()))
                        .limit(3L)
                        .forEach(entry -> {
                            int percentage = Math.round(entry.getValue().get() / 500.0F * 100.0F);
                            Bukkit.broadcastMessage(StringUtil.center("&7" + place.incrementAndGet() + ". " + entry.getKey().getDisplayName() + " &7- &a" + percentage + "%"));
                        });
                Player player = this.damageMap.entrySet().stream()
                        .filter(entry -> (entry.getKey() != null && (entry.getKey()).isOnline()))
                        .sorted(Map.Entry.comparingByValue(Comparator.comparingInt(AtomicInteger::get).reversed()))
                        .limit(3L).collect(Collectors.toList()).get(1).getKey();
                FPlayer fPlayer = FPlayers.getInstance().getByPlayer(player);
                if (fPlayer == null)
                    return;
                Faction faction = fPlayer.getFaction();
                if (faction == null)
                    return;
                if (faction.isSystemFaction())
                    return;
                FeatureManager.getInstance().getByClass(PvPTopFeature.class).getPointsManager().addPoints(faction, PointsSource.EVENTS, 125);
            }
            Bukkit.broadcastMessage("");
            this.damageMap.clear();
        }
    }

    private boolean trySpawnChest(double x, double z, World world) {
        Chunk chunk = world.getChunkAt((int) x >> 4, (int) z >> 4);
        for (int y = 50; y < 170; y++) {
            Block block = chunk.getBlock(7, y, 7);
            if (block.getType() == Material.AIR) {
                boolean allEmptyAbove = true;
                for (int emptyAboveSearch = 10, i = 1; i <= emptyAboveSearch; i++) {
                    if (chunk.getBlock(7, y + i, 7).getType() != Material.AIR) {
                        allEmptyAbove = false;
                        y += i;
                        break;
                    }
                }
                if (allEmptyAbove) {
                    Material blockTypeBelow = chunk.getBlock(7, y - 1, 7).getType();
                    if (blockTypeBelow == Material.WATER || blockTypeBelow == Material.STATIONARY_WATER || blockTypeBelow == Material.LAVA || blockTypeBelow == Material.STATIONARY_LAVA)
                        return false;
                    block.setType(Material.CHEST);
                    this.chestLocation = block.getLocation();
                    return true;
                }
            }
        }
        return false;
    }

    private void createChestHologram() {
    }

    @EventHandler
    public void onExplode(EntityExplodeEvent event) {
        if (this.chestLocation != null && event.getLocation().getWorld().equals(this.chestLocation.getWorld()) && event.getLocation().distanceSquared(this.chestLocation) <= 256.0D)
            event.blockList().clear();
    }

    @EventHandler
    public void onExplode(BlockExplodeEvent event) {
        if (this.chestLocation != null && event.getBlock().getLocation().getWorld().equals(this.chestLocation.getWorld()) && event.getBlock().getLocation().distanceSquared(this.chestLocation) <= 256.0D)
            event.blockList().clear();
    }

    @EventHandler
    public void onPlayerInteract(PlayerInteractEvent event) {
        if (this.chestLocation != null && (event.getAction() == Action.LEFT_CLICK_BLOCK || event.getAction() == Action.RIGHT_CLICK_BLOCK) && event.getClickedBlock().getLocation().equals(this.chestLocation)) {
            event.setCancelled(true);
            this.hasChestBeenHit = true;
            this.damageMap.computeIfAbsent(event.getPlayer(), player -> new AtomicInteger()).incrementAndGet();
            int durability = this.chestDurability.decrementAndGet();
            if (durability <= 0) {
                handleChestBreak();
            } else {
                Location chestLocationCenter = this.chestLocation.clone().add(0.5D, 0.5D, 0.5D);
                knockPlayerBack(event.getPlayer(), chestLocationCenter);
                chestLocationCenter.getWorld().playSound(chestLocationCenter, Sound.IRONGOLEM_HIT, 1.0F, 1.0F);
                ParticleEffect.FLAME.display(chestLocationCenter, 0.0F, 0.0F, 0.0F, 0.15F, 10);
                if (durability % 10 == 0)
                    sendMessageNearChest("&7The chest's durability is now &8(&6{0}&7/&6{1}&8)", durability, 500);
            }
        }
    }

    @EventHandler
    public void onEntityDamageByEntity(EntityDamageByEntityEvent event) {
        if (((CraftEntity) event.getEntity()).getHandle() instanceof ZombiePigmanBoss.ConquestZombiePigman || ((CraftEntity) event.getEntity()).getHandle() instanceof WitherSkeletonBoss.ConquestWitherSkeleton)
            for (Boss boss : this.bossList) {
                if (event.getEntity() == boss.getBukkitEntity()) {
                    boss.setLastAttackTime(System.currentTimeMillis());
                    break;
                }
            }
    }

    @EventHandler
    public void onDeath(EntityDeathEvent event) {
        if (((CraftEntity) event.getEntity()).getHandle() instanceof ZombiePigmanBoss.ConquestZombiePigman || ((CraftEntity) event.getEntity()).getHandle() instanceof WitherSkeletonBoss.ConquestWitherSkeleton)
            for (Boss boss : this.bossList) {
                if (event.getEntity() == boss.getBukkitEntity()) {
                    boss.setDead(true);
                    event.getDrops().clear();
                    break;
                }
            }
    }

    @EventHandler
    public void onPetPreApply(PetPreApplyEvent event) {
        if (this.chestLocation != null && event.getPet() instanceof org.infusedpvp.inventorypets.pets.type.cursed.SpiderPet && event.getPlayer().getWorld() == this.chestLocation.getWorld() && event.getPlayer().getLocation().distanceSquared(this.chestLocation) <= 100.0D) {
            event.getPlayer().sendMessage(FeatureManager.getInstance().getByClass(DeadmanChestFeature.class).prefix("&cYou cannot activate a {0} &cpet near a dead man chest!", event.getPet().getDisplayName()));
            event.setCancelled(true);
        }
    }

    private void handleChestBreak() {
        if (this.chestLocation != null) {
            Location chestLocationCenter = this.chestLocation.clone().add(0.5D, 0.5D, 0.5D);
            try {
                List<Reward> rewards = LootManagerPlugin.getInstance().getLootTableManager().findLootTable("Dead_Mans_Chest").getActiveTable().getRewards();
                if (rewards.isEmpty())
                    return;
                for (int i = 0; i < 6; i++) {
                    Reward reward = RewardUtils.getRandomReward(rewards);
                    this.chestLocation.getWorld().dropItemNaturally(chestLocationCenter, new ItemBuilder(reward.getItemStack().clone()).amount((reward.getMin() == reward.getMax()) ? reward.getMin() : RandomUtil.getRandInt(reward.getMin(), reward.getMax())));
                }
            } catch (Throwable t) {
                t.printStackTrace();
            }
            chestLocationCenter.getWorld().playSound(chestLocationCenter, Sound.EXPLODE, 1.0F, 1.0F);
            ParticleEffect.EXPLOSION_LARGE.display(chestLocationCenter, 0.0F, 0.0F, 0.0F, 0.17F, 20);
        }
        stop(true);
    }

    private void knockPlayerBack(Player player, Location location) {
        if (location == null)
            return;
        Vector to = player.getLocation().toVector();
        Vector from = location.toVector();
        player.setVelocity(to.subtract(from).normalize().multiply(2.1D).setY(0.9D));
    }

    private void sendMessageNearChest(String message, Object... arguments) {
        if (this.chestLocation == null)
            return;
        message = FeatureManager.getInstance().getByClass(DeadmanChestFeature.class).prefix(message, arguments);
        for (Player player : getNearbyPlayers(this.chestLocation, 6400.0D))
            player.sendMessage(message);
    }

    private List<Player> getNearbyPlayers(Location location, double radiusSquared) {
        List<Player> playerList = new ArrayList<>();
        for (Player player : location.getWorld().getPlayers()) {
            if (player.getLocation().distanceSquared(location) <= radiusSquared)
                playerList.add(player);
        }
        return playerList;
    }

    public boolean isRunning() {
        return this.running;
    }

    public Location getChestLocation() {
        return this.chestLocation;
    }
}


