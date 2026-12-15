package fr.geoventure.geontm.client;

import fr.geoventure.geontm.items.machine.ItemPWRPrinter;
import fr.geoventure.geontm.inventory.ModPwrMenus;
import net.minecraft.client.Minecraft;
import fr.geoventure.geontm.inventory.gui.GUIPWR;
import fr.geoventure.geontm.inventory.gui.GUIScreenSlicePrinter;

/** Client-only registrations for the PWR: the controller screen and the printer's slice screen hook. */
public final class PwrClientRegistrations {
    private PwrClientRegistrations() {}

    public static void registerScreens(GeoNtmClientRegistrations.ScreenSink sink) {
        sink.register(ModPwrMenus.PWR_CONTROLLER.get(), GUIPWR::new);
        ItemPWRPrinter.OPEN_SCREEN = (x1, y1, z1, x2, y2, z2, dir, whitelist) -> {
            Minecraft minecraft = Minecraft.getInstance();
            if (minecraft.player == null) return;
            if (!(minecraft.player.getMainHandItem().getItem() instanceof ItemPWRPrinter)) return;
            minecraft.gui.setScreen(new GUIScreenSlicePrinter(x1, y1, z1, x2, y2, z2, dir, whitelist));
        };
    }
}
