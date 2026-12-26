package fr.geoventure.geontm.items.armor;

import fr.geoventure.geontm.util.Txt;
import fr.geoventure.geontm.handler.ArmorModHandler;
import fr.geoventure.geocore.world.CompatTooltipContext;
import fr.geoventure.geocore.world.DamageEvents;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;

/**
 * 1.7 {@code ItemModCharm}: the Charm of Protection halves broadcaster damage, the Meteor Charm negates
 * it. Their meteor behaviour is {@link fr.geoventure.geontm.handler.BossSpawnHandler#strike}: worn as a helmet mod (or on a
 * pedestal within 100 blocks), the Meteor Charm cancels a strike and the Charm of Protection diverts it.
 */
public class ItemModCharm extends ItemArmorMod {

    protected final boolean meteor;

    public ItemModCharm(boolean meteor, Item.Properties properties) {
        super(ArmorModHandler.helmet_only, true, true, false, false, properties);
        this.meteor = meteor;
    }

    @Override
    protected void appendCompatHoverText(ItemStack stack, CompatTooltipContext context,
                                         List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(coloured(ChatFormatting.AQUA, Txt.s("geontm.txt.you_feel_blessed")));
        if (!meteor) {
            tooltip.add(coloured(ChatFormatting.AQUA, Txt.s("geontm.txt.diverts_meteors_away_from_the_player")));
            tooltip.add(coloured(ChatFormatting.AQUA, Txt.s("geontm.txt.meteors_no_longer_destroy_blocks")));
            tooltip.add(coloured(ChatFormatting.AQUA, Txt.s("geontm.txt.halves_broadcaster_damage")));
        } else {
            tooltip.add(coloured(ChatFormatting.AQUA, Txt.s("geontm.txt.disables_meteorite_spawning")));
            tooltip.add(coloured(ChatFormatting.AQUA, Txt.s("geontm.txt.negates_broadcaster_damage")));
        }
        super.appendCompatHoverText(stack, context, tooltip, flag);
    }

    @Override
    public void addArmorModDescription(List<Component> tooltip, ItemStack stack, ItemStack armor) {
        tooltip.add(modLine(ChatFormatting.GOLD, stack, ""));
    }

    @Override
    public void modDamage(DamageEvents.DamageEvent event, ItemStack armor) {
        // 1.7 compared against ModDamageSource.broadcast, whose message id was "broadcast".
        if ("broadcast".equals(event.source().getMsgId())) {
            if (!meteor) event.setAmount(event.amount() * 0.5F);
            else event.setAmount(0F);
        }
    }

    public boolean repelsMeteors() {
        return !meteor;
    }

    public boolean stopsMeteors() {
        return meteor;
    }
}
