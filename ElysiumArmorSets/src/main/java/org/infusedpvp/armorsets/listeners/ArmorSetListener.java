package org.infusedpvp.armorsets.listeners;

import com.massivecraft.factions.zcore.nbtapi.NBTItem;
import org.bukkit.Material;
import org.bukkit.entity.Arrow;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.entity.Projectile;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.event.player.PlayerChangedWorldEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.ItemStack;
import org.infusedpvp.armorsets.ArmorSetPlugin;
import org.infusedpvp.armorsets.events.PlayerArmorEquipEvent;
import org.infusedpvp.armorsets.events.PlayerArmorUnEquipEvent;
import org.infusedpvp.armorsets.sets.ArmorSet;
import org.infusedpvp.armorsets.sets.ArmorSetRegistry;
import org.infusedpvp.armorsets.sets.types.KothSet;
import org.infusedpvp.armorsets.sets.types.MagmaSet;
import org.infusedpvp.armorsets.struct.ArmorPiece;
import org.infusedpvp.commons.menu.button.Button;
import org.infusedpvp.commons.menu.type.chest.ChestMenu;
import org.infusedpvp.commons.utils.LocUtil;
import org.infusedpvp.commons.utils.PlayerUtils;

public class ArmorSetListener implements Listener {
  @EventHandler(priority = EventPriority.MONITOR)
  public void onWarp(PlayerChangedWorldEvent event) {
    Player player = event.getPlayer();

    if (player.getWorld().getName().toLowerCase().contains("exp")) {
      ArmorSet armorSet = ArmorSetPlugin.getInstance().getArmorSetRegistry().getActiveSet(player);

      if (armorSet == null)
        return;

      if (!ArmorSetPlugin.getInstance().getArmorSetRegistry().getExpeditionSet().contains(armorSet)) {
        ArmorSetPlugin.getInstance().getArmorSetRegistry().removeActiveSet(player, armorSet);
        player.sendMessage(ArmorSetPlugin.getPrefix("&CThis armor set is disabled here.", false));
      }
    } else if(!player.getWorld().getName().toLowerCase().contains("exp")) {
      ArmorSet armorSet = ArmorSetPlugin.getInstance().getArmorSetRegistry().getActiveSet(player);

      if (armorSet == null)
        return;

      if(ArmorSetPlugin.getInstance().getArmorSetRegistry().getExpeditionSet().contains(armorSet)) {
        ArmorSetPlugin.getInstance().getArmorSetRegistry().removeActiveSet(player, armorSet);
        player.sendMessage(ArmorSetPlugin.getPrefix("&cThis armor set is disabled here.", false));
      }
    }

  }
  
  @EventHandler(priority = EventPriority.MONITOR)
  public void onApply(PlayerArmorEquipEvent event) {
    Player player = event.getPlayer();
    ItemStack itemStack = event.getItemStack();

    if (itemStack == null || itemStack.getType() == Material.AIR)
      return;

    ArmorSetRegistry registry = ArmorSetPlugin.getInstance().getArmorSetRegistry();
    ArmorSet armor = registry.getByItem(itemStack);

    if (armor == null)
      return;

    if (registry.hasActiveSet(player))
      return;

    if (!armor.hasFullArmor(player))
      return;

    if (player.getWorld().getName().toLowerCase().contains("exp") && !ArmorSetPlugin.getInstance().getArmorSetRegistry().getExpeditionSet().contains(armor)) {
      ArmorSetPlugin.getInstance().getArmorSetRegistry().removeActiveSet(player, armor);
      player.sendMessage(ArmorSetPlugin.getPrefix("&cThis armor set is disabled here.", false));
      return;
    } else if(!player.getWorld().getName().toLowerCase().contains("exp") && ArmorSetPlugin.getInstance().getArmorSetRegistry().getExpeditionSet().contains(armor)) {
      player.sendMessage(ArmorSetPlugin.getPrefix("&cThis armor set is disabled here.", false));
      return;
    }

    registry.setActiveSet(player, armor);
  }
  
