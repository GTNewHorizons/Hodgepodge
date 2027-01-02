package com.mitchej123.hodgepodge.mixins.early.minecraft.world;

import net.minecraft.world.World;
import net.minecraft.world.gen.structure.StructureBoundingBox;
import net.minecraft.world.gen.structure.StructureVillagePieces;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(StructureVillagePieces.Village.class)
public interface AccessorVillageHeight {

    @Accessor("field_143015_k")
    int hodgepodge$getGroundLevel();

    @Invoker("getAverageGroundLevel")
    int hodgepodge$measureGroundLevel(World world, StructureBoundingBox area);
}
