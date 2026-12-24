package org.infusedpvp.features.types.balloons.data;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import net.minecraft.server.v1_8_R3.Entity;
import net.minecraft.server.v1_8_R3.EntityArmorStand;
import net.minecraft.server.v1_8_R3.EntityInsentient;
import net.minecraft.server.v1_8_R3.EntityLiving;
import net.minecraft.server.v1_8_R3.EntityPlayer;
import net.minecraft.server.v1_8_R3.EntitySilverfish;
import net.minecraft.server.v1_8_R3.Packet;
import net.minecraft.server.v1_8_R3.PacketPlayOutAttachEntity;
import net.minecraft.server.v1_8_R3.PacketPlayOutEntityDestroy;
import net.minecraft.server.v1_8_R3.PacketPlayOutEntityEquipment;
import net.minecraft.server.v1_8_R3.PacketPlayOutEntityTeleport;
import net.minecraft.server.v1_8_R3.PacketPlayOutSpawnEntityLiving;
import org.bukkit.Material;
import org.bukkit.craftbukkit.v1_8_R3.entity.CraftPlayer;
import org.bukkit.craftbukkit.v1_8_R3.inventory.CraftItemStack;
import org.bukkit.entity.Player;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.ItemStack;
import org.bukkit.util.Vector;
import org.infusedpvp.features.FeatureManager;
import org.infusedpvp.features.types.noties.NotificationFeature;
import org.infusedpvp.features.types.noties.data.NotificationType;
import org.infusedpvp.features.utils.EntityUtil;

public class NMSBalloon {
    private final List<Packet<?>> showPackets = new ArrayList<>();

    public List<Packet<?>> getShowPackets() {
        return this.showPackets;
    }

    private final List<Packet<?>> destroyPackets = new ArrayList<>();

    private EntityArmorStand stand;

    private final EntitySilverfish fish;

    private final Balloon balloon;

    private final Player player;

    public List<Packet<?>> getDestroyPackets() {
        return this.destroyPackets;
    }

    public EntityArmorStand getStand() {
        return this.stand;
    }

    public EntitySilverfish getFish() {
        return this.fish;
    }

    public Balloon getBalloon() {
        return this.balloon;
    }

    public Player getPlayer() {
        return this.player;
    }

    public NMSBalloon(Player player, Balloon balloon) {
        this.player = player;
        this.balloon = balloon;
        this.fish = new EntitySilverfish(((CraftPlayer) player).getHandle().getWorld());
        EntityUtil.clearPathfinderGoals(this.fish);
        this.fish.setLocation(player.getLocation().getX(), player.getLocation().getY(), player.getLocation().getZ(), player.getLocation().getYaw(), player.getLocation().getPitch());
        this.fish.setInvisible(true);
    }

    public void create() {
        this.stand = new EntityArmorStand(((CraftPlayer) this.player).getHandle().getWorld());
        this.stand.setArms(false);
        this.stand.setInvisible(true);
        this.stand.setGravity(false);
        this.stand.setCustomNameVisible(false);
        this.showPackets.addAll(Arrays.asList(new PacketPlayOutSpawnEntityLiving(this.stand), new PacketPlayOutSpawnEntityLiving(this.fish), new PacketPlayOutAttachEntity(1, this.fish, ((CraftPlayer) this.player).getHandle()), new PacketPlayOutEntityEquipment(this.stand.getId(), EquipmentSlot.HEAD.ordinal(), CraftItemStack.asNMSCopy(this.balloon.getDisplayItem()))));
        this.destroyPackets.addAll(Arrays.asList(new PacketPlayOutEntityDestroy(this.stand.getId()), new PacketPlayOutEntityEquipment(this.stand.getId(), EquipmentSlot.HEAD.ordinal(), CraftItemStack.asNMSCopy(new ItemStack(Material.AIR))), new PacketPlayOutEntityDestroy(this.fish.getId()), new PacketPlayOutAttachEntity(-1, this.fish, ((CraftPlayer) this.player).getHandle())));
        for (Player all : this.player.getWorld().getPlayers()) {
            if (!all.canSee(this.player))
                continue;
            sendShowPackets(all);
        }
    }

    public void tick() {
        double centerX = this.player.getLocation().getX();
        double centerY = this.player.getEyeLocation().getY();
        double centerZ = this.player.getLocation().getZ();
        float yaw = this.player.getLocation().getYaw();
        float pitch = this.player.getLocation().getPitch();
        double offsetAngle = Math.toRadians((-yaw + 90.0F));
        double offsetX = -1.0D * Math.sin(offsetAngle);
        double offsetZ = -1.0D * Math.cos(offsetAngle);
        double fishX = centerX + offsetX;
        double fishY = centerY + 1.5D;
        double fishZ = centerZ + offsetZ;
        this.fish.getBukkitEntity().setVelocity(new Vector(0, 0, 0));
        this.fish.setLocation(fishX, fishY - 0.7D, fishZ, yaw, pitch);
        this.stand.setLocation(fishX, fishY - 1.5D, fishZ, yaw, pitch);
        PacketPlayOutEntityTeleport teleportStand = new PacketPlayOutEntityTeleport(this.stand);
        PacketPlayOutEntityTeleport teleportFish = new PacketPlayOutEntityTeleport(this.fish);
        for (Player all : this.player.getWorld().getPlayers()) {
            if (!all.canSee(this.player))
                continue;
            EntityPlayer ent = ((CraftPlayer) all).getHandle();
            if (!FeatureManager.getInstance().getByClass(NotificationFeature.class).isDisabledFor(all, NotificationType.BALLOONS)) {
                ent.playerConnection.sendPacket(teleportStand);
                if (!FeatureManager.getInstance().getByClass(NotificationFeature.class).isDisabledFor(all, NotificationType.BALLOON_LEASH)) {
                    PacketPlayOutAttachEntity attachEntity = new PacketPlayOutAttachEntity(1, this.fish, ((CraftPlayer) this.player).getHandle());
                    ent.playerConnection.sendPacket(teleportFish);
                    ent.playerConnection.sendPacket(attachEntity);
                }
            }
        }
    }

    public void destroy() {
        this.stand.die();
        this.fish.die();
        for (Player all : this.player.getWorld().getPlayers())
            sendDestroyPackets(all);
    }

    public void sendShowPackets(Player player) {
        boolean showLeash = !FeatureManager.getInstance().getByClass(NotificationFeature.class).isDisabledFor(player, NotificationType.BALLOON_LEASH);
        boolean showBalloon = !FeatureManager.getInstance().getByClass(NotificationFeature.class).isDisabledFor(player, NotificationType.BALLOONS);
        EntityPlayer entityPlayer = ((CraftPlayer) player).getHandle();
        sendPackets(entityPlayer, this.showPackets.subList(0, 2));
        if (showLeash)
            entityPlayer.playerConnection.sendPacket(this.showPackets.get(2));
        if (showBalloon)
            entityPlayer.playerConnection.sendPacket(this.showPackets.get(3));
    }

    public void sendDestroyPackets(Player player) {
        sendPackets(((CraftPlayer) player).getHandle(), this.destroyPackets);
    }

    private void sendPackets(EntityPlayer player, List<Packet<?>> packets) {
        for (Packet<?> packet : packets)
            player.playerConnection.sendPacket(packet);
    }
}


 