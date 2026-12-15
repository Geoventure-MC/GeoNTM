package fr.geoventure.geontm.gametest;

import fr.geoventure.geontm.Constants;
import fr.geoventure.geocore.Ids;
import fr.geoventure.geocore.gametest.GameTests;
import fr.geoventure.geocore.world.Ingredients;
import fr.geoventure.geocore.world.Recipes;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

/**
 * GitHub issue 283: every 1.7 crafting recipe that names a {@code dyeX} ore name takes GEONTM's dyes (chemical dyes,
 * crayons, fluorite, tars, ...), not only the vanilla dye item.
 */
public final class Gh283GameTests {

    private Gh283GameTests() {}

    public static final GameTests.Suite TESTS = GameTests.suite(Constants.MOD_ID);
    public static final GameTests.Function CRAFTS =
            TESTS.function("gh283_ore_dye_recipes_take_geontm_dyes", 20, () -> Gh283GameTests::crafts);

    public static void init() {}

    /** Port colour name and 1.7's chemical dye / crayon suffix. */
    private static final String[][] COLOURS = {{"black", "black"}, {"blue", "blue"}, {"brown", "brown"},
            {"cyan", "cyan"}, {"gray", "gray"}, {"green", "green"}, {"light_blue", "lightblue"}, {"lime", "lime"},
            {"magenta", "magenta"}, {"orange", "orange"}, {"pink", "pink"}, {"purple", "purple"}, {"red", "red"},
            {"light_gray", "silver"}, {"white", "white"}, {"yellow", "yellow"}};

