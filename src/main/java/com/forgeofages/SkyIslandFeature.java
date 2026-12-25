package com.forgeofages;

import com.mojang.serialization.Codec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.worldgen.features.TreeFeatures;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.BiomeTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.entity.RandomizableContainerBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.ConfiguredFeature;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraftforge.registries.ForgeRegistries;

/** Летающий остров: линза с травой сверху и конусом камня снизу, деревья, озеро, сундук и небесная руда. */
public class SkyIslandFeature extends Feature<NoneFeatureConfiguration> {
    public SkyIslandFeature(Codec<NoneFeatureConfiguration> codec) { super(codec); }

    private static int hash(int x, int y, int z, long seed) {
        long h = x * 73856093L ^ y * 19349663L ^ z * 83492791L ^ seed;
        h ^= (h >>> 13); h *= 0x5bd1e995L; h ^= (h >>> 15);
        return (int) (h & 0x7fffffff);
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> ctx) {
        WorldGenLevel level = ctx.level();
        RandomSource rnd = ctx.random();
        BlockPos origin = ctx.origin();
        BlockPos o;
        boolean aligned = (origin.getX() & 15) == 0 && (origin.getZ() & 15) == 0 && origin.getY() == level.getMinBuildHeight();
        if (aligned) {
            int[] isl = SkyIslands.islandInChunk(level.getSeed(), new net.minecraft.world.level.ChunkPos(origin));
            if (isl == null) return false;
            o = new BlockPos(origin.getX() + 8, isl[2], origin.getZ() + 8);
        } else {
            o = origin;
        }
        int r = 7 + rnd.nextInt(8);           // радиус 7..14
        int y0 = o.getY();
        long seed = o.asLong();

        Holder<Biome> biome = level.getBiome(o);
        boolean desert = biome.is(Biomes.DESERT) || biome.is(BiomeTags.IS_BADLANDS);
        boolean cold = !desert && biome.value().getBaseTemperature() < 0.15F;
        BlockState topState = desert ? Blocks.SAND.defaultBlockState() : Blocks.GRASS_BLOCK.defaultBlockState();
        BlockState fillState = desert ? Blocks.SANDSTONE.defaultBlockState() : Blocks.DIRT.defaultBlockState();
        Block ore = ForgeRegistries.BLOCKS.getValue(new ResourceLocation(ForgeOfAges.ID, "sky_ore"));
        BlockState oreState = ore == null ? Blocks.STONE.defaultBlockState() : ore.defaultBlockState();

        // озеро: только на больших островах, в стороне от центра
        int pondR = r >= 12 ? 3 : (r >= 9 ? 2 : 0);
        double ang = rnd.nextDouble() * Math.PI * 2;
        int px = (int) Math.round(Math.cos(ang) * r * 0.45), pz = (int) Math.round(Math.sin(ang) * r * 0.45);

        for (int dx = -r; dx <= r; dx++) {
            for (int dz = -r; dz <= r; dz++) {
                double d = Math.sqrt(dx * dx + dz * dz);
                if (d > r) continue;
                double f = 1 - (d / r) * (d / r);
                int noise = hash(dx, 0, dz, seed) % 3 - 1;
                int depth = Math.max(1, (int) Math.round(f * r * 0.85) + (f > 0.2 ? noise : 0));
                double pd = Math.sqrt((dx - px) * (dx - px) + (dz - pz) * (dz - pz));
                boolean pondZone = pondR > 0 && pd <= pondR + 2;
                int topY = pondZone ? y0 + 1 : y0 + (int) Math.round(f * 2.2);
                for (int y = y0 - depth; y <= topY; y++) {
                    int below = topY - y;
                    BlockState s;
                    if (below == 0) s = pondZone && pd <= pondR ? Blocks.WATER.defaultBlockState() : topState;
                    else if (below <= 3) s = fillState;
                    else s = hash(dx, y, dz, seed) % 16 == 0 ? oreState : Blocks.STONE.defaultBlockState();
                    if (below == 1 && pondZone && pd <= pondR) s = desert ? Blocks.SAND.defaultBlockState() : Blocks.DIRT.defaultBlockState();
                    level.setBlock(new BlockPos(o.getX() + dx, y, o.getZ() + dz), s, 2);
                }
            }
        }

        // деревья
        if (!desert) {
            ResourceKey<ConfiguredFeature<?, ?>> key;
            if (cold) key = TreeFeatures.SPRUCE;
            else if (biome.is(BiomeTags.IS_JUNGLE)) key = TreeFeatures.JUNGLE_TREE_NO_VINE;
            else key = rnd.nextBoolean() ? TreeFeatures.OAK : TreeFeatures.BIRCH;
            int trees = r >= 12 ? 3 : 2;
            var reg = level.getLevel().registryAccess().registryOrThrow(Registries.CONFIGURED_FEATURE);
            for (int t = 0; t < trees; t++) {
                for (int attempt = 0; attempt < 8; attempt++) {
                    int dx = rnd.nextInt(2 * r - 5) - (r - 3), dz = rnd.nextInt(2 * r - 5) - (r - 3);
                    double d = Math.sqrt(dx * dx + dz * dz);
                    double pd = Math.sqrt((dx - px) * (dx - px) + (dz - pz) * (dz - pz));
                    if (d > r - 3 || d < 3 || (pondR > 0 && pd <= pondR + 3)) continue;
                    double f = 1 - (d / r) * (d / r);
                    BlockPos base = new BlockPos(o.getX() + dx, y0 + (int) Math.round(f * 2.2) + 1, o.getZ() + dz);
                    var holder = reg.getHolder(key);
                    if (holder.isPresent() && holder.get().value().place(level, ctx.chunkGenerator(), rnd, base)) break;
                }
            }
        }

        // сундук с наградой в центре
        BlockPos chest = new BlockPos(o.getX(), y0 + 3, o.getZ());
        for (int y = y0 + 4; y >= y0; y--) {
            BlockPos p = new BlockPos(o.getX(), y, o.getZ());
            if (!level.getBlockState(p).isAir() && level.getBlockState(p.above()).isAir()) { chest = p.above(); break; }
        }
        level.setBlock(chest, Blocks.CHEST.defaultBlockState().setValue(ChestBlock.FACING, Direction.Plane.HORIZONTAL.getRandomDirection(rnd)), 2);
        RandomizableContainerBlockEntity.setLootTable(level, rnd, chest, new ResourceLocation(ForgeOfAges.ID, "chests/sky_island"));

        // снег на холодных островах
        if (cold) {
            for (int dx = -r; dx <= r; dx++)
                for (int dz = -r; dz <= r; dz++) {
                    if (Math.sqrt(dx * dx + dz * dz) > r) continue;
                    for (int y = y0 + 4; y >= y0 - 1; y--) {
                        BlockPos p = new BlockPos(o.getX() + dx, y, o.getZ() + dz);
                        if (level.getBlockState(p).is(Blocks.GRASS_BLOCK) && level.getBlockState(p.above()).isAir()) {
                            level.setBlock(p.above(), Blocks.SNOW.defaultBlockState(), 2);
                            break;
                        }
                    }
                }
        }
        return true;
    }
}
