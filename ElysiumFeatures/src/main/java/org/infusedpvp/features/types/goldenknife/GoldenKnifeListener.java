package org.infusedpvp.features.types.goldenknife;

import com.massivecraft.factions.FPlayer;
import com.massivecraft.factions.FPlayers;
import com.massivecraft.factions.iface.RelationParticipator;
import com.massivecraft.factions.struct.Relation;
import com.massivecraft.factions.zcore.nbtapi.NBTItem;

import java.io.IOException;
import java.util.UUID;

import net.md_5.bungee.api.ChatColor;
import net.md_5.bungee.api.chat.ClickEvent;
import net.md_5.bungee.api.chat.ComponentBuilder;
import net.md_5.bungee.api.chat.HoverEvent;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.craftbukkit.v1_8_R3.entity.CraftHumanEntity;
import org.bukkit.craftbukkit.v1_8_R3.entity.CraftLivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.event.player.PlayerRespawnEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.metadata.FixedMetadataValue;
import org.bukkit.plugin.Plugin;
import org.infusedpvp.commons.item.ItemNames;
import org.infusedpvp.commons.utils.LocUtil;
import org.infusedpvp.commons.utils.StringUtil;
import org.infusedpvp.commons.utils.WebHookUtils;
import org.infusedpvp.features.FeatureManager;
import org.infusedpvp.features.FeaturesPlugin;
import org.infusedpvp.features.types.antidupe.AntiDupeFeature;
import org.infusedpvp.features.types.event.catandmouse.CatAndMouseFeature;
import org.infusedpvp.features.utils.DateUtil;
import org.infusedpvp.modules.menus.InvseeMenu;
import org.infusedpvp.modules.utils.BragUtils;

public class GoldenKnifeListener implements Listener {
    private final GoldenKnifeFeature system;

    private final AntiDupeFeature antiDupeFeature;

    public GoldenKnifeFeature getSystem() {
        return this.system;
    }

    public AntiDupeFeature getAntiDupeFeature() {
        return this.antiDupeFeature;
    }

    public GoldenKnifeListener(GoldenKnifeFeature system, AntiDupeFeature antiDupeFeature) {
        this.system = system;
        this.antiDupeFeature = antiDupeFeature;
    }

    @EventHandler(priority = EventPriority.LOWEST, ignoreCancelled = true)
    public void onAttack(EntityDamageByEntityEvent event) {
        if (!(event.getDamager() instanceof Player) || !(event.getEntity() instanceof Player))
            return;

        Player damager = (Player) event.getDamager();
        Player damaged = (Player) event.getEntity();

        if (damager.getInventory().getItemInHand().getType() == Material.AIR)
            return;

        NBTItem item = new NBTItem(damager.getInventory().getItemInHand());
        if (!item.hasKey("knife"))
            return;

        event.setCancelled(true);

        FPlayer fDamager = FPlayers.getInstance().getByPlayer(damager);
        FPlayer fDamaged = FPlayers.getInstance().getByPlayer(damaged);

        if (fDamager.getFaction().getRelationTo(fDamaged.getFaction()).isAtLeast(Relation.TRUCE))
            return;

        if (!LocUtil.canPvp(damaged, damaged.getLocation()))
            return;

        if(!LocUtil.canPvp(damager, damager.getLocation()))
            return;

        if (damager.getWorld().getName().toLowerCase().contains("exp")) {
            damager.sendMessage(StringUtil.color("&6&l[!] &CYou cannot use golden knives at expeditions."));
            return;
        }

        CatAndMouseFeature catAndMouseFeature = FeatureManager.getInstance().getByClass(CatAndMouseFeature.class);
        if(catAndMouseFeature.getPlayer() != null) {
            if(damaged == catAndMouseFeature.getPlayer()) {
                damager.sendMessage(catAndMouseFeature.prefix("You cannot use golden knives on this player."));
                return;
            }
        }

        if (GoldenKnifeCommand.DISABLED) {
            damager.sendMessage(StringUtil.color("&6&l[!] &CGolden Knives are currently disabled."));
            return;
        }

        ItemStack itemStack = damager.getItemInHand().clone();
        event.setDamage(0.0D);

        if (this.antiDupeFeature.isDuplicate(UUID.fromString(item.getString("antiDupeUUID")))) {
            WebHookUtils webHook = new WebHookUtils("REPLACE_WITH_WEBHOOK_URL");
            webHook.setContent(StringUtil.format("{0} has tried to use a **DUPED** Golden Knife on {1}. It has been removed!", damager.getName(), damaged.getName()));

            try {
                webHook.execute();
            } catch (IOException e) {
                throw new RuntimeException(e);
            }

            damager.sendMessage(this.antiDupeFeature.prefix("&cThis item has been flagged as being duplicated. If you think this is a bug please contact an admin!"));
            damager.getInventory().setItemInHand(null);
            event.setCancelled(true);
            return;
        }
        BragUtils.getBragInventories().put(damaged.getUniqueId(), new InvseeMenu(damaged));

        damager.getInventory().setItemInHand(null);
        damager.updateInventory();
        damaged.setMetadata("knifed", new FixedMetadataValue(FeaturesPlugin.getInstance(), damager.getName()));

        (((CraftLivingEntity) event.getEntity()).getHandle()).killer = ((CraftHumanEntity) event.getDamager()).getHandle();
        ((Player) event.getEntity()).setHealth(0.0D);
        ComponentBuilder builder = new ComponentBuilder(StringUtil.center(StringUtil.color("&8&l» &6&l" + damaged.getName() + "'s Inventory &8&l«")));
        builder.event(new HoverEvent(HoverEvent.Action.SHOW_TEXT, new ComponentBuilder("Click to view " + damaged.getName() + "'s inventory.").color(ChatColor.GOLD).create()));
        builder.event(new ClickEvent(ClickEvent.Action.RUN_COMMAND, "/brag " + damaged.getName()));
        builder.append(" ", ComponentBuilder.FormatRetention.NONE);
        Bukkit.broadcastMessage(StringUtil.center(StringUtil.color("&e" + damager.getName() + " &6has slain &e" + damaged.getName())));
        Bukkit.broadcastMessage(StringUtil.center(StringUtil.color("&eusing " + ItemNames.lookup(itemStack))));
        Bukkit.getServer().spigot().broadcast(builder.create());
        executeWebhook(damager, damaged);
        this.antiDupeFeature.addUUID(UUID.fromString(item.getString("antiDupeUUID")), System.currentTimeMillis());
    }

