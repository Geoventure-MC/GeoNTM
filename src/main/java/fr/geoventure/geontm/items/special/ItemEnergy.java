package fr.geoventure.geontm.items.special;

import fr.geoventure.geontm.advancement.GeoNtmCriteria;
import fr.geoventure.geontm.handler.ConsumableTreatment;
import fr.geoventure.geontm.handler.ConsumableTreatment.Context;
import fr.geoventure.geontm.handler.ConsumableTreatments;
import fr.geoventure.geontm.explosion.vanillant.ExplosionVNT;
import fr.geoventure.geontm.explosion.vanillant.standard.BlockAllocatorStandard;
import fr.geoventure.geontm.explosion.vanillant.standard.BlockProcessorStandard;
import fr.geoventure.geontm.explosion.vanillant.standard.DropChanceMutatorStandard;
import fr.geoventure.geontm.explosion.vanillant.standard.EntityProcessorCross;
import fr.geoventure.geontm.explosion.vanillant.standard.PlayerProcessorStandard;
import fr.geoventure.geontm.items.ModConsumableTailItems;
import fr.geoventure.geontm.particle.helper.ExplosionCreator;
import fr.geoventure.geocore.hook.Hook;
import fr.geoventure.geocore.world.CompatItem;
import fr.geoventure.geocore.world.CompatTooltipContext;
import fr.geoventure.geocore.world.ItemStacks;

import java.util.function.Function;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

import java.util.List;

/**
 * 1.12.2's ItemEnergy: cans, bottles and coffee drunk over 32 ticks, the bottles only with an opener in the inventory.
 * Each drink's effects, its can or bottle and its ring pull or cap are its {@code geontm:consumable_treatment}.
 */
public final class ItemEnergy extends CompatItem implements ConsumableTreatments.Handled {
    public enum Container { NONE, CAN, BOTTLE }

    private final String id;
    private final Container container;

    public ItemEnergy(Item.Properties properties, String id, Container container) {
        super(properties);
        this.id = id;
        this.container = container;
    }

    @Override
    protected int compatUseDuration(ItemStack stack, LivingEntity entity) {
        return 32;
    }

    @Override
    protected UseAnimation compatUseAnimation(ItemStack stack) {
        return UseAnimation.DRINK;
    }

    @Override
    protected InteractionResult compatUse(Level level, Player player, InteractionHand hand) {
        if (ConsumableTreatments.blocked(this, player)) return InteractionResult.TRY_WITH_EMPTY_HAND;
        if (container == Container.BOTTLE && !hasBottleOpener(player)) return InteractionResult.TRY_WITH_EMPTY_HAND;
        player.startUsingItem(hand);
        return InteractionResult.CONSUME;
    }

    /** Effects, the can or bottle and its ring pull or cap are the treatment; the chocolate milk's blast is not data. */
    @Override
    public ItemStack finishUsingItem(ItemStack stack, Level level, LivingEntity entity) {
        if (!(level instanceof ServerLevel server) || !(entity instanceof Player player)) return stack;
        ItemStack drunk = stack.copyWithCount(1);
        if (id.equals("chocolate_milk")) blast(server, player);
        ConsumableTreatment treatment = ConsumableTreatments.of(this);
        Context context = Context.consume(server, player, stack);
        // ItemStack applies native use remainders after this method; the treatment must not hand out a second one.
        if (!ItemStacks.hasUseRemainder(stack)) {
            context.fallbackRemainder(emptyFor(id));
        }
        if (treatment != null) treatment.run(context);
        // 1.7 achRadium fires inside coffee_radium's onEaten branch; the criterion names the coffee
        if (id.equals("coffee_radium") && player instanceof ServerPlayer drinker) {
            GeoNtmCriteria.CONSUMED.fire(drinker, drunk);
        }
        return context.result;
    }

    /**
     * What a drink without a can or bottle leaves (ADDON-API-INVENTORY H-75), by its id ({@code "coffee"}); the first
     * non-null item wins, none leaves nothing (1.7). GEONTM registers none; NTM: Space gives coffee its mug. A treatment's
     * {@code consume_item} that names a remainder wins over it.
     */
    public static final Hook<Function<String, Item>> EMPTY = Hook.notifying();