  @EventHandler(priority = EventPriority.LOW)
  public void onUnapply(PlayerArmorUnEquipEvent e) {
    Player player = e.getPlayer();
    ItemStack itemStack = e.getItemStack();

    if (itemStack == null || itemStack.getType() == Material.AIR)
      return;

    ArmorSetRegistry registry = ArmorSetPlugin.getInstance().getArmorSetRegistry();
    ArmorSet armor = registry.getByItem(itemStack);

    if (armor == null)
      return;

    if (!armor.hasFullArmor(player))
      registry.removeActiveSet(player, armor); 
  }
  
  @EventHandler(priority = EventPriority.MONITOR)
  public void onHit(EntityDamageByEntityEvent event) {
    if (event.isCancelled()) return;
    if (event.getEntity() instanceof Player) {

      Player target = (Player)event.getEntity();

      // WorldGuard Util checking if pvp is disabled in region
      if (!LocUtil.canPvp(target, target.getLocation())) return;

      // Gets the armor set from the Map<UUID,ArmorSet>, can return null!
      // Gets the defenders armorset.
      ArmorSet armorSet = ArmorSetPlugin.getInstance().getArmorSetRegistry().getActiveSet(target.getPlayer());

      // If defenders armorset is not null
      if (armorSet != null) {

        /**
         * Incoming is damage reduction.
         *
         * Example: Wraith incoming is 15.00.
         */
        double damageReduction = armorSet.getIncoming();

        if (armorSet instanceof MagmaSet && event.getDamager() instanceof Projectile) {
          damageReduction -= 30.0D;
        }

        /**
         * If defender has a weapon, it will add onto the damage reduction
         * if weapon provides damage reduction. If weapon has defense abilities
         * it will apply defense abilities to attacker. [armorSet.onDefenseWithWeapon();]
         *
         * Then sets the damage to the subtraction of current damage to current damage * (damage reduction * 0.01D)
         */
        if (armorSet.hasWeapon(target)) {
          damageReduction += armorSet.getWeaponIncoming();

          if (event.getDamager() instanceof LivingEntity)
            armorSet.onDefenseWithWeapon(target, (LivingEntity)event.getDamager(), event);
        }

        event.setDamage(event.getDamage(EntityDamageEvent.DamageModifier.BASE) - (event.getDamage(EntityDamageEvent.DamageModifier.BASE) * (damageReduction * 0.01D)));
        if (event.getDamager() instanceof LivingEntity)
          armorSet.onDamaged(target, (LivingEntity)event.getDamager(), event);
      } 
    }

    if (event.getDamager() instanceof Player) {
      Player attacker = (Player)event.getDamager();

      // Attacker player's armorset
      ArmorSet armorSet = ArmorSetPlugin.getInstance().getArmorSetRegistry().getActiveSet(attacker.getPlayer());

      if (armorSet != null) {
        double toIncrease = armorSet.getOutgoing();
        if (armorSet instanceof org.infusedpvp.armorsets.sets.types.expedition.MermaidSet && event.getEntity().hasMetadata("expoMob"))
          toIncrease += 20.0D; 
        if (armorSet.hasWeapon(attacker)) {
          toIncrease += armorSet.getWeaponBonus();
          if(event.getEntity() instanceof LivingEntity) {
            armorSet.onAttackWithWeapon(attacker, (LivingEntity)event.getEntity(), event);
          }
        }

        event.setDamage(event.getDamage(EntityDamageEvent.DamageModifier.BASE) + (event.getDamage(EntityDamageEvent.DamageModifier.BASE) * (toIncrease * 0.01D)));
        armorSet.onAttack(attacker, (LivingEntity)event.getEntity(), event);
      } 
    }

    if(!(event.getDamager() instanceof Arrow)) return;
    if(!(event.getEntity() instanceof LivingEntity)) return;

    Arrow arrowEntity = (Arrow) event.getDamager();

    if(!(arrowEntity.getShooter() instanceof Player)) return;


    Player attacker = (Player)((Arrow)event.getDamager()).getShooter();
    LivingEntity defenderEntity = (LivingEntity) event.getEntity();


    ArmorSet armorSet = ArmorSetPlugin.getInstance().getArmorSetRegistry().getActiveSet(attacker);

    if (armorSet != null) {
      double toIncrease = armorSet.getOutgoing();

      if (armorSet instanceof org.infusedpvp.armorsets.sets.types.expedition.MermaidSet && event.getEntity().hasMetadata("expoMob"))
        toIncrease += 20.0D;

      if (armorSet.hasWeapon(attacker) && armorSet.getWeaponBonus() > 0.0D)
        toIncrease += armorSet.getWeaponBonus();

      event.setDamage(event.getDamage(EntityDamageEvent.DamageModifier.BASE) + event.getDamage(EntityDamageEvent.DamageModifier.BASE) * toIncrease * 0.01D);
      armorSet.onProjectile(attacker, defenderEntity, event);
    }
  }
  
