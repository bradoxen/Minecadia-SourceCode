package org.infusedpvp.factionextras.feature.mobstacking.struct;

import lombok.Getter;
import lombok.Setter;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.ExperienceOrb;
import org.bukkit.inventory.ItemStack;

import java.util.List;

@Getter
@Setter
public class StackedDrops {
    private List<ItemStack> drops;

    private int xp;

    public StackedDrops(List<ItemStack> drops, int xp) {
        this.drops = drops;
        this.xp = xp;
    }

    public void addDrop(ItemStack drop) {
        this.drops.add(drop);
    }

    public void dropLoot(Location toSpawnAt) {
        for (ItemStack stack : this.drops) {
            int wantToSpawn = stack.getAmount();
            if (stack.getType() == Material.AIR)
                continue;
            for (int z = 0; z < wantToSpawn; z += 64)
                toSpawnAt.getWorld().dropItemNaturally(toSpawnAt, new ItemStack(stack.getType(), Math.min(64, wantToSpawn - z)));
        }
    }

    public void dropXp(Location toSpawnAt) {
        if (this.xp == 0)
            return;
        ExperienceOrb experienceOrb = (ExperienceOrb) toSpawnAt.getWorld().spawnEntity(toSpawnAt, EntityType.EXPERIENCE_ORB);
        experienceOrb.setExperience(this.xp);
    }

    public void dropAll(Location toSpawnAt) {
        dropLoot(toSpawnAt);
        dropXp(toSpawnAt);
    }
}
