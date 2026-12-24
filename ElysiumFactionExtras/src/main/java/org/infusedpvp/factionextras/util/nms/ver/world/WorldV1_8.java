package org.infusedpvp.factionextras.util.nms.ver.world;

import net.minecraft.server.v1_8_R3.*;
import org.bukkit.Effect;
import org.bukkit.Location;
import org.bukkit.craftbukkit.v1_8_R3.CraftWorld;
import org.bukkit.craftbukkit.v1_8_R3.entity.CraftPlayer;
import org.bukkit.craftbukkit.v1_8_R3.util.CraftMagicNumbers;
import org.bukkit.entity.Player;
import org.bukkit.util.Vector;
import org.infusedpvp.factionextras.util.nms.chunks.NMSChunkProvider;
import org.infusedpvp.factionextras.util.nms.struct.Position;
import org.infusedpvp.factionextras.util.nms.tileentities.NMSTileEntity;
import org.infusedpvp.factionextras.util.nms.ver.chunks.ChunkProviderV1_8;
import org.infusedpvp.factionextras.util.nms.ver.tileentities.MobSpawnerV1_8;
import org.infusedpvp.factionextras.util.nms.ver.tileentities.TileEntityBeaconV1_8;
import org.infusedpvp.factionextras.util.nms.ver.tileentities.TileEntityContainerV1_8;
import org.infusedpvp.factionextras.util.nms.ver.tileentities.TileEntityV1_8;
import org.infusedpvp.factionextras.util.nms.world.NMSWorld;
import org.infusedpvp.factionextras.util.nms.ver.chunks.ChunkProviderV1_8;
import org.infusedpvp.factionextras.util.nms.ver.tileentities.MobSpawnerV1_8;
import org.infusedpvp.factionextras.util.nms.ver.tileentities.TileEntityBeaconV1_8;
import org.infusedpvp.factionextras.util.nms.ver.tileentities.TileEntityContainerV1_8;
import org.infusedpvp.factionextras.util.nms.ver.tileentities.TileEntityV1_8;
import org.infusedpvp.factionextras.util.nms.world.NMSWorld;

public class WorldV1_8 implements NMSWorld {
    private final WorldServer worldServer;

    public WorldV1_8(WorldServer worldServer) {
        this.worldServer = worldServer;
    }

    public Object getHandle() {
        return this.worldServer;
    }

    public NMSChunkProvider getChunkProvider() {
        return new ChunkProviderV1_8(this.worldServer.chunkProviderServer);
    }

    public int getMinHeight() {
        return 0;
    }

    public NMSTileEntity getTileEntity(Position position) {
        BlockPosition blockPosition = new BlockPosition(position.getX(), position.getY(), position.getZ());
        TileEntity atLocation = this.worldServer.getTileEntity(blockPosition);
        if (atLocation == null)
            return null;
        if (atLocation instanceof TileEntityMobSpawner)
            return new MobSpawnerV1_8((TileEntityMobSpawner) atLocation);
        if (atLocation instanceof TileEntityBeacon)
            return new TileEntityBeaconV1_8((TileEntityBeacon) atLocation);
        if (atLocation instanceof TileEntityContainer)
            return new TileEntityContainerV1_8((TileEntityContainer) atLocation);
        return new TileEntityV1_8(atLocation);
    }

    public void animateChest(NMSTileEntity nmsTileEntity, boolean opening) {
        this.worldServer.playBlockAction(new BlockPosition(nmsTileEntity.getPosition().getX(), nmsTileEntity
                        .getPosition().getY(), nmsTileEntity
                        .getPosition().getZ()), (Block) nmsTileEntity
                        .getBlock().getHandle(), 1,

                opening ? 1 : 0);
    }

    public void playEffect(Location location, String effect, int data) {
        location.getWorld().playEffect(location, Effect.valueOf(effect), data);
    }

    public Position findTargetedBlock(Player player, double range) {
        Vec3D playerEyes = new Vec3D(player.getLocation().getX(), player.getLocation().getY() + player.getEyeHeight(), player.getLocation().getZ());
        Vector endPoint = player.getEyeLocation().getDirection().normalize().multiply(range);
        Vec3D end = new Vec3D(playerEyes.a + endPoint.getX(), playerEyes.b + endPoint.getY(), playerEyes.c + endPoint.getZ());
        MovingObjectPosition position = this.worldServer.rayTrace(playerEyes, end, false, false, false);
        if (position == null || position.type != MovingObjectPosition.EnumMovingObjectType.BLOCK)
            return null;
        return new Position(position.a().getX(), position.a().getY(), position.a().getZ());
    }

    public void refreshBlockAt(Player player, Position position) {
        BlockPosition blockPosition = new BlockPosition(position.getX(), position.getY(), position.getZ());
        PacketPlayOutBlockChange change = new PacketPlayOutBlockChange(this.worldServer, blockPosition);
        (((CraftPlayer) player).getHandle()).playerConnection.sendPacket(change);
    }

    public void setTypeQuickly(Location location, org.bukkit.Material material, byte b0) {
        WorldServer server = ((CraftWorld) location.getWorld()).getHandle();
        boolean before = server.chunkProviderServer.forceChunkLoad;
        server.chunkProviderServer.forceChunkLoad = true;
        server.chunkProviderServer.originalGetChunkAt(location.getBlockX() >> 4, location.getBlockZ() >> 4);
        this.worldServer.setTypeAndData(new BlockPosition(location.getX(), location.getY(), location.getZ()), CraftMagicNumbers.getBlock(material).fromLegacyData(b0), 2, false);
        server.chunkProviderServer.forceChunkLoad = before;
    }
}
