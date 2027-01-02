package com.mitchej123.hodgepodge.util;

import java.io.ByteArrayOutputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.util.ArrayDeque;
import java.util.zip.CRC32;
import java.util.zip.Deflater;
import java.util.zip.DeflaterOutputStream;

import net.minecraft.nbt.CompressedStreamTools;
import net.minecraft.nbt.NBTTagCompound;

/**
 * GZIP output stream that pools Deflater instances to avoid native cleanup overhead.
 */
public class PooledGzipOutputStream extends DeflaterOutputStream {

    private static final int MAX_POOLED_PER_THREAD = 4;
    private static final ThreadLocal<ArrayDeque<Deflater>> DEFLATER_POOL = ThreadLocal.withInitial(ArrayDeque::new);

    private static final byte[] GZIP_HEADER = { 0x1f, (byte) 0x8b, // Magic number
            0x08, // Compression method (deflate)
            0x00, // Flags
            0x00, 0x00, 0x00, 0x00, // Modification time
            0x00, // Extra flags
            0x00 // OS (unknown)
    };

    private final ArrayDeque<Deflater> pool;
    private final CRC32 crc = new CRC32();
    private int size;
    private boolean closed;

    private PooledGzipOutputStream(OutputStream out, Deflater deflater, ArrayDeque<Deflater> pool) throws IOException {
        super(out, deflater, 512);
        this.pool = pool;
        out.write(GZIP_HEADER);
    }

    public static PooledGzipOutputStream create(OutputStream out) throws IOException {
        ArrayDeque<Deflater> pool = DEFLATER_POOL.get();
        Deflater deflater = pool.pollFirst();
        if (deflater == null) {
            deflater = new Deflater(Deflater.DEFAULT_COMPRESSION, true);
        } else {
            deflater.reset();
        }
        return new PooledGzipOutputStream(out, deflater, pool);
    }

    public static void writeCompressed(NBTTagCompound nbt, OutputStream out) throws IOException {
        try (DataOutputStream dos = new DataOutputStream(create(out))) {
            CompressedStreamTools.func_150663_a/* writeTag */(nbt, dos);
        }
    }

    public static byte[] compressNBT(NBTTagCompound nbt) throws IOException {
        ByteArrayOutputStream baos = new ByteArrayOutputStream(256);
        writeCompressed(nbt, baos);
        return baos.toByteArray();
    }

    // No write(int) override: DeflaterOutputStream.write(int) already delegates here, so it would count bytes twice.
    @Override
    public void write(byte[] buf, int off, int len) throws IOException {
        super.write(buf, off, len);
        crc.update(buf, off, len);
        size += len;
    }

    @Override
    public void close() throws IOException {
        if (closed) return;
        closed = true;
        try {
            finish();
            writeTrailer();
        } finally {
            try {
                out.close();
            } finally {
                // Don't call def.end() while pooled - reset and return for reuse
                def.reset();
                if (pool.size() < MAX_POOLED_PER_THREAD) {
                    pool.offerFirst(def);
                } else {
                    def.end();
                }
            }
        }
    }

    private void writeTrailer() throws IOException {
        int crcVal = (int) crc.getValue();
        out.write(crcVal & 0xff);
        out.write((crcVal >> 8) & 0xff);
        out.write((crcVal >> 16) & 0xff);
        out.write((crcVal >> 24) & 0xff);

        out.write(size & 0xff);
        out.write((size >> 8) & 0xff);
        out.write((size >> 16) & 0xff);
        out.write((size >> 24) & 0xff);
    }
}
