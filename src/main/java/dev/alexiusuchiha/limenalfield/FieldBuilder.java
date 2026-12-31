package dev.alexiusuchiha.limenalfield;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;

public final class FieldBuilder {
    private static final BlockState WALL = Blocks.CONCRETE.white().defaultBlockState();
    private static final BlockState ROOF = Blocks.DARK_OAK_PLANKS.defaultBlockState();
    private static final BlockState WINDOW = Blocks.STAINED_GLASS_PANE.white().defaultBlockState();

    private FieldBuilder() {
    }

    public static void buildIfNeeded(ServerLevel world) {
        BlockPos marker = new BlockPos(0, world.getMinY() + 1, 0);
        if (world.getBlockState(marker).is(Blocks.BARRIER)) {
            return;
        }

        buildHouse(world, 3, 3, 4, 3, 4);
        int[] rows = {-22, -10, 10, 22};
        int[] outerColumns = {-27, -18, 18, 27};
        int[] fullColumns = {-27, -18, -9, 9, 18, 27};
        for (int z : new int[]{-22, 22}) {
            for (int x : fullColumns) {
                buildHouse(world, x, z, 2, 2, 3);
            }
        }
        for (int z : new int[]{-10, 10}) {
            for (int x : outerColumns) {
                buildHouse(world, x, z, 2, 2, 3);
            }
        }

        buildWaterTower(world, 0, 29);
        buildPath(world, 0, -1, -33);
        buildFence(world, -36, 36, -34, 34);

        world.setBlockAndUpdate(marker, Blocks.BARRIER.defaultBlockState());
    }

    private static void buildHouse(ServerLevel world, int centerX, int centerZ, int halfX, int halfZ, int wallHeight) {
        int baseY = surface(world, centerX, centerZ);
        int minX = centerX - halfX;
        int maxX = centerX + halfX;
        int minZ = centerZ - halfZ;
        int maxZ = centerZ + halfZ;

        for (int x = minX - 1; x <= maxX + 1; x++) {
            for (int z = minZ - 1; z <= maxZ + 1; z++) {
                int terrainY = surface(world, x, z);
                if (terrainY < baseY) {
                    for (int y = terrainY + 1; y <= baseY; y++) {
                        set(world, x, y, z, Blocks.DIRT.defaultBlockState());
                    }
                } else if (terrainY > baseY) {
                    for (int y = baseY; y <= terrainY; y++) {
                        set(world, x, y, z, Blocks.AIR.defaultBlockState());
                    }
                }
                set(world, x, baseY, z, Blocks.SMOOTH_QUARTZ.defaultBlockState());
            }
        }

        for (int y = baseY + 1; y <= baseY + wallHeight; y++) {
            for (int x = minX; x <= maxX; x++) {
                wallPiece(world, x, y, minZ, centerX, y - baseY, true);
                wallPiece(world, x, y, maxZ, centerX, y - baseY, false);
            }
            for (int z = minZ + 1; z < maxZ; z++) {
                wallPiece(world, minX, y, z, centerX, y - baseY, false);
                wallPiece(world, maxX, y, z, centerX, y - baseY, false);
            }
        }

        for (int dx = -halfX - 1; dx <= halfX + 1; dx++) {
            int roofRise = (halfX + 2 - Math.abs(dx)) / 2;
            int roofY = baseY + wallHeight + 1 + roofRise;
            for (int z = minZ - 1; z <= maxZ + 1; z++) {
                set(world, centerX + dx, roofY, z, ROOF);
            }
        }

        set(world, centerX - 1, baseY + 1, minZ, Blocks.DARK_OAK_PLANKS.defaultBlockState());
        set(world, centerX + 1, baseY + 1, minZ, Blocks.DARK_OAK_PLANKS.defaultBlockState());
        set(world, centerX - 1, baseY + 2, minZ, Blocks.DARK_OAK_PLANKS.defaultBlockState());
        set(world, centerX + 1, baseY + 2, minZ, Blocks.DARK_OAK_PLANKS.defaultBlockState());

        for (int z : new int[]{centerZ - 1, centerZ + 1}) {
            set(world, centerX - halfX, baseY + 2, z, WINDOW);
            set(world, centerX - halfX, baseY + 3, z, WINDOW);
            set(world, centerX + halfX, baseY + 2, z, WINDOW);
            set(world, centerX + halfX, baseY + 3, z, WINDOW);
        }

        set(world, centerX - 2, baseY + 1, minZ - 2, Blocks.SEA_LANTERN.defaultBlockState());
        set(world, centerX + 2, baseY + 1, minZ - 2, Blocks.SEA_LANTERN.defaultBlockState());
    }

