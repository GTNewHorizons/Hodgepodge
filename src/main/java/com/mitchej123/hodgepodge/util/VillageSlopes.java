package com.mitchej123.hodgepodge.util;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.WeakHashMap;

import net.minecraft.block.Block;
import net.minecraft.init.Blocks;
import net.minecraft.world.World;
import net.minecraft.world.biome.BiomeGenBase;
import net.minecraft.world.gen.NoiseGeneratorPerlin;
import net.minecraft.world.gen.structure.MapGenStructureIO;
import net.minecraft.world.gen.structure.StructureBoundingBox;
import net.minecraft.world.gen.structure.StructureVillagePieces;

import com.google.common.collect.ImmutableSet;
import com.mitchej123.hodgepodge.mixins.early.minecraft.world.AccessorVillageComponent;
import com.mitchej123.hodgepodge.mixins.early.minecraft.world.AccessorVillageHeight;

public final class VillageSlopes {

    private static final int RADIUS = 8;
    private static final NoiseGeneratorPerlin SLOPE_NOISE = new NoiseGeneratorPerlin(new Random(0), 1);
    private static final ImmutableSet<String> VN_VILLAGES = ImmutableSet
            .of("VNPl", "VNDe", "VNTa", "VNSa", "VNSn", "VNJu", "VNSw");
    private static final ImmutableSet<String> VN_BUILDINGS = ImmutableSet.of(
            "AnP1",
            "AnP2",
            "AnP3",
            "ArH1",
            "ArH2",
            "ArHo",
            "Arm1",
            "Arm2",
            "ArmH",
            "BiH1",
            "BuSh",
            "But1",
            "But2",
            "ButS",
            "CaH1",
            "CaH2",
            "CaHo",
            "Car1",
            "FiC1",
            "FiC2",
            "Fis1",
            "FisC",
            "FlH1",
            "FlH2",
            "FlHo",
            "Fle1",
            "FshC",
            "LaHo",
            "Lib1",
            "Lib2",
            "Libr",
            "MaHo",
            "Mas1",
            "Mas2",
            "MasH",
            "MeH1",
            "MeH2",
            "MeH3",
            "MeH4",
            "ShH1",
            "ShH2",
            "She1",
            "ShpH",
            "SmH1",
            "SmH2",
            "SmH3",
            "SmH4",
            "SmH5",
            "SmH6",
            "SmH7",
            "SmH8",
            "StAP",
            "Sta1",
            "Sta2",
            "Stbl",
            "TSm1",
            "TSm2",
            "Tan1",
            "Tan2",
            "Tann",
            "Tem1",
            "Tem2",
            "Tem3",
            "Tem4",
            "Temp",
            "ToSm",
            "Tsn1",
            "WSm1",
            "WSm2",
            "WdAP",
            "WeSm",
            "WpSm");
    private static final Map<StructureVillagePieces.Village, Integer> heights = new WeakHashMap<>();
    private static final Map<StructureVillagePieces.Village, List<StructureBoundingBox>> pendingSlopes = new WeakHashMap<>();

    private VillageSlopes() {}

    static boolean hasVillageYard(String id) {
        return id != null && id.length() == 8
                && VN_VILLAGES.contains(id.substring(0, 4))
                && VN_BUILDINGS.contains(id.substring(4));
    }

