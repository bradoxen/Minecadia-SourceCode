/*
 * Decompiled with CFR.
 */
package org.infusedpvp.features.utils;

import com.sk89q.worldguard.bukkit.WorldGuardPlugin;
import com.sk89q.worldguard.domains.Association;
import com.sk89q.worldguard.protection.ApplicableRegionSet;
import com.sk89q.worldguard.protection.association.Associables;
import com.sk89q.worldguard.protection.association.RegionAssociable;
import com.sk89q.worldguard.protection.flags.StateFlag;
import com.sk89q.worldguard.protection.managers.RegionManager;

import java.lang.Boolean;
import java.lang.Class;
import java.lang.Double;
import java.lang.Exception;
import java.lang.Object;
import java.lang.String;
import java.lang.System;
import java.lang.Throwable;
import java.lang.reflect.Constructor;
import java.lang.reflect.Method;
import java.util.Set;
import java.util.logging.Level;

import com.sk89q.worldguard.protection.regions.ProtectedRegion;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.block.Block;
import org.bukkit.entity.Player;
import org.bukkit.plugin.Plugin;
import org.jetbrains.annotations.Nullable;

public class WorldGuardUtils {
    private final Plugin owningPlugin;
    private Object worldGuard;
    private WorldGuardPlugin worldGuardPlugin;
    private Object regionContainer;
    private Method regionContainerGetMethod;
    private Method createQueryMethod;
    private Method regionQueryTestStateMethod;
    private Method locationAdaptMethod;
    private Method worldAdaptMethod;
    private Method regionManagerGetMethod;
    private Constructor<?> vectorConstructor;
    private Method vectorConstructorAsAMethodBecauseWhyNot;
    private StateFlag buildFlag;
    private StateFlag pvpFlag;
    private StateFlag exitFlag;
    private StateFlag breakFlag;
    private boolean initialized;

    public WorldGuardUtils(Plugin plugin, Plugin plugin2) {
        super();
        this.worldGuard = null;
        this.worldGuardPlugin = null;
        this.regionContainer = null;
        this.regionContainerGetMethod = null;
        this.createQueryMethod = null;
        this.regionQueryTestStateMethod = null;
        this.locationAdaptMethod = null;
        this.worldAdaptMethod = null;
        this.regionManagerGetMethod = null;
        this.vectorConstructor = null;
        this.vectorConstructorAsAMethodBecauseWhyNot = null;
        this.initialized = false;
        this.owningPlugin = plugin2;
        if (plugin instanceof WorldGuardPlugin) {
            this.worldGuardPlugin = (WorldGuardPlugin) plugin;
            try {
                this.worldGuard = Class.forName("com.sk89q.worldguard.WorldGuard").getMethod("getInstance", new Class[0]).invoke(null, new Object[0]);
                System.out.println("&aWorldGuard Support Success");
            } catch (Exception exception) {
                System.out.println("&aWorldGuard Support Success");
            }
        }
    }

    public boolean isEnabled() {
        return this.worldGuardPlugin != null;
    }

    protected RegionAssociable getAssociable(Player player) {
        RegionAssociable object = player == null ? Associables.constant(Association.NON_MEMBER) : this.worldGuardPlugin.wrapPlayer(player);
        return object;
    }

