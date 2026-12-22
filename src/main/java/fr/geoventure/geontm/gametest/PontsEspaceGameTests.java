package fr.geoventure.geontm.gametest;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import fr.geoventure.geocore.Ids;
import fr.geoventure.geontm.pont.CategorieEcran;
import fr.geoventure.geontm.pont.PeuplementPlanetes;
import fr.geoventure.geontm.pont.PontEspace;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.Identifier;

import java.io.IOException;
import java.io.Reader;
import java.util.ArrayList;
import java.util.List;

/** Astres de GeoSpace, faune naturelle de Duna, Eve et Moho, classement des écrans habillés. */
public final class PontsEspaceGameTests {

    private PontsEspaceGameTests() {}

    private static Identifier id(String s) {
        return Identifier.parse(s);
    }

    /** L'astre de chaque dimension de GeoSpace, sous le nom que la course à l'espace garde ; le reste est la Terre. */
    public static void orbites(GameTestHelper helper) {
        java.util.Map<String, String> astres = java.util.Map.of("mun", "moon", "duna", "mars", "eve", "venus", "moho", "mercury",
                "thatmo", "glacio", "minmus", "minmus", "ike", "ike", "dres", "dres", "laythe", "laythe", "tekto", "tekto");
        astres.forEach((dimension, astre) -> {
            helper.assertTrue(astre.equals(PontEspace.astreDOrbite(id("geospace:" + dimension))), "surface " + dimension);
            helper.assertTrue(PontEspace.surfacePourOrbite(id("geospace:" + dimension)) == null, dimension + " n'est pas une orbite");
        });
        helper.assertTrue("moon".equals(PontEspace.astreDOrbite(id("autre:moon_orbit"))), "orbite d'un autre mod");
        helper.assertTrue(PontEspace.surfacePourOrbite(id("geospace:orbit")) == null, "l'orbite commune est gérée par GeoSpace");
        helper.assertTrue("earth".equals(PontEspace.astreDOrbite(id("geospace:orbit"))), "orbite commune");
        helper.assertTrue("earth".equals(PontEspace.astreDOrbite(id("minecraft:overworld"))), "Terre");
        helper.assertTrue("earth".equals(PontEspace.astreDOrbite(null)), "dimension inconnue : Terre");
        helper.succeed();
    }

    /** Chaque apparition naturelle vise un mob enregistré, une étiquette de biome existante et un fichier de modificateur généré. */
    public static void peuplement(GameTestHelper helper) {
        var ressources = helper.getLevel().getServer().getResourceManager();
        for (PeuplementPlanetes.Faune f : PeuplementPlanetes.FAUNE) {
            helper.assertTrue(BuiltInRegistries.ENTITY_TYPE.containsKey(id(f.entite())), "mob non enregistré : " + f.entite());
            helper.assertTrue(f.poids() > 0 && f.min() >= 1 && f.max() >= f.min(), "groupe invalide : " + f);
            helper.assertTrue(ressources.getResource(Ids.of("geontm", "tags/worldgen/biome/space/" + f.astre() + ".json")).isPresent(),
                    "étiquette de biome absente : space/" + f.astre());
            String modificateur = "/biome_modifier/peuplement_" + f.astre() + "_" + f.entite().substring(f.entite().indexOf(':') + 1) + ".json";
            // le dossier suit le chargeur du nœud : forge/ en 1.20.1, neoforge/ en 26.x
            helper.assertTrue(ressources.getResource(Ids.of("geontm", "forge" + modificateur)).isPresent()
                            || ressources.getResource(Ids.of("geontm", "neoforge" + modificateur)).isPresent(),
                    "modificateur de biome non généré : " + f);
        }
        helper.succeed();
    }

