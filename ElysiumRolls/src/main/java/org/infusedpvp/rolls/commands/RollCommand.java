package org.infusedpvp.rolls.commands;

import co.aikar.commands.BaseCommand;
import co.aikar.commands.annotation.CommandAlias;
import co.aikar.commands.annotation.CommandCompletion;
import co.aikar.commands.annotation.CommandPermission;
import co.aikar.commands.annotation.Default;
import co.aikar.commands.annotation.Subcommand;
import co.aikar.commands.bukkit.contexts.OnlinePlayer;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;
import org.bukkit.Sound;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.infusedpvp.commons.item.ItemBuilder;
import org.infusedpvp.commons.menu.button.Button;
import org.infusedpvp.commons.menu.type.paginated.PaginatedMenu;
import org.infusedpvp.commons.utils.PlayerUtils;
import org.infusedpvp.commons.utils.RandomUtil;
import org.infusedpvp.lootmanager.struct.Reward;
import org.infusedpvp.lootmanager.struct.SubLootTable;
import org.infusedpvp.lootmanager.utils.RewardUtils;
import org.infusedpvp.rolls.RollPlugin;
import org.infusedpvp.rolls.menus.RollMenu;
import org.infusedpvp.rolls.struct.RollType;

@CommandAlias("roll|rollticket|slotbot|bot|rolls|slots")
public class RollCommand extends BaseCommand {
   private final RollPlugin plugin;

   public RollCommand(RollPlugin plugin) {
      this.plugin = plugin;
      RollPlugin.getInstance().getPaperCommandManager().getCommandCompletions().registerCompletion("@rolls", (q) -> {
         return (List)Arrays.stream(RollType.values()).map(RollType::getInternalName).collect(Collectors.toList());
      });
   }

   @Default
   public void onDefault(Player player) {
      (new RollMenu(player, this.plugin.getInventoryManager())).getInventory().open(player);
   }

   @CommandPermission("enforced.admin")
   @Subcommand("give|ticket")
   @CommandCompletion("@players @rolls")
   public void onGive(CommandSender sender, OnlinePlayer targetPlayer, RollType type, @Default("1") Integer amount) {
      Player target = targetPlayer != null ? targetPlayer.getPlayer() : (Player)sender;
      ItemStack itemStack = type.build(true);
      itemStack.setAmount(amount);
      PlayerUtils.giveOrDropProtectedItem(target, itemStack, 30);
      target.sendMessage(RollPlugin.prefix("You've received a {0}&7.", type.getDisplayName()));
      if (target != sender) {
         sender.sendMessage(RollPlugin.prefix("You've given {0} a {1}&7.", target.getName(), type.getDisplayName()));
      }

   }

   @Subcommand("testloot")
   @CommandPermission("enforced.admin")
   @CommandCompletion("@rolls @nothing")
   public void onTestLoot(Player player, RollType type, @Default("1") Integer amount) {
      ArrayList<Reward> pulled = new ArrayList();
      SubLootTable active = type.getLootTable().getActiveTable();
      if (active.getRewards().isEmpty()) {
         player.sendMessage(RollPlugin.prefix("&cThere are no rewards for this roll type."));
      } else {
         for(int x = 0; x < amount; ++x) {
            Reward reward2 = RewardUtils.getRandomReward(active.getRewards());
            pulled.add(reward2);
         }

         player.sendMessage(RollPlugin.prefix("Finished pulling rewards for {0}&7.", type.getDisplayName()));
         PlayerUtils.playSound(player, Sound.LEVEL_UP, 1.0F);
         PaginatedMenu menu = new PaginatedMenu("Roll Loot Test", 6, 28);
         menu.fillSides(Button.PLACEHOLDER);
         pulled.forEach((reward) -> {
            menu.addButton((new ItemBuilder(reward.getItemStack().clone())).amount(reward.getMin() == reward.getMax() ? reward.getMin() : RandomUtil.getRandInt(reward.getMin(), reward.getMax())));
         });
         menu.buildInventory();
         menu.show(player);
      }
   }
}
