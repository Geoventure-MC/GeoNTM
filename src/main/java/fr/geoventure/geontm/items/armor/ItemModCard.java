package fr.geoventure.geontm.items.armor;

import fr.geoventure.geontm.util.Txt;
import fr.geoventure.geontm.handler.ArmorModEvents;
import fr.geoventure.geontm.handler.ArmorModHandler;
import fr.geoventure.geontm.items.ModArmorModItems;
import fr.geoventure.geocore.world.CompatTooltipContext;
import fr.geoventure.geocore.world.DamageEvents;
import fr.geoventure.geocore.world.Sounds;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;

/**
 * 1.7 {@code ItemModCard}: the Ace of Spades (33% chance a gun does not consume ammo, read by
 * {@code IMagazine.shouldUseUpTrenchie}) and the Queen of Spades (33% chance to tank a hit outright).
 * Upstream hid both from the creative tab; they came from the red room and the pedestal only.
 */
public class ItemModCard extends ItemArmorMod {

    protected final boolean queen;

    public ItemModCard(boolean queen, Item.Properties properties) {
        super(ArmorModHandler.helmet_only, true, true, false, false, properties);
        this.queen = queen;
    }

    @Override
    protected void appendCompatHoverText(ItemStack stack, CompatTooltipContext context,
                                         List<Component> tooltip, TooltipFlag flag) {
        if (!queen) {
            tooltip.add(coloured(ChatFormatting.RED, Txt.s("geontm.txt.top_of_the_line")));
            tooltip.add(coloured(ChatFormatting.RED, Txt.s("geontm.txt.guns_now_have_a_33pct_chance_to_not_consume")));
        } else {
            tooltip.add(coloured(ChatFormatting.RED, Txt.s("geontm.txt.power_4")));
            tooltip.add(coloured(ChatFormatting.RED, Txt.s("geontm.txt.adds_a_33pct_chance_to_tank_damage_with_no_c")));
        }
        tooltip.add(Component.empty());
        super.appendCompatHoverText(stack, context, tooltip, flag);
    }

    @Override
    public void addArmorModDescription(List<Component> tooltip, ItemStack stack, ItemStack armor) {
        // Upstream's card line has no two-space indent, unlike every other module.
        tooltip.add(stack.getHoverName().copy().withStyle(ChatFormatting.RED));
    }

    @Override
    public void modDamage(DamageEvents.DamageEvent event, ItemStack armor) {
        if (queen && event.entity().getRandom().nextInt(3) == 0 && event.entity() instanceof Player player) {
            ArmorModEvents.plink(player, Sounds.minecraft("entity.item.break"), 0.5F,
                    1.0F + player.getRandom().nextFloat() * 0.5F);
            event.setAmount(0);
            event.cancel();
        }
    }

    /** 1.7 {@code ArmorTrenchmaster.hasAoS}: an Ace of Spades in the helmet's helmet-only slot. */
    public static boolean hasAoS(Player player) {
        if (player == null) return false;
        ItemStack helmet = player.getItemBySlot(EquipmentSlot.HEAD);
        if (helmet.isEmpty()) return false;
        ItemStack mod = ArmorModHandler.pryMod(helmet, ArmorModHandler.helmet_only);
        return mod.getItem() == ModArmorModItems.card_aos.get();
    }
}
