package org.infusedpvp.factionextras.feature.ftop.manager;

import com.massivecraft.factions.Board;
import com.massivecraft.factions.FLocation;
import com.massivecraft.factions.Faction;
import com.massivecraft.factions.Factions;
import lombok.Getter;
import lombok.Setter;
import org.bukkit.Bukkit;
import org.bukkit.Chunk;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.block.BlockState;
import org.bukkit.block.CreatureSpawner;
import org.bukkit.entity.EntityType;
import org.bukkit.inventory.ItemStack;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.scheduler.BukkitScheduler;
import org.bukkit.scheduler.BukkitTask;
import org.infusedpvp.commons.utils.StringUtil;
import org.infusedpvp.factionextras.FactionExtras;
import org.infusedpvp.factionextras.feature.ftop.FTopFeature;
import org.infusedpvp.factionextras.feature.ftop.api.DefaultSpawnerProvider;
import org.infusedpvp.factionextras.feature.ftop.api.EnforcedStackedSpawnerProvider;
import org.infusedpvp.factionextras.feature.ftop.api.IStackedSpawnerProvider;
import org.infusedpvp.factionextras.feature.ftop.struct.*;
import org.infusedpvp.factionextras.feature.ftop.util.FTopUtil;
import org.infusedpvp.factionextras.util.nms.NMS;
import org.infusedpvp.factionextras.FactionExtras;
import org.infusedpvp.factionextras.feature.ftop.FTopFeature;

import java.lang.reflect.Field;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicBoolean;

@Getter
@Setter
public class FTopManager {

    private static DateTimeFormatter timeFormat = DateTimeFormatter.ofPattern("yyyy/MM/dd-HH:mm:ss");
    private volatile Map<EntityType, Long> values;
    private volatile Map<String, Map<Location, ValuedLocation>> topFactionsMap;
    private volatile Map<String, Map<Location, ValuedLocation>> toFlush;
    private volatile Map<String, Map<Location, ValuedLocation>> displayFactionsMap;
    private volatile Map<String, Double> percentIncreases;
    private volatile Map<ZonedDateTime, Map<String, Double>> priorUpdates;
    private volatile Map<String, Double> lastUpdate;
    private volatile List<ClaimChangeAction> neededIterations;
    private volatile AtomicBoolean isSyncing;
    private volatile boolean isChecking;
    private volatile boolean isAdding;
    private IStackedSpawnerProvider stackedSpawnerProvider;
    private Field recentTps;
    private Object mcServer;
    private FTopFeature feature;
    private int calculateXChunksPerTicks = 5;
    private boolean firstSync;
    private BukkitTask bukkitTask;
    private BukkitTask claimSyncTask;
    private BukkitTask syncTask;
    private IFactionsTopCallback factionsTopCallback;
    private volatile int syncSize;
    private int pause;
    private long lastSorted;
    private List<Map.Entry<String, Map<Location, ValuedLocation>>> preSorted;
    private List<String> top3 = new ArrayList<>();

    public FTopManager(FTopFeature feature) {
        this.feature = feature;
    }

    public static <K, V extends Comparable<? super V>> Map<K, V> sortByValues(Map<K, V> map) {
        List<Map.Entry<K, V>> list = new ArrayList<>(map.entrySet());
        list.sort(Map.Entry.comparingByValue());
        Map<K, V> result = new LinkedHashMap<>();
        for (int i = list.size() - 1; i >= 0; i--) {
            Map.Entry<K, V> entry = list.get(i);
            result.put(entry.getKey(), entry.getValue());
        }
        return result;
    }

    public void disable() {
        if (claimSyncTask != null)
            claimSyncTask.cancel();
        bukkitTask.cancel();
        syncTask.cancel();
        this.isSyncing.set(false);
        this.factionsTopCallback = null;
        this.isAdding = false;
        this.isChecking = false;
        this.neededIterations = null;
        this.displayFactionsMap = null;
        this.toFlush = null;
        this.topFactionsMap = null;
        this.values = null;
    }

