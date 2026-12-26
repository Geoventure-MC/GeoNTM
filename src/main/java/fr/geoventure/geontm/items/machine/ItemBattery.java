package fr.geoventure.geontm.items.machine;

import java.util.ArrayList;
import fr.geoventure.geontm.api.energymk2.IBatteryItem;
import fr.geoventure.geontm.items.ModDataComponents;
import fr.geoventure.geontm.lib.Library;
import fr.geoventure.geocore.world.CompatItem;
import fr.geoventure.geocore.world.CompatTooltipContext;
import java.util.List;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;

/**
 * 1.7 {@code ItemBattery}: a plain HE battery item (the potato battery, PotatOS, the Electronium cube). The charge
 * is the {@link ModDataComponents#BATTERY_CHARGE} component, and like 1.7's NBT an absent charge reads as
 * <em>full</em> - a crafted battery is {@code getFullBattery} without having to carry the number. Setting a
 * charge writes it, so an emptied battery stays empty.
 */
public class ItemBattery extends CompatItem implements IBatteryItem {

    protected final long maxCharge;
    protected final long chargeRate;
    protected final long dischargeRate;

    public ItemBattery(Properties properties, long maxCharge, long chargeRate, long dischargeRate) {
        super(properties);
        this.maxCharge = maxCharge;
        this.chargeRate = chargeRate;
        this.dischargeRate = dischargeRate;
    }

    @Override
    public void chargeBattery(ItemStack stack, long i) {
        setCharge(stack, IBatteryItem.adjustCharge(getCharge(stack), i, getMaxCharge(stack), false));
    }

    @Override
    public void setCharge(ItemStack stack, long i) {
        ModDataComponents.BATTERY_CHARGE.set(stack, IBatteryItem.clampCharge(i, maxCharge));
    }

    @Override
    public void dischargeBattery(ItemStack stack, long i) {
        setCharge(stack, IBatteryItem.adjustCharge(getCharge(stack), i, getMaxCharge(stack), true));
    }

    @Override
    public long getCharge(ItemStack stack) {
        return IBatteryItem.clampCharge(ModDataComponents.BATTERY_CHARGE.get(stack).orElse(maxCharge), maxCharge);
    }

    @Override
    public long getMaxCharge(ItemStack stack) {
        return maxCharge;
    }

    @Override
    public long getChargeRate(ItemStack stack) {
        return chargeRate;
    }

    @Override
    public long getDischargeRate(ItemStack stack) {
        return dischargeRate;
    }

    /** 1.7 getSubItems: chargeable batteries expose empty, dischargeable batteries expose full. */
    public List<ItemStack> creativeStacks() {
        var stacks = new ArrayList<ItemStack>();
        if (chargeRate > 0) stacks.add(emptyStack());
        if (dischargeRate > 0) stacks.add(new ItemStack(this));
        return stacks;
    }

    /** 1.7 {@code getEmptyBattery}. */
    public ItemStack emptyStack() {
        ItemStack stack = new ItemStack(this);
        setCharge(stack, 0);
        return stack;
    }

    // 1.7 always shows the durability bar as the charge level
    @Override
    public boolean isBarVisible(ItemStack stack) {
        return true;
    }

    @Override
    public int getBarWidth(ItemStack stack) {
        return Math.round(13.0F * (float) ((double) getCharge(stack) / (double) maxCharge));
    }

    @Override
    public int getBarColor(ItemStack stack) {
        float f = Math.max(0.0F, (float) ((double) getCharge(stack) / (double) maxCharge));
        return Mth.hsvToRgb(f / 3.0F, 1.0F, 1.0F);
    }

    @Override
    protected void appendCompatHoverText(ItemStack stack, CompatTooltipContext context, List<Component> tooltip,
                                         TooltipFlag flag) {
        tooltip.add(Component.translatable("geontm.txt.energy_stored_he", String.valueOf(Library.getShortNumber(getCharge(stack))), String.valueOf(Library.getShortNumber(maxCharge))));
        tooltip.add(Component.translatable("geontm.txt.charge_rate_he_t", String.valueOf(Library.getShortNumber(chargeRate))));
        tooltip.add(Component.translatable("geontm.txt.discharge_rate_he_t", String.valueOf(Library.getShortNumber(dischargeRate))));
    }
}
