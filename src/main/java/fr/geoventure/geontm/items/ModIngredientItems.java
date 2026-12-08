package fr.geoventure.geontm.items;

import fr.geoventure.geontm.registration.Presets;
import fr.geoventure.geontm.registration.Reg;
import fr.geoventure.geontm.Constants;
import fr.geoventure.geontm.creativetabs.GeoNtmTab;
import fr.geoventure.geontm.creativetabs.ModTabs;
import fr.geoventure.geontm.items.ItemEnums.EnumAshType;
import fr.geoventure.geontm.items.ItemEnums.EnumIngotMetal;
import fr.geoventure.geontm.items.ItemEnums.EnumPartType;
import fr.geoventure.geontm.items.machine.ItemBattery;
import fr.geoventure.geocore.registry.DeferredRegister;
import fr.geoventure.geocore.registry.RegistryObject;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

import java.util.EnumMap;
import java.util.Locale;
import java.util.Map;

/** Hand-registered item families that need variant behavior or escaped generated-item ownership. */
public final class ModIngredientItems {

    private ModIngredientItems() {}

    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(Constants.MOD_ID);
    private static final Reg REG = Reg.of(ITEMS);
    private static final Map<EnumPartType, RegistryObject<Item>> PARTS = new EnumMap<>(EnumPartType.class);
    private static final Map<EnumAshType, RegistryObject<Item>> ASHES = new EnumMap<>(EnumAshType.class);

    /** 1.7 {@code ItemAmatExtractor}: an empty item, stack size 1, no creative tab. */
    public static final RegistryObject<Item> BISMUTH_TOOL = REG.simpleItem("bismuth_tool", p -> p.stacksTo(1))
            .transform(Presets.sprite());
    /** 1.7 {@code memory}: a battery holding {@code Long.MAX_VALUE / 100}, no creative tab. */
    public static final RegistryObject<ItemBattery> MEMORY = REG.item("memory",
                    (Item.Properties p) -> new ItemBattery(p, Long.MAX_VALUE / 100L, 100000000000000L, 100000000000000L),
                    p -> p.stacksTo(1))
            .transform(Presets.sprite("geontm:items/mo8_anim"));

    static {
        for (EnumPartType type : EnumPartType.VALUES) {
            String name = type.name().toLowerCase(Locale.ROOT);
            // the 1.7 metadata sprites keep their dotted names: part_generic.<type>
            RegistryObject<Item> item = REG.item("part_generic_" + name)
                    .transform(Presets.sprite("geontm:items/part_generic." + name));
            PARTS.put(type, item);
            ModTabs.addTo(GeoNtmTab.MATERIALS, item);
        }
        for (EnumAshType type : EnumAshType.VALUES) {
            String name = type.name().toLowerCase(Locale.ROOT);
            RegistryObject<Item> item = REG.item("powder_ash_" + name)
                    .transform(Presets.sprite("geontm:items/powder_ash." + name));
            ASHES.put(type, item);
            ModTabs.addTo(GeoNtmTab.MATERIALS, item);
        }
        for (EnumIngotMetal type : EnumIngotMetal.VALUES) {
            String name = type.name().toLowerCase(Locale.ROOT);
            REG.item("ingot_metal_" + name).transform(Presets.sprite("geontm:items/ingot_metal." + name));
        }
    }

    public static Item part(EnumPartType type) {
        return PARTS.get(type).get();
    }

    public static ItemStack part(EnumPartType type, int count) {
        return new ItemStack(part(type), count);
    }

    public static Item ash(EnumAshType type) {
        return ASHES.get(type).get();
    }

    public static ItemStack ash(EnumAshType type, int count) {
        return new ItemStack(ash(type), count);
    }

    public static void init() {}
}
