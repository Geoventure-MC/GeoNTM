package fr.geoventure.geontm.gametest.portimport.neo;

import fr.geoventure.geontm.Constants;
import fr.geoventure.geocore.gametest.GameTests;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.RegisterGameTestsEvent;

/** The {@code geontm:neoimport_*} GameTests, found by annotation; release jars drop this package. */
@EventBusSubscriber(modid = Constants.MOD_ID)
public final class NeoImportGameTestsNeoForge {
    private NeoImportGameTestsNeoForge() {}

    @SubscribeEvent
    public static void register(RegisterGameTestsEvent event) {
        GameTests.register(event, NeoImportGameTests.TESTS);
    }
}
