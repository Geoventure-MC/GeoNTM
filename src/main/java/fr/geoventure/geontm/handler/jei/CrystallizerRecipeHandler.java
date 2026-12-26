package fr.geoventure.geontm.handler.jei;

import fr.geoventure.geontm.util.Txt;
import fr.geoventure.geontm.inventory.recipes.CrystallizerRecipes;
import fr.geoventure.geontm.items.machine.ItemFluidIcon;
import fr.geoventure.geocore.viewer.ViewerType;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;

import java.util.ArrayList;
import java.util.List;

/**
 * JEI category for the ore acidizer (crystallizer), on the universal handler like the 1.12.2
 * {@code CrystallizerRecipeHandler}/{@code JeiRecipes.CrystallizerRecipe}: acid droplet + input item in
 * the universal grid (acid first, matching the old input order) and the old effectiveness stat line.
 */
public class CrystallizerRecipeHandler extends JEIUniversalHandler<CrystallizerRecipes.CrystallizerRecipe> {

    public CrystallizerRecipeHandler(ViewerType<CrystallizerRecipes.CrystallizerRecipe> type, Component title, ItemStack... machines) {
        super(type, title, machines);
    }

    @Override
    protected List<List<ItemStack>> inputs(CrystallizerRecipes.CrystallizerRecipe recipe) {
        List<List<ItemStack>> list = new ArrayList<>();
        ItemStack acid = ItemFluidIcon.make(recipe.fluid, recipe.acidAmount);
        if (!acid.isEmpty()) list.add(List.of(acid));
        List<ItemStack> item = recipe.input.getDisplayStacks();
        if (!item.isEmpty()) list.add(item);
        return list;
    }

    @Override
    protected List<List<ItemStack>> outputs(CrystallizerRecipes.CrystallizerRecipe recipe) {
        return List.of(List.of(recipe.output));
    }

    @Override
    protected float outputChance(CrystallizerRecipes.CrystallizerRecipe recipe, int slot) {
        return recipe.chance;
    }

    @Override
    public void draw(CrystallizerRecipes.CrystallizerRecipe recipe, GuiGraphicsExtractor g, double mouseX, double mouseY) {
        super.draw(recipe, g, mouseX, mouseY);
        int productivity = (int) (recipe.productivity * 100);
        if (productivity > 0) {
            text(g, "Effectiveness: +" + Math.min(productivity, 99) + Txt.s("geontm.txt.pct_per_level"), 8, 52);
        }
    }
}