    public void initialize() {
        if (!this.initialized) {
            Class clazz;
            this.initialized = true;
            if (this.worldGuard != null) {
                try {
                    Object object = this.worldGuard.getClass().getMethod("getPlatform", new Class[0]).invoke(this.worldGuard, new Object[0]);
                    this.regionContainer = object.getClass().getMethod("getRegionContainer", new Class[0]).invoke(object, new Object[0]);
                    this.createQueryMethod = this.regionContainer.getClass().getMethod("createQuery", new Class[0]);
                    Class clazz2 = Class.forName("com.sk89q.worldedit.util.Location");
                    Class clazz3 = Class.forName("com.sk89q.worldedit.world.World");
                    Class clazz4 = Class.forName("com.sk89q.worldedit.bukkit.BukkitAdapter");
                    this.worldAdaptMethod = clazz4.getMethod("adapt", new Class[]{World.class});
                    this.locationAdaptMethod = clazz4.getMethod("adapt", new Class[]{Location.class});
                    this.regionContainerGetMethod = this.regionContainer.getClass().getMethod("get", new Class[]{clazz3});
                    this.regionQueryTestStateMethod = Class.forName("com.sk89q.worldguard.protection.regions.RegionQuery").getMethod("testState", new Class[]{clazz2, RegionAssociable.class, StateFlag[].class});
                    Class clazz5 = Class.forName("com.sk89q.worldguard.protection.flags.Flags");
                    this.buildFlag = (StateFlag) clazz5.getField("BUILD").get(null);
                    this.pvpFlag = (StateFlag) clazz5.getField("PVP").get(null);
                    this.exitFlag = (StateFlag) clazz5.getField("EXIT").get(null);
                    this.breakFlag = (StateFlag) clazz5.getField("BLOCK_BREAK").get(null);
                } catch (Exception exception) {
                    this.owningPlugin.getLogger().log(Level.WARNING, "Failed to bind to WorldGuard, integration will not work!", exception);
                    this.regionContainer = null;
                    return;
                }
            }
            this.regionContainer = this.worldGuardPlugin.getRegionContainer();
            try {
                this.createQueryMethod = this.regionContainer.getClass().getMethod("createQuery", new Class[0]);
                this.regionContainerGetMethod = this.regionContainer.getClass().getMethod("get", new Class[]{World.class});
                this.regionQueryTestStateMethod = Class.forName("com.sk89q.worldguard.bukkit.RegionQuery").getMethod("testState", new Class[]{Location.class, RegionAssociable.class, StateFlag[].class});
                clazz = Class.forName("com.sk89q.worldguard.protection.flags.DefaultFlag");
                this.buildFlag = (StateFlag) clazz.getField("BUILD").get(null);
                this.pvpFlag = (StateFlag) clazz.getField("PVP").get(null);
                this.exitFlag = (StateFlag) clazz.getField("EXIT").get(null);
                this.breakFlag = (StateFlag) clazz.getField("BLOCK_BREAK").get(null);
            } catch (Exception exception) {
                this.owningPlugin.getLogger().log(Level.WARNING, "Failed to bind to WorldGuard, integration will not work!", exception);
                this.regionContainer = null;
                return;
            }
            try {
                clazz = Class.forName("com.sk89q.worldedit.Vector");
                this.vectorConstructor = clazz.getConstructor(new Class[]{Double.TYPE, Double.TYPE, Double.TYPE});
                this.regionManagerGetMethod = RegionManager.class.getMethod("getApplicableRegions", new Class[]{clazz});
            } catch (Exception exception) {
                try {
                    Class clazz6 = Class.forName("com.sk89q.worldedit.math.BlockVector3");
                    this.vectorConstructorAsAMethodBecauseWhyNot = clazz6.getMethod("at", new Class[]{Double.TYPE, Double.TYPE, Double.TYPE});
                    this.regionManagerGetMethod = RegionManager.class.getMethod("getApplicableRegions", new Class[]{clazz6});
                } catch (Exception exception2) {
                    this.owningPlugin.getLogger().log(Level.WARNING, "Failed to bind to WorldGuard (no Vector class?), integration will not work!", exception);
                    this.regionContainer = null;
                    return;
                }
            }
            if (this.regionContainer == null) {
                this.owningPlugin.getLogger().warning("Failed to find RegionContainer, WorldGuard integration will not function!");
            }
        }
    }

    @Nullable
    private RegionManager getRegionManager(World world) {
        if (this.regionContainer == null || this.regionContainerGetMethod == null) {
            return null;
        }
        RegionManager regionManager = null;
        try {
            regionManager = this.worldAdaptMethod != null ? (RegionManager) this.regionContainerGetMethod.invoke(this.regionContainer, new Object[]{this.worldAdaptMethod.invoke(null, new Object[]{world})}) : (RegionManager) this.regionContainerGetMethod.invoke(this.regionContainer, new Object[]{world});
        } catch (Exception exception) {
            this.owningPlugin.getLogger().log(Level.WARNING, "An error occurred looking up a WorldGuard RegionManager", exception);
        }
        return regionManager;
    }