    private static void wallPiece(ServerLevel world, int x, int y, int z, int centerX, int level, boolean front) {
        if (front && Math.abs(x - centerX) == 2 && level >= 2 && level <= 3) {
            set(world, x, y, z, WINDOW);
            return;
        }
        set(world, x, y, z, WALL);
    }

    private static void buildWaterTower(ServerLevel world, int centerX, int centerZ) {
        int baseY = surface(world, centerX, centerZ);
        for (int dx : new int[]{-2, 2}) {
            for (int dz : new int[]{-2, 2}) {
                for (int y = baseY + 1; y <= baseY + 11; y++) {
                    set(world, centerX + dx, y, centerZ + dz, Blocks.OAK_LOG.defaultBlockState());
                }
            }
        }
        for (int dx = -2; dx <= 2; dx++) {
            for (int dz = -2; dz <= 2; dz++) {
                set(world, centerX + dx, baseY + 9, centerZ + dz, Blocks.CONCRETE.lightGray().defaultBlockState());
                set(world, centerX + dx, baseY + 13, centerZ + dz, Blocks.CONCRETE.lightGray().defaultBlockState());
                if (Math.abs(dx) == 2 || Math.abs(dz) == 2) {
                    for (int y = baseY + 10; y <= baseY + 12; y++) {
                        set(world, centerX + dx, y, centerZ + dz, Blocks.IRON_BARS.defaultBlockState());
                    }
                }
            }
        }
        set(world, centerX, baseY + 14, centerZ, Blocks.SEA_LANTERN.defaultBlockState());
    }

    private static void buildPath(ServerLevel world, int x, int startZ, int endZ) {
        int step = startZ <= endZ ? 1 : -1;
        for (int z = startZ; ; z += step) {
            for (int dx = -1; dx <= 1; dx++) {
                int y = surface(world, x + dx, z);
                set(world, x + dx, y, z, Blocks.DIRT_PATH.defaultBlockState());
            }
            if (z == endZ) {
                break;
            }
        }
    }

    private static void buildFence(ServerLevel world, int minX, int maxX, int minZ, int maxZ) {
        for (int x = minX; x <= maxX; x++) {
            if (x != 0) {
                set(world, x, surface(world, x, minZ), minZ, Blocks.BIRCH_FENCE.defaultBlockState());
            }
            set(world, x, surface(world, x, maxZ), maxZ, Blocks.BIRCH_FENCE.defaultBlockState());
        }
        for (int z = minZ + 1; z < maxZ; z++) {
            set(world, minX, surface(world, minX, z), z, Blocks.BIRCH_FENCE.defaultBlockState());
            set(world, maxX, surface(world, maxX, z), z, Blocks.BIRCH_FENCE.defaultBlockState());
        }
    }

    private static int surface(ServerLevel world, int x, int z) {
        return world.getHeightmapPos(Heightmap.Types.WORLD_SURFACE, new BlockPos(x, world.getMinY(), z)).getY() - 1;
    }

    private static void set(ServerLevel world, int x, int y, int z, BlockState state) {
        world.setBlockAndUpdate(new BlockPos(x, y, z), state);
    }
}
