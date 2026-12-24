package com.mitchej123.hodgepodge.mixins.early.minecraft.render;

import static com.gtnewhorizon.gtnhlib.client.renderer.cel.util.ModelQuadUtil.VERTEX_SIZE;

import net.minecraft.block.Block;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.util.IIcon;

import org.lwjgl.opengl.GL11;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.mitchej123.hodgepodge.client.BottomFaceUV;

/** Keeps bottom face offsets local to each tessellator during concurrent chunk builds. */
@Mixin(Tessellator.class)
public abstract class MixinTessellator_BottomFaces implements BottomFaceUV.Buffer {

    @Shadow
    private int[] rawBuffer;
    @Shadow
    private int rawBufferIndex;
    @Shadow
    private int vertexCount;
    @Shadow
    private int drawMode;
    @Shadow
    private double xOffset, zOffset;

    @Unique
    private final BottomFaceUV hodgepodge$bottomFaces = new BottomFaceUV();

    @Override
    public Object[] hodgepodge$beginBlock(Block block, int x, int y, int z) {
        return hodgepodge$bottomFaces.begin(block, x, y, z, xOffset, zOffset, hodgepodge$quadEnd());
    }

    @Unique
    private int hodgepodge$quadEnd() {
        return drawMode == GL11.GL_QUADS && vertexCount % 4 == 0 && rawBufferIndex == vertexCount * VERTEX_SIZE
                ? rawBufferIndex
                : -1;
    }

    @Override
    public void hodgepodge$recordBottom(Block block, double x, double z, IIcon icon) {
        hodgepodge$bottomFaces.record(block, x + xOffset, z + zOffset, icon, hodgepodge$quadEnd());
    }

    @Override
    public void hodgepodge$endBlock() {
        hodgepodge$bottomFaces.end(rawBuffer, hodgepodge$quadEnd());
    }

    @Override
    public void hodgepodge$flushBottomFaces() {
        hodgepodge$bottomFaces.flush(rawBuffer, hodgepodge$quadEnd());
    }

    // Invalidate recorded offsets before the next draw reuses the array
    @Inject(method = "reset", at = @At("HEAD"))
    private void hodgepodge$resetBottomFaces(CallbackInfo ci) {
        hodgepodge$bottomFaces.reset();
    }
}