    public static void crafts(GameTestHelper helper) {
        ItemStack concrete = of("geontm:concrete_smooth");
        for (String[] c : COLOURS) {
            String out = c[0].equals("light_gray") ? "silver" : c[0];
            expect(helper, ring(helper, concrete, dye(c[1])), "geontm:concrete_" + out, 8, "concrete + " + c[1]);
        }
        for (String white : new String[] {"geontm:crayon_white", "geontm:fluorite", "geontm:oil_tar_paraffin", "minecraft:white_dye"}) {
            expect(helper, ring(helper, concrete, of(white)), "geontm:concrete_white", 8, "concrete + " + white);
        }
        String[][] ext = {{"bronze", "orange", "brown"}, {"hazard", "yellow", "black"}, {"indigo", "blue", "purple"},
                {"machine", "brown", "gray"}, {"machine_stripe", "brown", "black"}, {"pink", "pink", "red"},
                {"purple", "purple", "purple"}, {"sand", "yellow", "gray"}};
        for (String[] e : ext) {
            ItemStack a = of("geontm:crayon_" + e[1]), b = of("geontm:crayon_" + e[2]);
            expect(helper, craft(helper, concrete, concrete, concrete, a, null, b, concrete, concrete, concrete),
                    "geontm:concrete_ext_" + e[0], 6, "extended concrete " + e[0]);
        }
        ItemStack plate = of("geontm:platemetal_base");
        for (String[] c : COLOURS) {
            if (c[0].equals("brown") || c[0].equals("gray")) continue;
            expect(helper, ring(helper, plate, dye(c[1])), "geontm:platemetal_" + c[0], 8, "platemetal + " + c[1]);
        }
        for (String base : new String[] {"deco_pipe", "deco_pipe_rim", "deco_pipe_quad", "deco_pipe_framed"}) {
            expect(helper, ring(helper, of("geontm:" + base), of("geontm:cinnabar")), "geontm:" + base + "_red", 8, base + " red");
            expect(helper, ring(helper, of("geontm:" + base), dye("green")), "geontm:" + base + "_green", 8, base + " green");
            expect(helper, ring(helper, of("geontm:" + base + "_green"), of("geontm:crayon_green")), "geontm:" + base + "_marked",
                    8, base + " marked");
        }
        ItemStack torch = of("minecraft:redstone_torch"), circuit = of("geontm:circuit_basic");
        expect(helper, craft(helper, null, dye("green"), null, null, torch, null, null, circuit), "geontm:drone_waypoint", 4,
                "drone waypoint");
        expect(helper, craft(helper, null, of("geontm:powder_lapis"), null, null, torch, null, null, circuit),
                "geontm:drone_waypoint_request", 4, "request waypoint");
        ItemStack request = of("geontm:drone_waypoint_request"), crate = of("geontm:crate_steel");
        expect(helper, craft(helper, null, request, null, null, crate, null, null, of("geontm:sulfur")),
                "geontm:drone_crate_requester", 1, "requester crate");
        expect(helper, craft(helper, null, request, null, null, crate, null, null, of("geontm:powder_cadmium")),
                "geontm:drone_crate_provider", 1, "provider crate");
        ItemStack paper = of("minecraft:paper"), red = of("geontm:cinnabar"), coal = of("geontm:powder_coal");
        expect(helper, craft(helper, null, red, null, red, paper, red, null, red), "geontm:flame_opinion", 1, "flame opinion");
        expect(helper, craft(helper, null, coal, null, coal, paper, coal, null, coal), "geontm:flame_politics", 1,
                "flame politics");
        ItemStack sulfur = of("geontm:sulfur"), pink = dye("pink");
        expect(helper, craft(helper, null, sulfur, null, pink, paper, pink, null, sulfur), "geontm:flame_pony", 1, "flame pony");
        expect(helper, craft(helper, null, sulfur, null, sulfur, of("minecraft:stone"), sulfur, null, sulfur), "geontm:lemon",
                1, "lemon");
        ItemStack steel = tag(helper, "c:ingots/steel"), shell = tag(helper, "c:shells/steel"), tar = of("geontm:oil_tar_crude");
        expect(helper, craft(helper, steel, shell, steel, tar, shell, tar, steel, shell, steel), "geontm:machine_solar_boiler",
                1, "solar boiler");
        expect(helper, ring(helper, of("geontm:steel_scaffold_red"), of("geontm:oil_tar_coal")), "geontm:steel_scaffold", 8,
                "grey scaffold");
        ItemStack blue = of("geontm:crayon_blue"), euph = tag(helper, "c:ingots/euphemium"), yh = of("geontm:billet_yharonite");
        expect(helper, craft(helper, blue, yh, blue, euph, of("minecraft:clock"), euph, blue, yh, blue), "geontm:watch", 1,
                "watch");
        helper.succeed();
    }

    private static ItemStack dye(String suffix) {
        return of("geontm:chemical_dye_" + suffix);
    }

    private static Item item(String id) {
        return BuiltInRegistries.ITEM.getValue(Ids.parse(id));
    }

    private static ItemStack of(String id) {
        return new ItemStack(item(id));
    }

    private static ItemStack tag(GameTestHelper helper, String tag) {
        List<Item> items = Ingredients.tagItems(tag);
        helper.assertTrue(!items.isEmpty(), "tag " + tag + " is empty");
        return new ItemStack(items.get(0));
    }

    /** Eight of {@code outer} around {@code centre}. */
    private static ItemStack ring(GameTestHelper helper, ItemStack outer, ItemStack centre) {
        return craft(helper, outer, outer, outer, outer, centre, outer, outer, outer, outer);
    }

    private static ItemStack craft(GameTestHelper helper, ItemStack... stacks) {
        List<ItemStack> grid = new ArrayList<>();
        for (int i = 0; i < 9; i++) grid.add(i < stacks.length && stacks[i] != null ? stacks[i].copy() : ItemStack.EMPTY);
        return Recipes.craftingResult(helper.getLevel(), 3, 3, grid).orElse(ItemStack.EMPTY);
    }

    private static void expect(GameTestHelper helper, ItemStack result, String id, int count, String what) {
        helper.assertTrue(result.is(item(id)) && result.getCount() == count,
                what + ": expected " + count + "x " + id + ", got " + result);
    }
}
