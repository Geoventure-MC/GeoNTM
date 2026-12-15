package fr.geoventure.geontm.world.gen;

import fr.geoventure.geontm.world.feature.compat.LegacyFeature;

import fr.geoventure.geontm.registration.Reg;
import fr.geoventure.geontm.Constants;
import fr.geoventure.geontm.world.feature.AustraliumFeature;
import fr.geoventure.geontm.world.feature.BedrockDepositFeature;
import fr.geoventure.geontm.world.feature.ColtanDepositFeature;
import fr.geoventure.geontm.world.feature.CrustColumnFeature;
import fr.geoventure.geontm.world.feature.DepthDepositFeature;
import fr.geoventure.geontm.world.feature.DungeonBlockFeature;
import fr.geoventure.geontm.world.feature.FallenMeteoriteFeature;
import fr.geoventure.geontm.world.feature.Geyser;
import fr.geoventure.geontm.world.feature.GlyphidHiveFeature;
import fr.geoventure.geontm.world.feature.ImpactAftermathFeature;
import fr.geoventure.geontm.world.feature.LegacyFlowerFeature;
import fr.geoventure.geontm.world.feature.LegacyOreFeature;
import fr.geoventure.geontm.world.feature.OreCaveFeature;
import fr.geoventure.geontm.world.feature.OreLayer3DFeature;
import fr.geoventure.geontm.world.feature.PinkTreeFeature;
import fr.geoventure.geontm.world.feature.SchistStratumFeature;
import fr.geoventure.geontm.world.gen.terrain.MapGenBedrockOil;
import fr.geoventure.geontm.world.gen.terrain.MapGenBubble;
import fr.geoventure.geontm.world.gen.terrain.MapGenCrater;
import fr.geoventure.geocore.registry.DeferredRegister;
import fr.geoventure.geocore.registry.RegistryObject;
import fr.geoventure.geocore.world.Placements;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.levelgen.feature.Feature;
import fr.geoventure.geontm.world.feature.compat.OreConfiguration;
import net.minecraft.world.level.levelgen.placement.PlacementModifier;
import com.mojang.serialization.MapCodec;
import fr.geoventure.geontm.world.feature.compat.FeatureConfiguration;
import java.util.function.Supplier;

/**
 * HBM's world-generation feature <i>types</i>. What is placed where, how often and at which step is data: the
 * configured/placed features and biome modifiers {@link ModBiomeModifiers} declares, so {@code /place feature geontm:<id>}
 * works for every one of them. A type exists here only where no vanilla feature type expresses the 1.7 generator
 * (each class says why); the keyhole stone uses vanilla's {@code replace_single_block}.
 */
public final class ModFeatures {

    private ModFeatures() {}

    public static final DeferredRegister<MapCodec<? extends Feature>> FEATURES =
            DeferredRegister.create(Registries.FEATURE_TYPE, Constants.MOD_ID);
    private static final Reg REG = Reg.of(FEATURES);

    /** 26.3 : le registre {@code feature_type} reçoit le codec du type ; {@link LegacyFeature.Entry#get()} rend le type. */
    private static <C extends FeatureConfiguration> LegacyFeature.Entry<C> type(String id, Supplier<? extends LegacyFeature<C>> factory) {
        LegacyFeature.Entry<C> entry = new LegacyFeature.Entry<>(factory);
        REG.register(Registries.FEATURE_TYPE, id, entry::codec);
        return entry;
    }

    // 1.7 GeoNtmWorldGen: ores

    /** One 1.7 {@code WorldGenMinable} vein; the count, gate and height band are placement. */
    public static final LegacyFeature.Entry<OreConfiguration> LEGACY_ORE =
            type("legacy_ore", () -> new LegacyOreFeature(OreConfiguration.CODEC));