    public void setup() {
        this.values = new HashMap<>();
        this.lastUpdate = new ConcurrentHashMap<>();
        this.firstSync = true;
        this.isSyncing = new AtomicBoolean(false);
        this.topFactionsMap = new ConcurrentHashMap<>();
        this.toFlush = new HashMap<>();
        this.neededIterations = Collections.synchronizedList(new LinkedList<>());
        this.displayFactionsMap = new ConcurrentHashMap<>();
        for (String string : feature.getFile().getConfig().getConfigurationSection("feature.worths").getKeys(false)) {
            EntityType toPutIn = EntityType.valueOf(string);
            String worth = feature.getFile().getConfig().getString("feature.worths." + string);
            this.values.put(toPutIn, Long.parseLong(worth));
        }
        for (Faction f : Factions.getInstance().getAllFactions()) {
            if (f.isSystemFaction()) {
                continue;
            }
            registerFaction(f.getTag());
        }
        this.percentIncreases = new ConcurrentHashMap<>();
        this.priorUpdates = new ConcurrentHashMap<>();
        this.stackedSpawnerProvider = new EnforcedStackedSpawnerProvider();
        this.factionsTopCallback = new IFactionsTopCallback() {
            public void response() {
                Bukkit.getConsoleSender().sendMessage(StringUtil.color("&aFactions top successfully resynchronized."));
                setTopFactionsMap(FTopUtil.organizeFactionMap(feature.getManager().getTopFactionsMap()));
                topFacs();
            }

            public void update(String update) {
                if (this.cooldown > 0) {
                    this.cooldown--;
                    return;
                }
                this.cooldown = 200;
                Bukkit.getConsoleSender().sendMessage(StringUtil.color(update));
            }
        };
        runSync();
        runClaimSyncer();
    }

    public void topFacs() {
        int x = 0;
        List<String> facs = new ArrayList<>();

        for (Map.Entry<String, Map<Location, ValuedLocation>> entry : getTopFactionsMap().entrySet()) {
            if (x >= 3) {
                break;
            }
            facs.add(entry.getKey());
            x++;

        }

        if (facs == top3) return;

        for (int i = 0; i < facs.size(); i++) {
            String name = facs.get(i);
            long value = getCompletedValue(name);
            Bukkit.broadcastMessage(StringUtil.color("&a&l(!) &n" + name + "&a has taken " + beautifyPolarTop(i + 1) + "&a in /f top with " + StringUtil.formatMoney(value)));
        }
        System.out.println("3");

        top3.clear();
        top3.addAll(facs);
    }

    private String beautifyPolarTop(int i) {
        switch (i) {
            case 1: {
                return "&a&l#1";
            }
            case 2: {
                return "&6&l#2";
            }
            case 3: {
                return "&e&l#3";
            }
        }
        return "&7N/A";
    }

    public Double getTotalValue(String string, Collection<ValuedLocation> locations) {
        if (!isRegistered(string))
            return 0.0D;
        double next = 100 / 100.0D;
        long toReturn = 0L;
        synchronized (locations) {
            for (ValuedLocation valuedLocation : locations)
                toReturn += valuedLocation.getTotalValue();
        }
        return toReturn * next;
    }

    public long getCompletedValue(String string) {
        if (!isRegistered(string))
            return 0L;
        long toReturn = 0L;
        if (!this.topFactionsMap.containsKey(string))
            return 0L;
        for (ValuedLocation valuedLocation : (this.topFactionsMap.get(string)).values())
            toReturn += valuedLocation.getCompletedValue();
        return toReturn;
    }

    public void registerFaction(String faction) {
        this.displayFactionsMap.put(faction, formFactionData());
        this.topFactionsMap.put(faction, formFactionData());
        this.toFlush.put(faction, formFactionData());
    }

    public void deregisterFaction(String faction) {
        this.displayFactionsMap.remove(faction);
        this.topFactionsMap.remove(faction);
        this.toFlush.remove(faction);
        for (ZonedDateTime zonedDateTime : this.priorUpdates.keySet())
            ((Map<?, ?>) this.priorUpdates.get(zonedDateTime)).remove(faction);
        this.percentIncreases.remove(faction);
    }

    public EntityType getTypeFromStack(ItemStack stack) {
        return NMS.getTheNMS().getMagicItems().getSpawnerType(stack);
    }

