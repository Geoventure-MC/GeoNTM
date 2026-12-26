package fr.geoventure.geontm.items.armor;

import fr.geoventure.geontm.util.Txt;
import fr.geoventure.geontm.handler.ArmorModHandler;
import fr.geoventure.geocore.world.CompatTooltipContext;
import fr.geoventure.geocore.world.Effects;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;

/** 1.7 {@code ItemModMilk} (Bottle of Spider Milk): strips every harmful effect, every tick, on both sides. */
public class ItemModMilk extends ItemArmorMod {

    public ItemModMilk(Item.Properties properties) {
        super(ArmorModHandler.extra, true, true, true, true, properties);
    }

    @Override
    protected void appendCompatHoverText(ItemStack stack, CompatTooltipContext context,
                                         List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(coloured(ChatFormatting.WHITE, Txt.s("geontm.txt.removes_bad_potion_effects_2")));
        tooltip.add(Component.empty());
        super.appendCompatHoverText(stack, context, tooltip, flag);
    }

    @Override
    public void addArmorModDescription(List<Component> tooltip, ItemStack stack, ItemStack armor) {
        tooltip.add(modLine(ChatFormatting.WHITE, stack, Txt.s("geontm.txt.removes_bad_potion_effects")));
    }

    @Override
    public void modUpdate(LivingEntity entity, ItemStack armor) {
        List<Object> bad = new ArrayList<>();
        for (MobEffectInstance effect : entity.getActiveEffects()) {
            if (Effects.isHarmful(effect)) bad.add(Effects.kind(effect));
        }
        for (Object kind : bad) Effects.remove(entity, kind);
    }
}