    /** One 1.7 {@code DepthDeposit} sphere. */
    public static final LegacyFeature.Entry<DepthDepositFeature.Config> DEPTH_DEPOSIT =
            type("depth_deposit", () -> new DepthDepositFeature(DepthDepositFeature.Config.CODEC));

    public static final LegacyFeature.Entry<BedrockDepositFeature.Overworld.Config> BEDROCK_ORE =
            type("bedrock_ore", BedrockDepositFeature.Overworld::new);

    public static final LegacyFeature.Entry<BedrockDepositFeature.Nether.Config> BEDROCK_ORE_NETHER =
            type("bedrock_ore_nether", BedrockDepositFeature.Nether::new);

    public static final LegacyFeature.Entry<ColtanDepositFeature.Config> COLTAN_DEPOSIT =
            type("coltan_deposit", () -> new ColtanDepositFeature(ColtanDepositFeature.Config.CODEC));

    public static final LegacyFeature.Entry<AustraliumFeature.Config> AUSTRALIUM =
            type("australium", () -> new AustraliumFeature(AustraliumFeature.Config.CODEC));

    /** The nether's smoldering-netherrack and geyser column passes. */
    public static final LegacyFeature.Entry<CrustColumnFeature.Config> CRUST_COLUMN =
            type("crust_column", () -> new CrustColumnFeature(CrustColumnFeature.Config.CODEC));

    // 1.7 GeoNtmWorldGen: surface

    public static final LegacyFeature.Entry<LegacyFlowerFeature.Config> LEGACY_FLOWERS =
            type("legacy_flowers", () -> new LegacyFlowerFeature(LegacyFlowerFeature.Config.CODEC));

    public static final LegacyFeature.Entry<Geyser.Config> GEYSER_CHLORINE =
            type("geyser_chlorine", () -> new Geyser(Geyser.Config.CODEC));

    public static final LegacyFeature.Entry<FallenMeteoriteFeature.Config> FALLEN_METEORITE =
            type("fallen_meteorite", () -> new FallenMeteoriteFeature(FallenMeteoriteFeature.Config.CODEC));

    /** 1.7 ModEventHandlerImpact's worldgen half: impact dirt and denied decorations after Tom's impact. */
    public static final LegacyFeature.Entry<ImpactAftermathFeature.Config> IMPACT_AFTERMATH =
            type("impact_aftermath", () -> new ImpactAftermathFeature(ImpactAftermathFeature.Config.CODEC));

    public static final LegacyFeature.Entry<PinkTreeFeature.Config> PINK_TREE =
            type("pink_tree", () -> new PinkTreeFeature(PinkTreeFeature.Config.CODEC));

    public static final LegacyFeature.Entry<GlyphidHiveFeature.Config> GLYPHID_HIVE =
            type("glyphid_hive", () -> new GlyphidHiveFeature(GlyphidHiveFeature.Config.CODEC));

    // 1.7 GeoNtmWorld: chain-loaded terrain (MapGen)

    public static final LegacyFeature.Entry<MapGenBubble.Config> OIL_BUBBLE =
            type("oil_bubble", () -> new MapGenBubble(MapGenBubble.OIL_CODEC));

    public static final LegacyFeature.Entry<MapGenBubble.Config> OIL_SAND_BUBBLE =
            type("oil_sand_bubble", () -> new MapGenBubble(MapGenBubble.OIL_SAND_CODEC));

    public static final LegacyFeature.Entry<MapGenBedrockOil.Config> BEDROCK_OIL =
            type("bedrock_oil", () -> new MapGenBedrockOil(MapGenBedrockOil.Config.CODEC));

    public static final LegacyFeature.Entry<MapGenCrater.Config> SELLAFIELD_CRATER =
            type("sellafield_crater", () -> new MapGenCrater(MapGenCrater.Config.CODEC));

    // 1.7 noise features (DecorateBiomeEvent)

