package fr.geoventure.geontm.gametest.portimport.reinhardt;

import fr.geoventure.geontm.Constants;
import fr.geoventure.geocore.gametest.GameTests;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.RegisterGameTestsEvent;

/** The {@code geontm:reinhardtimport_*} GameTests; release jars drop this package. */
@EventBusSubscriber(modid = Constants.MOD_ID)
public final class ReinhardtImportGameTestsNeoForge {
    private ReinhardtImportGameTestsNeoForge() {}

    @SubscribeEvent
    public static void register(RegisterGameTestsEvent event) {
        GameTests.register(event, ReinhardtImportGameTests.TESTS);
        GameTests.register(event, ReinhardtFixtureGameTests.TESTS);
    }
}
