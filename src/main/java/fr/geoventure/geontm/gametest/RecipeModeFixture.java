package fr.geoventure.geontm.gametest;

import com.google.gson.JsonElement;
import fr.geoventure.geontm.config.GeneralConfig;
import fr.geoventure.geocore.data.DataFiles;
import fr.geoventure.geocore.world.RecipeTables;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import net.minecraft.core.HolderLookup;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.packs.resources.ResourceManager;

/** Installs synchronous recipe fixtures as a datapack load under the requested configuration would. */
final class RecipeModeFixture {
    private static ResourceManager source;
    private static Map<String, JsonElement> files;
    private static Set<String> removed;

    private RecipeModeFixture() {
    }

    static void under(GameTestHelper helper, boolean expensive, boolean mode528, Runnable body) {
        boolean oldExpensive = GeneralConfig.enableExpensiveMode;
        boolean old528 = GeneralConfig.enable528;
        var tables = GenericRecipeTableGameTests.tables().values();
        List<Runnable> restore = new ArrayList<>();
        for (var table : tables) restore.add(snapshot(table.table));
        try {
            GeneralConfig.enableExpensiveMode = expensive;
            GeneralConfig.enable528 = mode528;
            var resources = helper.getLevel().getServer().getResourceManager();
            if (resources != source) {
                files = DataFiles.read(DataFiles.recipeFolder(), resources);
                removed = new HashSet<>();
                for (var file : DataFiles.read(RecipeTables.REMOVALS, resources).values()) {
                    for (var id : file.getAsJsonObject().getAsJsonArray("recipes")) removed.add(id.getAsString());
                }
                source = resources;
            }
            for (var table : tables) install(table.table, files, removed, helper.getLevel().registryAccess());
            body.run();
        } finally {
            GeneralConfig.enableExpensiveMode = oldExpensive;
            GeneralConfig.enable528 = old528;
            for (var reset : restore) reset.run();
            for (var table : tables) table.registerRecipes();
        }
    }

    private static <T> Runnable snapshot(RecipeTables.Table<T> table) {
        var rows = List.copyOf(table.entries());
        return () -> table.replace(rows);
    }

    private static <T> void install(RecipeTables.Table<T> table, Map<String, JsonElement> files, Set<String> removed,
                                    HolderLookup.Provider registries) {
        List<RecipeTables.Entry<T>> rows = new ArrayList<>();
        for (var file : files.entrySet()) {
            var json = file.getValue().getAsJsonObject();
            if (!json.has("type") || !json.get("type").getAsString().equals(table.id()) || removed.contains(
                    file.getKey())) continue;
            List<String> flags = new ArrayList<>();
            var requires = json.get(RecipeTables.REQUIRES);
            if (requires != null) {
                if (requires.isJsonArray()) for (var flag : requires.getAsJsonArray()) flags.add(flag.getAsString());
                else flags.add(requires.getAsString());
            }
            if (RecipeTables.holds(flags, file.getKey()) && modsLoaded(json)) {
                rows.add(new RecipeTables.Entry<>(file.getKey(), table.fromJson(json, registries)));
            }
        }
        table.replace(rows);
    }

    /** The loader's own mod_loaded conditions (26.3's data adds them to rows naming an absent mod): as the recipe manager reads them. */
    private static boolean modsLoaded(com.google.gson.JsonObject json) {
        for (String key : new String[] {"neoforge:conditions", "forge:conditions", "conditions"}) {
            var list = json.get(key);
            if (list == null || !list.isJsonArray()) continue;
            for (var condition : list.getAsJsonArray()) {
                if (!condition.isJsonObject()) continue;
                var c = condition.getAsJsonObject();
                var type = c.get("type");
                var mod = c.get("modid");
                if (type != null && mod != null && type.getAsString().endsWith(":mod_loaded")
                        && !fr.geoventure.geocore.platform.Platform.isModLoaded(mod.getAsString())) return false;
            }
        }
        return true;
    }
}
