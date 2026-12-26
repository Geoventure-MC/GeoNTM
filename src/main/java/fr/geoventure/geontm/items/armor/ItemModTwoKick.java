package fr.geoventure.geontm.items.armor;

import fr.geoventure.geontm.util.Txt;
import fr.geoventure.geontm.handler.ArmorModHandler;
import fr.geoventure.geocore.world.CompatTooltipContext;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;

/**
 * 1.7 {@code ItemModTwoKick} (Ballistic Gauntlet): bare-handed punches fire 12 gauge shells from the
 * wearer's inventory. The shot is {@code ArmorModEvents.onPlayerAttack}, upstream's {@code onPlayerPunch}.
 */
public class ItemModTwoKick extends ItemArmorMod {

    public ItemModTwoKick(Item.Properties properties) {
        super(ArmorModHandler.servos, false, true, false, false, properties);
    }

    @Override
    protected void appendCompatHoverText(ItemStack stack, CompatTooltipContext context,
                                         List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable("geontm.txt.i_ve_had_worse").withStyle(ChatFormatting.ITALIC));
        tooltip.add(coloured(ChatFormatting.YELLOW, Txt.s("geontm.txt.punches_fire_12_gauge_shells")));
        tooltip.add(Component.empty());
        super.appendCompatHoverText(stack, context, tooltip, flag);
    }

    @Override
    public void addArmorModDescription(List<Component> tooltip, ItemStack stack, ItemStack armor) {
        tooltip.add(modLine(ChatFormatting.YELLOW, stack, Txt.s("geontm.txt.shotgun_punches")));
    }
}
