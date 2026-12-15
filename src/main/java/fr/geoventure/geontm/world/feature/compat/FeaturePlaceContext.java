package fr.geoventure.geontm.world.feature.compat;

import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.chunk.ChunkGenerator;

/** Le contexte de placement d'avant 26.3, reconstruit autour du {@code place(level, generator, random, origin)} de 26.3. */
public record FeaturePlaceContext<C>(WorldGenLevel level, ChunkGenerator chunkGenerator, RandomSource random,
                                     BlockPos origin, C config) {
}
