package fr.geoventure.geontm.gametest;

import net.minecraft.world.entity.EntityTypes;

import fr.geoventure.geontm.blocks.ModDecoContent;
import fr.geoventure.geontm.blocks.generic.DungeonSpawner.EnumSpawnerType;
import fr.geoventure.geontm.capability.GeoNtmLivingProps;
import fr.geoventure.geontm.inventory.fluid.Fluids;
import fr.geoventure.geontm.inventory.recipes.HydrotreatingRecipes;
import fr.geoventure.geontm.inventory.recipes.PedestalRecipes;
import fr.geoventure.geontm.inventory.recipes.PlasmaForgeRecipes;
import fr.geoventure.geontm.inventory.recipes.RockMillRecipes;
import fr.geoventure.geontm.inventory.recipes.SpaceAssemblerRecipes;
import fr.geoventure.geontm.inventory.recipes.loader.GenericRecipe;
import fr.geoventure.geontm.items.ModSingularityItems;
import fr.geoventure.geontm.items.ModTerrainItems;
import fr.geoventure.geontm.util.EnumUtil;
import fr.geoventure.geocore.Ids;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.entity.EntityType;

/** 1.7 X5894: singularity items and recipes, bog dirt and anthrax, the altar spawner and the red key pedestal recipe. */
public final class X5894ContentGameTests {

    private X5894ContentGameTests() {}

    public static void singularities(GameTestHelper helper) {
        for (String id : new String[] {"singularity", "singularity_counter_resonant", "singularity_super_heated", "black_hole",
                "plate_fuel_u233", "waste_plate_u233"}) {
            helper.assertFalse(BuiltInRegistries.ITEM.containsKey(Ids.of("geontm", id)), "1.7 removed geontm:" + id);
        }
        GenericRecipe space = SpaceAssemblerRecipes.INSTANCE.getRecipe("space.singularity");
        helper.assertTrue(space != null && space.outputItem[0].is(ModSingularityItems.singularity_standard.get()),
                "the 0G assembler turns the orbital assembly into a singularity container");
        GenericRecipe bhole = PlasmaForgeRecipes.INSTANCE.getRecipe("plsm.bhole");
        helper.assertTrue(bhole != null && bhole.outputItem[0].is(ModSingularityItems.singularity_bhole.get()),
                "the plasma forge turns a container into a black hole");
        helper.succeed();
    }

    public static void bogDirtAndAnthrax(GameTestHelper helper) {
        GenericRecipe swamp = RockMillRecipes.INSTANCE.getRecipe("rock.swamp");
        helper.assertTrue(swamp != null && swamp.inputItem[0].matchesRecipe(ModDecoContent.dirt_swamp.get().asItem().getDefaultInstance(), false),
                "the rock mill crushes bog dirt");

        helper.assertTrue(ModTerrainItems.bacteria_anthrax_inert.get() != null, "inert anthrax is registered");
        var pig = helper.spawn(EntityTypes.PIG, new BlockPos(1, 1, 1));
        pig.setHealth(5F);
        GeoNtmLivingProps.applyAnthrax(pig);
        pig.heal(4F);
        helper.runAfterDelay(2, () -> {
            helper.assertTrue(GeoNtmLivingProps.hasAnthrax(pig), "anthrax lasts 300 ticks");
            helper.assertTrue(pig.getHealth() <= 5F, "an infected entity cannot regenerate, health " + pig.getHealth());
            pig.discard();
            helper.succeed();
        });
    }

    public static void altarAndPedestal(GameTestHelper helper) {
        helper.assertTrue(EnumUtil.grabEnumSafely(EnumSpawnerType.class, 1) == EnumSpawnerType.ALTAR,
                "1.7 structure files store the altar spawner as type 1");
        helper.assertTrue(PedestalRecipes.recipes().stream().anyMatch(r -> r.output.equals("geontm:key_red")),
                "the red key is a pedestal recipe");
        HydrotreatingRecipes.HydrotreatingRecipe flue = HydrotreatingRecipes.getOutput(Fluids.FLUE);
        helper.assertTrue(flue != null && flue.out1().type == Fluids.CARBONDIOXIDE, "flue gas hydrotreats into CO2");
        helper.succeed();
    }
}
