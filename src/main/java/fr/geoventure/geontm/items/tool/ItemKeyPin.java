package fr.geoventure.geontm.items.tool;

import fr.geoventure.geontm.items.ModItems;
import fr.geoventure.geontm.blocks.ModSecurityContent;
import fr.geoventure.geocore.world.CompatItem;
import fr.geoventure.geocore.world.CompatTooltipContext;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;

import java.util.List;

/**
 * An item carrying a pin configuration: keys, counterfeit keys and padlocks. Port of 1.7.10's
 * {@code ItemKeyPin}; the old {@code pins} NBT integer is the typed {@link ModSecurityContent#KEY_PINS}
 * component. The counterfeit key ({@code key_fake}) can neither be copied nor re-pinned. Only the
 * keys ({@link ItemKey}) open locks; padlocks ({@code ItemLock}) carry pins but are not {@code KeyPins}.
 */
public class ItemKeyPin extends CompatItem {

    public ItemKeyPin(Properties properties) {
        super(properties);
    }

    @Override
    protected void appendCompatHoverText(ItemStack stack, CompatTooltipContext context,
                                         List<Component> tooltip, TooltipFlag flag) {
        if (pins(stack) != 0)
            tooltip.add(Component.translatable("geontm.txt.pin_configuration", String.valueOf(pins(stack))));
        else
            tooltip.add(Component.translatable("geontm.txt.pins_not_set"));

        if (this == ModItems.key_fake.get()) {
            tooltip.add(Component.literal(""));
            tooltip.add(Component.translatable("geontm.txt.pins_can_neither_be_changed_nor_copied"));
        }
    }

    /** The old static {@code getPins}; renamed so {@link ItemKey} can offer the instance-side {@code KeyPins.getPins}. */
    public static int pins(ItemStack stack) {
        return ModSecurityContent.KEY_PINS.getOr(stack, 0);
    }

    public static void setPins(ItemStack stack, int i) {
        ModSecurityContent.KEY_PINS.set(stack, i);
    }

    public boolean canTransfer() {
        return this != ModItems.key_fake.get();
    }
}
