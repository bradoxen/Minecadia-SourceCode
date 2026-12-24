package org.infusedpvp.factionextras.feature.chunkbuster;

import lombok.Getter;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemFlag;
import org.bukkit.inventory.ItemStack;
import org.infusedpvp.commons.item.ItemBuilder;
import org.infusedpvp.commons.nbt.NBTEditor;
import org.infusedpvp.commons.utils.Cooldown;
import org.infusedpvp.commons.utils.StringUtil;
import org.infusedpvp.factionextras.FactionExtras;
import org.infusedpvp.features.Feature;

import java.util.*;

@Getter
public class ChunkBusterFeature extends Feature {

    private final String itemDisplay;
    private final Set<Long> currentBusts;
    private final Map<UUID, Cooldown> cooldowns;

    public ChunkBusterFeature() {
        super("ChunkBuster", "&c&lChunkBuster &8➼ &7");

        this.itemDisplay = StringUtil.color("&8» &c&lChunk Buster&r &8«");
        this.currentBusts = new HashSet<>();
        this.cooldowns = new HashMap<>();
    }

    @Override
    public void onEnable() {
        FactionExtras.getInstance().getPaperCommandManager().registerCommand(new ChunkBusterCommand(this));
        registerListener(new ChunkBusterListener(this));
    }

    public ItemStack getChunkBuster(int amount) {
        return NBTEditor.set(
                new ItemBuilder(Material.BEACON)
                        .amount(amount)
                        .name(itemDisplay)
                        .lore(" ",
                                "&fPlace me to mine out",
                                "&fan entire Chunk from",
                                "&fSky limit to Bedrock.",
                                " ",
                                "&c&lNOTE", "&7You may only place &f1",
                                "&7Chunk Buster every &f5 &7seconds.",
                                " ")
                        .flag(ItemFlag.HIDE_ATTRIBUTES),
                true,
                "chunkBuster"
        );
    }
    public boolean isChunkBuster(ItemStack itemStack) {
        return itemStack.getType() == Material.BEACON && itemStack.hasItemMeta() && (NBTEditor.contains(itemStack, "chunkBuster") || NBTEditor.contains(itemStack, "chunkbuster"));
    }

    public void addCooldown(Player player) {
        cooldowns.put(player.getUniqueId(), new Cooldown(5));
    }

    public Cooldown getCooldown(Player player) {
        return cooldowns.get(player.getUniqueId());
    }

    public void removeCooldown(Player player) {
        cooldowns.remove(player.getUniqueId());
    }

}
