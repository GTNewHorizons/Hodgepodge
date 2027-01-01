package com.mitchej123.hodgepodge.mixins.early.minecraft.outlineshapes;

import static net.minecraft.util.AxisAlignedBB.getBoundingBox;

import net.minecraft.block.BlockCauldron;
import net.minecraft.world.World;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

import com.gtnewhorizon.gtnhlib.api.IBlockWithOutlineShape;
import com.gtnewhorizon.gtnhlib.api.OutlineShape;

@Mixin(BlockCauldron.class)
public abstract class MixinBlockCauldron_OutlineShape implements IBlockWithOutlineShape {

    @Unique
    private static final OutlineShape hodgepodge$BASIN_FILLING = OutlineShape
            .of(getBoundingBox(0.125, 0.3125, 0.125, 0.875, 1, 0.875));

    @Override
    public OutlineShape getInteractionShape(World world, int x, int y, int z) {
        return hodgepodge$BASIN_FILLING;
    }
}
