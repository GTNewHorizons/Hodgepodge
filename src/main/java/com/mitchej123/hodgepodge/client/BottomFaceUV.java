package com.mitchej123.hodgepodge.client;

import static com.gtnewhorizon.gtnhlib.client.renderer.cel.util.ModelQuadUtil.TEX_X_INDEX;
import static com.gtnewhorizon.gtnhlib.client.renderer.cel.util.ModelQuadUtil.TEX_Y_INDEX;
import static com.gtnewhorizon.gtnhlib.client.renderer.cel.util.ModelQuadUtil.VERTEX_SIZE;
import static com.gtnewhorizon.gtnhlib.client.renderer.cel.util.ModelQuadUtil.X_INDEX;
import static com.gtnewhorizon.gtnhlib.client.renderer.cel.util.ModelQuadUtil.Y_INDEX;
import static com.gtnewhorizon.gtnhlib.client.renderer.cel.util.ModelQuadUtil.Z_INDEX;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import net.minecraft.block.Block;
import net.minecraft.util.IIcon;

/** Tracks bottom quads until both sides of each surface have been emitted. */
public final class BottomFaceUV {

    public interface Buffer {

        Object[] hodgepodge$beginBlock(Block block, int x, int y, int z);

        void hodgepodge$recordBottom(Block block, double x, double z, IIcon icon);

        void hodgepodge$endBlock();

        void hodgepodge$flushBottomFaces();
    }

    private static final int QUAD = 4 * VERTEX_SIZE;
    private final List<Batch> blocks = new ArrayList<>();
    private int depth;

    // Cache boxed WrapMethod coordinates across a 16 by 16 by 16 chunk section
    private final Integer[] xs = new Integer[16], ys = new Integer[16], zs = new Integer[16];

    public Object[] begin(Block block, int x, int y, int z, double xOffset, double zOffset, int start) {
        if (depth == blocks.size()) blocks.add(new Batch());
        Batch batch = blocks.get(depth++);
        batch.x = x + xOffset;
        batch.z = z + zOffset;
        batch.start = start;
        batch.args[0] = block;
        batch.args[1] = coordinate(xs, x);
        batch.args[2] = coordinate(ys, y);
        batch.args[3] = coordinate(zs, z);
        return batch.args;
    }

    private static Integer coordinate(Integer[] axis, int value) {
        int index = value & 15;
        Integer cached = axis[index];
        if (cached != null && cached == value) return cached;
        axis[index] = value;
        return axis[index];
    }

    public void record(Block block, double x, double z, IIcon icon, int end) {
        if (depth == 0) return;
        Batch batch = blocks.get(depth - 1);
        if (!batch.canRecord(end)) return;
        if (batch.count == batch.faces.size()) batch.faces.add(new Face());
        Face face = batch.faces.get(batch.count++);
        face.offset = end - QUAD;
        face.paired = false;
        // Preserve the selected crop for translated parts and substitute blocks
        face.centerSum = block == batch.args[0] && x == batch.x && z == batch.z
                ? (double) icon.getMinU() + icon.getMaxU()
                : Double.NaN;
    }

    public void end(int[] data, int end) {
        Batch batch = blocks.get(--depth);
        try {
            batch.finish(data, end);
        } finally {
            if (depth > 0) blocks.get(depth - 1).exclude(batch.start, end);
            batch.args[0] = null;
            batch.clear();
        }
    }

    public void flush(int[] data, int end) {
        for (int i = depth - 1; i >= 0; i--) {
            Batch batch = blocks.get(i);
            batch.finish(data, end);
            end = batch.start;
            batch.clear();
        }
    }

    public void reset() {
        for (int i = 0; i < depth; i++) blocks.get(i).clear();
    }

    private static final class Batch {

        private final List<Face> faces = new ArrayList<>();
        private final Object[] args = new Object[4];
        private double x, z;
        private int start;
        private int count;
        private int[] children = new int[0];
        private int skipped;

