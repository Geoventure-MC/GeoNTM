package fr.geoventure.geontm.inventory.gui;

import fr.geoventure.geocore.gui.CompatContainerScreen;
import fr.geoventure.geocore.gui.GuiDraw;
import fr.geoventure.geontm.inventory.container.ContainerCrate;
import fr.geoventure.geontm.tileentity.machine.storage.CrateType;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

/**
 * Client screen for the storage crates. One screen serves all three: it sizes itself and picks its
 * background texture / label colours from the menu's {@link CrateType} (ported from the 1.12.2
 * {@code GUICrateBase}, which read the same constants off the crate tile). 26.1 render API
 * (extractBackground + blit; labels via extractLabels).
 */
public class GUICrate extends CompatContainerScreen<ContainerCrate> {

    protected final CrateType type;

    public GUICrate(ContainerCrate menu, Inventory playerInventory, Component title) {
        super(menu, playerInventory, title, menu.getCrateType().guiWidth, menu.getCrateType().guiHeight);
        this.type = menu.getCrateType();
    }

    @Override
    public void extractBackground(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        GuiDraw.blit(graphics, type.texture, this.leftPos, this.topPos, 0.0F, 0.0F,
                this.imageWidth, this.imageHeight, 256, 256);
    }

    @Override
    protected void extractLabels(GuiGraphicsExtractor graphics, int mouseX, int mouseY) {
        // Title centred in the type's colour; player-inventory label at the type's offset/colour.
        GuiDraw.text(graphics, this.font, this.title, (this.imageWidth - this.font.width(this.title)) / 2, this.titleLabelY,
                0xFF000000 | type.titleColor, false);
        GuiDraw.text(graphics, this.font, this.playerInventoryTitle, type.inventoryLabelX, this.imageHeight - 96 + 2,
                0xFF000000 | type.inventoryLabelColor, false);
    }
}
