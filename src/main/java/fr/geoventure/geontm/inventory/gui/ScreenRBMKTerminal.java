package fr.geoventure.geontm.inventory.gui;

import fr.geoventure.geontm.util.Txt;
import fr.geoventure.geontm.packet.ControlEventPayload;
import fr.geoventure.geontm.tileentity.machine.rbmk.BlockEntityRBMKTerminal;
import fr.geoventure.geocore.gui.CompatScreen;
import fr.geoventure.geocore.gui.GuiDraw;
import fr.geoventure.geocore.net.GeoCoreNetwork;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.nbt.CompoundTag;
import fr.geoventure.geocore.gui.KeyInput;
import net.minecraft.network.chat.Component;

/**
 * The terminal prompt. Not a container menu: the block opens it client-side and every command travels
 * back as a {@link ControlEventPayload}, which is what the fork's {@code NBTControlPacket} did.
 *
 * <p>The screen itself is only the input line and a key legend; the scrollback is drawn on the block's
 * own face by {@link fr.geoventure.geontm.client.render.RBMKTerminalRenderer}, which reads the line being typed
 * straight off this screen through {@link #workingLine}.
 */
public final class ScreenRBMKTerminal extends CompatScreen {

    private final BlockEntityRBMKTerminal terminal;
    private EditBox line;

    public ScreenRBMKTerminal(BlockEntityRBMKTerminal terminal) {
        super(Component.translatable("container.rbmkTerminal"));
        this.terminal = terminal;
    }

    /** Whether this screen is open on {@code terminal}; other terminals keep their own top line. */
    public static boolean editing(BlockEntityRBMKTerminal terminal) {
        return Minecraft.getInstance().gui.screen() instanceof ScreenRBMKTerminal screen && screen.terminal == terminal;
    }

    /** What {@code terminal}'s face draws on its top line while this screen is open on it. */
    public static String workingLine(BlockEntityRBMKTerminal terminal) {
        return editing(terminal) && ((ScreenRBMKTerminal) Minecraft.getInstance().gui.screen()).line != null
                ? ((ScreenRBMKTerminal) Minecraft.getInstance().gui.screen()).line.getValue()
                : "";
    }

    @Override
    protected void init() {
        line = new EditBox(font, 0, 0, 0, 0, Component.empty());
        line.setMaxLength(50);
        line.setBordered(false);
        addWidget(line); // 1.7 never draws its text field: the typed line shows on the terminal face
        setInitialFocus(line);
    }

    @Override
    protected void extractBackgroundCompat(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partial) {
        if (terminal.isRemoved()) {
            onClose();
            return;
        }
        String[] legend = {
                Txt.s("geontm.txt.esc_quit"),
                Txt.s("geontm.txt.chan_channel_set_selected_channel"),
                Txt.s("geontm.txt.send_cmd_send_single_signal_over_selected_ch"),
                Txt.s("geontm.txt.start_cmd_continuously_send_signal_over_sele"),
                Txt.s("geontm.txt.stop_stop_continuous_sending"),
                Txt.s("geontm.txt.clear_delete_command_history")};
        GuiDraw.pushMatrix(graphics);
        GuiDraw.scale(graphics, 0.5F, 0.5F);
        for (int i = 0; i < legend.length; i++) {
            GuiDraw.text(graphics, font, legend[i], 2, 2 + i * 10, 0xFFFFFF, false);
        }
        GuiDraw.popMatrix(graphics);
    }

    /** 1.7 draws no default background: the scrollback on the terminal's face stays readable. */
    @Override
    protected boolean menuBackground() {
        return false;
    }

    @Override
    protected boolean keyPressedCompat(KeyInput event) {
        if (event.key() == com.mojang.blaze3d.platform.InputConstants.KEY_RETURN || event.key() == com.mojang.blaze3d.platform.InputConstants.KEY_NUMPADENTER) {
            CompoundTag data = new CompoundTag();
            data.putString("cmd", line.getValue());
            GeoCoreNetwork.sendToServer(ControlEventPayload.CODEC,
                    new ControlEventPayload(terminal.getBlockPos(), data));
            line.setValue("");
            return true;
        }
        return false;
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