    public static void generate(World world, StructureBoundingBox area, List<?> pieces) {
        int width = area.maxX - area.minX + 1;
        TerrainBlend[] targets = null;
        int[] limits = null;
        int[] cuts = null;
        for (Object piece : pieces) {
            if (!(piece instanceof StructureVillagePieces.Village house) || house instanceof StructureVillagePieces.Road
                    || house instanceof StructureVillagePieces.Torch)
                continue;
            StructureBoundingBox box = house.getBoundingBox();
            if (box.maxX - box.minX < 2 || box.maxZ - box.minZ < 2) continue;
            if (!box.intersectsWith(area.minX - RADIUS, area.minZ - RADIUS, area.maxX + RADIUS, area.maxZ + RADIUS))
                continue;
            if (targets == null) {
                targets = new TerrainBlend[width * (area.maxZ - area.minZ + 1)];
                limits = new int[targets.length];
                cuts = new int[targets.length];
                Arrays.fill(cuts, Integer.MAX_VALUE);
                Arrays.fill(limits, Integer.MAX_VALUE);
            }
            boolean vanilla = hasStoneBase(house.getClass());
            String id = MapGenStructureIO.func_143036_a(house);
            if (id != null && id.startsWith("VN") && (id.endsWith("StD1") || id.endsWith("StDe"))) continue;
            boolean hasYard = hasVillageYard(id);
            int level = vanilla ? terraceHeight(world, house, area) : frontHeight(world, house, box);
            if (hasYard) {
                List<StructureBoundingBox> missed;
                synchronized (pendingSlopes) {
                    if (level <= 0) {
                        pendingSlopes.computeIfAbsent(house, ignored -> new ArrayList<>()).add(area);
                        continue;
                    }
                    missed = pendingSlopes.remove(house);
                }
                if (missed != null) {
                    for (StructureBoundingBox previous : missed) {
                        completeSlope(world, previous, box, pieces, level);
                    }
                }
            }
            for (int z = Math.max(area.minZ, box.minZ - RADIUS); z <= Math.min(area.maxZ, box.maxZ + RADIUS); z++) {
                for (int x = Math.max(area.minX, box.minX - RADIUS); x <= Math.min(area.maxX, box.maxX + RADIUS); x++) {
                    int dx = Math.max(0, Math.max(box.minX - x, x - box.maxX));
                    int dz = Math.max(0, Math.max(box.minZ - z, z - box.maxZ));
                    int index = (z - area.minZ) * width + x - area.minX;
                    if (targets[index] == null) targets[index] = new TerrainBlend();
                    targets[index].add(level, dx, dz, hasYard);
                    if (level > 0) {
                        int limit = cutLimit(level, dx, dz);
                        limits[index] = Math.min(limits[index], limit);
                        if (vanilla || (hasYard && (dx != 0 || dz != 0))) cuts[index] = Math.min(cuts[index], limit);
                    }
                }
            }
        }
        for (int i = 0; targets != null && i < targets.length; i++) {
            TerrainBlend blend = targets[i];
            if (blend == null || blend.protectedColumn) continue;
            int x = area.minX + i % width, z = area.minZ + i / width;
            int ground = world.getTopSolidOrLiquidBlock(x, z) - 1;
            int target = Math.min(blend.height(ground, world.getSeed(), x, z), limits[i]);
            int cut = blend.cutHeight(cuts[i], target);
            fill(world, x, z, target, cut, blend.maxCut(), true);
        }
        for (Object piece : pieces) {
            if (!(piece instanceof StructureVillagePieces.Road road)) continue;
            boolean vn = "VNPath".equals(MapGenStructureIO.func_143036_a(road));
            if (!vn && road.getClass() != StructureVillagePieces.Path.class) continue;
            StructureBoundingBox path = road.getBoundingBox();
            if (path.intersectsWith(area)) gradePath(world, area, path, cuts, width, vn);
        }
    }

    private static void completeSlope(World world, StructureBoundingBox previous, StructureBoundingBox box,
            List<?> pieces, int level) {
        for (int z = Math.max(previous.minZ, box.minZ - RADIUS); z <= Math.min(previous.maxZ, box.maxZ + RADIUS); z++) {
            columns: for (int x = Math.max(previous.minX, box.minX - RADIUS); x
                    <= Math.min(previous.maxX, box.maxX + RADIUS); x++) {
                if (!world.blockExists(x, 64, z)) continue;
                for (Object piece : pieces) {
                    if (piece instanceof StructureVillagePieces.Village village
                            && village.getBoundingBox().intersectsWith(x, z, x, z))
                        continue columns;
                }
                int ground = world.getTopSolidOrLiquidBlock(x, z) - 1;
                TerrainBlend blend = slopeBlend(box, level, x, z);
                int limit = cutLimit(
                        level,
                        Math.max(box.minX - x, Math.max(0, x - box.maxX)),
                        Math.max(box.minZ - z, Math.max(0, z - box.maxZ)));
                int target = Math.min(blend.height(ground, world.getSeed(), x, z), limit);
                fill(world, x, z, target, blend.cutHeight(limit, target), blend.maxCut(), true);
            }
        }
    }

