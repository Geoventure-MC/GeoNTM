package fr.geoventure.geontm.items.armor;

import fr.geoventure.geontm.util.Txt;
import fr.geoventure.geontm.handler.ArmorModHandler;
import fr.geoventure.geocore.world.CompatTooltipContext;
import fr.geoventure.geocore.world.Effects;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;

/** 1.7 {@code ItemModSerum}: trades any poison for five seconds of Strength V. */
public class ItemModSerum extends ItemArmorMod {

    public ItemModSerum(Item.Properties properties) {
        super(ArmorModHandler.extra, true, true, true, true, properties);
    }

    @Override
    protected void appendCompatHoverText(ItemStack stack, CompatTooltipContext context,
                                         List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(coloured(ChatFormatting.GREEN, Txt.s("geontm.txt.cures_poison_and_gives_strength")));
        tooltip.add(Component.empty());
        super.appendCompatHoverText(stack, context, tooltip, flag);
    }

    @Override
    public void addArmorModDescription(List<Component> tooltip, ItemStack stack, ItemStack armor) {
        tooltip.add(modLine(ChatFormatting.BLUE, stack, Txt.s("geontm.txt.replaces_poison_with_strength")));
    }

    @Override
    public void modUpdate(LivingEntity entity, ItemStack armor) {
        if (!entity.level().isClientSide() && Effects.has(entity, MobEffects.POISON)) {
            Effects.remove(entity, MobEffects.POISON);
            Effects.add(entity, Effects.strength(), 100, 4);
        }
    }
}