    @Nullable
    public ApplicableRegionSet getRegionSet(Location location) {
        RegionManager regionManager = this.getRegionManager(location.getWorld());
        if (regionManager == null) {
            return null;
        }
        try {
            return (ApplicableRegionSet) this.regionManagerGetMethod.invoke(regionManager, new Object[]{this.vectorConstructorAsAMethodBecauseWhyNot == null ? this.vectorConstructor.newInstance(new Object[]{Double.valueOf(location.getX()), Double.valueOf(location.getY()), Double.valueOf(location.getZ())}) : this.vectorConstructorAsAMethodBecauseWhyNot.invoke(null, new Object[]{Double.valueOf(location.getX()), Double.valueOf(location.getY()), Double.valueOf(location.getZ())})});
        } catch (Exception exception) {
            this.owningPlugin.getLogger().log(Level.WARNING, "An error occurred looking up a WorldGuard ApplicableRegionSet", exception);
            return null;
        }
    }

    public boolean isWithinRegion(Player player, String string) {
        if (this.worldGuardPlugin == null) {
            return false;
        }
        ApplicableRegionSet applicableRegionSet = this.getRegionSet(player.getLocation());
        if (applicableRegionSet == null) {
            return false;
        }
        Set<ProtectedRegion> set = applicableRegionSet.getRegions();
        if (set == null) {
            return false;
        }
        return set.stream().anyMatch(protectedRegion -> protectedRegion.getId().equals(string));
    }

    public boolean isPvPEnabled(Player player, Location location) {
        if (this.worldGuardPlugin == null || location == null) {
            return true;
        }
        ApplicableRegionSet applicableRegionSet = this.getRegionSet(location);
        return applicableRegionSet == null || applicableRegionSet.queryState(this.getAssociable(player), new StateFlag[]{this.pvpFlag}) != StateFlag.State.DENY;
    }

    public boolean isPvPEnabled(Location location) {
        if (this.worldGuardPlugin == null || location == null) {
            return true;
        }
        ApplicableRegionSet applicableRegionSet = this.getRegionSet(location);
        return applicableRegionSet == null || applicableRegionSet.queryState(null, new StateFlag[]{this.pvpFlag}) != StateFlag.State.DENY;
    }

    public boolean isBlockBreakEnabled(Location location) {
        if (this.worldGuardPlugin == null || location == null) {
            return true;
        }
        ApplicableRegionSet applicableRegionSet = this.getRegionSet(location);
        return applicableRegionSet == null || applicableRegionSet.queryState(null, new StateFlag[]{this.breakFlag}) != StateFlag.State.DENY;
    }

    public boolean isExitAllowed(Player player, Location location) {
        if (this.worldGuardPlugin == null || location == null) {
            return true;
        }
        ApplicableRegionSet applicableRegionSet = this.getRegionSet(location);
        return applicableRegionSet == null || applicableRegionSet.queryState(this.getAssociable(player), new StateFlag[]{this.exitFlag}) != StateFlag.State.DENY;
    }

    public boolean hasBuildPermission(Player player, Block block) {
        if (block != null && this.createQueryMethod != null && this.regionContainer != null) {
            try {
                Object object = this.createQueryMethod.invoke(this.regionContainer, new Object[0]);
                boolean bl = this.locationAdaptMethod != null ? ((Boolean) this.regionQueryTestStateMethod.invoke(object, new Object[]{this.locationAdaptMethod.invoke(null, new Object[]{block.getLocation()}), this.getAssociable(player), new StateFlag[]{this.buildFlag}})).booleanValue() : ((Boolean) this.regionQueryTestStateMethod.invoke(object, new Object[]{block.getLocation(), this.getAssociable(player), new StateFlag[]{this.buildFlag}})).booleanValue();
                return bl;
            } catch (Exception exception) {
                this.owningPlugin.getLogger().log(Level.WARNING, "An error occurred querying WorldGuard", exception);
            }
        }
        return true;
    }
}
