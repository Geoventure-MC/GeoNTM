package fr.geoventure.geontm.world.gen;

import fr.geoventure.geontm.Constants;
import fr.geoventure.geontm.config.DungeonConfig;
import fr.geoventure.geontm.registration.Reg;
import fr.geoventure.geontm.world.feature.DungeonBlockFeature;
import fr.geoventure.geontm.world.feature.FallenMeteoriteFeature;
import fr.geoventure.geontm.world.feature.GlyphidHiveFeature;
import fr.geoventure.geontm.world.gen.LegacyDungeonBlocks.Blocks;
import fr.geoventure.geontm.world.gen.component.LegacyBlock;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import fr.geoventure.geocore.Ids;
import fr.geoventure.geocore.data.Tags;
import fr.geoventure.geocore.registry.RegistryObject;
import fr.geoventure.geocore.world.RegistryLookups;
import fr.geoventure.geocore.world.Structures;
import net.minecraft.core.BlockPos;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceKey;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.StructureManager;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.feature.Feature;
import fr.geoventure.geontm.world.feature.compat.LegacyFeature;
import fr.geoventure.geontm.world.feature.compat.FeatureConfiguration;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructurePiece;
import net.minecraft.world.level.levelgen.structure.StructureType;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePieceSerializationContext;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePieceType;

import java.util.Optional;

/**
 * The small things of 1.7 {@code GeoNtmWorldGen.generateSurface} a player hunts for, as structures so {@code /locate} finds
 * them: one {@code geontm:scattered} structure per feature ({@code feature} = the configured feature that builds it), placed
 * by {@code geontm:config_spread} at 1.7's rate. A column that fails the feature's 1.7 test on the noise terrain is no site.
 * The feature runs at the piece's column once the chunk decorates, on the real terrain, so {@code /locate} can name a site
 * it then declines (a column under a tree). The placed feature stays for worlds with Generate Structures off.
 */
public class ScatteredStructure extends Structure {

    public static final MapCodec<ScatteredStructure> CODEC = RecordCodecBuilder.mapCodec(i -> i.group(
            settingsCodec(i),
            Codec.STRING.fieldOf("feature").forGetter(s -> s.feature)
    ).apply(i, ScatteredStructure::new));

    protected static final Reg REG = Reg.of(LegacyDungeonStructure.STRUCTURE_TYPES, LegacyDungeonStructure.STRUCTURE_PIECES);

    public static final RegistryObject<StructureType<ScatteredStructure>> TYPE =
            REG.register(Registries.STRUCTURE_TYPE, "scattered", () -> Structures.type(CODEC));
    public static final RegistryObject<StructurePieceType> PIECE =
            REG.register(Registries.STRUCTURE_PIECE, "scattered_piece", () -> (StructurePieceType) Piece::new);

    public static void init() {}

    protected final String feature;

    public ScatteredStructure(StructureSettings settings, String feature) {
        super(settings);
        this.feature = feature;
    }

    @Override
    public StructureType<?> type() {
        return TYPE.get();
    }

    @Override
    protected Optional<GenerationStub> findGenerationPoint(GenerationContext context) {
        LegacyDungeonWorld.Terrain terrain = LegacyDungeonWorld.terrain(context.chunkGenerator(), context.randomState(), context.heightAccessor());
        return site(context.registryAccess(), context.random(), context.chunkPos(), terrain).filter(Site::buildable).map(site -> {
            BoundingBox box = new BoundingBox(site.x(), context.heightAccessor().getMinY(), site.z(), site.x(), context.heightAccessor().getMaxY(), site.z());
            return new GenerationStub(new BlockPos(site.x(), site.y(), site.z()), builder -> builder.addPiece(new Piece(feature, site.x(), site.z(), site.seed(), box)));
        });
    }