    private static Item emptyFor(String id) {
        for (Function<String, Item> listener : EMPTY) {
            Item given = listener.apply(id);
            if (given != null) return given;
        }
        return null;
    }

    private static boolean hasBottleOpener(Player player) {
        for (int slot = 0; slot < player.getInventory().getContainerSize(); slot++)
            if (player.getInventory().getItem(slot).is(ModConsumableTailItems.bottle_opener.get())) return true;
        if (player.getOffhandItem().is(ModConsumableTailItems.bottle_opener.get())) return true;
        return false;
    }

    /** 1.7: "Totally not made from nitroglycerine." A size-50 blast at chest height that drops nothing. */
    private static void blast(ServerLevel level, Player player) {
        double y = player.getY() + player.getBbHeight() / 2;
        ExplosionCreator.composeEffectStandard(level, player.getX(), y, player.getZ());
        ExplosionVNT xnt = new ExplosionVNT(level, player.getX(), y, player.getZ(), 50F);
        xnt.setBlockAllocator(new BlockAllocatorStandard(32));
        xnt.setBlockProcessor(new BlockProcessorStandard().withChance(new DropChanceMutatorStandard(0F)));
        xnt.setEntityProcessor(new EntityProcessorCross(5D));
        xnt.setPlayerProcessor(new PlayerProcessorStandard());
        xnt.explode();
    }

    @Override
    protected void appendCompatHoverText(ItemStack stack, CompatTooltipContext context,
                                         List<Component> tooltip, TooltipFlag flag) {
        switch (id) {
            case "can_smart" -> tooltip.add(Component.translatable("geontm.txt.cheap_and_full_of_bubbles"));
            case "can_creature" -> tooltip.add(Component.translatable("geontm.txt.basically_gasoline_in_a_tin_can"));
            case "can_redbomb" -> tooltip.add(Component.translatable("geontm.txt.liquefied_explosives"));
            case "can_mrsugar" -> tooltip.add(Component.translatable("geontm.txt.an_intellectual_drink_for_the_chosen_ones"));
            case "can_overcharge" -> tooltip.add(Component.translatable("geontm.txt.possible_side_effects_include_heart_attacks"));
            case "can_luna" -> tooltip.add(Component.translatable("geontm.txt.contains_actual_selenium_and_star_metal_tast"));
            case "can_bepis" -> tooltip.add(Component.translatable("geontm.txt.beppp"));
            case "can_breen" -> tooltip.add(Component.translatable("geontm.txt.don_t_drink_the_water_they_put_something_in"));
            case "chocolate_milk" -> {
                tooltip.add(Component.translatable("geontm.txt.regular_chocolate_milk_safe_to_drink"));
                tooltip.add(Component.translatable("geontm.txt.totally_not_made_from_nitroglycerine"));
            }
            case "bottle_nuka" -> tooltip.add(Component.translatable("geontm.txt.contains_about_210_kcal_and_1500_msv"));
            case "bottle_cherry" -> tooltip.add(Component.translatable("geontm.txt.now_with_severe_radiation_poisoning_in_every"));
            case "bottle_quantum" -> tooltip.add(Component.translatable("geontm.txt.comes_with_a_colorful_mix_of_over_70_isotope"));
            case "bottle2_korl" -> tooltip.add(Component.translatable("geontm.txt.contains_actual_orange_juice"));
            case "bottle2_fritz" -> tooltip.add(Component.translatable("geontm.txt.moremore_caffeine"));
            case "bottle_sparkle" -> tooltip.add(Component.translatable("geontm.txt.the_most_delicious_beverage_in_the_wasteland"));
            case "bottle_rad" -> tooltip.add(Component.translatable("geontm.txt.tastes_like_radish_and_radiation"));
            default -> { }
        }
        if (container == Container.BOTTLE) tooltip.add(Component.translatable("geontm.txt.requires_bottle_opener"));
    }
}