        private boolean canRecord(int end) {
            if (start < 0 || end < start + QUAD) return false;
            return count == 0 || end - QUAD > faces.get(count - 1).offset;
        }

        private void clear() {
            count = 0;
            skipped = 0;
            start = 0;
        }

        // Exclude nested draws from the search for matching back faces
        private void exclude(int from, int to) {
            if (from < 0 || from >= to) return;
            if (skipped == children.length) children = Arrays.copyOf(children, skipped * 2 + 2);
            children[skipped++] = from;
            children[skipped++] = to;
        }

        private void finish(int[] data, int end) {
            if (count == 0 || end < faces.get(count - 1).offset + QUAD || end > data.length) return;
            alignBacks(data, end);
            for (int i = 0; i < count; i++) faces.get(i).project(data);
        }

        /** Scans independent quads in draw order for the other side of each bottom face. */
        private void alignBacks(int[] data, int end) {
            int next = 0;
            int bottom = faces.get(0).offset;
            int child = 0;
            for (int q = start; q < end; q += QUAD) {
                if (child < skipped && q == children[child]) {
                    q = children[child + 1] - QUAD;
                    child += 2;
                    continue;
                }
                // Exclude every bottom quad so the result cannot depend on the update order
                if (q == bottom) {
                    next++;
                    bottom = next < count ? faces.get(next).offset : end;
                    continue;
                }
                alignBack(data, q);
            }
        }

        private void alignBack(int[] data, int q) {
            int y = data[q + Y_INDEX];
            if (data[q + 2 * VERTEX_SIZE + Y_INDEX] != y) return;
            for (int i = 0; i < count; i++) {
                Face face = faces.get(i);
                if (!face.paired && data[face.offset + Y_INDEX] == y) {
                    face.paired = alignWith(data, face.offset, q);
                }
            }
        }

        private static boolean alignWith(int[] data, int offset, int q) {
            int diagonal = offset + 2 * VERTEX_SIZE;
            if (data[offset + X_INDEX] == data[diagonal + X_INDEX]
                    || data[offset + Z_INDEX] == data[diagonal + Z_INDEX])
                return false;
            for (int corner = 0; corner < 4; corner++) {
                if (!matches(data, offset, q, corner)) continue;
                for (int i = 0; i < 4; i++) {
                    int other = q + ((corner - i) & 3) * VERTEX_SIZE;
                    data[offset + i * VERTEX_SIZE + TEX_X_INDEX] = data[other + TEX_X_INDEX];
                }
                return true;
            }
            return false;
        }

        private static boolean matches(int[] data, int offset, int q, int corner) {
            for (int i = 0; i < 4; i++) {
                int a = offset + i * VERTEX_SIZE;
                int b = q + ((corner - i) & 3) * VERTEX_SIZE;
                // For every rotation, read the original U at the diagonally opposite corner
                int original = offset + (i ^ 2) * VERTEX_SIZE;
                if (data[a + X_INDEX] != data[b + X_INDEX] || data[a + Y_INDEX] != data[b + Y_INDEX]
                        || data[a + Z_INDEX] != data[b + Z_INDEX]
                        || data[a + TEX_Y_INDEX] != data[b + TEX_Y_INDEX]
                        || data[original + TEX_X_INDEX] != data[b + TEX_X_INDEX])
                    return false;
            }
            return true;
        }

    }

    private static final class Face {

        int offset;
        double centerSum;
        boolean paired;

        // Convert a local reflection to a reflection about the center of the whole icon
        void project(int[] data) {
            if (paired || Double.isNaN(centerSum)) return;
            double shift = centerSum - readU(data, offset) - readU(data, offset + 2 * VERTEX_SIZE);
            if (shift == 0) return;
            for (int i = offset; i < offset + QUAD; i += VERTEX_SIZE) {
                data[i + TEX_X_INDEX] = Float.floatToRawIntBits((float) (readU(data, i) + shift));
            }
        }

        private static double readU(int[] data, int vertex) {
            return Float.intBitsToFloat(data[vertex + TEX_X_INDEX]);
        }
    }
}