    static TerrainBlend slopeBlend(StructureBoundingBox box, int level, int x, int z) {
        int dx = Math.max(0, Math.max(box.minX - x, x - box.maxX));
        int dz = Math.max(0, Math.max(box.minZ - z, z - box.maxZ));
        TerrainBlend blend = new TerrainBlend();
        blend.add(level, dx, dz, false);
        return blend;
    }

    private static final int MAX_PATH_CUT = 6;

    private static void gradePath(World world, StructureBoundingBox area, StructureBoundingBox path, int[] cuts,
            int width, boolean vn) {
        boolean alongX = path.maxX - path.minX > path.maxZ - path.minZ;
        int start = alongX ? path.minX : path.minZ;
        int end = alongX ? path.maxX : path.maxZ;
        int edge = alongX ? path.minZ : path.minX;
        int first = Math.max(start, alongX ? area.minX : area.minZ);
        int last = Math.min(end, alongX ? area.maxX : area.maxZ);
        int from = Math.max(start, first - MAX_PATH_CUT);
        int[] levels = new int[Math.min(end, last + MAX_PATH_CUT) - from + 1];
        Arrays.fill(levels, Integer.MAX_VALUE);
        for (int i = 0; i < levels.length; i++) {
            for (int j = edge; j < edge + 3; j++) {
                int x = alongX ? from + i : j;
                int z = alongX ? j : from + i;
                if (!world.blockExists(x, 64, z)) continue;
                int y = world.getTopSolidOrLiquidBlock(x, z) - 1;
                if (y <= 0) continue;
                Block block = world.getBlock(x, y, z);
                if (block != Blocks.gravel && !natural(block, world.getBiomeGenForCoords(x, z))) continue;
                if (cuts != null && area.isVecInside(x, 64, z)) {
                    int limit = cuts[(z - area.minZ) * width + x - area.minX];
                    if (y - limit <= MAX_PATH_CUT) y = Math.min(y, limit);
                }
                levels[i] = vn && levels[i] != Integer.MAX_VALUE ? Math.max(levels[i], y) : Math.min(levels[i], y);
            }
        }
        if (vn) raiseApproaches(levels);
        else smoothPath(levels);
        for (int i = first; i <= last; i++) {
            int level = levels[i - from];
            if (level == Integer.MAX_VALUE) continue;
            for (int j = edge; j < edge + 3; j++) {
                int x = alongX ? i : j;
                int z = alongX ? j : i;
                if (area.isVecInside(x, 64, z)) fill(world, x, z, vn ? level : 0, level, MAX_PATH_CUT, false);
            }
        }
    }

    static void raiseApproaches(int[] levels) {
        for (int i = 1; i < levels.length; i++) raiseStep(levels, i, i - 1);
        for (int i = levels.length - 2; i >= 0; i--) raiseStep(levels, i, i + 1);
    }

    private static void raiseStep(int[] levels, int i, int neighbor) {
        if (levels[neighbor] != Integer.MAX_VALUE) levels[i] = Math.max(levels[i], levels[neighbor] - 1);
    }

    static void smoothPath(int[] levels) {
        for (int i = 1; i < levels.length; i++) lowerStep(levels, i, i - 1);
        for (int i = levels.length - 2; i >= 0; i--) lowerStep(levels, i, i + 1);
    }

    private static void lowerStep(int[] levels, int i, int neighbor) {
        if (levels[i] != Integer.MAX_VALUE && levels[neighbor] != Integer.MAX_VALUE)
            levels[i] = Math.min(levels[i], levels[neighbor] + 1);
    }

    public static void fillYards(World world, StructureBoundingBox area, List<?> pieces) {
        for (Object piece : pieces) {
            if (!(piece instanceof StructureVillagePieces.Village house)) continue;
            Class<?> type = house.getClass();
            if (type != StructureVillagePieces.Hall.class && type != StructureVillagePieces.House3.class) continue;
            StructureBoundingBox box = house.getBoundingBox();
            if (!box.intersectsWith(area)) continue;
            int facing = ((AccessorVillageComponent) house).hodgepodge$getFacing();
            for (int z = Math.max(area.minZ, box.minZ); z <= Math.min(area.maxZ, box.maxZ); z++) {
                for (int x = Math.max(area.minX, box.minX); x <= Math.min(area.maxX, box.maxX); x++) {
                    if (isYard(type, box, facing, x, z)) fillYardColumn(world, x, box.minY - 1, z);
                }
            }
        }
    }

