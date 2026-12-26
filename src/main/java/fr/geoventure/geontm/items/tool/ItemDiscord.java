package fr.geoventure.geontm.items.tool;

import fr.geoventure.geocore.world.CompatItem;
import fr.geoventure.geocore.world.CompatTooltipContext;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.Shapes;
import org.jspecify.annotations.Nullable;

import java.util.List;

/**
 * 1.7 {@code ItemDiscord}, the Rod of Discord: teleports the user onto the block face it looks at, up to
 * 100 blocks away ({@code Library.rayTrace(player, 100, 1)}), one block out along the hit face and one
 * down, with the enderman teleport sound at both ends and 32 portal particles. Looking at nothing, it
 * takes the face through which the ray enters its last cell ({@link #target}).
 */
public class ItemDiscord extends CompatItem {

    public ItemDiscord(Properties properties) {
        super(properties);
    }

    @Override
    protected InteractionResult compatUse(Level world, Player player, InteractionHand hand) {
        BlockHitResult hit = target(player);

        if (hit != null) {
            if (!world.isClientSide()) {
                if (player.isPassenger()) player.stopRiding();

                Direction dir = hit.getDirection();
                world.playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.ENDERMAN_TELEPORT,
                        SoundSource.PLAYERS, 1.0F, 1.0F);

                Vec3 at = hit.getLocation();
                player.teleportTo(at.x + dir.getStepX(), at.y + dir.getStepY() - 1, at.z + dir.getStepZ());

                world.playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.ENDERMAN_TELEPORT,
                        SoundSource.PLAYERS, 1.0F, 1.0F);
                player.resetFallDistance();
            }

            for (int i = 0; i < 32; ++i) {
                world.addParticle(ParticleTypes.PORTAL, player.getX(), player.getY() + player.getRandom().nextDouble() * 2.0D,
                        player.getZ(), player.getRandom().nextGaussian(), 0.0D, player.getRandom().nextGaussian());
            }
        }

        // 1.7 returned the stack without starting a use: no swing, no consumption
        return InteractionResult.SUCCESS;
    }

    /**
     * 1.7 {@code Library.rayTrace(player, 100, 1)}, whose {@code returnLastUncollidableBlock} turns an all-air ray
     * into the face through which it enters its final cell; null only when the ray misses that cell's box.
     */
    protected static @Nullable BlockHitResult target(Player player) {
        HitResult hit = player.pick(100, 1.0F, false);
        if (hit.getType() == HitResult.Type.BLOCK) return (BlockHitResult) hit;
        Vec3 from = player.getEyePosition(1.0F);
        Vec3 to = from.add(player.getViewVector(1.0F).scale(100.0D));
        return Shapes.block().clip(from, to, BlockPos.containing(to));
    }

    @Override
    protected void appendCompatHoverText(ItemStack stack, CompatTooltipContext context, List<Component> list,
                                         TooltipFlag flag) {
        list.add(Component.translatable("geontm.txt.i_ve_seen_the_rod_of_discord_and_honestly").withStyle(ChatFormatting.YELLOW, ChatFormatting.ITALIC));
        list.add(Component.translatable("geontm.txt.it_s_not_as_amazing_as_people_say").withStyle(ChatFormatting.YELLOW, ChatFormatting.ITALIC));
        list.add(Component.literal(""));
        list.add(Component.translatable("geontm.txt.rod_of_discord_is_crucial_in_so_many_boss_fi").withStyle(ChatFormatting.RED, ChatFormatting.ITALIC));
        list.add(Component.translatable("geontm.txt.imagine_getting_coiled_by_worm_bosses").withStyle(ChatFormatting.RED, ChatFormatting.ITALIC));
        list.add(Component.literal(""));
        list.add(Component.translatable("geontm.txt.oh_you_mean_the_terraria_item").withStyle(ChatFormatting.YELLOW, ChatFormatting.ITALIC));
        list.add(Component.translatable("geontm.txt.idk_about_that_thing").withStyle(ChatFormatting.YELLOW, ChatFormatting.ITALIC));
    }
}
