package fr.geoventure.geontm.items.machine;

import fr.geoventure.geocore.world.CompatTooltipContext;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;

import java.util.List;

/**
 * 1.7 {@code upgrade_radius} and {@code upgrade_health}: plain {@code ItemMachineUpgrade()} instances (type
 * {@code SPECIAL}, tier 0) whose only consumer is the forcefield emitter, and whose tooltip lines were
 * special-cased by identity in {@code ItemMachineUpgrade.addInformation}. The lines are the 1.7 literals.
 */
public class ItemForceFieldUpgrade extends ItemMachineUpgrade {

    protected final boolean radius;

    public ItemForceFieldUpgrade(boolean radius, Item.Properties properties) {
        super(UpgradeType.SPECIAL, 0, properties);
        this.radius = radius;
    }

    @Override
    protected void appendCompatHoverText(ItemStack stack, CompatTooltipContext context, List<Component> tooltip,
                                         TooltipFlag flag) {
        if (radius) {
            tooltip.add(Component.translatable("geontm.txt.forcefield_range_upgrade").withStyle(ChatFormatting.RED));
            tooltip.add(Component.translatable("geontm.txt.radius_16_consumption_500"));
        } else {
            tooltip.add(Component.translatable("geontm.txt.forcefield_health_upgrade").withStyle(ChatFormatting.RED));
            tooltip.add(Component.translatable("geontm.txt.max_health_50_consumption_250"));
        }
        tooltip.add(Component.translatable("geontm.txt.stacks_to_16"));
    }
}
