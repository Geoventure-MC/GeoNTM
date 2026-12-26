package fr.geoventure.geontm.items.armor;

import fr.geoventure.geontm.util.Txt;
import fr.geoventure.geontm.handler.ArmorModHandler;
import fr.geoventure.geocore.world.ArmorSlot;
import fr.geoventure.geocore.world.Armors;
import fr.geoventure.geocore.world.Attributes;
import fr.geoventure.geocore.world.CompatTooltipContext;
import fr.geoventure.geocore.world.Effects;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;

/**
 * 1.7 {@code ItemModServos}: on a chestplate Haste and +50%/+150% attack damage; on leggings +25%/+50%
 * speed and Jump Boost. The damage and speed bonuses are legacy operation 2 (multiply total).
 */
public class ItemModServos extends ItemArmorMod {

    protected final boolean desh;

    public ItemModServos(boolean desh, Item.Properties properties) {
        super(ArmorModHandler.servos, false, true, true, false, properties);
        this.desh = desh;
    }

    @Override
    protected void appendCompatHoverText(ItemStack stack, CompatTooltipContext context,
                                         List<Component> tooltip, TooltipFlag flag) {
        if (!desh) {
            tooltip.add(coloured(ChatFormatting.DARK_PURPLE, Txt.s("geontm.txt.chestplate_haste_i_damage_50pct")));
            tooltip.add(coloured(ChatFormatting.DARK_PURPLE, Txt.s("geontm.txt.leggings_speed_25pct_jump_ii")));
        } else {
            tooltip.add(coloured(ChatFormatting.DARK_PURPLE, Txt.s("geontm.txt.chestplate_haste_iii_damage_150pct")));
            tooltip.add(coloured(ChatFormatting.DARK_PURPLE, Txt.s("geontm.txt.leggings_speed_50pct_jump_iii")));
        }
        tooltip.add(Component.empty());
        super.appendCompatHoverText(stack, context, tooltip, flag);
    }

    @Override
    public void addArmorModDescription(List<Component> tooltip, ItemStack stack, ItemStack armor) {
        ArmorSlot slot = slotOf(armor);
        if (slot == ArmorSlot.CHESTPLATE) {
            tooltip.add(modLine(ChatFormatting.DARK_PURPLE, stack, desh ? Txt.s("geontm.txt.haste_iii_damage_150pct") : Txt.s("geontm.txt.haste_i_damage_50pct")));
        }
        if (slot == ArmorSlot.LEGGINGS) {
            tooltip.add(modLine(ChatFormatting.DARK_PURPLE, stack, desh ? Txt.s("geontm.txt.speed_50pct_jump_iii") : Txt.s("geontm.txt.speed_25pct_jump_ii")));
        }
    }

    @Override
    public void modUpdate(LivingEntity entity, ItemStack armor) {
        ArmorSlot slot = slotOf(armor);
        if (slot == ArmorSlot.CHESTPLATE) Effects.add(entity, Effects.haste(), 60, desh ? 2 : 0);
        if (slot == ArmorSlot.LEGGINGS) Effects.add(entity, Effects.jumpBoost(), 60, desh ? 2 : 1);
    }

    @Override
    public void collectModifiers(ItemStack armor, ArmorSlot slot, List<Modifier> modifiers) {
        if (slot == ArmorSlot.CHESTPLATE)
            modifiers.add(new Modifier(Modifier.ATTACK_DAMAGE, desh ? 1.5D : 0.5D, Attributes.Op.MULTIPLY_TOTAL));
        if (slot == ArmorSlot.LEGGINGS)
            modifiers.add(new Modifier(Modifier.MOVEMENT_SPEED, desh ? 0.5D : 0.25D, Attributes.Op.MULTIPLY_TOTAL));
    }

    protected static ArmorSlot slotOf(ItemStack armor) {
        return Armors.slotOf(armor);

    }
}
