package fr.geoventure.geontm.items.tool;

import fr.geoventure.geontm.blocks.multiblock.MultiblockSurface;
import fr.geoventure.geocore.world.CompatItem;
import fr.geoventure.geocore.world.CompatTooltipContext;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;

import java.util.List;
import fr.geoventure.geontm.blocks.ModEnergyNetContent;
import fr.geoventure.geontm.tileentity.network.TileEntityPylonBase;

/**
 * {@code wiring_red_copper}: right-click one pylon, then another, and a wire runs between them (1.7's
 * {@code ItemWiring}). The first pylon's position is the old NBT {@code x/y/z} triple, now the
 * {@link ModEnergyNetContent#WIRE_START} component; every outcome keeps the original chat line.
 */
public class ItemWiring extends CompatItem {

    public ItemWiring(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        Player player = context.getPlayer();
        if (player == null || player.isShiftKeyDown()) return InteractionResult.TRY_WITH_EMPTY_HAND;

        Level level = context.getLevel();
        BlockPos pos = context.getClickedPos();
        ItemStack stack = context.getItemInHand();

        // A click on any cell of a folded pylon means its core.
        BlockPos core = MultiblockSurface.coreOfAny(level, pos);
        if (core != null) pos = core;

        BlockEntity te = level.getBlockEntity(pos);
        if (!(te instanceof TileEntityPylonBase second)) return InteractionResult.TRY_WITH_EMPTY_HAND;

        BlockPos start = ModEnergyNetContent.WIRE_START.get(stack).orElse(null);
        if (start == null) {
            ModEnergyNetContent.WIRE_START.set(stack, pos.immutable());
            if (!level.isClientSide()) player.sendSystemMessage(Component.translatable("geontm.txt.wire_start"));
        } else if (!level.isClientSide()) {
            if (level.getBlockEntity(start) instanceof TileEntityPylonBase first) {
                switch (TileEntityPylonBase.canConnect(first, second)) {
                    case 0 -> {
                        first.addConnection(pos);
                        second.addConnection(start);
                        player.sendSystemMessage(Component.translatable("geontm.txt.wire_end"));
                    }
                    case 1 -> player.sendSystemMessage(Component.translatable("geontm.txt.wire_error_pylons_are_not_the_same_type"));
                    case 2 -> player.sendSystemMessage(Component.translatable("geontm.txt.wire_error_cannot_connect_to_the_same_pylon"));
                    case 3 -> player.sendSystemMessage(Component.translatable("geontm.txt.wire_error_pylon_is_too_far_away"));
                    default -> { }
                }
            } else {
                player.sendSystemMessage(Component.translatable("geontm.txt.wire_error"));
            }
            ModEnergyNetContent.WIRE_START.remove(stack);
        }

        player.swing(context.getHand(), net.minecraft.world.item.component.SwingAnimation.DEFAULT, false);
        return InteractionResult.SUCCESS;
    }

    @Override
    protected void appendCompatHoverText(ItemStack stack, CompatTooltipContext context,
                                         List<Component> tooltip, TooltipFlag flag) {
        BlockPos start = ModEnergyNetContent.WIRE_START.get(stack).orElse(null);
        if (start != null) {
            tooltip.add(Component.translatable("geontm.txt.wire_start_x", String.valueOf(start.getX())));
            tooltip.add(Component.translatable("geontm.txt.wire_start_y", String.valueOf(start.getY())));
            tooltip.add(Component.translatable("geontm.txt.wire_start_z", String.valueOf(start.getZ())));
        } else {
            tooltip.add(Component.translatable("geontm.txt.right_click_poles_to_connect"));
        }
    }
}
