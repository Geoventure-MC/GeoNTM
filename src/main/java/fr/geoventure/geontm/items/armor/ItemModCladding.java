package fr.geoventure.geontm.items.armor;

import fr.geoventure.geontm.api.data.ArmorDataMaps;
import fr.geoventure.geontm.handler.ArmorModHandler;
import fr.geoventure.geocore.world.CompatTooltipContext;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;

/** Radiation cladding module; its value is {@link ArmorDataMaps#RADIATION_CLADDING}. */
public final class ItemModCladding extends ItemArmorMod {

    public ItemModCladding(Item.Properties properties) {
        super(ArmorModHandler.cladding, true, true, true, true, properties);
    }

    @Override
    protected void appendCompatHoverText(ItemStack stack, CompatTooltipContext context,
                                         List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable("geontm.txt.rad_resistance", String.valueOf(ArmorDataMaps.cladding(this))).withStyle(ChatFormatting.YELLOW));
        tooltip.add(Component.empty());
        super.appendCompatHoverText(stack, context, tooltip, flag);
    }

    @Override
    public void addArmorModDescription(List<Component> tooltip, ItemStack stack, ItemStack armor) {
        tooltip.add(Component.literal("  ").append(stack.getHoverName().copy().withStyle(ChatFormatting.YELLOW))
                .append(Component.translatable("geontm.txt.radiation_resistance", String.valueOf(ArmorDataMaps.cladding(this))).withStyle(ChatFormatting.YELLOW)));
    }
}