    public void add(String faction, EntityType entityType, int amount, Location location, int totalInStack) {
        if (!isRegistered(faction))
            registerFaction(faction);
        Map<Location, ValuedLocation> amounts = !this.isSyncing.get() ? this.topFactionsMap.get(faction) : this.toFlush.get(faction);
        if (amounts.containsKey(location)) {
            amounts.get(location).add(amount);
        } else {
            List<TimedLong> toInstert = new ArrayList<>();
            Long valuePerSpawner = this.values.get(entityType);
            for (int z = 1; z <= totalInStack; z++)
                toInstert.add(new TimedLong(System.currentTimeMillis(), valuePerSpawner, 0));
            ValuedLocation valuedLocation = new ValuedLocation(valuePerSpawner, 0, entityType, toInstert);
            amounts.put(location, valuedLocation);
        }
        if (!this.isSyncing.get())
            finalCheckSpecific(amounts, faction);
    }

    public void remove(String faction, EntityType entityType, int amount, Location location, int totalInStack) {
        if (!isRegistered(faction))
            registerFaction(faction);
        Map<Location, ValuedLocation> amounts = !this.isSyncing.get() ? this.topFactionsMap.get(faction) : this.toFlush.get(faction);
        if (amounts.containsKey(location)) {
            if (amounts.get(location).remove(amount))
                amounts.remove(location);
        } else if (amount != totalInStack) {
            List<TimedLong> toInstert = new ArrayList<>();
            Long valuePerSpawner = this.values.get(entityType);
            for (int z = 1; z <= totalInStack - amount; z++)
                toInstert.add(new TimedLong(System.currentTimeMillis(), valuePerSpawner, 0));
            ValuedLocation valuedLocation = new ValuedLocation(valuePerSpawner, 0, entityType, toInstert);
            amounts.put(location, valuedLocation);
        }
        if (!this.isSyncing.get())
            finalCheckSpecific(amounts, faction);
    }

    private void runSync() {
        BukkitRunnable bukkitRunnable = new BukkitRunnable() {
            public void run() {
                factionsTopCallback = new IFactionsTopCallback() {
                    public boolean console() {
                        return true;
                    }

                    public void response() {
                        Bukkit.getConsoleSender().sendMessage(StringUtil.color("&2&lFactions Top Successfully Resynchronized."));
                        setTopFactionsMap(FTopUtil.organizeFactionMap(feature.getManager().getTopFactionsMap()));
                        topFacs();
                    }

                    public void update(String update) {
                        if (this.cooldown > 0) {
                            this.cooldown--;
                            return;
                        }
                        this.cooldown = 200;
                        Bukkit.getConsoleSender().sendMessage(StringUtil.color(update));
                    }
                };
                sync();
            }
        };
        this.syncTask = bukkitRunnable.runTaskTimer(FactionExtras.getInstance(), 0L, 20 * 1200);
    }

    public void commandSync(IFactionsTopCallback factionsTopCallback) {
        sync();
        this.factionsTopCallback = factionsTopCallback;
    }

    public boolean isSyncing() {
        return this.isSyncing.get();
    }

    public void sync() {
        if (isSyncing.get()) return;
        isSyncing.set(true);

        BukkitRunnable bukkitRunnable = new BukkitRunnable() {
            public void run() {
                try {
                    isAdding = true;
                    List<ClaimChangeAction> localIterations = new ArrayList<>();
                    Factions factions = Factions.getInstance();

                    for (Faction faction : factions.getAllFactions()) {
                        if (faction.isSystemFaction()) continue;

                        String factionTag = faction.getTag();
                        if (!isRegistered(factionTag))
                            registerFaction(factionTag);

                        Set<FLocation> claims = Board.getInstance().getAllClaims(faction);

                        for (FLocation location : claims) {
                            if (location == null) continue;
                            localIterations.add(new ClaimChangeAction(location.getWorld().getName(),
                                    new Integer[]{location.getChunk().getX(), location.getChunk().getZ()},
                                    ClaimChangeType.CLAIM, factionTag));
                        }
                    }

                    synchronized (neededIterations) {
                        neededIterations.addAll(0, localIterations);
                    }

                    syncSize = neededIterations.size();

                    if (syncSize == 0)
                        isSyncing.set(false);
                } catch (Exception exc) {
                    exc.printStackTrace();
                } finally {
                    isAdding = false;
                    isSyncing.set(false); // Ensure to reset isSyncing flag
                }
            }
        };

        bukkitTask = bukkitRunnable.runTask(FactionExtras.getInstance());
    }


    public Map<Location, ValuedLocation> formFactionData() {
        return new ConcurrentHashMap<>();
    }

    public boolean isRegistered(String faction) {
        return this.displayFactionsMap.containsKey(faction);
    }

