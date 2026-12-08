package fr.geoventure.geontm.gametest;

import fr.geoventure.geontm.inventory.RecipesCommon;
import fr.geoventure.geontm.inventory.fluid.Fluids;
import fr.geoventure.geontm.inventory.recipes.PyroOvenRecipes;
import fr.geoventure.geontm.inventory.recipes.SILEXRecipes;
import fr.geoventure.geontm.items.ItemEnums.EnumAshType;
import fr.geoventure.geontm.items.ItemEnums.EnumPartType;
import fr.geoventure.geontm.items.ModBatteryItems;
import fr.geoventure.geontm.items.ModIngredientItems;
import fr.geoventure.geontm.items.ModItems;
import fr.geoventure.geontm.items.machine.ItemBatteryPack;
import fr.geoventure.geontm.items.machine.ItemFluidIcon;
import fr.geoventure.geocore.Ids;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

/** Registry, state, tag, and deferred-recipe contracts for the ingredient items. */
public final class IngredientGameTests {

    private IngredientGameTests() {}

    public static void registry(GameTestHelper helper) {
        for (EnumPartType type : EnumPartType.VALUES) {
            assertId(helper, ModIngredientItems.part(type), "part_generic_" + type.name().toLowerCase());
        }
        for (EnumAshType type : EnumAshType.VALUES) {
            assertId(helper, ModIngredientItems.ash(type), "powder_ash_" + type.name().toLowerCase());
        }
        helper.succeed();
    }

    public static void tagsAndRecipes(GameTestHelper helper) {
        assertTag(helper, ModItems.sulfur.get(), "dusts/sulfur");
        assertTag(helper, ModItems.fluorite.get(), "dusts/fluorite");
        assertTag(helper, ModItems.niter.get(), "dusts/niter");
        assertTag(helper, ModItems.lithium.get(), "ingots/lithium");
        assertTag(helper, ModIngredientItems.ash(EnumAshType.SOOT), "dusts/ash");

        SILEXRecipes.register();
        SILEXRecipes.SILEXRecipe fullerene = SILEXRecipes.getOutput(ItemFluidIcon.make(Fluids.FULLERENE));
        helper.assertTrue(fullerene != null && fullerene.outputs.size() == 1
                        && fullerene.outputs.get(0).stack().is(ModIngredientItems.ash(EnumAshType.FULLERENE))
                        && fullerene.outputs.get(0).weight() == 1,
                "FULLERENE SILEX must produce one Fullerene ash output");

        boolean soot = false;
        for (PyroOvenRecipes.PyroOvenRecipe recipe : PyroOvenRecipes.getAll()) {
            if (recipe.outputItem != null && recipe.outputItem.is(ModIngredientItems.ash(EnumAshType.SOOT))) {
                soot = recipe.duration == 40 && recipe.inputItem instanceof RecipesCommon.TagStack tag
                        && tag.tag.equals(PyroOvenRecipes.TARS);
            }
        }
        helper.assertTrue(soot, "ANY_TAR pyrolysis must produce soot through the c:tars tag");

        ItemBatteryPack lithium = ModBatteryItems.PACKS.get(ItemBatteryPack.EnumBatteryPack.BATTERY_LITHIUM).get();
        ItemStack battery = new ItemStack(lithium);
        helper.assertTrue(lithium.getMaxCharge(battery) == 180_000_000L
                        && lithium.getChargeRate(battery) == 100_000L
                        && lithium.getDischargeRate(battery) == 10_000L,
                "Lithium battery capacity and rates must remain 1.12.2-compatible");
        helper.succeed();
    }

    private static void assertId(GameTestHelper helper, Item item, String path) {
        ResourceLocation expected = Ids.of("geontm", path);
        helper.assertTrue(expected.equals(BuiltInRegistries.ITEM.getKey(item)),
                "Expected item id " + expected + ", got "
                        + BuiltInRegistries.ITEM.getKey(item));
    }

    private static void assertTag(GameTestHelper helper, Item item, String path) {
        TagKey<Item> tag = TagKey.create(Registries.ITEM, Ids.of("c", path));
        helper.assertTrue(new ItemStack(item).is(tag), "Item is missing c:" + path + " membership");
    }
}
