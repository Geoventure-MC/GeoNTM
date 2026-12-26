package fr.geoventure.geontm.items.tool;

import fr.geoventure.geontm.util.Txt;
import fr.geoventure.geocore.world.Protection;
import fr.geoventure.geocore.world.Explosions;
import fr.geoventure.geontm.entity.projectile.EntityRubble;
import fr.geoventure.geontm.explosion.vanillant.ExplosionVNT;
import fr.geoventure.geontm.explosion.vanillant.standard.EntityProcessorCrossSmooth;
import fr.geoventure.geontm.explosion.vanillant.standard.PlayerProcessorStandard;
import fr.geoventure.geontm.items.ModMeleeKitItems;
import fr.geoventure.geontm.main.MainRegistry;
import fr.geoventure.geontm.particle.helper.ExplosionCreator;
import fr.geoventure.geontm.potion.ModEffects;
import fr.geoventure.geontm.sound.ModGunSounds;
import fr.geoventure.geocore.world.CompatSwordItem;
import fr.geoventure.geocore.world.CompatTooltipContext;
import fr.geoventure.geocore.world.Compat;
import fr.geoventure.geocore.world.Effects;
import fr.geoventure.geocore.world.ToolTier;
import fr.geoventure.geocore.world.Tools;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

import java.util.List;

/**
 * 1.7 {@code WeaponSpecial}: a vanilla sword whose hit, right-click and tooltip each branch on which item
 * it is. The {@code this == ModItems.x} comparisons are the {@link Kind} passed at registration.
 *
 * <p>1.7's {@code hitEntity} returned {@code false} without calling {@code ItemSword}'s, so none of these
 * wear on an ordinary hit (only the caber's explicit 505). The sword's attack modifier is 1.7
 * {@code ItemSword}'s {@code 4 + material damage}. The Fiend achievement check in {@code onUpdate} is the
 * {@code fiend}/{@code fiend2} advancements' equipment criterion ({@code GeoNtmAdvancementDeclarations}; the same test
 * as {@code ArmorUtil.checkForFiend}).
 */
public class WeaponSpecial extends CompatSwordItem {

    public enum Kind {
        SCHRABIDIUM_HAMMER, ULLAPOOL_CABER, SHIMMER_SLEDGE, SHIMMER_AXE, WOOD_GAVEL, LEAD_GAVEL, DIAMOND_GAVEL,
        MEMESPOON, STOPSIGN, SOPSIGN, CHERNOBYLSIGN, WRENCH_FLIPPED, BOTTLE_OPENER
    }

    protected final Kind kind;

    public WeaponSpecial(Properties properties, ToolTier tier, Kind kind) {
        super(properties, tier, 4.0F + tier.attackDamageBonus(), Tools.SWORD_SPEED, movement(kind), false);
        this.kind = kind;
    }

    /** 1.7 {@code getItemAttributeModifiers}: the hammer, the shimmers and the flipped wrench slow the wielder. */
    protected static double movement(Kind kind) {
        return switch (kind) {
            case SCHRABIDIUM_HAMMER -> -0.5;
            case SHIMMER_SLEDGE, SHIMMER_AXE -> -0.2;
            case WRENCH_FLIPPED -> -0.1;
            default -> 0.0;
        };
    }

    public Kind kind() {
        return kind;
    }

    protected static void playAt(Level level, LivingEntity entity, SoundEvent sound, float volume, float pitch) {
        level.playSound(null, entity.getX(), entity.getY(), entity.getZ(), sound, SoundSource.PLAYERS, volume, pitch);
    }

