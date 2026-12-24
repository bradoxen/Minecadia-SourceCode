package org.infusedpvp.expeditions.menu;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

import com.massivecraft.factions.util.CC;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.infusedpvp.commons.item.ItemBuilder;
import org.infusedpvp.commons.menu.button.Button;
import org.infusedpvp.commons.menu.button.ClickInformation;
import org.infusedpvp.commons.menu.type.paginated.PaginatedMenu;
import org.infusedpvp.expeditions.ExpeditionPlugin;
import org.infusedpvp.expeditions.manager.ExpeditionManager;
import org.infusedpvp.expeditions.struct.ExpeditionTier;
import org.infusedpvp.lootmanager.LootManagerPlugin;
import org.infusedpvp.lootmanager.struct.Reward;

public class ExpeditionRewardMenu {
  private final ExpeditionTier tier;

  public ExpeditionRewardMenu(ExpeditionTier tier) {
    this.tier = tier;
  }

  public void show(Player player) {
    PaginatedMenu menu = new PaginatedMenu("All Available Rewards", 6, 28);
    menu.fillSides(Button.PLACEHOLDER);
    menu.setRefresh(true);

    String friendlyName = (this.tier.getFriendlyName() != null) ? this.tier.getFriendlyName() : "Unknown";
    menu.setButton(4, new ItemBuilder(Material.STAINED_GLASS_PANE)
            .durability(this.tier.getColor().getWoolData())
            .name(this.tier.getChatColor() + friendlyName)
            .lore("", "&7Expedition: " + this.tier.getType().getDisplayName()));

    List<Reward> rewards = new ArrayList<>(this.tier.getLootTable().getActiveTable().getRewards())
            .stream()
            .sorted(Comparator.comparing(Reward::getChance))
            .collect(Collectors.toList());

    ExpeditionManager expeditionManager = ExpeditionPlugin.getInstance().getExpeditionManager();

    for (Reward reward : rewards) {
      String rewardName = reward.getItemStack().getItemMeta().getDisplayName();
      if (rewardName == null) {
        rewardName = "Unknown Reward";
      }

      if (expeditionManager.getToggledRewards().get(player.getUniqueId()) == null) {
        expeditionManager.getToggledRewards().put(player.getUniqueId(), new ArrayList<>());
        System.out.println("Added " + player.getUniqueId() + " to filter map as they did not exist.");
      }

      String selected = expeditionManager.getToggledRewards().get(player.getUniqueId()).contains(reward.getItem()) ? "&a&lENABLED" : "&c&lDISABLED";

      menu.addButton(new Button(new ItemBuilder(reward.getItemStack())
              .clearLore()
              .name(rewardName)
              .lore("", "&fAmount: &b" + ((reward.getMin() == reward.getMax()) ?
                              reward.getMin() : (reward.getMin() + "&f - &b" + reward.getMax())),
                      "&fChance: &b??.??", "", selected)
              , (player2, clickInformation1) -> {
        if (expeditionManager.getToggledRewards().get(player2.getUniqueId()).contains(reward.getItem())) {
          List<String> toggledRewards = expeditionManager.getToggledRewards().get(player2.getUniqueId());
          toggledRewards.remove(reward.getItem());

          expeditionManager.getToggledRewards().put(player2.getUniqueId(), toggledRewards);
          player2.sendMessage(CC.translate("&6&lExpeditions &8➼ &7You have disabled " + reward.getItemStack().getItemMeta().getDisplayName()));
        } else {
          List<String> toggledRewards = expeditionManager.getToggledRewards().get(player2.getUniqueId());
          toggledRewards.add(reward.getItem());

          expeditionManager.getToggledRewards().put(player2.getUniqueId(), toggledRewards);
          player2.sendMessage(CC.translate("&6&lExpeditions &8➼ &7You have enabled " + reward.getItemStack().getItemMeta().getDisplayName()));
        }
      }));
    }

    menu.setButton(49, new Button(new ItemBuilder(Material.ARROW)
            .name("&bGo Back")
            .lore("&7Go back to select", "&7a different island tier."),
            (player2, clickInformation1) -> new ExpeditionIslandMenu().show(player2)));

    menu.buildInventory();
    menu.show(player);
  }
}
