package fr.geoventure.geontm.portimport.source.modernized;

import fr.geoventure.geontm.portimport.steps.SavedDataStep;
import fr.geoventure.geontm.portimport.target.Continuum;
import fr.geoventure.geontm.portimport.toolkit.BlockTable;
import fr.geoventure.geontm.portimport.toolkit.IdTable;
import fr.geoventure.geontm.portimport.toolkit.TableChunks;
import fr.geoventure.geontm.portimport.toolkit.TableCtx;
import fr.geoventure.geontm.portimport.toolkit.TableSource;
import fr.geoventure.geontm.portimport.toolkit.Tables;
import java.io.IOException;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import org.jetbrains.annotations.Nullable;

/**
 * GEONTM's Nuclear Tech Modernized ({@code geontm_m}, 1.20.1 Forge, 0.2.0 and 0.2.1): blocks, items and entities through the
 * generated tables, machines through {@link Machines}, item data through {@link ModernizedStacks}, chunk and living
 * radiation, satellites. Multiblock cores take the facing their own cells show.
 */
public final class ModernizedSource extends TableSource {
    public static final String ID = "modernized";
    static final String RADIATION = "radiation";
    static final String SATELLITES = "satellites";
    static final String LOOT = "loot";
    static final IdTable EFFECTS = IdTable.load("/geontm_portimport/modernized/effects.tsv");
    static final IdTable LOOT_TABLES = IdTable.load("/geontm_portimport/modernized/loot_tables.tsv");

    public ModernizedSource() {
        super(ID, "GEONTM's Nuclear Tech Modernized", "Modernized", "geontm_m", List.of("geontm_m"), "/geontm_portimport/modernized");
    }

    @Override
    protected void configure(Tables tables) {
        tables.stackHook = ModernizedStacks.INSTANCE;
        // a Continuum multiblock core needs its cells placed, whatever the row says
        for (Map.Entry<String, List<BlockTable.Row>> e : tables.blocks.rows().entrySet()) {
            List<BlockTable.Row> rows = e.getValue();
            for (int i = 0; i < rows.size(); i++) {
                BlockTable.Row row = rows.get(i);
                if (row.action() == BlockTable.Action.MAP && Continuum.hasBlock(row.target()) && Continuum.isMultiblockCore(row.target()))
                    rows.set(i, new BlockTable.Row(row.portId(), row.match(), BlockTable.Action.CORE, row.target(), row.state()));
            }
        }
    }

    @Override
    protected List<String> dataPrefixes() {
        return List.of("geontm_modernized_");
    }

    @Override
    protected Map<String, SavedDataStep.Handler<TableCtx>> savedData() {
        return Map.of("geontm_modernized_satellites", ModernizedLive::satellites,
                // Continuum rebuilds its power graph from the cables it loads
                "geontm_modernized_energy_networks", (ctx, dim, folder, content) -> ctx.report.count("energy network files left to Continuum's graph"));
    }

    @Override
    protected TableChunks<TableCtx> chunks() {
        return new ModernizedChunks();
    }

    /** One port block entity as Continuum's block entity of the converted block {@code state} ({@code {Name, Properties}}); null parks it. */
    public static @Nullable CompoundTag blockEntity(TableCtx ctx, CompoundTag portBe, CompoundTag state, String where) {
        String type = Continuum.blockEntityType(state.getString("Name"), state.getCompound("Properties"));
        if (type == null) return null;
        BlockPos pos = new BlockPos(portBe.getInt("x"), portBe.getInt("y"), portBe.getInt("z"));
        return Machines.get(portBe.getString("id")).map((ModernizedCtx) ctx, portBe, type, Continuum.state(state), pos, where);
    }

    @Override
    public TableCtx context(Path world, @Nullable MinecraftServer server) throws IOException {
        return new ModernizedCtx(this, world, liveOrder(), tables(), server);
    }

    @Override
    protected List<String> liveKinds() {
        return List.of(RADIATION, SATELLITES, LOOT);
    }

    @Override
    protected void live(TableCtx ctx, ServerLevel level, String kind, CompoundTag record) {
        ModernizedLive.apply(ctx, level, kind, record);
    }

    @Override
    protected void player(TableCtx ctx, CompoundTag player, String where) {
        Living.player(ctx, player, where);
        super.player(ctx, player, where);
    }
}