    private void runClaimSyncer() {
        BukkitScheduler scheduler = Bukkit.getServer().getScheduler();

        scheduler.runTaskTimer(FactionExtras.getInstance(), () -> {
            Map<String, Map<Location, ValuedLocation>> toPutIn = new ConcurrentHashMap<>();

            List<ClaimChangeAction> toIterate = new ArrayList<>();
            if (isAdding || neededIterations.isEmpty() || isSyncing.get()) return;
            if (!isChecking && factionsTopCallback != null) {
                factionsTopCallback.update("&2Factions top currently resyncing. Processed " + (syncSize - neededIterations.size()) + "/" + syncSize + " chunks. (" + calculateXChunksPerTicks + " per tick)");
            }

            synchronized (neededIterations) {
                toIterate.addAll(neededIterations.subList(0, Math.min(calculateXChunksPerTicks, neededIterations.size())));
            }

            // Run the critical section synchronously on the main thread
            scheduler.runTask(FactionExtras.getInstance(), () -> {
                toIterate.forEach(claimChangeAction -> {
                    World world = Bukkit.getWorld(claimChangeAction.getWorld());
                    if (world == null) return;
                    boolean wasLoaded = world.isChunkLoaded(claimChangeAction.getChunkCoordinates()[0], claimChangeAction.getChunkCoordinates()[1]);

                    // Load the chunk synchronously
                    Chunk chunk = world.getChunkAt(claimChangeAction.getChunkCoordinates()[0], claimChangeAction.getChunkCoordinates()[1]);
                    String faction = claimChangeAction.getFaction();
                    if (faction == null || faction.isEmpty() || Factions.getInstance().getByTag(faction).isSystemFaction())
                        return;

                    Map<Location, ValuedLocation> next = topFactionsMap.computeIfAbsent(faction, k -> new ConcurrentHashMap<>());

                    for (BlockState blockState : chunk.getTileEntities()) {
                        if (!(blockState instanceof CreatureSpawner)) continue;
                        CreatureSpawner creatureSpawner = (CreatureSpawner) blockState;
                        EntityType entityType = creatureSpawner.getSpawnedType();
                        if (!values.containsKey(entityType)) continue;
                        int amount = stackedSpawnerProvider.getStackSize(creatureSpawner);

                        synchronized (next.values()) {
                            if (claimChangeAction.getClaimChangeType() == ClaimChangeType.CLAIM) {
                                ValuedLocation valuedLocation = next.computeIfAbsent(blockState.getLocation(), k -> {
                                    List<TimedLong> toInsert = new ArrayList<>();
                                    Long valuePerSpawner = values.get(entityType);
                                    for (int z = 1; z <= amount; z++)
                                        toInsert.add(new TimedLong(System.currentTimeMillis(), valuePerSpawner, 0));
                                    return new ValuedLocation(valuePerSpawner, 0, entityType, toInsert);
                                });

                                if (!(stackedSpawnerProvider instanceof DefaultSpawnerProvider)) {
                                    if (amount != valuedLocation.getAmount()) {
                                        List<TimedLong> list = valuedLocation.getSpawnersInStack();
                                        Long long_ = values.get(entityType);
                                        if (amount > valuedLocation.getAmount()) {
                                            for (int i = 1; i <= amount - valuedLocation.getAmount(); i++)
                                                list.add(new TimedLong(System.currentTimeMillis(), long_, 0));
                                        } else {
                                            for (int i = 1; i <= valuedLocation.getAmount() - amount && !list.isEmpty(); i++)
                                                list.remove(list.size() - 1);
                                        }
                                    }
                                }
                            } else {
                                next.remove(blockState.getLocation());
                            }
                        }
                    }

                    toPutIn.put(faction, next);
                    if (!wasLoaded) chunk.unload();
                });
                synchronized (neededIterations) {
                    neededIterations.removeAll(toIterate);
                }
            });

        }, 0L, 1L);
    }

    private Map<String, Double> getOldUpdate() {
        ZonedDateTime earliest = null;
        ZonedDateTime target = ZonedDateTime.now().minusHours(1);
        for (ZonedDateTime zonedDateTime : this.priorUpdates.keySet()) {
            if (earliest == null) {
                earliest = zonedDateTime;
                continue;
            }
            if (zonedDateTime.isBefore(target) && zonedDateTime.isAfter(earliest))
                earliest = zonedDateTime;
        }
        if (earliest == null)
            return null;
        return this.priorUpdates.get(earliest);
    }

