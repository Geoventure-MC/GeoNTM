package fr.geoventure.geontm.items.tool;

import fr.geoventure.geontm.blocks.generic.ModStructureWandBlocks;
import fr.geoventure.geontm.items.ModDataComponents;
import fr.geoventure.geontm.util.SavedIds;
import net.minecraft.world.level.block.Blocks;
import fr.geoventure.geocore.data.Tags;
import fr.geoventure.geocore.world.CompatItem;
import fr.geoventure.geocore.world.CompatTooltipContext;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

import java.util.List;

/**
 * 1.7 {@code ItemWand} ({@code wand_k}, "Construction Wand"): a creative box-fill tool. Crouch-click a block to save
 * it, click one corner, click the other corner and the whole box is set to the saved block. Crouch-click air to save
 * air (1.7 wrote block id 0).
 *
 * <p>The stack keeps 1.7's NBT keys in the persistent-data component. 1.7 saved {@code block} (numeric block id) and
 * {@code meta}; the flattened equivalent of that pair is one block state, so {@code block} holds the global
 * block-state id ({@link Block#getId}) and {@code meta} stays 0. Both are just as world-local as 1.7's numeric ids,
 * and state id 0 is air exactly as block id 0 was.
 *
 * <p>Odd but kept: {@code 0, 0, 0} is the "no position" sentinel, so a corner clicked at the world origin is
 * forgotten; the fill uses setBlock flag 3 (update + notify) for every block, with no size limit.
 *
 * <p>1.7 decided the chat message on the client from the client's copy of the NBT and did the fill on the server.
 * Here the server owns the state and sends the same message, so the two cannot disagree.
 */
public class ItemWand extends CompatItem {

    public ItemWand(Properties properties) {
        super(properties);
    }

    protected static CompoundTag data(ItemStack stack) {
        return ModDataComponents.PERSISTENT_DATA.get(stack).map(CompoundTag::copy).orElse(new CompoundTag());
    }

    protected static String blockName(BlockState state) {
        return state.getBlock().getDescriptionId();
    }

    /** The saved block, by state name (1.7 kept a block id + meta; a numeric state id is never saved, History 19ej-ids). */
    protected static BlockState savedBlock(CompoundTag tag) {
        return SavedIds.getState(tag, "block", Blocks.AIR.defaultBlockState());
    }

    @Override
    protected void appendCompatHoverText(ItemStack stack, CompatTooltipContext context, List<Component> list, TooltipFlag flag) {
        list.add(Component.translatable("geontm.txt.creative_only_item"));
        list.add(Component.translatable("geontm.txt.destruction_brings_creation"));
        list.add(Component.translatable("geontm.txt.set_positions_with_right_click"));
        list.add(Component.translatable("geontm.txt.set_block_with_shift_right_click"));

        CompoundTag tag = ModDataComponents.PERSISTENT_DATA.get(stack).orElse(null);
        int x = tag == null ? 0 : Tags.getIntOr(tag, "x", 0);
        int y = tag == null ? 0 : Tags.getIntOr(tag, "y", 0);
        int z = tag == null ? 0 : Tags.getIntOr(tag, "z", 0);

        if (tag != null && !(x == 0 && y == 0 && z == 0)) {
            list.add(Component.translatable("geontm.txt.pos", String.valueOf(x), String.valueOf(y), String.valueOf(z)));
        } else {
            list.add(Component.translatable("geontm.txt.positions_not_set"));
        }
        if (tag != null) {
            list.add(Component.translatable("geontm.txt.block_saved", String.valueOf(blockName(savedBlock(tag)))));
        }
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        Player player = context.getPlayer();
        Level level = context.getLevel();
        if (player == null) return InteractionResult.TRY_WITH_EMPTY_HAND;
        if (level.isClientSide()) return InteractionResult.SUCCESS;

        ItemStack stack = context.getItemInHand();
        BlockPos pos = context.getClickedPos();
        int x = pos.getX(), y = pos.getY(), z = pos.getZ();
        CompoundTag tag = data(stack);

        if (player.isShiftKeyDown()) {
            SavedIds.putState(tag, "block", level.getBlockState(pos));
            tag.putInt("meta", 0);
            player.sendSystemMessage(Component.translatable("geontm.txt.set_block", String.valueOf(blockName(savedBlock(tag)))));
        } else {
            if (Tags.getIntOr(tag, "x", 0) == 0 && Tags.getIntOr(tag, "y", 0) == 0 && Tags.getIntOr(tag, "z", 0) == 0) {
                tag.putInt("x", x);
                tag.putInt("y", y);
                tag.putInt("z", z);
                player.sendSystemMessage(Component.translatable("geontm.txt.position_set"));
            } else {
                int ox = Tags.getIntOr(tag, "x", 0);
                int oy = Tags.getIntOr(tag, "y", 0);
                int oz = Tags.getIntOr(tag, "z", 0);

                tag.putInt("x", 0);
                tag.putInt("y", 0);
                tag.putInt("z", 0);

                BlockState state = savedBlock(tag);
                // 1.7: block == ModBlocks.wand_air only fills air
                boolean replaceAir = state.is(ModStructureWandBlocks.wand_air.get());
                BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();

                for (int i = Math.min(ox, x); i <= Math.max(ox, x); i++) {
                    for (int j = Math.min(oy, y); j <= Math.max(oy, y); j++) {
                        for (int k = Math.min(oz, z); k <= Math.max(oz, z); k++) {
                            cursor.set(i, j, k);
                            if (replaceAir && !level.getBlockState(cursor).isAir()) continue;
                            level.setBlock(cursor, state, 3);
                        }
                    }
                }
                player.sendSystemMessage(Component.translatable("geontm.txt.selection_filled"));
            }
        }

        ModDataComponents.PERSISTENT_DATA.set(stack, tag);
        return InteractionResult.SUCCESS;
    }

    @Override
    protected InteractionResult compatUse(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        CompoundTag tag = data(stack);

        if (player.isShiftKeyDown() && !level.isClientSide()) {
            SavedIds.putState(tag, "block", Blocks.AIR.defaultBlockState()); // 1.7 block id 0 = air
            tag.putInt("meta", 0);
            player.sendSystemMessage(Component.translatable("geontm.txt.set_block", String.valueOf(blockName(Blocks.AIR.defaultBlockState()))));
        }
        // 1.7 created an empty tag on any right-click, which makes the "Block saved" tooltip line appear.
        if (!level.isClientSide()) ModDataComponents.PERSISTENT_DATA.set(stack, tag);

        return InteractionResult.TRY_WITH_EMPTY_HAND;
    }
}
