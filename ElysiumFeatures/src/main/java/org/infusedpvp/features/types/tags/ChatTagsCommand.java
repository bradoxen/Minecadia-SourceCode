package org.infusedpvp.features.types.tags;

import co.aikar.commands.BaseCommand;
import co.aikar.commands.annotation.CommandAlias;
import co.aikar.commands.annotation.Default;

import java.util.Set;
import java.util.concurrent.ThreadLocalRandom;

import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.infusedpvp.commons.item.ItemBuilder;
import org.infusedpvp.commons.menu.button.Button;
import org.infusedpvp.commons.menu.button.ClickInformation;
import org.infusedpvp.commons.menu.type.chest.ChestMenu;
import org.infusedpvp.commons.menu.type.paginated.PaginatedMenu;
import org.infusedpvp.commons.utils.PlayerUtils;
import org.infusedpvp.commons.utils.StringUtil;
import org.infusedpvp.features.types.tags.data.ActiveChatTag;
import org.infusedpvp.features.types.tags.data.ChatTag;

@CommandAlias("chattags|tags")
public class ChatTagsCommand extends BaseCommand {
    private final ChatTagsFeature feature;

    private ChestMenu menu;

    public ChatTagsCommand(ChatTagsFeature feature) {
        this.feature = feature;
    }

    @Default
    public void onCommand(Player player) {
        buildMainMenu(player);
    }

    public void buildMainMenu(Player player) {
        this.menu = new ChestMenu("Tags", 1);
        this.menu.setButton(3, new Button(new ItemBuilder(Material.PAPER).name("&e&lYour Tags").lore("", "&fClick me to view all of your tags", "&fand to change your active tag.", ""), (player1, clickInformation) -> {
            Set<ChatTag> tags = this.feature.getManager().getAllChatTags(player1);
            PaginatedMenu subCategory = new PaginatedMenu("Your Tags", 4, 27);
            subCategory.setButton(27, Button.PLACEHOLDER);
            subCategory.setButton(35, Button.PLACEHOLDER);
            for (ChatTag tag : tags) {
                ItemBuilder builder = new ItemBuilder(Material.NAME_TAG).name(tag.getDisplayName());
                if (tag.getLore() != null)
                    for (String s : StringUtil.formatLore(tag.getLore()))
                        builder.lore(s);

                builder.lore("");
                builder.lore("&7&oYour Preview");
                builder.lore("  " + player1.getDisplayName() + " " + tag.getDisplayName() + " &8» &f" + (ThreadLocalRandom.current().nextBoolean() ? "InfusedPvP is Love." : "InfusedPvP is Life."));
                builder.lore("");
                builder.lore(StringUtil.format("&7Click me to {0} this", this.feature.getManager().isActiveTag(player1, tag) ? "&7&ndeactivate" : "&7&nactivate"));
                builder.lore("&7as your active tag.");

                subCategory.addButton(new Button(builder, (player2, clickInformation1) -> {
                    if (this.feature.getManager().isActiveTag(player2, tag)) {
                        ActiveChatTag tag1 = this.feature.getManager().getEquippedChatTag(player1);
                        tag1.remove();
                        player2.sendMessage(this.feature.prefix("&7You have deactivated the {0} &7tag.", tag.getDisplayName()));
                        this.feature.getManager().removeActiveChatTag(player1);
                        player2.playSound(player2.getLocation(), Sound.LEVEL_UP, 1.0F, 1.0F);
                        player2.closeInventory();
                    } else {
                        if (this.feature.getManager().getActiveChatTag(player1) != null) {
                            this.feature.getManager().getActiveChatTag(player1).remove();
                            this.feature.getManager().removeActiveChatTag(player1);
                        }

                        player1.sendMessage(this.feature.prefix("&7You have activated the {0} &7tag.", tag.getDisplayName()));
                        ActiveChatTag activeChatTag = new ActiveChatTag(player1, tag);
                        this.feature.getManager().getActiveChatTags().add(activeChatTag);
                        player1.playSound(player.getLocation(), Sound.LEVEL_UP, 1.0F, 1.0F);
                        player1.closeInventory();
                    }
                }));
            }
            subCategory.setButton(31, new Button(new ItemBuilder(Material.ARROW).name("&bGo Back").lore("&7Go back to the", "&7main tag menu."), (player2, clickInformation1) ->
                    this.menu.show(player2)));
            subCategory.buildInventory();
            subCategory.show(player1);
        }));

        this.menu.setButton(5, new Button(new ItemBuilder(Material.PAPER).name("&6&lAll Tags").lore("", "&fClick me to view all of the", "&fpossible tags you can get.", ""), (player1, clickInformation) -> {
            Set<ChatTag> tags = this.feature.getManager().getRegisteredChatTags();
            PaginatedMenu subCategory = new PaginatedMenu("All Tags", 4, 27);
            subCategory.setButton(27, Button.PLACEHOLDER);
            subCategory.setButton(35, Button.PLACEHOLDER);

            for (ChatTag tag : tags) {
                ItemBuilder builder = new ItemBuilder(Material.NAME_TAG).name(tag.getDisplayName());
                if (tag.getLore() != null)
                    for (String s : StringUtil.formatLore(tag.getLore()))
                        builder.lore(s);

                builder.lore("");
                builder.lore("&7&oYour Preview");
                builder.lore("  " + player1.getDisplayName() + " &8[" + tag.getDisplayName() + "&8] &8» &f" + (ThreadLocalRandom.current().nextBoolean() ? "InfusedPvP is Love." : "InfusedPvP is Life."));
                builder.lore("");

                subCategory.addButton(new Button(builder, (player2, clickInformation1) -> {
                    if (player2.isOp()) {
                        player2.getInventory().addItem(tag.getRedeemableVoucher());
                        PlayerUtils.playSound(player2, Sound.CHICKEN_EGG_POP, 2.0F);
                    }
                }));
            }

            subCategory.setButton(31, new Button(new ItemBuilder(Material.ARROW).name("&bGo Back").lore("&7Go back to the", "&7main tag menu."), (player2, clickInformation1) -> this.menu.show(player2)));
            subCategory.buildInventory();
            subCategory.show(player1);
        }));

        this.menu.buildInventory();
        this.menu.show(player);
    }
}


 