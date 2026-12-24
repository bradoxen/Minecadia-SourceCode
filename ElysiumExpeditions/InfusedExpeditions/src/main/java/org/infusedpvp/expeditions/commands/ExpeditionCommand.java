package org.infusedpvp.expeditions.commands;

import co.aikar.commands.BaseCommand;
import co.aikar.commands.annotation.CommandAlias;
import co.aikar.commands.annotation.CommandCompletion;
import co.aikar.commands.annotation.CommandPermission;
import co.aikar.commands.annotation.Default;
import co.aikar.commands.annotation.HelpCommand;
import co.aikar.commands.annotation.Subcommand;
import co.aikar.commands.bukkit.contexts.OnlinePlayer;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.TimeUnit;
import java.util.function.Consumer;

import com.massivecraft.factions.util.CC;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.infusedpvp.bins.BinPlugin;
import org.infusedpvp.bins.menus.CollectionMenu;
import org.infusedpvp.bins.struct.CollectionItem;
import org.infusedpvp.bins.struct.CollectionType;
import org.infusedpvp.commons.item.ItemBuilder;
import org.infusedpvp.commons.menu.button.Button;
import org.infusedpvp.commons.menu.type.paginated.PaginatedMenu;
import org.infusedpvp.commons.utils.inventory.InvUtil;
import org.infusedpvp.expeditions.ExpeditionPlugin;
import org.infusedpvp.expeditions.manager.ExpeditionManager;
import org.infusedpvp.expeditions.menu.ExpeditionBoatMenu;
import org.infusedpvp.expeditions.menu.ExpeditionRewardMenu;
import org.infusedpvp.expeditions.struct.ExpeditionTier;
import org.infusedpvp.expeditions.struct.ExpeditionType;
import org.infusedpvp.expeditions.struct.bonus.BonusType;
import org.infusedpvp.expeditions.struct.bonus.ExpeditionBonus;
import org.infusedpvp.expeditions.struct.item.ExpeditionItems;
import org.infusedpvp.lootmanager.struct.Reward;
import org.infusedpvp.lootmanager.utils.RandomUtil;
import org.infusedpvp.lootmanager.utils.RewardUtils;
import org.infusedpvp.modules.ModulesPlugin;
import org.infusedpvp.modules.profiles.Profile;

@CommandAlias("expedition")
public class ExpeditionCommand extends BaseCommand {
  private final ExpeditionPlugin plugin;
  
  public ExpeditionCommand(ExpeditionPlugin plugin) {
    this.plugin = plugin;
  }
  
  @HelpCommand("help")
  public void onHelp(Player player) {
    if (!player.isOp())
      player.chat("/expeditions"); 
  }
  
  @Subcommand("boat")
  public void onBoat(Player player) {
    Map<String, String> expeditionData = ExpeditionPlugin.getInstance().getExpeditionManager().getInExpeditions().get(player.getUniqueId());
    if (expeditionData == null || expeditionData.isEmpty()) {
      player.sendMessage(ExpeditionPlugin.prefix("&cYou are currently not in an expedition and may not use this."));
      return;
    } 
    new ExpeditionBoatMenu().show(player);
  }

  @Subcommand("editfilter")
  public void onFilter(Player player) {
    new ExpeditionRewardMenu(ExpeditionTier.EXPEDITION_TIER_VI).show(player);
  }

  @Subcommand("togglefilter")
  public void onFilterToggle(Player player) {
    ExpeditionManager expeditionManager = ExpeditionPlugin.getInstance().getExpeditionManager();

    if (expeditionManager.getFilterEnabled().get(player.getUniqueId()) == null) {
      player.sendMessage(CC.translate("&6&lExpeditions &8➼ &7You have enabled your item filter"));
      expeditionManager.getFilterEnabled().put(player.getUniqueId(), true);
      return;
    }

    if (expeditionManager.getFilterEnabled().get(player.getUniqueId())) {
      player.sendMessage(CC.translate("&6&lExpeditions &8➼ &7You have disabled your item filter"));
      expeditionManager.getFilterEnabled().put(player.getUniqueId(), false);
    } else {
      player.sendMessage(CC.translate("&6&lExpeditions &8➼ &7You have enabled your item filter"));
      expeditionManager.getFilterEnabled().put(player.getUniqueId(), true);
    }
  }
  
  @Subcommand("claim")
  public void onClaim(Player player) {
    List<CollectionItem> items = BinPlugin.getInstance().getBinManager().getFromType(player, CollectionType.EXPEDITION);
    new CollectionMenu(player, CollectionType.EXPEDITION, items).getInventory().open(player);
  }
  
  @Subcommand("placer")
  @CommandPermission("enforced.admin")
  @CommandCompletion("@expeditionTiers")
  public void onChestCommand(Player player, ExpeditionTier tier) {
    InvUtil.addItems(player, this.plugin.getExpeditionManager().makeBuilder(tier));
    player.sendMessage(ExpeditionPlugin.prefix("You have given yourself a expedition placer with tier {0}&7.", tier.name()));
  }
  
  @Subcommand("item")
  @CommandPermission("enforced.admin")
  @CommandCompletion("@players star")
  public void onGive(CommandSender sender, OnlinePlayer player, String name) {
    ItemStack builder = null;
    if (name.equalsIgnoreCase("star"))
      builder = ExpeditionItems.buildExpeditionStar(); 
    sender.sendMessage(ExpeditionPlugin.prefix("You have given {0} items.", player.getPlayer().getName()));
    InvUtil.addItems(player.getPlayer(), builder);
  }
  
