package fr.geoventure.geontm.items.machine;

import fr.geoventure.geocore.data.ModelData;
import fr.geoventure.geontm.items.ModDataComponents;
import fr.geoventure.geontm.items.special.ItemNuclearWaste;
import fr.geoventure.geocore.world.CompatTooltipContext;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.TooltipFlag;

/** 1.7 ZIRNOX {@code ItemDepletedFuel}: heat is mutable stack state, not another ID, and a dropped stack is protected. */
public class ItemZirnoxWaste extends ItemNuclearWaste {

    public static final int HOT_TINT = 0xFFBFA5;

    public ItemZirnoxWaste(Properties properties) {
        super(properties);
    }

    public static boolean isHot(ItemStack stack) {
        return ModDataComponents.wasteHot(stack);
    }

    public static ItemStack makeHot(Item item, int count) {
        ItemStack stack = new ItemStack(item, count);
        setHot(stack, true);
        return stack;
    }

    public static void setHot(ItemStack stack, boolean hot) {
        if (hot) {
            ModDataComponents.wasteHot(stack, true);
            ModelData.setColor(stack, HOT_TINT);
        } else {
            ModDataComponents.removeWasteHot(stack);
            ModDataComponents.removeCustomModelData(stack);
        }
    }

    @Override
    protected void appendCompatHoverText(ItemStack stack, CompatTooltipContext context,
                                         List<Component> tooltip, TooltipFlag flag) {
        if (isHot(stack)) {
            tooltip.add(Component.translatable("item.geontm.nuclear_waste.cool").withStyle(ChatFormatting.GOLD));
        }
    }
}
