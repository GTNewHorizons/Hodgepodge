package com.mitchej123.hodgepodge.util;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import net.minecraft.world.gen.structure.StructureBoundingBox;
import net.minecraft.world.gen.structure.StructureVillagePieces;

import org.junit.jupiter.api.Test;

class VillageSlopesTest {

    @Test
    void levelsCartographerYardsInAllVillageStyles() {
        for (String id : new String[] { "VNPlCar1", "VNDeCar1", "VNTaCar1", "VNSaCar1", "VNSnCar1", "VNJuCaH1",
                "VNSwCaHo", "VNPlFis1", "VNJuWdAP" }) {
            assertTrue(VillageSlopes.hasVillageYard(id), id);
        }
    }

    @Test
    void leavesFarmsCentersAndRoadsOutOfYardLeveling() {
        for (String id : new String[] { "VNPlLFa1", "VNPlF01", "VNPlMeP4", "VNTaMP1", "VNJuTre", "VNSwWiFa", "VNPath",
                "VNTaStD1", "VNSaStS1", "VNXXCar1", "ViL" }) {
            assertFalse(VillageSlopes.hasVillageYard(id), id);
        }
        assertFalse(VillageSlopes.hasVillageYard(null));
    }

    @Test
    void joinsTheFishersSlopeAcrossThePopulationBoundary() {
        StructureBoundingBox box = new StructureBoundingBox(313, 75, 323, 323, 83, 332);
        int[] heights = new int[8];
        for (int i = 0; i < heights.length; i++)
            heights[i] = VillageSlopes.slopeBlend(box, 76, 305 + i, 323).height(70);
        assertArrayEquals(new int[] { 70, 70, 72, 73, 74, 76, 76, 76 }, heights);
        assertEquals(70, VillageSlopes.slopeBlend(box, 76, 313, 323).height(70));
    }

    @Test
    void clearsTheTaigaHillsideOnEitherPass() {
        StructureBoundingBox box = new StructureBoundingBox(570, 66, -3, 582, 72, 4);
        for (int z = -5; z <= -4; z++) {
            VillageSlopes.TerrainBlend first = new VillageSlopes.TerrainBlend();
            first.add(66, 0, -3 - z, true);
            VillageSlopes.TerrainBlend retry = VillageSlopes.slopeBlend(box, 66, 570, z);
            for (VillageSlopes.TerrainBlend blend : new VillageSlopes.TerrainBlend[] { first, retry }) {
                assertEquals(66, blend.height(69, -4766355448016872133L, 570, z));
                assertTrue(blend.maxCut() >= 3);
            }
        }
    }

    @Test
    void variesTheOuterSlopeWithoutMovingItsEndpoints() {
        StructureBoundingBox box = new StructureBoundingBox(-32, 70, 0, 32, 75, 8);
        boolean varied = false;
        for (int x = -32; x <= 32; x++) {
            VillageSlopes.TerrainBlend slope = VillageSlopes.slopeBlend(box, 70, x, -5);
            int height = slope.height(60, 42L, x, -5);
            assertEquals(height, VillageSlopes.slopeBlend(box, 70, x, -5).height(60, 42L, x, -5));
            assertTrue(height >= 60 && height <= 70);
            varied |= height != 65;
            assertEquals(70, VillageSlopes.slopeBlend(box, 70, x, -2).height(60, 42L, x, -2));
            assertEquals(60, VillageSlopes.slopeBlend(box, 70, x, -8).height(60, 42L, x, -8));
        }
        assertTrue(varied);
    }

    @Test
    void levelsTheCartographerSidesButDoesNotCutTheYard() {
        for (int distance = 0; distance <= 2; distance++) {
            VillageSlopes.TerrainBlend blend = new VillageSlopes.TerrainBlend();
            blend.add(74, distance, 0, true);
            int cut = blend.cutHeight(VillageSlopes.cutLimit(74, distance, 0), blend.height(75));
            assertEquals(distance == 0 ? Integer.MAX_VALUE : 74, cut);
        }
    }

    @Test
    void fillsThePenAndRecessWithoutTouchingTheStoneFootprint() {
        StructureBoundingBox pen = new StructureBoundingBox(296, 75, 358, 304, 81, 368);
        assertTrue(VillageSlopes.isYard(StructureVillagePieces.Hall.class, pen, 0, 299, 366));
        assertFalse(VillageSlopes.isYard(StructureVillagePieces.Hall.class, pen, 0, 299, 362));
        StructureBoundingBox house = new StructureBoundingBox(313, 74, 358, 321, 80, 369);
        assertTrue(VillageSlopes.isYard(StructureVillagePieces.House3.class, house, 0, 314, 367));
        assertTrue(VillageSlopes.isYard(StructureVillagePieces.House3.class, house, 0, 320, 369));
        assertFalse(VillageSlopes.isYard(StructureVillagePieces.House3.class, house, 0, 315, 367));
    }

