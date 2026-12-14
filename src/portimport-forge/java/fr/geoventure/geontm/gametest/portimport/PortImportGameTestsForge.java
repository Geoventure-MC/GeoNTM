package fr.geoventure.geontm.gametest.portimport;

import fr.geoventure.geontm.Constants;
import fr.geoventure.geocore.gametest.GameTests;
import net.minecraftforge.event.RegisterGameTestsEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** The {@code geontm:portimport_*} GameTests, found by annotation; release jars drop this package. */
@Mod.EventBusSubscriber(modid = Constants.MOD_ID, bus = Mod.EventBusSubscriber.Bus.MOD)
public final class PortImportGameTestsForge {
    private PortImportGameTestsForge() {}

    @SubscribeEvent
    public static void register(RegisterGameTestsEvent event) {
        GameTests.register(event, PortImportGameTests.TESTS);
        GameTests.register(event, PortImportAliasTestsForge.TESTS);
    }
}
