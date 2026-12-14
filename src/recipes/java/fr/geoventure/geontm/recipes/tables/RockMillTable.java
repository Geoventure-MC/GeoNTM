package fr.geoventure.geontm.recipes.tables;

import static fr.geoventure.geontm.inventory.OreDictManager.*;

import fr.geoventure.geontm.blocks.ModBlocks;
import fr.geoventure.geontm.blocks.ModDecoContent;
import fr.geoventure.geontm.blocks.ModFallingBlocks;
import fr.geoventure.geontm.blocks.ModOreBlocks;
import fr.geoventure.geontm.inventory.RecipesCommon.ComparableStack;
import fr.geoventure.geontm.inventory.RecipesCommon.TagStack;
import fr.geoventure.geontm.inventory.fluid.FluidStack;
import fr.geoventure.geontm.inventory.fluid.Fluids;
import fr.geoventure.geontm.inventory.recipes.RockMillRecipes;
import fr.geoventure.geontm.inventory.recipes.loader.GenericRecipe;
import fr.geoventure.geontm.inventory.recipes.loader.GenericRecipe.OutputChoice;
import fr.geoventure.geontm.inventory.recipes.loader.GenericTableSource;
import fr.geoventure.geontm.items.ItemEnums.EnumAshType;
import fr.geoventure.geontm.items.ModFuelItems;
import fr.geoventure.geontm.items.ModIngredientItems;
import fr.geoventure.geontm.items.ModFinalConsumableItems;
import fr.geoventure.geontm.items.ModItems;
import fr.geoventure.geontm.items.ModTerrainItems;
import fr.geoventure.geocore.Ids;
import net.minecraft.core.registries.Registries;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

/** 1.7 {@code RockMillRecipes.registerDefaults}. */
public final class RockMillTable extends GenericTableSource<GenericRecipe> {

    private static final TagKey<Item> KEY_COBBLESTONE = TagKey.create(Registries.ITEM, Ids.of("c", "cobblestones"));
    private static final TagKey<Item> KEY_SAND = TagKey.create(Registries.ITEM, Ids.of("c", "sands"));

    public RockMillTable() {
        super(RockMillRecipes.INSTANCE);
    }

