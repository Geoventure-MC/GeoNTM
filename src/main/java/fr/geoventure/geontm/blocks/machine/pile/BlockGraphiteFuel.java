package fr.geoventure.geontm.blocks.machine.pile;

import fr.geoventure.geontm.api.block.IBlowable;
import fr.geoventure.geontm.lib.ForgeDirection;
import fr.geoventure.geontm.blocks.ModNuclearMiscBlocks;
import fr.geoventure.geontm.items.ModNuclearMiscItems;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import fr.geoventure.geontm.tileentity.machine.pile.TileEntityPileFuel;

/** Pile Fuel (LEGACY): a uranium rod in a channel; {@code OUT} means it has bred rich in Pu-239. */
@Deprecated
public class BlockGraphiteFuel extends BlockGraphiteDrilledTE implements IBlowable {

    public BlockGraphiteFuel(Properties properties) {
        super(properties);
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new TileEntityPileFuel(pos, state);
    }

    @Override
    public boolean hasAnalogOutputSignal(BlockState state) {
        return true;
    }

    @Override
    protected int onAnalogOutputSignal(BlockState state, Level level, BlockPos pos) {
        if (!(level.getBlockEntity(pos) instanceof TileEntityPileFuel pile)) return 0;
        return Mth.clamp((pile.progress * 15) / (TileEntityPileFuel.maxProgress - 1000), 0, 15);
    }

    @Override
    public boolean onScrew(Level level, Player player, BlockPos pos, Direction side, Vec3 hit, InteractionHand hand, ToolType tool) {
        if (!level.isClientSide()) {
            BlockState state = level.getBlockState(pos);

            if (tool == ToolType.SCREWDRIVER && isChannelFace(state, side)) {
                level.setBlock(pos, withChannel(ModNuclearMiscBlocks.BLOCK_GRAPHITE_DRILLED.get(), state), 3);
                ejectItem(level, pos, side, getInsertedItem(state));
            }

            if (tool == ToolType.HAND_DRILL && level.getBlockEntity(pos) instanceof TileEntityPileFuel pile) {
                player.sendSystemMessage(Component.translatable("geontm.txt.cp1_fuel_assembly", String.valueOf(pos.getX()), String.valueOf(pos.getY()), String.valueOf(pos.getZ())).withStyle(ChatFormatting.GOLD));
                player.sendSystemMessage(Component.translatable("geontm.txt.heat", String.valueOf(pile.heat), String.valueOf(TileEntityPileFuel.maxHeat)).withStyle(ChatFormatting.YELLOW));
                player.sendSystemMessage(Component.translatable("geontm.txt.depletion", String.valueOf(pile.progress), String.valueOf(TileEntityPileFuel.maxProgress)).withStyle(ChatFormatting.YELLOW));
                player.sendSystemMessage(Component.translatable("geontm.txt.flux", String.valueOf(pile.lastNeutrons)).withStyle(ChatFormatting.YELLOW));
                if (state.getValue(OUT)) {
                    player.sendSystemMessage(Component.translatable("geontm.txt.pu_239_rich").withStyle(ChatFormatting.DARK_GREEN));
                }
            }
        }
        return true;
    }

    @Override
    protected ItemStack getInsertedItem(BlockState state) {
        return new ItemStack(state.getValue(OUT) ? ModNuclearMiscItems.PILE_ROD_PU239.get() : ModNuclearMiscItems.PILE_ROD_URANIUM.get());
    }

    @Override
    protected ItemStack getInsertedItem() {
        return new ItemStack(ModNuclearMiscItems.PILE_ROD_URANIUM.get());
    }

    @Override
    public void applyFan(Level level, BlockPos pos, ForgeDirection direction, int distance) {
        if (level.getBlockEntity(pos) instanceof TileEntityPileFuel pile) pile.heat -= pile.heat * 0.025;
    }
}
