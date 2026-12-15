package fr.geoventure.geontm.world.gen.nbt;

import com.mojang.serialization.MapCodec;
import fr.geoventure.geontm.blocks.network.BlockFluidDuct;
import fr.geoventure.geontm.inventory.fluid.Fluids;
import fr.geoventure.geontm.world.gen.NTMWorldGenerator;
import fr.geoventure.geocore.data.Tags;
import fr.geoventure.geocore.registry.BlockEntities;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructurePlaceSettings;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureProcessor;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureProcessorType;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate.StructureBlockInfo;

/** Converts a template duct's exact-fluid marker to the native block-entity payload before vanilla placement. */
public final class DuctFluidProcessor implements StructureProcessor {
    public static final String KEY = "geontm_duct_fluid";
    public static final DuctFluidProcessor INSTANCE = new DuctFluidProcessor();
    public static final MapCodec<DuctFluidProcessor> MAP_CODEC =
            MapCodec.unit(() -> INSTANCE);

    private DuctFluidProcessor() {}

    @Override public MapCodec<? extends StructureProcessor> codec() { return NTMWorldGenerator.DUCT_FLUID.get(); }

    @Override
    public List<StructureBlockInfo> finalizeProcessing(ServerLevelAccessor level, BlockPos position, BlockPos referencePos,
            List<StructureBlockInfo> original, List<StructureBlockInfo> processed, StructurePlaceSettings settings) {
        var result = new ArrayList<StructureBlockInfo>(processed.size());
        for (var info : processed) {
            var marker = info.nbt();
            if (marker == null || !Tags.contains(marker, KEY)) {
                result.add(info);
                continue;
            }
            if (!(info.state().getBlock() instanceof BlockFluidDuct)) {
                throw new IllegalStateException(KEY + " on " + info.state());
            }
            if (!Tags.keys(marker).equals(Set.of(KEY))) throw new IllegalStateException("Untranslated duct marker data " + marker);
            var name = Tags.getStringOr(marker, KEY, "");
            var fluid = Fluids.byRegistryNameExact(name);
            if (!fluid.getRegistryName().equals(name)) throw new IllegalStateException("Unregistered template duct fluid " + name);
            var entity = ((EntityBlock) info.state().getBlock()).newBlockEntity(info.pos(), info.state());
            var data = BlockEntities.saveWithoutMetadata(entity, level.registryAccess());
            data.putString("id", BuiltInRegistries.BLOCK_ENTITY_TYPE.getKey(entity.getType()).toString());
            Fluids.write(data, "type", fluid);
            result.add(new StructureBlockInfo(info.pos(), info.state(), data));
        }
        return result;
    }
}
