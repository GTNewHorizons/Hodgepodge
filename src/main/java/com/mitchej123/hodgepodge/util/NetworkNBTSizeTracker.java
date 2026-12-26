package com.mitchej123.hodgepodge.util;

import net.minecraft.nbt.NBTSizeTracker;

/**
 * Counts roughly how much memory a tag uses once it is loaded, while vanilla mostly counts its serialized size. The
 * serialized size also has to be possible for the compressed data the tag is read from.
 */
public class NetworkNBTSizeTracker extends NBTSizeTracker {

    // Every tag, name and string is counted in at least one call, this covers their object headers and references.
    private static final long BITS_PER_CALL = 16 * 8;
    // An empty NBTTagCompound with its map.
    private static final long BITS_PER_COMPOUND = 160 * 8;
    // Deflate shrinks data at most 1032 times.
    private static final long MAX_COMPRESSION = 1032;
    // Vanilla counts at most 5 bytes for each serialized byte: 1 byte list entries, with 4 more for the object.
    private static final long MAX_COUNTED_PER_BYTE = 5;

    private long remainingDataBits;

    public NetworkNBTSizeTracker(long maxBytes, int compressedLength) {
        super(maxBytes);
        this.remainingDataBits = compressedLength * MAX_COMPRESSION * MAX_COUNTED_PER_BYTE * 8;
    }

    @Override
    public void func_152450_a(long bits) {
        this.remainingDataBits -= bits;
        if (this.remainingDataBits < 0) {
            throw new RuntimeException("NBT size does not match the data available");
        }
        super.func_152450_a(bits + BITS_PER_CALL);
    }

    public void countCompound() {
        super.func_152450_a(BITS_PER_COMPOUND);
    }
}