    /** The cobble and sand rows name their icon: 1.7's first "cobblestone" and "sand" entries are the vanilla blocks, the tags' are not. */
    @Override
    protected void registerDefaults() {

        int consumption = 25;
        int duraShort = 100;
        int duraLong = 200;

        String groupCrush = "autoswitch.crushing";

        this.register(new GenericRecipe("rock.cobble").setup(duraShort, consumption).setNameWrapper("rock.crushing")
                .inputItems(new TagStack(KEY_COBBLESTONE))
                .inputFluids(new FluidStack(Fluids.WATER, 250))
                .outputFluids(new FluidStack(Fluids.COLLOID, 250))
                .outputChoices(
                        new OutputChoice(new ItemStack(Items.GRAVEL), 95),
                        new OutputChoice(new ItemStack(ModItems.powder_quartz.get()), 5)
                ).setIcon(new ItemStack(Items.COBBLESTONE)).setGroup(groupCrush, this));

        this.register(new GenericRecipe("rock.gravel").setup(duraShort, consumption).setNameWrapper("rock.crushing")
                .inputItems(new ComparableStack(Items.GRAVEL))
                .inputFluids(new FluidStack(Fluids.WATER, 250))
                .outputFluids(new FluidStack(Fluids.COLLOID, 250))
                .outputChoices(
                        new OutputChoice(new ItemStack(Items.SAND), 75),
                        new OutputChoice(new ItemStack(Items.FLINT), 20),
                        new OutputChoice(new ItemStack(ModItems.powder_boron.get()), 5)
                ).setIconToFirstIngredient().setGroup(groupCrush, this));

        this.register(new GenericRecipe("rock.sand").setup(duraShort, consumption).setNameWrapper("rock.crushing")
                .inputItems(new TagStack(KEY_SAND))
                .inputFluids(new FluidStack(Fluids.WATER, 250))
                .outputFluids(new FluidStack(Fluids.COLLOID, 250))
                .outputChoices(
                        new OutputChoice(new ItemStack(ModItems.dust.get()), 90),
                        new OutputChoice(new ItemStack(ModItems.powder_calcium.get()), 5),
                        new OutputChoice(new ItemStack(ModItems.fluorite.get()), 5)
                ).setIcon(new ItemStack(Items.SAND)).setGroup(groupCrush, this));

        this.register(new GenericRecipe("rock.netherrack").setup(duraShort, consumption).setNameWrapper("rock.crushing")
                .inputItems(new ComparableStack(Items.NETHERRACK))
                .inputFluids(new FluidStack(Fluids.WATER, 250))
                .outputFluids(new FluidStack(Fluids.LAVA, 100))
                .outputChoices(
                        new OutputChoice(new ItemStack(Items.GRAVEL), 50),
                        new OutputChoice(new ItemStack(Items.SOUL_SAND), 25),
                        new OutputChoice(new ItemStack(Items.GLOWSTONE_DUST), 15),
                        new OutputChoice(new ItemStack(ModItems.powder_quartz.get()), 10)
                ).setIconToFirstIngredient().setGroup(groupCrush, this));

        this.register(new GenericRecipe("rock.soulsand").setup(duraShort, consumption).setNameWrapper("rock.crushing")
                .inputItems(new ComparableStack(Items.SOUL_SAND))
                .inputFluids(new FluidStack(Fluids.WATER, 250))
                .outputFluids(new FluidStack(Fluids.LAVA, 100))
                .outputChoices(
                        new OutputChoice(new ItemStack(Items.SAND), 50),
                        new OutputChoice(new ItemStack(ModFuelItems.powder_fire.get()), 25),
                        new OutputChoice(new ItemStack(ModItems.powder_uranium.get()), 15),
                        new OutputChoice(new ItemStack(Items.BLAZE_POWDER), 5),
                        new OutputChoice(new ItemStack(Items.NETHER_WART), 5)
                ).setIconToFirstIngredient().setGroup(groupCrush, this));

        this.register(new GenericRecipe("rock.schist").setup(duraLong, consumption).setNameWrapper("rock.crushing")
                .inputItems(new ComparableStack(ModBlocks.stone_gneiss.get().asItem()))
                .inputFluids(new FluidStack(Fluids.WATER, 250))
                .outputFluids(new FluidStack(Fluids.COLLOID, 250))
                .outputChoices(
                        new OutputChoice(new ItemStack(Items.GRAVEL), 50),
                        new OutputChoice(new ItemStack(Items.SAND), 10),
                        new OutputChoice(new ItemStack(ModItems.powder_lithium.get()), 25),
                        new OutputChoice(new ItemStack(ModItems.powder_niobium.get()), 5),
                        new OutputChoice(new ItemStack(ModItems.powder_uranium.get()), 5),
                        new OutputChoice(new ItemStack(ModItems.powder_gold.get()), 5)
                ).setIconToFirstIngredient().setGroup(groupCrush, this));

        this.register(new GenericRecipe("rock.basalt").setup(duraLong, consumption).setNameWrapper("rock.crushing")
                .inputItems(new ComparableStack(ModBlocks.basalt.get().asItem()))
                .inputFluids(new FluidStack(Fluids.WATER, 250))
                .outputFluids(new FluidStack(Fluids.COLLOID, 250))
                .outputChoices(
                        new OutputChoice(new ItemStack(Items.GRAVEL), 50),
                        new OutputChoice(ModIngredientItems.ash(EnumAshType.MISC, 1), 25),
                        new OutputChoice(new ItemStack(ModItems.powder_quartz.get()), 15),
                        new OutputChoice(new ItemStack(ModFallingBlocks.gravel_obsidian.get()), 10)
                ).setIconToFirstIngredient().setGroup(groupCrush, this));

        this.register(new GenericRecipe("rock.hematite").setup(duraLong, consumption).setNameWrapper("rock.crushing")
                .inputItems(HEMATITE.ore())
                .inputFluids(new FluidStack(Fluids.WATER, 250))
                .outputFluids(new FluidStack(Fluids.COLLOID, 250))
                .outputChoices(
                        new OutputChoice(new ItemStack(Items.GRAVEL), 65),
                        new OutputChoice(new ItemStack(ModItems.powder_iron.get()), 25),
                        new OutputChoice(new ItemStack(ModItems.powder_titanium.get()), 10)
                ).setIconToFirstIngredient().setGroup(groupCrush, this));

        this.register(new GenericRecipe("rock.bauxite").setup(duraLong, consumption).setNameWrapper("rock.crushing")
                .inputItems(BAUXITE.ore())
                .inputFluids(new FluidStack(Fluids.WATER, 250))
                .outputFluids(new FluidStack(Fluids.COLLOID, 250))
                .outputChoices(
                        new OutputChoice(new ItemStack(Items.GRAVEL), 25),
                        new OutputChoice(new ItemStack(Items.CLAY_BALL), 25),
                        new OutputChoice(new ItemStack(ModOreBlocks.stone_resource_hematite.get()), 25),
                        new OutputChoice(new ItemStack(ModBlocks.ore_titanium.get()), 25)
                ).setIconToFirstIngredient().setGroup(groupCrush, this));

        this.register(new GenericRecipe("rock.swamp").setup(duraShort, consumption).setNameWrapper("rock.crushing")
                .inputItems(new ComparableStack(ModDecoContent.dirt_swamp.get().asItem()))
                .outputChoices(
                        new OutputChoice(new ItemStack(ModFinalConsumableItems.briquette_peat.get(), 4), 150),
                        new OutputChoice(new ItemStack(Items.DIRT), 49),
                        new OutputChoice(new ItemStack(ModTerrainItems.bacteria_anthrax_inert.get()), 1)
                ).setIconToFirstIngredient().setGroup(groupCrush, this));

        // port: 1.7 takes the Sift backport's sculk grass and light sculk grass; vanilla sculk and sculk vein stand in
        this.register(new GenericRecipe("rock.sculkgrass").setup(duraLong, consumption).setNameWrapper("rock.crushing")
                .inputItems(new ComparableStack(Items.SCULK))
                .inputFluids(new FluidStack(Fluids.WATER, 250))
                .outputFluids(new FluidStack(Fluids.SLOP, 250))
                .outputChoices(
                        new OutputChoice(new ItemStack(Items.DIRT), 50),
                        new OutputChoice(new ItemStack(ModItems.powder_lead.get()), 25),
                        new OutputChoice(new ItemStack(ModItems.powder_asbestos.get()), 25)
                ).setIconToFirstIngredient().setGroup(groupCrush, this));

        this.register(new GenericRecipe("rock.lightsculkgrass").setup(duraLong, consumption).setNameWrapper("rock.crushing")
                .inputItems(new ComparableStack(Items.SCULK_VEIN))
                .inputFluids(new FluidStack(Fluids.WATER, 250))
                .outputFluids(new FluidStack(Fluids.SLOP, 250))
                .outputChoices(
                        new OutputChoice(new ItemStack(Items.DIRT), 50),
                        new OutputChoice(new ItemStack(ModItems.scrap_nuclear.get()), 25),
                        new OutputChoice(new ItemStack(ModItems.scrap_oil.get()), 25)
                ).setIconToFirstIngredient().setGroup(groupCrush, this));

        this.register(new GenericRecipe("rock.clay").setup(duraLong, consumption)
                .inputItems(new TagStack(KEY_SAND, 2))
                .inputFluids(new FluidStack(Fluids.COLLOID, 2_500))
                .outputItems(new ItemStack(Items.CLAY_BALL, 4)));

        this.register(new GenericRecipe("rock.colloid").setup(duraShort, consumption)
                .inputFluids(new FluidStack(Fluids.COLLOID, 1_000))
                .outputItems(new ItemStack(Items.SAND)));

        // port: blackstone is newer than 1.7; it crushes like basalt
        this.register(new GenericRecipe("rock.blackstone").setup(duraLong, consumption).setNameWrapper("rock.crushing")
                .inputItems(new ComparableStack(Items.BLACKSTONE))
                .inputFluids(new FluidStack(Fluids.WATER, 250))
                .outputFluids(new FluidStack(Fluids.COLLOID, 250))
                .outputChoices(
                        new OutputChoice(new ItemStack(Items.GRAVEL), 50),
                        new OutputChoice(ModIngredientItems.ash(EnumAshType.MISC, 1), 25),
                        new OutputChoice(new ItemStack(ModItems.powder_quartz.get()), 15),
                        new OutputChoice(new ItemStack(ModFallingBlocks.gravel_obsidian.get()), 10)
                ).setIconToFirstIngredient().setGroup(groupCrush, this));
    }
}
