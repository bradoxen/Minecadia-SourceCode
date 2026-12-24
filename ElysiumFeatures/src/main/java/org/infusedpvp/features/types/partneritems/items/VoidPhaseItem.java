package org.infusedpvp.features.types.partneritems.items;

import com.massivecraft.factions.FactionsPlugin;
import net.minecraft.server.v1_8_R3.Packet;
import net.minecraft.server.v1_8_R3.PacketPlayOutEntityEquipment;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.craftbukkit.v1_8_R3.entity.CraftPlayer;
import org.bukkit.craftbukkit.v1_8_R3.inventory.CraftItemStack;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.ItemFlag;
import org.bukkit.inventory.ItemStack;
import org.bukkit.metadata.FixedMetadataValue;
import org.bukkit.plugin.Plugin;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.infusedpvp.commons.item.ItemBuilder;
import org.infusedpvp.commons.runnable.RunnableBuilder;
import org.infusedpvp.commons.utils.StringUtil;
import org.infusedpvp.features.FeaturesPlugin;
import org.infusedpvp.features.types.partneritems.data.PartnerItem;

public class VoidPhaseItem extends PartnerItem implements Listener {
    private final String itemDisplay;

    public VoidPhaseItem() {
        super("Void_Phase", ChatColor.GREEN);
        this.itemDisplay = StringUtil.color("&8» &a&lVoid Phase &8«");
    }

    public static void toggleArmor(Player player, boolean hide) {
        PacketPlayOutEntityEquipment item = new PacketPlayOutEntityEquipment(player.getEntityId(), 0, CraftItemStack.asNMSCopy(hide ? null : player.getItemInHand()));
        PacketPlayOutEntityEquipment helmet = new PacketPlayOutEntityEquipment(player.getEntityId(), 4, CraftItemStack.asNMSCopy(hide ? null : player.getInventory().getHelmet()));
        PacketPlayOutEntityEquipment chestplate = new PacketPlayOutEntityEquipment(player.getEntityId(), 3, CraftItemStack.asNMSCopy(hide ? null : player.getInventory().getChestplate()));
        PacketPlayOutEntityEquipment leggings = new PacketPlayOutEntityEquipment(player.getEntityId(), 2, CraftItemStack.asNMSCopy(hide ? null : player.getInventory().getLeggings()));
        PacketPlayOutEntityEquipment boots = new PacketPlayOutEntityEquipment(player.getEntityId(), 1, CraftItemStack.asNMSCopy(hide ? null : player.getInventory().getBoots()));
        for (Player other : Bukkit.getServer().getOnlinePlayers()) {
            if (other == player)
                continue;
            try {
                CraftPlayer craftPlayer = (CraftPlayer) other;
                (craftPlayer.getHandle()).playerConnection.sendPacket(item);
                (craftPlayer.getHandle()).playerConnection.sendPacket(helmet);
                (craftPlayer.getHandle()).playerConnection.sendPacket(chestplate);
                (craftPlayer.getHandle()).playerConnection.sendPacket(leggings);
                (craftPlayer.getHandle()).playerConnection.sendPacket(boots);
            } catch (Exception ex) {
                ex.printStackTrace();
            }
        }
    }

    public int getCooldown() {
        return 60;
    }

    public ItemStack createItem() {
        return new ItemBuilder(Material.INK_SACK).name(this.itemDisplay).lore("", "&fMake yourself invisible for", "&f1 minute until you either deal", "&for take damage.", "").flag(ItemFlag.HIDE_ATTRIBUTES);
    }

    public boolean isItem(ItemStack itemStack) {
        return (itemStack.getType() == Material.INK_SACK && itemStack.getItemMeta().getDisplayName().equals(this.itemDisplay) && itemStack.getItemMeta().getLore().size() > 1 && itemStack.getItemMeta().getLore().get(3).endsWith("take damage."));
    }

    public boolean removeItem() {
        return false;
    }

    public String getDescription() {
        return "You are now fully invisible! Your armor no longer shows!";
    }

    public boolean performAbility(Player player, PlayerInteractEvent event) {
        player.setMetadata("invis", new FixedMetadataValue(FactionsPlugin.getInstance(), true));
        toggleArmor(player, true);
        player.addPotionEffect(new PotionEffect(PotionEffectType.INVISIBILITY, 1200, 1), true);
        RunnableBuilder.bind(() -> {
            if (player.hasMetadata("invis")) {
                player.removeMetadata("invis", FactionsPlugin.getInstance());
                toggleArmor(player, false);
                player.removePotionEffect(PotionEffectType.INVISIBILITY);
            }
        }).runSyncLater(1200L);
        return true;
    }

    @EventHandler(ignoreCancelled = true, priority = EventPriority.MONITOR)
    public void onEntityDamage(EntityDamageEvent event) {
        if (!(event.getEntity() instanceof Player))
            return;
        Player player = (Player) event.getEntity();
        if (!player.hasMetadata("invis"))
            return;
        player.removeMetadata("invis", FeaturesPlugin.getInstance());
        toggleArmor(player, false);
        player.removePotionEffect(PotionEffectType.INVISIBILITY);
    }

    @EventHandler(ignoreCancelled = true, priority = EventPriority.MONITOR)
    public void onEntityDamageByEntity(EntityDamageByEntityEvent event) {
        if (!(event.getDamager() instanceof Player))
            return;
        Player player = (Player) event.getDamager();
        if (!player.hasMetadata("invis"))
            return;
        player.removeMetadata("invis", FeaturesPlugin.getInstance());
        toggleArmor(player, false);
        player.removePotionEffect(PotionEffectType.INVISIBILITY);
    }
}


 