    /** Écrans de GeoNTM : tous les {@code GUI...} sont habillés, la guerre a sa couleur, le reste garde l'image d'origine. */
    public static void ecrans(GameTestHelper helper) {
        String p = "fr.geoventure.geontm.inventory.gui.";
        helper.assertTrue(CategorieEcran.de(p + "GUIMachinePress") == CategorieEcran.INDUSTRIE, "presse");
        helper.assertTrue(CategorieEcran.de(p + "GUIPWR") == CategorieEcran.INDUSTRIE, "PWR");
        helper.assertTrue(CategorieEcran.de(p + "GUIAnvil") == CategorieEcran.INDUSTRIE, "enclume");
        helper.assertTrue(CategorieEcran.de(p + "GUILaunchPad") == CategorieEcran.GUERRE, "rampe de lancement");
        helper.assertTrue(CategorieEcran.de(p + "GUIMachineRadarNTSlots") == CategorieEcran.GUERRE, "radar");
        helper.assertTrue(CategorieEcran.de(p + "GUITurretChekhov") == CategorieEcran.GUERRE, "tourelle");
        helper.assertTrue(CategorieEcran.de(p + "ScreenRBMKRod") == CategorieEcran.AUCUNE, "RBMK garde son image");
        helper.assertTrue(CategorieEcran.de("autre.mod.GUIMachinePress") == CategorieEcran.AUCUNE, "écran d'un autre mod");
        helper.assertTrue(CategorieEcran.de(null) == CategorieEcran.AUCUNE, "nul");
        helper.succeed();
    }

    /**
     * Matières rares : desh (Mun), saturnite (Duna), starmetal (Dres) et schrabidium (Moho) ne sont dans aucune structure de
     * génération hors des fichiers {@code espace_*}, et ceux-ci ne visent que des biomes de GeoSpace, jamais la Terre.
     */
    public static void mineraisRares(GameTestHelper helper) {
        var ressources = helper.getLevel().getServer().getResourceManager();
        List<String> fuites = new ArrayList<>();
        int[] espace = {0};
        // configured_feature jusqu'à 26.2, feature depuis 26.3 (la feature configurée y est devenue la feature elle-même)
        java.util.Map<Identifier, net.minecraft.server.packs.resources.Resource> fichiers = new java.util.HashMap<>();
        fichiers.putAll(ressources.listResources("worldgen/configured_feature", id -> id.getPath().endsWith(".json")));
        fichiers.putAll(ressources.listResources("worldgen/feature", id -> id.getPath().endsWith(".json")));
        fichiers.forEach((id, resource) -> {
            try (var in = resource.open()) {
                String texte = new String(in.readAllBytes(), java.nio.charset.StandardCharsets.UTF_8);
                boolean rare = texte.contains("geontm:ore_mun_desh") || texte.contains("geontm:ore_mars_saturnite")
                        || texte.contains("geontm:ore_glacio_starmetal") || texte.contains("geontm:ore_schrabidium");
                boolean nomme = id.getPath().contains("/espace_");
                if (rare && !nomme) fuites.add(id.toString());
                if (rare && nomme) espace[0]++;
            } catch (IOException e) {
                throw new IllegalStateException(id.toString(), e);
            }
        });
        helper.assertTrue(fuites.isEmpty(), "minerai rare hors fichiers espace_* : " + fuites);
        helper.assertTrue(espace[0] == 4, "desh, saturnite, starmetal et schrabidium : une génération chacun, vu " + espace[0]);
        int[] modificateurs = {0};
        // Un modificateur par astre, sur l'étiquette geontm:space/<astre> qui ne liste que des biomes de GeoSpace.
        java.util.Map<Identifier, net.minecraft.server.packs.resources.Resource> modifs = new java.util.HashMap<>();
        for (String dossier : new String[] {"forge/biome_modifier", "neoforge/biome_modifier"}) {
            modifs.putAll(ressources.listResources(dossier, id -> id.getPath().contains("/espace_") && id.getPath().endsWith(".json")));
        }
        modifs.forEach((id, resource) -> {
                    try (Reader reader = resource.openAsReader()) {
                        JsonObject json = JsonParser.parseReader(reader).getAsJsonObject();
                        JsonElement biomes = json.get("biomes");
                        boolean etiquette = biomes != null && biomes.isJsonPrimitive() && biomes.getAsString().startsWith("#geontm:space/");
                        helper.assertTrue(etiquette,
                                id + " vise autre chose qu'un biome de GeoSpace : " + biomes);
                        modificateurs[0]++;
                    } catch (IOException e) {
                        throw new IllegalStateException(id.toString(), e);
                    }
                });
        helper.assertTrue(modificateurs[0] == 4, "quatre modificateurs attendus, vu " + modificateurs[0]);
        helper.succeed();
    }
}
