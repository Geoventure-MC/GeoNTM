package fr.geoventure.geontm.items.tool;

import fr.geoventure.geontm.Constants;
import fr.geoventure.geontm.api.event.GeoNtmEvents;
import fr.geoventure.geontm.config.GeneralConfig;
import fr.geoventure.geontm.interfaces.IBomb;
import fr.geoventure.geontm.interfaces.IBomb.BombReturnCode;
import fr.geoventure.geontm.sound.ModSounds;
import fr.geoventure.geocore.data.GeoCoreComponent;
import fr.geoventure.geocore.world.CompatItem;
import fr.geoventure.geocore.world.CompatTooltipContext;
import fr.geoventure.geocore.world.Regions;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;

/**
 * 1.7 {@code ItemMultiDetonator}: shift-click blocks to collect positions, right-click to fire every
 * {@link IBomb} among them, shift-click in the air to clear. The three parallel int arrays
 * ({@code xValues}/{@code yValues}/{@code zValues}) are one list-of-positions component here.
 */
public class ItemMultiDetonator extends CompatItem {

    public static final GeoCoreComponent<List<BlockPos>> POSITIONS =
            GeoCoreComponent.of(Constants.MOD_ID, "detonator_positions", BlockPos.CODEC.listOf());

    public ItemMultiDetonator(Properties properties) {
        super(properties.stacksTo(1));
    }

    @Override
    protected void appendCompatHoverText(ItemStack stack, CompatTooltipContext context, List<Component> tooltip,
                                         TooltipFlag flag) {
        tooltip.add(Component.translatable("geontm.txt.shift_right_click_block_to_add_position"));
        tooltip.add(Component.translatable("geontm.txt.right_click_to_detonate"));
        tooltip.add(Component.translatable("geontm.txt.shift_right_click_in_the_air_to_clear_positi"));

        List<BlockPos> locations = getLocations(stack);
        if (locations.isEmpty()) {
            tooltip.add(Component.translatable("geontm.txt.no_position_set").withStyle(ChatFormatting.RED));
        } else {
            for (BlockPos pos : locations) {
                tooltip.add(Component.literal(pos.getX() + " / " + pos.getY() + " / " + pos.getZ())
                        .withStyle(ChatFormatting.YELLOW));
            }
        }
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        Player player = context.getPlayer();
        if (player == null || !player.isShiftKeyDown()) return InteractionResult.TRY_WITH_EMPTY_HAND;

        Level level = context.getLevel();
        addLocation(context.getItemInHand(), context.getClickedPos());
        if (!level.isClientSide()) {
            player.sendSystemMessage(prefix().append(Component.translatable("geontm.txt.position_added").withStyle(ChatFormatting.GREEN)));
        }
        level.playSound(null, player.getX(), player.getY(), player.getZ(), ModSounds.TECH_BOOP.get(),
                SoundSource.PLAYERS, 2.0F, 1.0F);
        return InteractionResult.SUCCESS;
    }

    @Override
    protected InteractionResult compatUse(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        List<BlockPos> locations = getLocations(stack);

        if (locations.isEmpty()) {
            if (!level.isClientSide()) {
                player.sendSystemMessage(prefix().append(Component.translatable("geontm.txt.no_position_set").withStyle(ChatFormatting.RED)));
            }
            return InteractionResult.SUCCESS;
        }

        if (!player.isShiftKeyDown()) {
            AtomicInteger succ = new AtomicInteger();
            // one count per location plus this call, so the summary follows the bleep and the last detonation
            AtomicInteger pending = new AtomicInteger(locations.size() + 1);
            Runnable report = () -> {
                if (pending.decrementAndGet() == 0) {
                    player.sendSystemMessage(prefix().append(Component.literal("Déclenchées : " + succ.get() + "/" + locations.size() + "!")
                            .withStyle(ChatFormatting.YELLOW)));
                }
            };
            if (!level.isClientSide()) {
                for (BlockPos pos : locations) {
                    Runnable fire = () -> {
                        IBomb bomb = IBomb.at(level, pos, level.getBlockState(pos));
                        if (bomb != null) {
                            BombReturnCode ret = GeoNtmEvents.detonate(bomb, level, pos, player);
                            if (ret.wasSuccessful()) succ.incrementAndGet();
                            if (GeneralConfig.enableExtendedLogging) {
                                Constants.LOG.info("[DET] Tried to detonate block at {} / {} / {} by {}!", pos.getX(), pos.getY(),
                                        pos.getZ(), player.getName().getString());
                            }
                        }
                        report.run();
                    };
                    Regions.onOwner((ServerLevel) level, pos, fire);
                }
            }
            level.playSound(null, player.getX(), player.getY(), player.getZ(), ModSounds.TECH_BLEEP.get(),
                    SoundSource.PLAYERS, 1.0F, 1.0F);
            if (!level.isClientSide()) report.run();
        } else {
            POSITIONS.remove(stack);
            level.playSound(null, player.getX(), player.getY(), player.getZ(), ModSounds.TECH_BOOP.get(),
                    SoundSource.PLAYERS, 2.0F, 1.0F);
            if (!level.isClientSide()) {
                player.sendSystemMessage(prefix().append(Component.translatable("geontm.txt.locations_cleared").withStyle(ChatFormatting.RED)));
            }
        }
        return InteractionResult.SUCCESS;
    }

    protected static MutableComponent prefix() {
        return Component.literal("[").withStyle(ChatFormatting.DARK_AQUA)
                .append(Component.translatable("item.geontm.detonator_multi").withStyle(ChatFormatting.DARK_AQUA))
                .append(Component.literal("] ").withStyle(ChatFormatting.DARK_AQUA));
    }

    protected static void addLocation(ItemStack stack, BlockPos pos) {
        List<BlockPos> locations = new ArrayList<>(getLocations(stack));
        locations.add(pos);
        POSITIONS.set(stack, List.copyOf(locations));
    }

    public static List<BlockPos> getLocations(ItemStack stack) {
        return POSITIONS.getOr(stack, List.of());
    }
}