    @Override
    protected void compatHurtEnemy(ItemStack stack, LivingEntity entity, LivingEntity attacker) {
        Level world = entity.level();
        if (!(world instanceof ServerLevel server)) return;

        switch (kind) {
            case SCHRABIDIUM_HAMMER -> {
                entity.setHealth(0.0F);
                playAt(world, entity, ModMeleeKitItems.BONK.get(), 3.0F, 1.0F);
            }
            case ULLAPOOL_CABER -> {
                // createExplosion(null, x, y, z, 7.5, true): a smoking (block-breaking) blast, no fire
                Explosions.explode(world, null, entity.getX(), entity.getY(), entity.getZ(), 7.5F, false, Level.ExplosionInteraction.TNT);
                Tools.hurt(stack, 505, attacker);
            }
            case SHIMMER_SLEDGE -> {
                push(entity, attacker.getLookAngle().scale(5));
                playAt(world, entity, ModMeleeKitItems.BANG.get(), 3.0F, 1.0F);
            }
            case SHIMMER_AXE -> {
                entity.setHealth(entity.getHealth() / 2);
                playAt(world, entity, ModMeleeKitItems.SLICE.get(), 3.0F, 1.0F);
            }
            case WOOD_GAVEL -> playAt(world, entity, ModGunSounds.WHACK.get(), 3.0F, 1.0F);
            case LEAD_GAVEL -> {
                playAt(world, entity, ModGunSounds.WHACK.get(), 3.0F, 1.0F);
                Effects.addRegistered(entity, ModEffects.LEAD.get(), 15 * 20, 4);
            }
            case DIAMOND_GAVEL -> {
                float ded = entity.getMaxHealth() / 3;
                entity.setHealth(entity.getHealth() - ded);
                playAt(world, entity, ModGunSounds.WHACK.get(), 3.0F, 1.0F);
            }
            case MEMESPOON -> memespoon(server, entity, attacker);
            case STOPSIGN, SOPSIGN -> playAt(world, entity, ModMeleeKitItems.STOP.get(), 1.0F, 1.0F);
            case BOTTLE_OPENER -> {
                // 1.7: one in seven hits blinds (5 min), slows III (5 min), fatigues III (5 min) or nauseates (1 min)
                int i = world.getRandom().nextInt(7);
                if (i == 0) Effects.add(entity, MobEffects.BLINDNESS, 5 * 60 * 20, 0);
                if (i == 1) Effects.add(entity, MobEffects.SLOWNESS, 5 * 60 * 20, 2);
                if (i == 2) Effects.add(entity, MobEffects.MINING_FATIGUE, 5 * 60 * 20, 2);
                if (i == 3) Effects.add(entity, MobEffects.NAUSEA, 1 * 60 * 20, 0);
                // 1.7 NTMSounds.VANILLA_ANVIL ("random.anvil_land")
                playAt(world, entity, SoundEvents.ANVIL_LAND, 3.0F, 1.0F);
            }
            default -> { }
        }
    }

    /** The Market Gardener: crits (a flat 50) while falling, a VNT blast when falling far in survival. */
    protected static void memespoon(ServerLevel world, LivingEntity entity, LivingEntity attacker) {
        if (!(attacker instanceof Player player)) return;

        if (attacker.fallDistance >= 2) {
            playAt(world, entity, ModMeleeKitItems.BANG.get(), 3.0F, 0.75F);
            Compat.hurt(entity, world, world.damageSources().playerAttack(player), 50F);
        }

        if (attacker.fallDistance >= 20 && !player.isCreative()) {
            double y = entity.getY() + entity.getBbHeight() / 2D;
            ExplosionVNT vnt = new ExplosionVNT(world, entity.getX(), y, entity.getZ(), 15, attacker);
            vnt.setEntityProcessor(new EntityProcessorCrossSmooth(1, 150).setupPiercing(25, 0.5F));
            vnt.setPlayerProcessor(new PlayerProcessorStandard());
            ExplosionCreator.composeEffectSmall(world, entity.getX(), y, entity.getZ());
            vnt.explode();
        }
    }

    /** 1.7 added straight onto {@code motionX/Y/Z}; a player target only moves if the server says so. */
    static void push(LivingEntity entity, Vec3 delta) {
        entity.setDeltaMovement(entity.getDeltaMovement().add(delta));
        entity.syncVelocity = true;
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        Level world = context.getLevel();
        BlockPos pos = context.getClickedPos();
        Player player = context.getPlayer();

        if (kind == Kind.SHIMMER_SLEDGE) {
            BlockState state = world.getBlockState(pos);
            if (!state.isAir() && state.getBlock().getExplosionResistance() < 6000 && player != null
                    && Protection.mayAlter(world, pos, Protection.Source.of(player), Protection.Cause.TERRAFORM)) {
                if (!world.isClientSide()) {
                    EntityRubble rubble = new EntityRubble(world, pos.getX() + 0.5F, pos.getY(), pos.getZ() + 0.5F);
                    rubble.setBlockState(state);
                    rubble.setDeltaMovement(rubble.getDeltaMovement().add(player.getLookAngle().scale(5)));
                    world.playSound(null, rubble.getX(), rubble.getY(), rubble.getZ(), ModMeleeKitItems.BANG.get(),
                            SoundSource.PLAYERS, 3.0F, 1.0F);
                    world.addFreshEntity(rubble);
                    world.destroyBlock(pos, false);
                }
            }
            return InteractionResult.SUCCESS;
        }

        if (kind == Kind.SHIMMER_AXE) {
            world.playSound(null, pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, ModMeleeKitItems.KAPENG.get(),
                    SoundSource.PLAYERS, 3.0F, 1.0F);
            if (!world.isClientSide()) {
                Protection.Source source = Protection.Source.of(player);
                timber(world, pos, source);
                timber(world, pos.above(), source);
                timber(world, pos.below(), source);
            }
            return InteractionResult.SUCCESS;
        }

        return super.useOn(context);
    }

