package fr.geoventure.geontm.items.tool;

import fr.geoventure.geontm.items.ModItems;
import fr.geoventure.geontm.tileentity.machine.TileEntityLockableBase;
import fr.geoventure.geocore.world.Compat;
import fr.geoventure.geocore.world.CompatItem;
import fr.geoventure.geocore.world.CompatTooltipContext;
import net.minecraft.ChatFormatting;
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
import fr.geoventure.geontm.util.LockTargets;

/**
 * The key imitation kit. Port of 1.7.10's {@code ItemCounterfeitKeys}: used on a locked, cheesable
 * {@link TileEntityLockableBase} it turns itself into a counterfeit key with the lock's pins and hands
 * the player a second copy. Elaborate (non-cheesable) locks refuse with the old chat lines.
 */
public class ItemCounterfeitKeys extends CompatItem {

    public ItemCounterfeitKeys(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        Level level = context.getLevel();
        BlockPos pos = context.getClickedPos();
        Player player = context.getPlayer();
        if (player == null) return InteractionResult.TRY_WITH_EMPTY_HAND;

        BlockEntity te = LockTargets.coreAt(level, pos);

        if (te instanceof TileEntityLockableBase locked) {

            if (locked.isLocked() && locked.cheesable) {
                if (!level.isClientSide()) {
                    ItemStack st = new ItemStack(ModItems.key_fake.get());
                    ItemKeyPin.setPins(st, locked.getPins());

                    player.getInventory().setItem(Compat.selectedSlot(player), st.copy());

                    if (!player.getInventory().add(st.copy())) {
                        player.drop(st.copy(), false, net.minecraft.util.Prediction.SERVER_ONLY);
                    }

                    player.inventoryMenu.broadcastChanges();
                }

                player.swing(context.getHand(), net.minecraft.world.item.component.SwingAnimation.DEFAULT, false);

                return InteractionResult.SUCCESS;
            } else if (!locked.cheesable) {
                if (!level.isClientSide()) {
                    player.sendSystemMessage(Component.literal("This lock is too elaborate for a counterfeit key to be made")
                            .withStyle(ChatFormatting.LIGHT_PURPLE));
                    player.sendSystemMessage(Component.literal("Perhaps there is another way around here to unlock it")
                            .withStyle(ChatFormatting.LIGHT_PURPLE));
                }
            }
        }

        return InteractionResult.TRY_WITH_EMPTY_HAND;
    }

    @Override
    protected void appendCompatHoverText(ItemStack stack, CompatTooltipContext context,
                                         List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.literal("Use on a locked container to create two counterfeit keys!"));
    }
}
