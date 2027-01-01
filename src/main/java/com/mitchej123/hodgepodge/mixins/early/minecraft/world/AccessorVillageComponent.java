package com.mitchej123.hodgepodge.mixins.early.minecraft.world;

import net.minecraft.world.gen.structure.StructureComponent;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(StructureComponent.class)
public interface AccessorVillageComponent {

    @Accessor("coordBaseMode")
    int hodgepodge$getFacing();
}
