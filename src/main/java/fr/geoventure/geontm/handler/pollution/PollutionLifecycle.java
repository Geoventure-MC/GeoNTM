package fr.geoventure.geontm.handler.pollution;

import fr.geoventure.geontm.uninos.NetInbox;
import fr.geoventure.geocore.platform.Lifecycle;
import fr.geoventure.geocore.world.Regions;
import net.minecraft.server.level.ServerLevel;

/** Loader-neutral bootstrap for the pollution field's server-side driver. */
public final class PollutionLifecycle {
    private static boolean initialized;
    private PollutionLifecycle() {}
    public static void init() {
        if (initialized) return;
        initialized = true;
        Lifecycle.onBeforeLevelTicks(server -> {
            if (!Regions.hosted()) return;
            for (ServerLevel level : server.getAllLevels()) PollutionSavedData.get(level);
        });
        NetInbox.install();
        NetInbox.exclusive(PollutionHandler::updateSystem, PollutionHandler::due, PollutionHandler::idle);
    }
}