    /**
     * The gneiss band. Injected at {@code LOCAL_MODIFICATIONS}, i.e. <b>before</b> the ore veins at
     * {@code UNDERGROUND_ORES}, the gneiss veins target {@code stone_gneiss} exactly and find nothing if the band is
     * not down yet. 1.7 ran the noise features during biome decoration and {@code GeoNtmWorldGen} after it.
     */
    public static final LegacyFeature.Entry<SchistStratumFeature.Config> SCHIST_STRATUM =
            type("schist_stratum", () -> new SchistStratumFeature(SchistStratumFeature.Config.CODEC));

    /** The sulfur and asbestos cave-wall strata (the old {@code OreCave} pair). */
    public static final LegacyFeature.Entry<OreCaveFeature.Config> ORE_CAVES =
            type("ore_caves", () -> new OreCaveFeature(OreCaveFeature.Config.CODEC));

    /** The hematite / bauxite / malachite 3D-noise layers (the old {@code OreLayer3D} trio). */
    public static final LegacyFeature.Entry<OreLayer3DFeature.Config> ORE_LAYERS =
            type("ore_layers", () -> new OreLayer3DFeature(OreLayer3DFeature.Config.CODEC));

    // 1.7 GeoNtmWorldGen.generateSurface: scattered dungeon blocks

    public static final LegacyFeature.Entry<DungeonBlockFeature.LockedSafe.Config> LOCKED_SAFE =
            type("locked_safe", () -> new DungeonBlockFeature.LockedSafe(WorldgenKeys.VAULTS, WorldgenKeys.VAULT));
    public static final LegacyFeature.Entry<DungeonBlockFeature.Landmine.Config> LANDMINE_AP =
            type("landmine_ap", () -> new DungeonBlockFeature.Landmine(DungeonBlockFeature.Landmine.AP_CODEC,
                    WorldgenKeys.MINES, WorldgenKeys.LANDMINE));
    public static final LegacyFeature.Entry<DungeonBlockFeature.Landmine.Config> LANDMINE_HE =
            type("landmine_he", () -> new DungeonBlockFeature.Landmine(DungeonBlockFeature.Landmine.HE_CODEC, WorldgenKeys.BOSNIA));
    public static final LegacyFeature.Entry<DungeonBlockFeature.BrokenLantern.Config> BROKEN_LANTERN =
            type("broken_lantern", () -> new DungeonBlockFeature.BrokenLantern(WorldgenKeys.LANTERN));
    public static final LegacyFeature.Entry<DungeonBlockFeature.LandedCapsule.Config> LANDED_CAPSULE =
            type("landed_capsule", () -> new DungeonBlockFeature.LandedCapsule(WorldgenKeys.CAPSULE));
    public static final LegacyFeature.Entry<DungeonBlockFeature.Broadcaster.Config> CORRUPTED_BROADCASTER =
            type("corrupted_broadcaster", () -> new DungeonBlockFeature.Broadcaster(WorldgenKeys.BROADCASTER));
    public static final LegacyFeature.Entry<DungeonBlockFeature.BlueprintChest.Config> BLUEPRINT_CHEST =
            type("blueprint_chest", DungeonBlockFeature.BlueprintChest::new);

    // geontm.cfg values in the placed features

    public static final DeferredRegister<MapCodec<? extends PlacementModifier>> PLACEMENT_TYPES =
            DeferredRegister.create(Registries.PLACEMENT_MODIFIER_TYPE, Constants.MOD_ID);

    /** {@code geontm:config}: reads an {@code geontm.cfg} count, chance or switch when the chunk generates. */
    public static final RegistryObject<MapCodec<ConfigPlacement>> CONFIG_PLACEMENT =
            Reg.of(PLACEMENT_TYPES).register(Registries.PLACEMENT_MODIFIER_TYPE, "config",
                    () -> Placements.type(ConfigPlacement.CODEC));

    static {
        ConfigPlacement.TYPE = CONFIG_PLACEMENT::get;
    }

    public static void init() {}
}
