package org.infusedpvp.features.types.partneritems.items;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

import org.bukkit.ChatColor;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.bukkit.entity.Fish;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerFishEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.event.player.PlayerItemDamageEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.util.Vector;
import org.infusedpvp.commons.item.ItemBuilder;
import org.infusedpvp.commons.utils.Cooldown;
import org.infusedpvp.commons.utils.LocUtil;
import org.infusedpvp.commons.utils.StringUtil;
import org.infusedpvp.features.types.partneritems.data.PartnerItem;

public class GrapplerItem extends PartnerItem implements Listener {
    public static double VELOCITY_CHANGE = 0.25D;

    private final String itemDisplay;

    private final Map<UUID, Cooldown> grapplerCooldown = new HashMap<>();

    public GrapplerItem() {
        super("Grappler", ChatColor.AQUA);
        this.itemDisplay = StringUtil.color("&8» &b&lGrappler &8«");
        this.fullDescription = getDescription();
    }

    public int getCooldown() {
        return 16;
    }

    public ItemStack createItem() {
        return new ItemBuilder(Material.FISHING_ROD).name(this.itemDisplay).lore("", "&7Grapple yourself across the world and", "&7pull other entities towards you.", "");
    }

    public boolean isItem(ItemStack itemStack) {
        if (itemStack == null || !itemStack.getType().equals(Material.FISHING_ROD))
            return false;
        ItemMeta itemMeta = itemStack.getItemMeta();
        return (itemMeta.hasDisplayName() && itemMeta.getDisplayName().equals(this.itemDisplay) && itemMeta.hasLore() && !itemMeta.getLore().isEmpty() && itemMeta.getLore().stream().anyMatch(string -> string.endsWith("towards you.")));
    }

    public boolean removeItem() {
        return true;
    }

    public String getDescription() {
        return "You have been launched!";
    }

    public boolean performAbility(Player player, PlayerInteractEvent event) {
        return false;
    }

    @EventHandler(priority = EventPriority.LOW)
    private void onDamage(PlayerItemDamageEvent event) {
        ItemStack itemStack = event.getItem();
        if (isItem(itemStack))
            event.setCancelled(true);
    }

    @EventHandler(priority = EventPriority.NORMAL)
    private void onPlayerFish(PlayerFishEvent event) {
        if (event.isCancelled())
            return;
        Player player = event.getPlayer();
        if (!isItem(player.getItemInHand()))
            return;
        if (event.getState() == PlayerFishEvent.State.FISHING)
            return;
        Fish fish = event.getHook();
        if (fish == null) {
            player.sendMessage("Your hook hasn't landed yet.");
            return;
        }
        if (event.getCaught() != null) {
            event.getHook().remove();
            return;
        }
        if (!LocUtil.canPvp(player, player.getLocation()))
            return;
        if (this.grapplerCooldown.containsKey(player.getUniqueId()) && !this.grapplerCooldown.get(player.getUniqueId()).isOver()) {
            player.sendMessage(StringUtil.colorFormat("&b&lGrappler &8⤖ &7You are currently on a cooldown of {0}.", this.grapplerCooldown.get(player.getUniqueId()).getFormattedTime()));
            return;
        }
        Location hookedLocation = fish.getLocation();
        Block hookedBlock = hookedLocation.getBlock();
        Block aboveHookedBlock = hookedBlock.getRelative(BlockFace.UP);
        Block belowHookedBlock = hookedBlock.getRelative(BlockFace.DOWN);
        if (!canGrapple(hookedBlock) && !canGrapple(aboveHookedBlock) && !canGrapple(belowHookedBlock))
            return;
        player.getWorld().playSound(player.getLocation(), Sound.ZOMBIE_INFECT, 0.5F, 1.8F);
        Location loc = player.getLocation();
        Location hookLoc = event.getHook().getLocation();
        double dis = loc.distance(hookLoc);
        boolean jump = !player.isOnGround();
        boolean multiplyInsane = (dis < 4.0D);
        double v1 = (jump && multiplyInsane) ? (1.5D + 0.24D * dis * 2.5D) : (0.5D + 0.24D * dis);
        double X = v1 * (hookLoc.getX() - loc.getX()) / dis;
        double Y = (0.5D + 0.12D * dis) * (hookLoc.getY() - loc.getY()) / dis - -0.04D * dis;
        double Z = v1 * (hookLoc.getZ() - loc.getZ()) / dis;
        Vector v = player.getVelocity();
        v.setX(X);
        v.setY(Y);
        v.setZ(Z);
        player.setVelocity(v);
        if (event.getCaught() != null && !(event.getCaught() instanceof org.bukkit.entity.LivingEntity))
            event.getCaught().remove();
        long cooldown = 12L;
        if (player.hasMetadata("fisherman"))
            cooldown = (long) (cooldown * 0.85D);
        this.grapplerCooldown.put(player.getUniqueId(), new Cooldown(cooldown));
    }

    private boolean canGrapple(Block block) {
        return (block.getType() != Material.STATIONARY_WATER && block.getType() != Material.WATER);
    }
}


