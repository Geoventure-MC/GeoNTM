package fr.geoventure.geontm.blocks.machine;

import fr.geoventure.geontm.sound.ModSounds;
import fr.geoventure.geocore.registry.TickingBlock;
import fr.geoventure.geontm.tileentity.ModBlockEntities;
import fr.geoventure.geontm.tileentity.machine.TileEntityRadSensor;
import fr.geoventure.geocore.world.BlockTooltip;
import fr.geoventure.geocore.world.CompatBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.ChatFormatting;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.entity.player.Player;
import org.jspecify.annotations.Nullable;

import java.util.List;

/** Radiation sensor with the legacy dose reset, redstone ladder, and comparator ladder. */
public class RadSensor extends CompatBlock implements TickingBlock, BlockTooltip {

    public RadSensor(Properties properties) {
        super(properties);
    }

    @Override
    @Nullable
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new TileEntityRadSensor(pos, state);
    }

    @Override
    protected InteractionResult onUseWithoutItem(BlockState state, Level level, BlockPos pos,
                                                                       Player player, BlockHitResult hit) {
        if (!level.isClientSide() && level.getBlockEntity(pos) instanceof TileEntityRadSensor sensor) {
            level.playSound(null, player.getX(), player.getY(), player.getZ(), ModSounds.TECH_BOOP.get(),
                    SoundSource.BLOCKS, 1.0F, 1.0F);
            player.sendSystemMessage(Component.translatable("geontm.txt.radiaton_sensor")
                    .withStyle(ChatFormatting.GOLD));
            player.sendSystemMessage(Component.translatable("geontm.txt.current_chunk_radiation").withStyle(ChatFormatting.YELLOW)
                    .append(Component.literal(sensor.chunkRads + " RAD/s").withStyle(ChatFormatting.GREEN)));
            player.sendSystemMessage(Component.translatable("geontm.txt.redstone_signal_output").withStyle(ChatFormatting.YELLOW)
                    .append(Component.literal(Integer.toString(sensor.redstoneOutput)).withStyle(ChatFormatting.RED)));
            player.sendSystemMessage(Component.translatable("geontm.txt.recieved_radiation_dose").withStyle(ChatFormatting.YELLOW)
                    .append(Component.literal(sensor.recievedDose + " RAD").withStyle(ChatFormatting.GREEN)));
            player.sendSystemMessage(Component.translatable("geontm.txt.comparator_signal_output").withStyle(ChatFormatting.YELLOW)
                    .append(Component.literal(Integer.toString(sensor.comparatorOutput)).withStyle(ChatFormatting.RED)));
        }
        return InteractionResult.SUCCESS;
    }

    @Override
    public boolean isSignalSource(BlockState state) {
        return true;
    }

    @Override
    public int getSignal(BlockState state, BlockGetter level, BlockPos pos, Direction direction) {
        if (direction == Direction.UP) return 0;
        return level.getBlockEntity(pos) instanceof TileEntityRadSensor sensor ? sensor.redstoneOutput : 0;
    }

    @Override
    public int getDirectSignal(BlockState state, BlockGetter level, BlockPos pos, Direction direction) {
        return getSignal(state, level, pos, direction);
    }

    @Override
    public boolean hasAnalogOutputSignal(BlockState state) {
        return true;
    }

    @Override
    protected int onAnalogOutputSignal(BlockState state, Level level, BlockPos pos) {
        return level.getBlockEntity(pos) instanceof TileEntityRadSensor sensor ? sensor.comparatorOutput : 0;
    }

    @Override
    public void appendBlockTooltip(ItemStack stack, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable(getDescriptionId() + ".desc").withStyle(ChatFormatting.GRAY));
    }
}
