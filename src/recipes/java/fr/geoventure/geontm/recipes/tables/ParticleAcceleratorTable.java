package fr.geoventure.geontm.recipes.tables;

import static fr.geoventure.geontm.inventory.OreDictManager.SBD;
import static fr.geoventure.geontm.inventory.OreDictManager.U238;

import fr.geoventure.geontm.inventory.RecipesCommon.AStack;
import fr.geoventure.geontm.inventory.RecipesCommon.ComparableStack;
import fr.geoventure.geontm.inventory.recipes.ParticleAcceleratorRecipes;
import fr.geoventure.geontm.inventory.recipes.ParticleAcceleratorRecipes.Row;
import fr.geoventure.geontm.inventory.recipes.loader.ItemSpec;
import fr.geoventure.geontm.items.ItemEnums.EnumExpensiveType;
import fr.geoventure.geontm.items.ModFoodItems;
import fr.geoventure.geontm.items.ModIntermediateItems;
import fr.geoventure.geontm.items.ModItems;
import fr.geoventure.geontm.items.ModRBMKItems;
import fr.geoventure.geontm.items.ModSingularityItems;
import fr.geoventure.geocore.world.RecipeSource;
import java.util.Optional;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

/** 1.7 {@code ParticleAcceleratorRecipes.registerDefaults}. */
public final class ParticleAcceleratorTable extends RecipeSource<Row> {

    public ParticleAcceleratorTable() {
        super(ParticleAcceleratorRecipes.TABLE.table);
    }

    @Override
    protected void registerDefaults() {

        add(new ParticleAcceleratorRecipe(
                new ComparableStack(ModItems.particle_hydrogen.get()),
                new ComparableStack(ModItems.particle_copper.get()),
                300,
                new ItemStack(ModItems.particle_amat.get()),
                null
                ));
        add(new ParticleAcceleratorRecipe(
                new ComparableStack(ModItems.particle_amat.get()),
                new ComparableStack(ModItems.particle_amat.get()),
                400,
                new ItemStack(ModItems.particle_aschrab.get()),
                null
                ));
        add(new ParticleAcceleratorRecipe(
                new ComparableStack(ModItems.particle_aschrab.get()),
                new ComparableStack(ModItems.particle_aschrab.get()),
                10_000,
                new ItemStack(ModItems.particle_dark.get()),
                null
                ));
        add(new ParticleAcceleratorRecipe(
                new ComparableStack(ModItems.particle_hydrogen.get()),
                new ComparableStack(ModItems.particle_amat.get()),
                2_500,
                new ItemStack(ModItems.particle_muon.get()),
                null
                ));
        add(new ParticleAcceleratorRecipe(
                new ComparableStack(ModItems.particle_hydrogen.get()),
                new ComparableStack(ModItems.particle_lead.get()),
                6_500,
                new ItemStack(ModItems.particle_higgs.get()),
                null
                ));
        add(new ParticleAcceleratorRecipe(
                new ComparableStack(ModItems.particle_muon.get()),
                new ComparableStack(ModItems.particle_higgs.get()),
                5_000,
                new ItemStack(ModItems.particle_tachyon.get()),
                null
                ));
        add(new ParticleAcceleratorRecipe(
                new ComparableStack(ModItems.particle_muon.get()),
                new ComparableStack(ModItems.particle_dark.get()),
                12_500,
                new ItemStack(ModItems.particle_strange.get()),
                null
                ));
        add(new ParticleAcceleratorRecipe(
                new ComparableStack(ModItems.particle_strange.get()),
                new ComparableStack(ModItems.powder_magic.get()),
                12_500,
                new ItemStack(ModItems.particle_sparkticle.get()),
                new ItemStack(ModItems.dust.get())
                ));
        add(new ParticleAcceleratorRecipe(
                new ComparableStack(ModItems.particle_copper.get()),
                U238.billet(),
                10_000,
                new ItemStack(ModSingularityItems.singularity_proto.get()),
                new ItemStack(ModItems.nuclear_waste_tiny.get())
                ));
        add(new ParticleAcceleratorRecipe(
                new ComparableStack(ModItems.particle_sparkticle.get()),
                new ComparableStack(ModItems.particle_higgs.get()),
                70_000,
                new ItemStack(ModRBMKItems.particle_digamma.get()),
                null
                ));
        add(new ParticleAcceleratorRecipe(
                new ComparableStack(ModIntermediateItems.expensive(EnumExpensiveType.GOLD_DUST)),
                SBD.ingot(),
                10_000,
                new ItemStack(ModIntermediateItems.expensive(EnumExpensiveType.DEGENERATE_MATTER)),
                null
                ));
        add(new ParticleAcceleratorRecipe(
                new ComparableStack(Items.CHICKEN),
                new ComparableStack(Items.CHICKEN),
                100,
                new ItemStack(ModFoodItems.nugget.get()),
                new ItemStack(ModFoodItems.nugget.get())
                ));
    }

    /** 1.7 {@code ParticleAcceleratorRecipe}: two particles, a minimum momentum, one or two outputs. */
    private record ParticleAcceleratorRecipe(AStack input1, AStack input2, int momentum, ItemStack output1, ItemStack output2) {}

    /** 1.7 {@code recipes.add(recipe)}; the id is the first output's item name. */
    private void add(ParticleAcceleratorRecipe recipe) {
        register(BuiltInRegistries.ITEM.getKey(recipe.output1().getItem()).getPath(),
                new Row(recipe.input1(), recipe.input2(), recipe.momentum(), spec(recipe.output1()),
                        Optional.ofNullable(recipe.output2()).map(ParticleAcceleratorTable::spec), nextOrder()));
    }

    private static ItemSpec spec(ItemStack stack) {
        return ItemSpec.of(stack).getOrThrow();
    }
}
