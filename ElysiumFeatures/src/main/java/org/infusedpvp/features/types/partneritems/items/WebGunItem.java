package org.infusedpvp.features.types.partneritems.items;

import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.Egg;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.entity.ProjectileHitEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.ItemFlag;
import org.bukkit.inventory.ItemStack;
import org.bukkit.metadata.FixedMetadataValue;
import org.bukkit.plugin.Plugin;
import org.bukkit.projectiles.ProjectileSource;
import org.infusedpvp.commons.item.ItemBuilder;
import org.infusedpvp.commons.runnable.RunnableBuilder;
import org.infusedpvp.commons.utils.Cooldown;
import org.infusedpvp.commons.utils.LocUtil;
import org.infusedpvp.commons.utils.StringUtil;
import org.infusedpvp.commons.utils.inventory.InvUtil;
import org.infusedpvp.features.FeatureManager;
import org.infusedpvp.features.FeaturesPlugin;
import org.infusedpvp.features.types.partneritems.PartnerItemFeature;
import org.infusedpvp.features.types.partneritems.data.PartnerItem;

public class WebGunItem extends PartnerItem implements Listener {
    public WebGunItem() {
        super("Web_Gun", ChatColor.WHITE);
    }

    private final String itemDisplay = StringUtil.color("&8» &f&lWeb Gun &8«");

    private final Set<Block> blocks = new HashSet<>();

    private final BlockFace[] blockFaces = new BlockFace[]{BlockFace.SELF, BlockFace.NORTH, BlockFace.NORTH_EAST, BlockFace.EAST};

    public int getCooldown() {
        return 30;
    }

    public String getDescription() {
        return "";
    }

    public ItemStack createItem() {
        return new ItemBuilder(Material.EGG)
                .enchantment(Enchantment.DURABILITY, 3)
                .name(this.itemDisplay)
                .lore(" ", "&fWhen you throw this egg,", "&fa 2x2 area of cobwebs form.", " ")

                .flag(ItemFlag.HIDE_ATTRIBUTES).flag(ItemFlag.HIDE_ENCHANTS);
    }

    public boolean isItem(ItemStack itemStack) {
        return (itemStack.getType() == Material.EGG &&
                itemStack.getItemMeta().getDisplayName().equals(this.itemDisplay) &&
                itemStack.getItemMeta().getLore().size() > 1 && itemStack.getItemMeta().getLore().get(1).endsWith("egg,"));
    }

    public boolean removeItem() {
        return true;
    }

    public boolean performAbility(Player player, PlayerInteractEvent event) {
        event.setCancelled(true);
        Egg egg = player.launchProjectile(Egg.class);
        egg.setShooter(player);
        egg.setMetadata("webGun", new FixedMetadataValue(FeaturesPlugin.getInstance(), player.getUniqueId()));
        return true;
    }

    @EventHandler(priority = EventPriority.NORMAL)
    public void onLand(ProjectileHitEvent event) {
        if (!(event.getEntity() instanceof Egg))
            return;
        Egg egg = (Egg) event.getEntity();
        if (!egg.hasMetadata("webGun"))
            return;
        UUID uuid = (UUID) egg.getMetadata("webGun").get(0).value();
        Player player = Bukkit.getPlayer(uuid);
        if (player == null || !player.isOnline())
            return;
        Location location = egg.getLocation();
        if (!LocUtil.canPvp(player, location)) {
            InvUtil.addItems(player, getItem());
            PartnerItemFeature AbilityItemsSystem = FeatureManager.getInstance().getByClass(PartnerItemFeature.class);
            player.sendMessage(AbilityItemsSystem.prefix("Your {0} &7was refunded due to attempting to use it in a safezone area.", getDisplayName()));
            Cooldown cooldown = getCooldown(player);
            if (cooldown != null)
                cooldown.stop();
            return;
        }
        List<Block> blocks = Arrays.stream(this.blockFaces).map(blockFace -> location.getBlock().getRelative(blockFace)).filter(block -> (block.isEmpty() && LocUtil.canPvp(player, block.getLocation()))).collect(Collectors.toList());
        blocks.forEach(block -> block.setType(Material.WEB));
        this.blocks.addAll(blocks);
        RunnableBuilder.bind(() -> {
            blocks.forEach(block -> block.setType(Material.AIR));
            blocks.forEach(this.blocks::remove);
        }).runSyncLater(200L);
    }

    @EventHandler(ignoreCancelled = true, priority = EventPriority.HIGHEST)
    public void onBreak(BlockBreakEvent event) {
        Block block = event.getBlock();
        if (block.getType() != Material.WEB || !this.blocks.contains(block))
            return;
        event.setCancelled(true);
    }
}


