package fr.geoventure.geontm.items.tool;

import fr.geoventure.geontm.blocks.generic.BlockWandStructure.TileEntityWandStructure;
import fr.geoventure.geontm.blocks.generic.ModStructureWandBlocks;
import fr.geoventure.geontm.items.ModDataComponents;
import fr.geoventure.geocore.data.Tags;
import fr.geoventure.geocore.world.CompatItem;
import fr.geoventure.geocore.world.CompatTooltipContext;
import net.minecraft.ChatFormatting;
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
import net.minecraft.world.level.block.state.BlockState;
import fr.geoventure.geontm.util.SavedIds;

import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

/**
 * 1.7 {@code ItemWandS} ({@code wand_s}, "Structure Wand"). Two plain clicks mark a box and drop a configured
 * {@code wand_structure} save block one below its minimum corner; crouch-clicking a block toggles it on the
 * save blacklist; crouch-clicking air clears the blacklist. The custom machine controller also builds its
 * structure when clicked with this wand ({@code BlockCustomMachine}).
 *
 * <p>The blacklist is 1.7's {@code blocks}/{@code metas} int arrays. A 1.7 (block, meta) pair is one flattened
 * block state, so {@code blocks} is a list of block-state names ({@code namespace:block[prop=value]}); a global
 * block-state id is never saved.
 *
 * <p>The second click places a {@code wand_structure} saving block one below the box's minimum corner and hands it
 * the box size and this wand's blacklist; its screen then saves the box as an {@code NBTStructure} file.
 */
public class ItemWandS extends CompatItem {

    public ItemWandS(Properties properties) {
        super(properties);
    }

    protected static CompoundTag data(ItemStack stack) {
        return ModDataComponents.PERSISTENT_DATA.get(stack).map(CompoundTag::copy).orElse(new CompoundTag());
    }

    protected static String blockName(BlockState state) {
        return state.getBlock().getDescriptionId();
    }

    @Override
    protected void appendCompatHoverText(ItemStack stack, CompatTooltipContext context, List<Component> list, TooltipFlag flag) {
        list.add(Component.translatable("geontm.txt.creative_only_item"));
        list.add(Component.translatable("geontm.txt.replication_breeds_decadence"));
        list.add(Component.translatable("geontm.txt.saves_an_area_defined_by_two_right_clicks"));
        list.add(Component.translatable("geontm.txt.adds_a_block_to_the_blacklist_by_crouch_righ"));

        CompoundTag tag = ModDataComponents.PERSISTENT_DATA.get(stack).orElse(null);
        if (tag == null) return;

        int px = Tags.getIntOr(tag, "x", 0);
        int py = Tags.getIntOr(tag, "y", 0);
        int pz = Tags.getIntOr(tag, "z", 0);

        if (px != 0 || py != 0 || pz != 0) {
            list.add(Component.translatable("geontm.txt.from", String.valueOf(px), String.valueOf(py), String.valueOf(pz)).withStyle(ChatFormatting.AQUA));
        } else {
            list.add(Component.translatable("geontm.txt.no_start_position_set").withStyle(ChatFormatting.AQUA));
        }

        Set<BlockState> blocks = getBlocks(tag);
        if (!blocks.isEmpty()) {
            list.add(Component.translatable("geontm.txt.blacklist_2"));
            for (BlockState block : blocks) {
                list.add(Component.literal("- " + blockName(block)).withStyle(ChatFormatting.RED));
            }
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
            BlockState target = level.getBlockState(pos);
            Set<BlockState> blocks = getBlocks(tag);

            if (blocks.contains(target)) {
                blocks.remove(target);
                player.sendSystemMessage(Component.translatable("geontm.txt.removed_from_blacklist", String.valueOf(blockName(target))));
            } else {
                blocks.add(target);
                player.sendSystemMessage(Component.translatable("geontm.txt.added_to_blacklist", String.valueOf(blockName(target))));
            }

            setBlocks(tag, blocks);
        } else {
            int px = Tags.getIntOr(tag, "x", 0);
            int py = Tags.getIntOr(tag, "y", 0);
            int pz = Tags.getIntOr(tag, "z", 0);

            if (px == 0 && py == 0 && pz == 0) {
                setPosition(tag, x, y, z);
                player.sendSystemMessage(Component.translatable("geontm.txt.first_position_set"));
            } else {
                setPosition(tag, 0, 0, 0);

                int minX = Math.min(x, px);
                int minY = Math.min(y, py) - 1;
                int minZ = Math.min(z, pz);

                int sizeX = Math.abs(x - px) + 1;
                int sizeY = Math.abs(y - py) + 1;
                int sizeZ = Math.abs(z - pz) + 1;

                BlockPos at = new BlockPos(minX, minY, minZ);
                level.setBlock(at, ModStructureWandBlocks.wand_structure.get().defaultBlockState(), 3);

                if (level.getBlockEntity(at) instanceof TileEntityWandStructure structure) {
                    structure.sizeX = sizeX;
                    structure.sizeY = sizeY;
                    structure.sizeZ = sizeZ;

                    structure.blacklist = new LinkedHashSet<>();
                    structure.blacklist.addAll(getBlocks(tag));
                    structure.setChanged();
                } else {
                    player.sendSystemMessage(Component.translatable("geontm.txt.could_not_add_a_structure_block"));
                    ModDataComponents.PERSISTENT_DATA.set(stack, tag);
                    return InteractionResult.SUCCESS;
                }

                player.sendSystemMessage(Component.translatable("geontm.txt.structure_block_configured_and_added_at", String.valueOf(minX), String.valueOf(minY), String.valueOf(minZ)));
            }
        }

        ModDataComponents.PERSISTENT_DATA.set(stack, tag);
        return InteractionResult.SUCCESS;
    }

    protected static void setPosition(CompoundTag tag, int x, int y, int z) {
        tag.putInt("x", x);
        tag.putInt("y", y);
        tag.putInt("z", z);
    }

    protected static Set<BlockState> getBlocks(CompoundTag tag) {
        return new LinkedHashSet<>(SavedIds.readStateList(tag, "blocks"));
    }

    protected static void setBlocks(CompoundTag tag, Set<BlockState> blocks) {
        tag.put("blocks", SavedIds.stateList(blocks));
        tag.remove("metas");
    }

    @Override
    protected InteractionResult compatUse(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (level.isClientSide()) return InteractionResult.TRY_WITH_EMPTY_HAND;

        CompoundTag tag = data(stack);
        if (player.isShiftKeyDown()) {
            tag.put("blocks", SavedIds.stateList(List.of()));
            tag.remove("metas");
            player.sendSystemMessage(Component.translatable("geontm.txt.cleared_blacklist"));
        }
        ModDataComponents.PERSISTENT_DATA.set(stack, tag);

        return InteractionResult.TRY_WITH_EMPTY_HAND;
    }
}