    private void finalChecks(Map<String, Map<Location, ValuedLocation>> toPutIn, boolean isSyncing) {
        (new BukkitRunnable() {
            public void run() {
                if (toPutIn.isEmpty())
                    return;
                isChecking = true;
                for (String faction : toPutIn.keySet()) {
                    Map<Location, ValuedLocation> nextIterations = toPutIn.get(faction);
                    if (toFlush.containsKey(faction))
                        nextIterations.putAll(toFlush.get(faction));
                    topFactionsMap.put(faction, new HashMap<>(nextIterations));
                    displayFactionsMap.put(faction, new ConcurrentHashMap<>(nextIterations));
                }
                List<Map.Entry<String, Map<Location, ValuedLocation>>> thisUpdate = new ArrayList(sortByCheckValues(displayFactionsMap).entrySet());
                if (isSyncing) {
                    Map<String, Double> map = getOldUpdate();
                    if (map != null) {
                        List<Map.Entry<String, Double>> prevUpdate = new ArrayList<>(sortByValues(map).entrySet());
                        for (Map.Entry<String, Double> entry : prevUpdate) {
                            for (Map.Entry<String, Map<Location, ValuedLocation>> otherEntry : thisUpdate) {
                                if (entry.getKey().equals(otherEntry.getKey())) {
                                    double valueThen = entry.getValue();
                                    double valueNow = getTotalValue(entry.getKey(), (otherEntry.getValue()).values());
                                    if (valueThen == 0.0D && valueNow == 0.0D) {
                                        percentIncreases.put(entry.getKey(), 0.0D);
                                        continue;
                                    }
                                    if (valueThen == 0.0D) {
                                        percentIncreases.put(entry.getKey(), 100.0D);
                                        continue;
                                    }
                                    if (valueNow == 0.0D) {
                                        percentIncreases.put(entry.getKey(), -100.0D);
                                        continue;
                                    }
                                    if (valueNow < valueThen) {
                                        double div = valueNow / valueThen;
                                        div = (1.0D - div) * -100.0D;
                                        percentIncreases.put(entry.getKey(), div);
                                        continue;
                                    }
                                    if (valueNow > valueThen) {
                                        double div = valueNow / valueThen;
                                        div = (div - 1.0D) * 100.0D;
                                        percentIncreases.put(entry.getKey(), div);
                                        continue;
                                    }
                                    percentIncreases.put(entry.getKey(), 0.0D);
                                }
                            }
                        }
                    }
                }
                if (getIsSyncing().get())
                    getIsSyncing().set(false);
                firstSync = false;
                if (isSyncing) {
                    ZonedDateTime time = ZonedDateTime.now();
                    lastUpdate.clear();
                    for (String faction : displayFactionsMap.keySet()) {
                        double d = getTotalValue(faction, (displayFactionsMap.get(faction)).values());
                        lastUpdate.put(faction, d);
                        Map<String, Double> stringDoubleMap = priorUpdates.computeIfAbsent(time, k -> new HashMap<>());
                        stringDoubleMap.put(faction, d);
                    }
                }
                toFlush.values().forEach(Map::clear);
                toPutIn.clear();
                if (factionsTopCallback != null) {
                    factionsTopCallback.response();
                    factionsTopCallback = null;
                }
                isChecking = false;
            }
        }).runTask(FactionExtras.getInstance());
    }

    private void finalCheckSpecific(Map<Location, ValuedLocation> toPutIn, String faction) {
        (new BukkitRunnable() {
            public void run() {
                topFactionsMap.put(faction, toPutIn);
                displayFactionsMap.put(faction, toPutIn);
            }
        }).runTask(FactionExtras.getInstance());
    }

    public Map<String, Map<Location, ValuedLocation>> sortByCheckValues(Map<String, Map<Location, ValuedLocation>> map) {
        Comparator<String> valueComparator = (k1, k2) -> {
            if (k1 == null || k2 == null)
                return 0;
            if (k1.equals(k2))
                return 0;
            Double totalValue = getTotalValue(k2, new ArrayList<>(( map.get(k2)).values()));
            Double totalValue1 = getTotalValue(k1, new ArrayList<>(( map.get(k1)).values()));
            int compare = totalValue.compareTo(totalValue1);
            return (compare == 0) ? 1 : compare;
        };
        Set<String> toRemove = new HashSet<>();
        for (String key : map.keySet()) {
            if (map.get(key) == null)
                toRemove.add(key);
        }
        toRemove.forEach(map::remove);
        Map<String, Map<Location, ValuedLocation>> sortedByValues = new TreeMap<>(valueComparator);
        sortedByValues.putAll(map);
        return sortedByValues;
    }


