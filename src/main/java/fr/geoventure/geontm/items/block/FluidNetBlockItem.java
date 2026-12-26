package fr.geoventure.geontm.items.block;

import fr.geoventure.geontm.blocks.generic.RedBarrel;
import fr.geoventure.geontm.blocks.machine.BlockFluidBarrel;
import fr.geoventure.geontm.inventory.fluid.Fluids;
import fr.geoventure.geocore.world.CompatBlockItem;
import fr.geoventure.geocore.world.CompatTooltipContext;
import fr.geoventure.geocore.world.ItemStacks;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.block.Block;

import java.util.List;
import fr.geoventure.geontm.blocks.ModFluidNetBlocks;

/**
 * Block item for the fluid-network blocks: the fluid barrels' hard-coded capacity/material lines and, for a barrel
 * picked up with fluid in it, the 1.7 {@code IPersistentInfoProvider} line showing what it holds.
 */
public final class FluidNetBlockItem extends CompatBlockItem {

    public FluidNetBlockItem(Block block, Properties properties) {
        super(block, properties);
    }

    @Override
    protected void appendCompatHoverText(ItemStack stack, CompatTooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        if (getBlock() instanceof BlockFluidBarrel barrel) {
            int fill = ItemStacks.carriedInt(stack, "fill");
            if (fill > 0) {
                int max = ItemStacks.carriedInt(stack, "max");
                                tooltip.add(Component.literal(fill + "/" + max + "mB ").withStyle(ChatFormatting.YELLOW)
                        .append(Fluids.byRegistryName(ItemStacks.carriedString(stack, "type")).getDisplayName()));
            }
            if (barrel == ModFluidNetBlocks.barrel_plastic.get()) {
                tooltip.add(Component.translatable("geontm.txt.capacity_12_000mb").withStyle(ChatFormatting.AQUA));
                tooltip.add(Component.translatable("geontm.txt.cannot_store_hot_fluids").withStyle(ChatFormatting.YELLOW));
                tooltip.add(Component.translatable("geontm.txt.cannot_store_corrosive_fluids").withStyle(ChatFormatting.YELLOW));
                tooltip.add(Component.translatable("geontm.txt.cannot_store_antimatter").withStyle(ChatFormatting.YELLOW));
            } else if (barrel == ModFluidNetBlocks.barrel_corroded.get()) {
                tooltip.add(Component.translatable("geontm.txt.capacity_16_000mb").withStyle(ChatFormatting.AQUA));
                tooltip.add(Component.translatable("geontm.txt.leaky").withStyle(ChatFormatting.RED));
            } else if (barrel == ModFluidNetBlocks.barrel_steel.get()) {
                tooltip.add(Component.translatable("geontm.txt.capacity_16_000mb").withStyle(ChatFormatting.AQUA));
                tooltip.add(Component.translatable("geontm.txt.can_store_hot_fluids").withStyle(ChatFormatting.GREEN));
                tooltip.add(Component.translatable("geontm.txt.can_store_corrosive_fluids").withStyle(ChatFormatting.GREEN));
                tooltip.add(Component.translatable("geontm.txt.cannot_store_highly_corrosive_fluids_properl").withStyle(ChatFormatting.YELLOW));
                tooltip.add(Component.translatable("geontm.txt.cannot_store_antimatter").withStyle(ChatFormatting.YELLOW));
            } else if (barrel == ModFluidNetBlocks.barrel_antimatter.get()) {
                tooltip.add(Component.translatable("geontm.txt.capacity_16_000mb").withStyle(ChatFormatting.AQUA));
                tooltip.add(Component.translatable("geontm.txt.can_store_hot_fluids").withStyle(ChatFormatting.GREEN));
                tooltip.add(Component.translatable("geontm.txt.can_store_highly_corrosive_fluids").withStyle(ChatFormatting.GREEN));
                tooltip.add(Component.translatable("geontm.txt.can_store_antimatter").withStyle(ChatFormatting.GREEN));
            } else if (barrel == ModFluidNetBlocks.barrel_tcalloy.get()) {
                tooltip.add(Component.translatable("geontm.txt.capacity_24_000mb").withStyle(ChatFormatting.AQUA));
                tooltip.add(Component.translatable("geontm.txt.can_store_hot_fluids").withStyle(ChatFormatting.GREEN));
                tooltip.add(Component.translatable("geontm.txt.can_store_highly_corrosive_fluids").withStyle(ChatFormatting.GREEN));
                tooltip.add(Component.translatable("geontm.txt.cannot_store_antimatter").withStyle(ChatFormatting.YELLOW));
            }
        }
        // 1.7 ItemBlockLore: the red/pink/lox/taint barrels carry this one line.
        if (getBlock() instanceof RedBarrel) {
            tooltip.add(Component.translatable("geontm.txt.static_fluid_barrel"));
        }
    }
}
