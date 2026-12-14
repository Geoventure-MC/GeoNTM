import com.google.gson.JsonObject;
import fr.geoventure.harness.api.Client;
import fr.geoventure.harness.api.Expect;
import fr.geoventure.harness.api.Scenario;

/**
 * GitHub issue 259: R and U on a fluid droplet ({@code geontm:fluid_icon}) in JEI found no recipes. Each lookup holds the
 * droplet and asks JEI for its recipes as the item, the way JEI's ingredient list does.
 */
public final class Gh259DropletLookup implements Scenario {

    @Override
    public void run(Client c) throws Exception {
        c.waitInWorld(180_000L);
        c.cmd("gamemode creative");
        c.waitTicks(40);
        JsonObject acid = lookup(c, "geontm:sulfuric_acid", "output");
        JsonObject hotoil = lookup(c, "geontm:hotoil", "input");
        JsonObject sodium = lookup(c, "geontm:sodium_hot", "input");
        System.out.println("[Gh259] acid " + acid + " hotoil " + hotoil + " sodium " + sodium);
        Expect.that(acid.getAsJsonObject("counts").has("geontm:chemical_plant"), "R on sulfuric acid finds chemical plant rows: " + acid);
        Expect.that(hotoil.getAsJsonObject("counts").size() > 0, "U on hot crude oil finds its uses: " + hotoil);
        Expect.that(sodium.getAsJsonObject("counts").size() > 0, "U on hot liquid sodium finds its uses: " + sodium);
    }

    private static JsonObject lookup(Client c, String fluid, String focus) throws Exception {
        c.cmd("clear");
        c.cmd(c.node().startsWith("1.20.")
                ? "give @s geontm:fluid_icon{\"geontm:fluid\":\"" + fluid + "\",\"geontm:fluid_amount\":1000}"
                : "give @s geontm:fluid_icon[geontm:fluid=\"" + fluid + "\",geontm:fluid_amount=1000]");
        c.hotbar(1);
        c.waitTicks(5);
        JsonObject p = new JsonObject();
        p.addProperty("focus", focus);
        return c.query("jei", p);
    }
}