    @EventHandler
    public void onInventoryClick(InventoryClickEvent event) {
        if (!(event.getWhoClicked() instanceof Player))
            return;
        if (!(event.getClickedInventory() instanceof org.bukkit.inventory.PlayerInventory))
            return;
        Player player = (Player) event.getWhoClicked();
        ItemStack clickedItem = event.getCurrentItem();
        if (clickedItem == null || !clickedItem.hasItemMeta() || !clickedItem.getItemMeta().hasDisplayName())
            return;
        NBTItem nbtItem = new NBTItem(clickedItem);
        if (player.isOp())
            return;
        if (nbtItem.getBoolean("knife"))
            if (DateUtil.isExpired(nbtItem.getItem())) {
                event.setCurrentItem(null);
                player.sendMessage(this.system.prefix("&cYour Golden Knife has expired and has been removed."));
                player.updateInventory();
                event.setCancelled(true);
            } else if (!nbtItem.hasKey("expiryDate")) {
                ItemStack newKnife = this.system.getGoldenKnife(true);
                player.getInventory().setItem(event.getSlot(), newKnife);
                player.sendMessage(this.system.prefix("&aYour Golden Knife has been updated with a new expiry date."));
                player.updateInventory();
                event.setCancelled(true);
            }
    }

    @EventHandler
    public void onPlayerInteract(PlayerInteractEvent event) {
        Player player = event.getPlayer();
        ItemStack item = player.getInventory().getItemInHand();
        if (item == null || !item.hasItemMeta() || !item.getItemMeta().hasDisplayName())
            return;
        NBTItem nbtItem = new NBTItem(item);
        if (nbtItem.getBoolean("knife") &&
                DateUtil.isExpired(nbtItem.getItem())) {
            player.getInventory().remove(item);
            player.sendMessage(StringUtil.color("&cYour Golden Knife has expired and has been removed."));
            event.setCancelled(true);
        }
    }

    @EventHandler
    public void onRespawnAfterKnife(PlayerRespawnEvent event) {
        if (event.getPlayer().hasMetadata("knifed"))
            event.getPlayer().removeMetadata("knifed", FeaturesPlugin.getInstance());
    }

    public void executeWebhook(Player damager, Player damaged) {
        try {
            WebHookUtils webHook = new WebHookUtils("REPLACE_WITH_WEBHOOK_URL");
            webHook.setContent(StringUtil.format("{0} has used a Golden Knife on {1}.", damager.getName(), damaged.getName()));
            webHook.execute();
        } catch (Throwable ex) {
            ex.printStackTrace();
        }
    }
}


