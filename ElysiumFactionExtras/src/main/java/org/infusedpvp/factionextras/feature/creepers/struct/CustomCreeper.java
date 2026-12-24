package org.infusedpvp.factionextras.feature.creepers.struct;

import net.minecraft.server.v1_8_R3.EntityCreeper;
import net.minecraft.server.v1_8_R3.World;

/**
 * @author Interlopers
 * Creation - 6/6/2023
 */

public class CustomCreeper extends EntityCreeper{

    private EntityCreeper creeper;

    public CustomCreeper(World world) {
        super(world);
    }

}
