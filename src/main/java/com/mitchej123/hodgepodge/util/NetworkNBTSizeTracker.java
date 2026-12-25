package com.mitchej123.hodgepodge.util;

import net.minecraft.nbt.NBTSizeTracker;

/**
 * Counts roughly how much memory a tag uses once it is loaded, while vanilla mostly counts its serialized size.
 */
public class NetworkNBTSizeTracker extends NBTSizeTracker {

    // Every tag, name and string is counted in at least one call, this covers their object headers and references.
    private static final long BITS_PER_CALL = 16 * 8;
    // An empty NBTTagCompound with its map.
    private static final long BITS_PER_COMPOUND = 160 * 8;

    public NetworkNBTSizeTracker(long maxBytes) {
        super(maxBytes);
    }

    @Override
    public void func_152450_a(long bits) {
        super.func_152450_a(bits + BITS_PER_CALL);
    }

    public void countCompound() {
        super.func_152450_a(BITS_PER_COMPOUND);
    }
}