    //    private void runClaimSyncer() {
//        BukkitScheduler scheduler = Bukkit.getServer().getScheduler();
//        CompletableFuture.runAsync(() -> {
//            Map<String, Map<Location, ValuedLocation>> toPutIn = new ConcurrentHashMap<>();
//            scheduler.runTaskTimer(FactionExtras.getInstance(), () -> {
//                List<ClaimChangeAction> toIterate = new ArrayList<>();
//                if (isAdding || neededIterations.isEmpty() || (isSyncing.get() && toPutIn.isEmpty())) return;
//                if (!isChecking && factionsTopCallback != null) {
//                    factionsTopCallback.update("&2Factions top currently resyncing. Processed " + (syncSize - neededIterations.size()) + "/" + syncSize + " chunks. (" + calculateXChunksPerTicks + " per tick)");
//                }
//                synchronized (neededIterations) {
//                    toIterate.addAll(neededIterations.subList(0, Math.min(calculateXChunksPerTicks, neededIterations.size())));
//                }
//                toIterate.parallelStream().forEach(claimChangeAction -> {
//                    World world = Bukkit.getWorld(claimChangeAction.getWorld());
//                    if (world == null) return;
//                    boolean wasLoaded = world.isChunkLoaded(claimChangeAction.getChunkCoordinates()[0], claimChangeAction.getChunkCoordinates()[1]);
//                    Chunk chunk = world.getChunkAt(claimChangeAction.getChunkCoordinates()[0], claimChangeAction.getChunkCoordinates()[1]);
//                    String faction = claimChangeAction.getFaction();
//                    if (faction == null || faction.isEmpty() || Factions.getInstance().getByTag(faction).isSystemFaction())
//                        return;
//
//                    Map<Location, ValuedLocation> next = topFactionsMap.computeIfAbsent(faction, k -> new ConcurrentHashMap<>());
//                    for (BlockState blockState : chunk.getTileEntities()) {
//                        if (!(blockState instanceof CreatureSpawner)) continue;
//                        CreatureSpawner creatureSpawner = (CreatureSpawner) blockState;
//                        EntityType entityType = creatureSpawner.getSpawnedType();
//                        if (!values.containsKey(entityType)) continue;
//                        int amount = stackedSpawnerProvider.getStackSize(creatureSpawner);
//                        synchronized (next.values()) {
//                            if (claimChangeAction.getClaimChangeType() == ClaimChangeType.CLAIM) {
//                                ValuedLocation valuedLocation = next.computeIfAbsent(blockState.getLocation(), k -> {
//                                    List<TimedLong> toInsert = new ArrayList<>();
//                                    Long valuePerSpawner = values.get(entityType);
//                                    for (int z = 1; z <= amount; z++)
//                                        toInsert.add(new TimedLong(System.currentTimeMillis(), valuePerSpawner, 0));
//                                    return new ValuedLocation(valuePerSpawner, 0, entityType, toInsert);
//                                });
//                                if (!(stackedSpawnerProvider instanceof DefaultSpawnerProvider)) {
//                                    if (amount != valuedLocation.getAmount()) {
//                                        List<TimedLong> list = valuedLocation.getSpawnersInStack();
//                                        Long long_ = values.get(entityType);
//                                        if (amount > valuedLocation.getAmount()) {
//                                            for (int i = 1; i <= amount - valuedLocation.getAmount(); i++)
//                                                list.add(new TimedLong(System.currentTimeMillis(), long_, 0));
//                                        } else {
//                                            for (int i = 1; i <= valuedLocation.getAmount() - amount && !list.isEmpty(); i++)
//                                                list.remove(list.size() - 1);
//                                        }
//                                    }
//                                }
//                            } else {
//                                next.remove(blockState.getLocation());
//                            }
//                        }
//                    }
//                    toPutIn.put(faction, next);
//                    if (!wasLoaded) chunk.unload();
//                });
//                synchronized (neededIterations) {
//                    neededIterations.removeAll(toIterate);
//                }
//            }, 0L, 1L);
//        });
//    }
}
