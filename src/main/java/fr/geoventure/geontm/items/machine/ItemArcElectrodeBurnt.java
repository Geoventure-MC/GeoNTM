package fr.geoventure.geontm.items.machine;

import fr.geoventure.geontm.util.Txt;
import fr.geoventure.geocore.world.CompatItem;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

/** The spent metadata variants emitted when a fresh arc electrode is exhausted. */
public class ItemArcElectrodeBurnt extends CompatItem {

    public final ItemArcElectrode.ElectrodeType type;

    public ItemArcElectrodeBurnt(Item.Properties properties, ItemArcElectrode.ElectrodeType type) {
        super(properties);
        this.type = type;
    }

    @Override
    public Component getName(ItemStack stack) {
        return Component.translatable("geontm.txt.molten", Txt.nom(type.displayName));
    }
}
