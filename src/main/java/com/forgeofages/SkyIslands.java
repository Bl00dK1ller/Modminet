package com.forgeofages;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.ChunkPos;
import java.util.Random;

/** Положение островов считается по формуле от зерна мира, поэтому компас может их находить. */
public final class SkyIslands {
    public static final int CELL = 22; // одна ячейка 22x22 чанка, в 80% ячеек есть остров

    private SkyIslands() {}

    /** Возвращает {чанкX, чанкZ, высота} острова в ячейке или null. */
    public static int[] island(long seed, int cellX, int cellZ) {
        Random r = new Random(seed ^ (cellX * 341873128712L) ^ (cellZ * 132897987541L) ^ 0x5DEECE66DL);
        r.nextInt();
        if (r.nextInt(100) >= 80) return null;
        int ox = 1 + r.nextInt(CELL - 2), oz = 1 + r.nextInt(CELL - 2);
        int y = 140 + r.nextInt(61);
        return new int[]{cellX * CELL + ox, cellZ * CELL + oz, y};
    }

    public static int[] islandInChunk(long seed, ChunkPos cp) {
        int[] i = island(seed, Math.floorDiv(cp.x, CELL), Math.floorDiv(cp.z, CELL));
        return i != null && i[0] == cp.x && i[1] == cp.z ? i : null;
    }

    public static BlockPos nearest(long seed, BlockPos from) {
        int cx = Math.floorDiv(from.getX() >> 4, CELL), cz = Math.floorDiv(from.getZ() >> 4, CELL);
        double best = Double.MAX_VALUE;
        BlockPos result = null;
        for (int dx = -5; dx <= 5; dx++)
            for (int dz = -5; dz <= 5; dz++) {
                int[] i = island(seed, cx + dx, cz + dz);
                if (i == null) continue;
                double x = i[0] * 16 + 8, z = i[1] * 16 + 8;
                double d = (x - from.getX()) * (x - from.getX()) + (z - from.getZ()) * (z - from.getZ());
                if (d < best) { best = d; result = new BlockPos((int) x, i[2], (int) z); }
            }
        return result;
    }
}
