package fr.geoventure.geontm.blocks.network;

import fr.geoventure.geontm.util.Txt;
import fr.geoventure.geontm.api.energymk2.IEnergyConnectorBlock;
import fr.geoventure.geontm.api.fluidmk2.IFluidConnectorBlockMK2;
import fr.geoventure.geontm.blocks.ITooltipProvider;
import fr.geoventure.geontm.blocks.multiblock.BlockMultiblockMachine;
import fr.geoventure.geontm.blocks.multiblock.MultiblockSurface;
import fr.geoventure.geontm.interfaces.ILookOverlay;
import fr.geoventure.geontm.inventory.fluid.FluidType;
import fr.geoventure.geontm.items.machine.IItemFluidId;
import fr.geoventure.geontm.lib.ForgeDirection;
import fr.geoventure.geontm.tileentity.TilePort.PortDef;
import fr.geoventure.geontm.tileentity.network.TileEntityFlowControlPump;
import fr.geoventure.geontm.util.BobMathUtil;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

/**
 * 1.7 {@code FlowControlPump}: three blocks across the facing, the pump in the middle and a fluid port on each end.
 * An identifier sets the fluid; a plain click opens the settings screen.
 */
public class FlowControlPump extends BlockMultiblockMachine implements IFluidConnectorBlockMK2, ILookOverlay, ITooltipProvider {

    /** Installed by the client registrations; the screen is not a container. */
    public static Consumer<TileEntityFlowControlPump> OPEN_SCREEN = pump -> {};

    public FlowControlPump(Properties properties) {
        super(properties);
    }

    @Override protected BlockEntity createCoreBlockEntity(BlockPos pos, BlockState state) { return new TileEntityFlowControlPump(pos, state); }
    @Override public int[] getDimensions() { return new int[] {0, 0, 0, 0, 1, 1}; }
    @Override public int getOffset() { return 0; }

    @Override
    public boolean canConnect(FluidType type, BlockGetter world, int x, int y, int z, ForgeDirection dir) {
        BlockPos pos = new BlockPos(x, y, z);
        return MultiblockSurface.coreEntity(world, pos) instanceof TileEntityFlowControlPump pump
                && IEnergyConnectorBlock.isPort(PortDef.connections(pump.getInPort(), pump.getOutPort()), pos, dir);
    }

    @Override
    protected void visitCells(BlockPos core, Direction facing, CellVisitor visitor) {
        super.visitCells(core, facing, visitor);
        Direction out = sideOf(facing);
        visitor.cell(core.relative(out), 1 << out.ordinal());
        visitor.cell(core.relative(out.getOpposite()), 1 << out.getOpposite().ordinal());
    }

    /** 1.7 stamps a fluid proxy on both end blocks. */
    @Override
    protected void visitPassiveCells(BlockPos core, Direction facing, PassiveCellVisitor visitor) {
        passiveEverywhere(core, facing, visitor, PASSIVE_FLUID_IN);
    }

    /** The outlet end: 1.7 {@code dir.getRotation(DOWN)}. */
    static Direction sideOf(Direction facing) {
        return facing.getCounterClockWise();
    }

    @Override
    protected InteractionResult onUseItem(BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, ItemStack stack, BlockHitResult hit) {
        if (!(stack.getItem() instanceof IItemFluidId id)) return InteractionResult.TRY_WITH_EMPTY_HAND;
        if (!(MultiblockSurface.coreEntity(level, pos) instanceof TileEntityFlowControlPump pump)) return InteractionResult.TRY_WITH_EMPTY_HAND;
        if (!level.isClientSide()) {
            FluidType type = id.getType(level, pos.getX(), pos.getY(), pos.getZ(), stack);
            pump.tank[0].setTankType(type);
            pump.setChanged();
            player.sendSystemMessage(Component.translatable("geontm.txt.changed_type_to").withStyle(ChatFormatting.YELLOW)
                    .append(type.getDisplayName()).append(Component.literal("!")));
        }
        return InteractionResult.SUCCESS;
    }

    @Override
    protected InteractionResult useAtCore(BlockState state, Level level, BlockPos core, Player player, BlockHitResult hit) {
        if (player.isShiftKeyDown() || !(level.getBlockEntity(core) instanceof TileEntityFlowControlPump pump)) {
            return InteractionResult.TRY_WITH_EMPTY_HAND;
        }
        if (level.isClientSide()) OPEN_SCREEN.accept(pump);
        return InteractionResult.SUCCESS;
    }

    @Override
    public ILookOverlay.Data getLookOverlay(Level level, BlockPos pos, Player player) {
        if (!(MultiblockSurface.coreEntity(level, pos) instanceof TileEntityFlowControlPump pump)) return null;
        List<String> text = new ArrayList<>();
        text.add(ChatFormatting.GREEN + "-> " + ChatFormatting.RESET + pump.tank[0].getTankType().getDisplayNameString()
                + " (" + pump.tank[0].getPressure() + " PU): " + BobMathUtil.format(pump.bufferSize) + "mB/t" + ChatFormatting.RED + " ->");
        text.add(Txt.s("geontm.txt.priority") + ChatFormatting.YELLOW + Txt.noms(pump.priority.name()));
        if (pump.redstone) text.add(ChatFormatting.RED + Txt.s("geontm.txt.disabled_by_redstone"));
        if (pump.tank[0].getFill() > 0) text.add(BobMathUtil.format(pump.tank[0].getFill()) + Txt.s("geontm.txt.mb_buffered"));
        return new ILookOverlay.Data(getName().getString(), 0xffff00, 0x404000, text);
    }

    @Override
    public int[][] getAllPorts(ForgeDirection dir) {
        return rotatePorts(new int[][] {
                {1, 0, 0, ForgeDirection.EAST.ordinal()},
                {-1, 0, 0, ForgeDirection.WEST.ordinal()},
        }, dir);
    }
}