  @EventHandler(priority = EventPriority.MONITOR)
  public void onDeath(PlayerDeathEvent event) {
    Player player = event.getEntity();
    ArmorSetRegistry registry = ArmorSetPlugin.getInstance().getArmorSetRegistry();
    ArmorSet dead = registry.getActiveSet(player);
    if (dead == null)
      return; 
    registry.removeActiveSet(player, dead);
  }
  
  @EventHandler
  public void onClick(PlayerInteractEvent event) {
    if (event.getItem() == null || event.getItem().getType() == Material.AIR)
      return; 
    NBTItem item = new NBTItem(event.getItem());
    if (!item.hasKey("armorSet"))
      return; 
    if (event.getAction() == Action.PHYSICAL)
      return; 
    event.setCancelled(true);
    if (item.hasKey("armorSet")) {
      ArmorSet set = ArmorSetPlugin.getInstance().getArmorSetRegistry().getByName(item.getString("armorSet"));
      if (item.getBoolean("redeemItem") || item.getBoolean("randomItem")) {
        ChestMenu menu;
        switch (event.getAction()) {
          case LEFT_CLICK_AIR:
          case LEFT_CLICK_BLOCK:
            menu = new ChestMenu(set.getDisplayName() + " Set", 3);
            menu.fillSides(Button.PLACEHOLDER);
            for (ArmorPiece piece : ArmorPiece.values()) {
              ItemStack stack = set.buildArmor(piece);
              if (stack != null)
                menu.addButton(new Button(stack)); 
            } 
            menu.buildInventory();
            menu.show(event.getPlayer());
            break;
          case RIGHT_CLICK_AIR:
          case RIGHT_CLICK_BLOCK:
            if (item.getBoolean("redeemItem")) {
              for (ArmorPiece piece : ArmorPiece.values()) {
                ItemStack i = set.buildArmor(piece);
                if (i != null)
                  PlayerUtils.giveOrDropProtectedItem(event.getPlayer(), i, 5); 
              } 
              event.setCancelled(true);
              event.getPlayer().updateInventory();
              event.getPlayer().sendMessage(ArmorSetPlugin.getPrefix("&7You've received the " + set.getDisplayName() + " &7armor set items.", false));
            } else if (item.getBoolean("randomItem")) {
              ItemStack i = set.getRandomPiece();
              if (i != null) {
                event.setCancelled(true);
                PlayerUtils.giveOrDropProtectedItem(event.getPlayer(), i, 5);
                event.getPlayer().updateInventory();
                event.getPlayer().sendMessage(ArmorSetPlugin.getPrefix("&7You've received the " + i.getItemMeta().getDisplayName() + " &7from the " + set.getDisplayName() + " &7armor set.", false));
              } 
            } 
            if (item.getItem().getAmount() > 1) {
              item.getItem().setAmount(item.getItem().getAmount() - 1);
              event.getPlayer().setItemInHand(item.getItem());
            } else {
              event.getPlayer().setItemInHand(null);
            } 
            break;
        } 
      } 
    } 
  }
}


/*
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.2.26
 */