    /** The column chunk {@code chunk} offers, with the feature's random; empty when the config or the chest's roll says none. */
    public Optional<Site> site(RegistryAccess registries, RandomSource rand, ChunkPos chunk, LegacyDungeonWorld.Terrain terrain) {
        if (ConfigSpreadPlacement.dungeonChance(feature) <= 0) return Optional.empty();
        FeatureConfiguration config = configured(registries, feature).config();
        boolean chest = config instanceof DungeonBlockFeature.BlueprintChest.Config;
        // 1.7 ran the meteorite and the chest outside its enableDungeons block
        if (DungeonConfig.enableDungeons == 0 && !chest && !feature.equals(LegacyDungeonDeclarations.METEORITE)) return Optional.empty();

        int i = chunk.getMinBlockX();
        int j = chunk.getMinBlockZ();
        if (config instanceof DungeonBlockFeature.BlueprintChest.Config c && !DungeonBlockFeature.BlueprintChest.passes(c, i, j, rand)) return Optional.empty();
        int x = chest ? i + 8 : i + rand.nextInt(16);
        int z = chest ? j + 8 : j + rand.nextInt(16);
        long seed = rand.nextLong();
        int y = terrain.height(x, z);
        return Optional.of(new Site(x, y, z, seed, buildable(config, terrain, x, y, z, seed)));
    }

    /** The column test of the feature's 1.7 branch, on noise terrain where stone stands for any solid; {@code y} is 1.7's {@code getHeightValue}. */
    public static boolean buildable(FeatureConfiguration config, LegacyDungeonWorld.Terrain terrain, int x, int y, int z, long seed) {
        if (config instanceof DungeonBlockFeature.BlueprintChest.Config) return true;
        if (config instanceof DungeonBlockFeature.LandedCapsule.Config c) return terrain.block(x, y - c.depth() + 1, z) == Blocks.stone;
        if (config instanceof GlyphidHiveFeature.Config c) {
            for (int k = c.scanUp(); k >= -c.scanDown(); k--) if (terrain.block(x, y + k - 1, z) == Blocks.stone) return true;
            return false;
        }
        if (config instanceof FallenMeteoriteFeature.Config c) {
            // the same first draw the feature makes from this seed
            LegacyBlock floor = terrain.block(x, y - RandomSource.create(seed).nextInt(c.maxSink()) - 2, z);
            return floor != Blocks.air && floor != Blocks.water && floor != Blocks.lava;
        }
        return terrain.block(x, y - 1, z) == Blocks.stone;
    }

    /** 26.3 : le registre {@code worldgen/feature} porte directement la feature configurée (ici un {@link LegacyFeature.Configured}). */
    protected static LegacyFeature.Configured<?> configured(RegistryAccess registries, String feature) {
        ResourceKey<Feature> key = ResourceKey.create(Registries.FEATURE, Ids.of(Constants.MOD_ID, feature));
        return (LegacyFeature.Configured<?>) RegistryLookups.holder(registries, Registries.FEATURE, key).value();
    }

    /** A chunk's column and whether the feature can stand on it. */
    public record Site(int x, int y, int z, long seed, boolean buildable) {}

    /** One site: the feature, its column and its random. */
    public static class Piece extends StructurePiece {

        protected final String feature;
        protected final int x, z;
        protected final long seed;

        Piece(String feature, int x, int z, long seed, BoundingBox box) {
            super(PIECE.get(), 0, box);
            this.feature = feature;
            this.x = x;
            this.z = z;
            this.seed = seed;
        }

        public Piece(StructurePieceSerializationContext context, CompoundTag tag) {
            super(PIECE.get(), tag);
            this.feature = Tags.getStringOr(tag, "feature", LegacyDungeonDeclarations.LOCKED_SAFE);
            this.x = Tags.getIntOr(tag, "sx", 0);
            this.z = Tags.getIntOr(tag, "sz", 0);
            this.seed = Tags.getLongOr(tag, "seed", 0L);
        }

        @Override
        protected void addAdditionalSaveData(StructurePieceSerializationContext context, CompoundTag tag) {
            tag.putString("feature", feature);
            tag.putInt("sx", x);
            tag.putInt("sz", z);
            tag.putLong("seed", seed);
        }

        @Override
        public void postProcess(WorldGenLevel level, StructureManager structureManager, ChunkGenerator generator, RandomSource random,
                                BoundingBox chunkBox, ChunkPos chunkPos, BlockPos pivot) {
            LegacyFeature.Configured<?> configured = configured(level.registryAccess(), feature);
            RandomSource rand = RandomSource.create(seed);
            if (configured.type() instanceof DungeonBlockFeature.BlueprintChest chest) {
                // the placement and the site already passed 1.7's grid test and roll
                chest.build((DungeonBlockFeature.BlueprintChest.Config) configured.config(), level, rand, x, z);
            } else {
                configured.place(level, generator, rand, new BlockPos(x, level.getHeight(Heightmap.Types.MOTION_BLOCKING, x, z), z));
            }
        }
    }
}