    protected static void timber(Level world, BlockPos pos, Protection.Source source) {
        BlockState state = world.getBlockState(pos);
        if (!state.isAir() && state.getBlock().getExplosionResistance() < 6000
                && Protection.mayAlter(world, pos, source, Protection.Cause.TERRAFORM)) {
            world.destroyBlock(pos, false);
        }
    }

    @Override
    protected void appendCompatHoverText(ItemStack stack, CompatTooltipContext context, List<Component> list,
                                         TooltipFlag flag) {
        switch (kind) {
            case SCHRABIDIUM_HAMMER -> {
                list.add(Component.translatable("geontm.txt.even_though_it_says_1000000000"));
                list.add(Component.translatable("geontm.txt.damage_it_s_actually_onehit_anything"));
            }
            case BOTTLE_OPENER -> {
                list.add(Component.translatable("geontm.txt.my_very_own_bottle_opener"));
                list.add(Component.translatable("geontm.txt.use_with_caution"));
            }
            case ULLAPOOL_CABER -> {
                list.add(Component.translatable("geontm.txt.high_yield_scottish_face_removal"));
                list.add(Component.translatable("geontm.txt.a_sober_person_would_throw_it"));
            }
            case SHIMMER_SLEDGE -> {
                if (MainRegistry.polaroidID == 11) {
                    list.add(Component.translatable("geontm.txt.shimmer_no"));
                    list.add(Component.translatable("geontm.txt.drop_that_hammer"));
                    list.add(Component.translatable("geontm.txt.you_re_going_to_hurt_somebody"));
                    list.add(Component.translatable("geontm.txt.shimmer_no"));
                    list.add(Component.translatable("geontm.txt.shimmer_pls"));
                } else {
                    list.add(Component.translatable("geontm.txt.breaks_everything_even_portals"));
                }
            }
            case SHIMMER_AXE -> list.add(Component.literal(MainRegistry.polaroidID == 11
                    ? Txt.s("geontm.txt.shim_s_toolbox_does_an_e_x_p_a_n_d") : Txt.s("geontm.txt.timber")));
            case WRENCH_FLIPPED -> list.add(Component.translatable("geontm.txt.wrench_2_the_wrenchening"));
            case MEMESPOON -> {
                list.add(Component.translatable("geontm.txt.level_10_shovel").withStyle(ChatFormatting.DARK_GRAY));
                list.add(Component.translatable("geontm.txt.deals_crits_while_the_wielder_is_rocket_jump").withStyle(ChatFormatting.AQUA));
                list.add(Component.translatable("geontm.txt.20pct_slower_firing_speed").withStyle(ChatFormatting.RED));
                list.add(Component.translatable("geontm.txt.no_random_critical_hits").withStyle(ChatFormatting.RED));
            }
            case WOOD_GAVEL -> list.add(Component.translatable("geontm.txt.thunk"));
            case LEAD_GAVEL -> list.add(Component.translatable("geontm.txt.you_are_hereby_sentenced_to_lead_poisoning"));
            case DIAMOND_GAVEL -> {
                list.add(Component.translatable("geontm.txt.the_joke_it_makes_sense_now"));
                list.add(Component.literal(""));
                list.add(Component.translatable("geontm.txt.deals_as_much_damage_as_it_needs_to").withStyle(ChatFormatting.BLUE));
            }
            default -> { }
        }
    }
}