  @Subcommand("sethub")
  @CommandPermission("enforced.admin")
  public void onSetLocation(Player player) {
    player.sendMessage(ExpeditionPlugin.prefix("You have set the hub location for expeditions."));
    ExpeditionType.UNCHARTED_ISLES.setHub(player.getLocation());
    this.plugin.getSpawnLocationsFile().writeHubToConfig(player.getLocation());
  }
  
  @Subcommand("setspawnfortier")
  @CommandPermission("enforced.admin")
  @CommandCompletion("@expeditionTiers")
  public void onSetLocation(Player player, ExpeditionTier tier) {
    player.sendMessage(ExpeditionPlugin.prefix("You have set the hub location for tier {0}&7.", tier.name()));
    tier.setToGo(player.getLocation());
    this.plugin.getSpawnLocationsFile().writeSpawnToConfig(player.getLocation(), tier);
  }
  
  @Subcommand("setlevel")
  @CommandPermission("enforced.admin")
  @CommandCompletion("@players")
  public void onSet(CommandSender sender, OnlinePlayer player, @Default("1") Integer level) {
    Player player2 = player.getPlayer();
    if (!player2.isOnline()) {
      sender.sendMessage(ExpeditionPlugin.prefix("&cThe player provided is currently offline."));
      return;
    } 
    Profile profile = ModulesPlugin.getInstance().getProfileManager().getProfile(player.getPlayer().getUniqueId());
    profile.setExpeditionLevels(level);
    sender.sendMessage(ExpeditionPlugin.prefix("You set {0}'s expedition level to {1}.", player.getPlayer().getName(), level));
    player.getPlayer().sendMessage(ExpeditionPlugin.prefix("Your level has been set to {0}.", level));
  }
  
  @Subcommand("setexp")
  @CommandPermission("enforced.admin")
  @CommandCompletion("@players")
  public void onSetExp(CommandSender sender, OnlinePlayer player, @Default("1") Integer level) {
    Player player2 = player.getPlayer();
    if (!player2.isOnline()) {
      sender.sendMessage(ExpeditionPlugin.prefix("&cThe player provided is currently offline."));
      return;
    } 
    Profile profile = ModulesPlugin.getInstance().getProfileManager().getProfile(player.getPlayer().getUniqueId());
    profile.setExpeditionXP(level);
    sender.sendMessage(ExpeditionPlugin.prefix("You set {0}'s expedition exp to {1}.", player.getPlayer().getName(), level));
    player.getPlayer().sendMessage(ExpeditionPlugin.prefix("Your exp has been set to {0}.", level));
  }
  
  @Subcommand("addmulti")
  @CommandPermission("enforced.admin")
  public void onMulti(CommandSender sender, BonusType type, double multi, long time) {
    sender.sendMessage(ExpeditionPlugin.prefix("You have created a new expedition booster."));
    ExpeditionBonus bonus = new ExpeditionBonus(type, multi, TimeUnit.HOURS.toMillis(time) + System.currentTimeMillis());
  }
  
  @Subcommand("testloot")
  @CommandCompletion("@expeditionTiers nothing")
  @CommandPermission("enforced.admin")
  public void onTestLoot(Player player, ExpeditionTier tier, @Default("1") Integer amount, @Default("false") Boolean relic) {
    ArrayList<Reward> pulled = new ArrayList<>();
    if (tier.getLootTable().getActiveTable().getRewards().isEmpty()) {
      player.sendMessage(ExpeditionPlugin.prefix("&cThe active table has no set rewards."));
      return;
    } 
    for (int x = 0; x < amount; x++) {
      int pulls = RandomUtil.getRandInt(0, 1);
      int mobs = (tier == ExpeditionTier.EXPEDITION_TIER_VI) ? RandomUtil.getRandInt(3, 4) : 3;
      for (int y = 0; y < mobs; y++) {
        if (RandomUtil.getChance(40.0D)) {
          int rewards = RandomUtil.getRandInt(0, 1);
          if (relic)
            rewards += RandomUtil.getRandInt(2, 3); 
          for (int a = 0; a < rewards; a++) {
            Reward reward2 = RewardUtils.getRandomReward(tier.getLootTable().getActiveTable().getRewards());
            pulled.add(reward2);
          } 
        } 
      } 
      for (int z = 0; z < pulls; z++) {
        Reward reward3 = RewardUtils.getRandomReward(tier.getLootTable().getActiveTable().getRewards());
        pulled.add(reward3);
      } 
    } 
    player.sendMessage(ExpeditionPlugin.prefix("Finished pulling rewards for {0}&7.", tier.getChatColor() + tier.getFriendlyName()));
    PaginatedMenu menu = new PaginatedMenu("Expedition Loot Test", 6, 28);
    menu.fillSides(Button.PLACEHOLDER);
    pulled.forEach((Consumer<? super Reward>)(reward -> menu.addButton(new ItemBuilder(reward.getItemStack().clone()).amount((reward.getMin() == reward.getMax()) ? reward.getMin() : RandomUtil.getRandInt(reward.getMin(), reward.getMax())))));
    menu.buildInventory();
    menu.show(player);
  }
}


/*
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.2.26
 */