    static boolean isYard(Class<?> type, StructureBoundingBox box, int facing, int x, int z) {
        int side = facing % 2 == 0 ? x - box.minX : z - box.minZ;
        int depth = switch (facing) {
            case 0 -> z - box.minZ;
            case 1 -> box.maxX - x;
            case 2 -> box.maxZ - z;
            case 3 -> x - box.minX;
            default -> -1;
        };
        return depth >= 5 && (type == StructureVillagePieces.Hall.class
                || type == StructureVillagePieces.House3.class && (side < 2 || depth >= 11));
    }

    private static void fillYardColumn(World world, int x, int target, int z) {
        int ground = target;
        while (ground > 0 && target - ground < 12) {
            Block block = world.getBlock(x, ground, z);
            if (block != Blocks.air && block != Blocks.tallgrass
                    && block != Blocks.double_plant
                    && block != Blocks.snow_layer)
                break;
            ground--;
        }
        if (ground <= 0 || ground == target) return;
        BiomeGenBase biome = world.getBiomeGenForCoords(x, z);
        Block base = world.getBlock(x, ground, z);
        if (!base.getMaterial().isSolid() || !natural(base, biome)) return;
        Block filler = biome.fillerBlock == null ? Blocks.dirt : biome.fillerBlock;
        Block top = biome.topBlock == null ? Blocks.grass : biome.topBlock;
        Block above = world.getBlock(x, target + 1, z);
        if (above == Blocks.double_plant && world.getBlock(x, target, z) == Blocks.double_plant)
            world.setBlock(x, target + 1, z, Blocks.air, 0, 2);
        for (int y = ground + 1; y <= target; y++)
            world.setBlock(x, y, z, y == target && !above.getMaterial().isSolid() ? top : filler, 0, 2);
    }

    static boolean hasStoneBase(Class<?> type) {
        return type == StructureVillagePieces.Church.class || type == StructureVillagePieces.Hall.class
                || type == StructureVillagePieces.House1.class
                || type == StructureVillagePieces.House2.class
                || type == StructureVillagePieces.House3.class
                || type == StructureVillagePieces.House4Garden.class
                || type == StructureVillagePieces.WoodHut.class;
    }

    private static int terraceHeight(World world, StructureVillagePieces.Village house, StructureBoundingBox area) {
        AccessorVillageHeight village = (AccessorVillageHeight) house;
        int height = village.hodgepodge$getGroundLevel();
        if (height < 0) height = village.hodgepodge$measureGroundLevel(world, area);
        if (height < 0) return Math.max(0, frontHeight(world, house, house.getBoundingBox()) - 1);
        return height - 1;
    }

    static int cutLimit(int level, int dx, int dz) {
        int distance = (int) Math.ceil(Math.sqrt(dx * dx + dz * dz));
        return distance > RADIUS ? Integer.MAX_VALUE : level + Math.max(0, distance - 2);
    }

    static final class TerrainBlend {

        private double weightedHeight, weight, strongest;
        private boolean protectedColumn;
        private int yard;
        private boolean insideYard;

        void add(int level, int dx, int dz, boolean hasYard) {
            if (dx == 0 && dz == 0) {
                if (hasYard) {
                    insideYard = true;
                    yard = level;
                } else protectedColumn = true;
                return;
            }
            if (level <= 0) return;
            double t = Math.min(1, (RADIUS - Math.hypot(dx, dz)) / (RADIUS - 2));
            if (t <= 0) return;
            double influence = t * t * (3 - 2 * t);
            strongest = Math.max(strongest, influence);
            weight += influence;
            weightedHeight += level * influence;
        }

        int cutHeight(int limit, int target) {
            return insideYard || limit == Integer.MAX_VALUE ? Integer.MAX_VALUE : Math.min(limit, target);
        }

        int maxCut() {
            return 2 + (int) Math.round(4 * strongest);
        }

