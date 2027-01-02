package com.mitchej123.hodgepodge.mixins.early.minecraft.world;

import java.util.Random;

import net.minecraft.world.World;
import net.minecraft.world.gen.structure.StructureBoundingBox;
import net.minecraft.world.gen.structure.StructureStart;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.mitchej123.hodgepodge.util.VillageSlopes;

@Mixin(StructureStart.class)
public class MixinStructureStart {

    @Inject(method = "generateStructure", at = @At("HEAD"))
    private void hodgepodge$shapeSlopes(World world, Random random, StructureBoundingBox area, CallbackInfo ci) {
        VillageSlopes.generate(world, area, ((StructureStart) (Object) this).getComponents());
    }

    @Inject(method = "generateStructure", at = @At("RETURN"))
    private void hodgepodge$fillVillageYards(World world, Random random, StructureBoundingBox area, CallbackInfo ci) {
        VillageSlopes.fillYards(world, area, ((StructureStart) (Object) this).getComponents());
    }
}
