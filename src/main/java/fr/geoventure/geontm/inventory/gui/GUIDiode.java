package fr.geoventure.geontm.inventory.gui;

import fr.geoventure.geontm.util.Txt;
import fr.geoventure.geontm.api.energymk2.IEnergyHandlerMK2.ConnectionPriority;
import fr.geoventure.geontm.tileentity.network.TileEntityNetworkSeparator;
import fr.geoventure.geontm.packet.ControlEventPayload;
import fr.geoventure.geocore.gui.CompatScreen;
import fr.geoventure.geocore.gui.GuiDraw;
import fr.geoventure.geocore.gui.KeyInput;
import fr.geoventure.geocore.gui.MouseInput;
import fr.geoventure.geocore.net.GeoCoreNetwork;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;

/**
 * 1.7's {@code GUIDiode}: a throughput field and a priority button over the dimmed world; closing it
 * sends both to the separator as one control event. Not a container screen.
 */
public final class GUIDiode extends CompatScreen {

    private final TileEntityNetworkSeparator diode;
    private EditBox textThroughput;
    private int priority;
    private int buttonX, buttonY;

    public GUIDiode(TileEntityNetworkSeparator diode) {
        super(Component.translatable("block.geontm.network_separator"));
        this.diode = diode;
        this.priority = diode.priority.ordinal();
    }

    @Override
    protected void init() {
        textThroughput = new EditBox(font, this.width / 2 - 150, 100, 90, 20, Component.empty());
        textThroughput.setValue("" + diode.configuredLimit);
        textThroughput.setMaxLength(11);
        addRenderableWidget(textThroughput);
        focusedEditBoxForInput = textThroughput;
        buttonX = this.width / 2 + 20;
        buttonY = 100;
    }

    @Override
    protected void extractBackgroundCompat(GuiGraphicsExtractor g, int mouseX, int mouseY, float partialTick) {
        GuiDraw.text(g, font, Txt.s("geontm.txt.throughput"), this.width / 2 - 150, 80, 0xFFA0A0A0, false);
        GuiDraw.text(g, font, "(max. 10,000,000,000 HE)", this.width / 2 - 150, 90, 0xFFA0A0A0, false);
        GuiDraw.text(g, font, Txt.s("geontm.txt.priority_2"), this.width / 2 + 20, 80, 0xFFA0A0A0, false);

        // The priority button, drawn as a plain vanilla-style box.
        boolean hover = mouseX >= buttonX && mouseX < buttonX + 90 && mouseY >= buttonY && mouseY < buttonY + 20;
        GuiDraw.fill(g, buttonX, buttonY, buttonX + 90, buttonY + 20, 0xFF000000);
        GuiDraw.fill(g, buttonX + 1, buttonY + 1, buttonX + 89, buttonY + 19, hover ? 0xFF7A7AA0 : 0xFF6F6F6F);
        String label = ConnectionPriority.VALUES[priority].name();
        GuiDraw.text(g, font, label, buttonX + 45 - font.width(label) / 2, buttonY + 6, 0xFFFFFFFF, true);
    }

    @Override
    protected boolean mouseClickedCompat(MouseInput event, boolean doubleClick) {
        if (event.x() >= buttonX && event.x() < buttonX + 90 && event.y() >= buttonY && event.y() < buttonY + 20) {
            priority++;
            if (priority >= ConnectionPriority.VALUES.length) priority = 0;
            Minecraft.getInstance().getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.UI_BUTTON_CLICK, 1.0F));
            return true;
        }
        return false;
    }

    @Override
    protected boolean keyPressedCompat(KeyInput event) {
        if (textThroughput != null && textThroughput.isFocused() && event.key() != com.mojang.blaze3d.platform.InputConstants.KEY_ESCAPE) {
            event.keyPressed(textThroughput);
            return true;
        }
        if (event.key() != com.mojang.blaze3d.platform.InputConstants.KEY_ESCAPE && this.minecraft != null && event.matches(this.minecraft.options.keyInventory)) {
            onClose();
            return true;
        }
        return false;
    }

    @Override
    public void onClose() {
        CompoundTag data = new CompoundTag();
        data.putByte("priority", (byte) priority);
        try {
            data.putLong("limit", Long.parseLong(textThroughput.getValue()));
        } catch (Exception ignored) {}
        GeoCoreNetwork.sendToServer(ControlEventPayload.CODEC, new ControlEventPayload(diode.getBlockPos(), data));
        super.onClose();
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