        int height(int ground, long seed, int x, int z) {
            if (strongest == 0 || strongest == 1 || protectedColumn || insideYard) return height(ground);
            int offset = Long.hashCode(seed);
            double noise = SLOPE_NOISE.func_151601_a(x / 8.0 + (offset & 65535), z / 8.0 + (offset >>> 16));
            return height(ground, strongest + noise * strongest * (1 - strongest));
        }

        int height(int ground) {
            return height(ground, strongest);
        }

        private int height(int ground, double influence) {
            if (protectedColumn) return ground;
            if (yard > 0) return Math.max(ground, yard);
            if (weight == 0) return ground;
            return (int) Math.round(ground + (weightedHeight / weight - ground) * influence);
        }
    }

    private static int frontHeight(World world, StructureVillagePieces.Village house, StructureBoundingBox box) {
        synchronized (heights) {
            Integer cached = heights.get(house);
            if (cached != null) return cached;
        }
        int facing = ((AccessorVillageComponent) house).hodgepodge$getFacing();
        if (facing < 0 || facing > 3) return 0;
        int[] samples = new int[(facing % 2 == 0 ? box.maxX - box.minX : box.maxZ - box.minZ) + 1];
        int count = 0;
        for (int i = 0; i < samples.length; i++) {
            int x = facing % 2 == 0 ? box.minX + i : facing == 1 ? box.maxX : box.minX;
            int z = facing % 2 == 1 ? box.minZ + i : facing == 2 ? box.maxZ : box.minZ;
            if (!world.blockExists(x, 64, z)) continue;
            int y = world.getTopSolidOrLiquidBlock(x, z) - 1;
            if (y > 0 && natural(world.getBlock(x, y, z), world.getBiomeGenForCoords(x, z))) samples[count++] = y;
        }
        if (count == 0) return 0;
        Arrays.sort(samples, 0, count);
        int level = samples[count / 2];
        synchronized (heights) {
            heights.put(house, level);
        }
        return level;
    }

    private static boolean natural(Block block, BiomeGenBase biome) {
        return block == biome.topBlock || block == biome.fillerBlock
                || block == Blocks.grass
                || block == Blocks.dirt
                || block == Blocks.stone;
    }

    private static void fill(World world, int x, int z, int target, int limit, int maxCut, boolean allowLeaves) {
        int ground = world.getTopSolidOrLiquidBlock(x, z) - 1;
        if (ground > limit && ground - limit <= maxCut) {
            BiomeGenBase biome = world.getBiomeGenForCoords(x, z);
            if (biome.topBlock == null || biome.topBlock == Blocks.air) return;
            for (int y = limit; y <= ground; y++) {
                Block block = world.getBlock(x, y, z);
                if (block == Blocks.air || block.getMaterial().isLiquid() || !natural(block, biome)) return;
            }
            Block above = world.getBlock(x, ground + 1, z);
            if (above != Blocks.air && above != Blocks.tallgrass
                    && above != Blocks.snow_layer
                    && !(allowLeaves && above.isLeaves(world, x, ground + 1, z)))
                return;
            int topY = above == Blocks.tallgrass || above == Blocks.snow_layer ? ground + 1 : ground;
            for (int y = topY; y > limit; y--) world.setBlock(x, y, z, Blocks.air, 0, 2);
            world.setBlock(x, limit, z, biome.topBlock, 0, 2);
            return;
        }
        if (ground <= 0 || ground >= target || target - ground > 12) return;
        BiomeGenBase biome = world.getBiomeGenForCoords(x, z);
        if (!natural(world.getBlock(x, ground, z), biome)) return;
        for (int y = ground + 1; y <= target; y++) {
            Block block = world.getBlock(x, y, z);
            if (block != Blocks.air && block != Blocks.tallgrass && block != Blocks.snow_layer) return;
        }
        Block filler = biome.fillerBlock == null ? Blocks.dirt : biome.fillerBlock;
        Block top = biome.topBlock == null ? Blocks.grass : biome.topBlock;
        for (int y = ground + 1; y < target; y++) world.setBlock(x, y, z, filler, 0, 2);
        world.setBlock(x, target, z, top, 0, 2);
    }
}