    @Test
    void rotatesYardsWithBuildings() {
        for (int facing = 0; facing < 4; facing++) {
            for (Class<?> type : new Class<?>[] { StructureVillagePieces.Hall.class,
                    StructureVillagePieces.House3.class }) {
                int depth = type == StructureVillagePieces.Hall.class ? 11 : 12;
                StructureBoundingBox box = new StructureBoundingBox(
                        0,
                        74,
                        0,
                        facing % 2 == 0 ? 8 : depth - 1,
                        80,
                        facing % 2 == 0 ? depth - 1 : 8);
                int count = 0;
                for (int x = 0; x <= box.maxX; x++)
                    for (int z = 0; z <= box.maxZ; z++) if (VillageSlopes.isYard(type, box, facing, x, z)) count++;
                assertEquals(depth == 11 ? 54 : 21, count);
            }
        }
    }

    @Test
    void smoothsTheHutApproachInBothDirections() {
        int[] rows = { 71, 71, 71, 75, 74, 75, 76, 77, 77, 77, 77, 78, 76 };
        VillageSlopes.smoothPath(rows);
        assertArrayEquals(new int[] { 71, 71, 71, 72, 73, 74, 75, 76, 77, 77, 77, 77, 76 }, rows);
    }

    @Test
    void skipsMissingRows() {
        int[] rows = { 70, Integer.MAX_VALUE, 76, 78 };
        VillageSlopes.smoothPath(rows);
        assertArrayEquals(new int[] { 70, Integer.MAX_VALUE, 76, 77 }, rows);
    }

    @Test
    void onlyVanillaBuildingsExposeTheirBase() {
        assertTrue(VillageSlopes.hasStoneBase(StructureVillagePieces.House4Garden.class));
        assertTrue(VillageSlopes.hasStoneBase(StructureVillagePieces.WoodHut.class));
        assertFalse(VillageSlopes.hasStoneBase(StructureVillagePieces.Field1.class));
        assertFalse(VillageSlopes.hasStoneBase(StructureVillagePieces.Well.class));
        class CustomHouse extends StructureVillagePieces.House4Garden {
        }
        assertFalse(VillageSlopes.hasStoneBase(CustomHouse.class));
    }

    @Test
    void uphillAndDownhillMeetAtTheSameTerrace() {
        for (int distance = 1; distance <= 2; distance++) {
            assertEquals(75, VillageSlopes.cutLimit(75, distance, 0));
            VillageSlopes.TerrainBlend blend = new VillageSlopes.TerrainBlend();
            blend.add(75, distance, 0, false);
            assertEquals(75, blend.height(69));
        }
        assertEquals(76, VillageSlopes.cutLimit(75, 3, 0));
        assertEquals(Integer.MAX_VALUE, VillageSlopes.cutLimit(75, 6, 6));
    }

    @Test
    void blendsWithOriginalGround() {
        int[] expected = { 64, 70, 70, 70, 68, 67, 66, 64, 64, 64 };
        for (int i = 0; i < expected.length; i++) {
            VillageSlopes.TerrainBlend blend = new VillageSlopes.TerrainBlend();
            blend.add(70, i, 0, false);
            assertEquals(expected[i], blend.height(64));
        }
    }

    @Test
    void combinesSlopesInEitherOrder() {
        for (int first : new int[] { 70, 74 }) {
            VillageSlopes.TerrainBlend blend = new VillageSlopes.TerrainBlend();
            blend.add(first, 5, 0, false);
            blend.add(144 - first, 5, 0, false);
            assertEquals(68, blend.height(64));
            blend.add(75, 0, 0, false);
            assertEquals(64, blend.height(64));
        }
    }

    @Test
    void fillsPlainsGapsWithoutLoweringGround() {
        VillageSlopes.TerrainBlend blend = new VillageSlopes.TerrainBlend();
        blend.add(76, 0, 0, true);
        assertEquals(76, blend.height(71));
        assertEquals(78, blend.height(78));
    }

    @Test
    void raisesThePlainsRoadApproach() {
        int[] rows = { 72, 72, 72, 74, 76, 76, 76, Integer.MAX_VALUE, 70 };
        VillageSlopes.raiseApproaches(rows);
        assertArrayEquals(new int[] { 72, 73, 74, 75, 76, 76, 76, Integer.MAX_VALUE, 70 }, rows);
    }
}
