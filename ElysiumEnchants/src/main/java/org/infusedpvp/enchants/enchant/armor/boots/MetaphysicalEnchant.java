package org.infusedpvp.enchants.enchant.armor.boots;

import com.comphenix.protocol.PacketType;
import com.comphenix.protocol.ProtocolLibrary;
import com.comphenix.protocol.events.ListenerPriority;
import com.comphenix.protocol.events.PacketAdapter;
import com.comphenix.protocol.events.PacketEvent;
import com.rit.sucy.CustomEnchantment;
import com.rit.sucy.EnchantmentAPI;
import java.util.Map;
import org.bukkit.entity.Player;
import org.bukkit.event.Listener;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.Plugin;
import org.bukkit.potion.PotionEffectType;
import org.infusedpvp.enchants.Enchants;
import org.infusedpvp.enchants.enchant.EnchantInfo;
import org.infusedpvp.enchants.enchant.InfusedEnchant;
import org.infusedpvp.enchants.util.RandomUtil;
import org.infusedpvp.enchants.util.material.MaterialList;

@EnchantInfo(maxLevel = 4, description = "A chance to resist slowness and blindness being applied.", expeditionEnchant = true)
public class MetaphysicalEnchant extends InfusedEnchant implements Listener {
  public MetaphysicalEnchant() {
    super("Metaphysical", MaterialList.BOOTS);
    ProtocolLibrary.getProtocolManager().addPacketListener(new PacketAdapter(Enchants.getInstance(), ListenerPriority.NORMAL, PacketType.Play.Server.ENTITY_EFFECT) {
          public void onPacketSending(PacketEvent event) {
            if (event.getPacketType() == PacketType.Play.Server.ENTITY_EFFECT) {
              int entityID = event.getPacket().getIntegers().read(0);
              if (entityID != event.getPlayer().getEntityId())
                return;

              byte effectID = event.getPacket().getBytes().read(0);
              PotionEffectType effectType = PotionEffectType.getById(effectID);

              if (effectType != PotionEffectType.BLINDNESS && effectType != PotionEffectType.SLOW)
                return;

              Player player = event.getPlayer();

              ItemStack boots = player.getInventory().getBoots();
              Map<CustomEnchantment, Integer> enchants = EnchantmentAPI.getEnchantments(boots);

              int level = enchants.getOrDefault(MetaphysicalEnchant.this, -1);

              if (level == -1)
                return;

              double chance = 2.0D * level;

              if (!RandomUtil.getChance(chance))
                return;

              event.getPlayer().removePotionEffect(effectType);
              event.setCancelled(true);
            } 
          }
        });
  }
}


/*
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.2.26
 */