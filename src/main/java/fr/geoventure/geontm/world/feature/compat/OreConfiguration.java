package fr.geoventure.geontm.world.feature.compat;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.structure.templatesystem.RuleTest;

import java.util.List;

/** La configuration {@code ore} d'avant 26.3 (cibles, taille, rejet à l'air), même JSON, pour {@code geontm:legacy_ore}. */
public class OreConfiguration implements FeatureConfiguration {
    public static final Codec<OreConfiguration> CODEC = RecordCodecBuilder.create(i -> i.group(
            Codec.list(TargetBlockState.CODEC).fieldOf("targets").forGetter(c -> c.targetStates),
            Codec.intRange(0, 64).fieldOf("size").forGetter(c -> c.size),
            Codec.floatRange(0.0F, 1.0F).fieldOf("discard_chance_on_air_exposure").forGetter(c -> c.discardChanceOnAirExposure)
    ).apply(i, OreConfiguration::new));

    public final List<TargetBlockState> targetStates;
    public final int size;
    public final float discardChanceOnAirExposure;

    public OreConfiguration(List<TargetBlockState> targetStates, int size, float discardChanceOnAirExposure) {
        this.targetStates = targetStates;
        this.size = size;
        this.discardChanceOnAirExposure = discardChanceOnAirExposure;
    }

    public OreConfiguration(List<TargetBlockState> targetStates, int size) {
        this(targetStates, size, 0.0F);
    }

    public OreConfiguration(RuleTest target, BlockState state, int size) {
        this(List.of(new TargetBlockState(target, state)), size, 0.0F);
    }

    public static TargetBlockState target(RuleTest target, BlockState state) {
        return new TargetBlockState(target, state);
    }

    public static class TargetBlockState {
        public static final Codec<TargetBlockState> CODEC = RecordCodecBuilder.create(i -> i.group(
                RuleTest.CODEC.fieldOf("target").forGetter(t -> t.target),
                BlockState.CODEC.fieldOf("state").forGetter(t -> t.state)
        ).apply(i, TargetBlockState::new));

        public final RuleTest target;
        public final BlockState state;

        TargetBlockState(RuleTest target, BlockState state) {
            this.target = target;
            this.state = state;
        }
    }
}
