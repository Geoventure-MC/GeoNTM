package fr.geoventure.geontm.world.feature.compat;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.LevelWriter;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.feature.Feature;

import java.util.function.Supplier;

/**
 * Un type de feature à configuration séparée, comme avant 26.3. Le registre {@code feature_type} de 26.3 reçoit
 * {@link #typeCodec()} : il lit les champs de la configuration à plat à côté de {@code type} et produit un
 * {@link Configured}, la feature 26.3 qui délègue à {@link #place(FeaturePlaceContext)}.
 */
public abstract class LegacyFeature<C extends FeatureConfiguration> {

    private final Codec<C> configCodec;
    private MapCodec<Configured<C>> typeCodec;

    protected LegacyFeature(Codec<C> configCodec) {
        this.configCodec = configCodec;
    }

    public abstract boolean place(FeaturePlaceContext<C> context);

    public final boolean place(C config, WorldGenLevel level, ChunkGenerator generator, RandomSource random, BlockPos origin) {
        return place(new FeaturePlaceContext<>(level, generator, random, origin, config));
    }

    public Codec<C> configCodec() {
        return configCodec;
    }

    /** La feature 26.3 de cette configuration. */
    public Configured<C> configured(C config) {
        return new Configured<>(this, config);
    }

    public synchronized MapCodec<Configured<C>> typeCodec() {
        if (typeCodec == null) {
            typeCodec = MapCodec.assumeMapUnsafe(configCodec).xmap(c -> new Configured<>(this, c), Configured::config);
        }
        return typeCodec;
    }

    protected void setBlock(LevelWriter level, BlockPos pos, BlockState state) {
        level.setBlock(pos, state, 3);
    }

    /** La feature 26.3 : un type {@link LegacyFeature} et sa configuration. */
    public record Configured<C extends FeatureConfiguration>(LegacyFeature<C> type, C config) implements Feature {
        @Override
        public MapCodec<Configured<C>> codec() {
            return type.typeCodec();
        }

        @Override
        public boolean place(WorldGenLevel level, ChunkGenerator chunkGenerator, RandomSource random, BlockPos origin) {
            return type.place(new FeaturePlaceContext<>(level, chunkGenerator, random, origin, config));
        }
    }

    /** Poignée d'un type enregistré : {@link #get()} rend le type, mémorisé au premier appel. */
    public static final class Entry<C extends FeatureConfiguration> implements Supplier<LegacyFeature<C>> {
        private final Supplier<? extends LegacyFeature<C>> factory;
        private LegacyFeature<C> value;

        public Entry(Supplier<? extends LegacyFeature<C>> factory) {
            this.factory = factory;
        }

        @Override
        public synchronized LegacyFeature<C> get() {
            if (value == null) value = factory.get();
            return value;
        }

        public MapCodec<? extends Feature> codec() {
            return get().typeCodec();
        }
    }
}
