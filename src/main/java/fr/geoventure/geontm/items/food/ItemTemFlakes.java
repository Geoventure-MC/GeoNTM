package fr.geoventure.geontm.items.food;

import fr.geoventure.geocore.world.CompatTooltipContext;
import java.util.List;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;

/**
 * 1.7 {@code ItemTemFlakes}: zero-hunger, always edible, heals 2 HP. The three metadata tiers only differ in
 * their crafting cost and tooltip; the port registers {@code tem_flakes}, {@code tem_flakes_normal} and
 * {@code tem_flakes_expensive}.
 */
public class ItemTemFlakes extends ItemModFood {

    protected final int tier;

    public ItemTemFlakes(Properties properties, int tier) {
        super(properties);
        this.tier = tier;
    }

    @Override
    protected void appendCompatHoverText(ItemStack stack, CompatTooltipContext context, List<Component> tooltip,
                                         TooltipFlag flag) {
        switch (tier) {
            case 0 -> tooltip.add(Component.translatable("geontm.txt.heals_2hp_discount_food_of_tem"));
            case 1 -> tooltip.add(Component.translatable("geontm.txt.heals_2hp_food_of_tem"));
            default -> tooltip.add(Component.translatable("geontm.txt.heals_food_of_tem_expensiv"));
        }
    }
}
