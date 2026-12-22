package fr.geoventure.geontm.pont;

import fr.geoventure.geontm.Constants;
import fr.geoventure.geontm.api.environment.Environment;
import fr.geoventure.geontm.saveddata.satellites.Satellite;
import fr.geoventure.geontm.saveddata.satellites.XSatelliteRegistry;
import fr.geoventure.geontm.tileentity.TileEntityLoadedBase;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import org.jspecify.annotations.Nullable;

import java.lang.reflect.Method;
import java.util.List;
import java.util.Locale;
import java.util.UUID;
import java.util.function.Supplier;

/** Inscrit chaque satellite mis en orbite dans la course à l'espace de Geoventure, au nom de son lanceur. */
public final class PontEspace {

    private static final String API = "fr.geoventure.geomods.api.GeoSpaceApi";
    private static final String CLE_LANCEUR = "geoventure_lanceur";
    private static final String CLE_ORBITE = "geoventure_orbit";
    private static @Nullable Method inscrire;
    private static @Nullable Method retirer;
    private static boolean stationsReliees = false;

    private PontEspace() {}

    public static void installer() {
        relierStationsOrbitales();
        try {
            inscrire = Class.forName(API).getMethod("registerSatellite",
                    UUID.class, String.class, String.class, String.class, String.class);
            XSatelliteRegistry.ORBITED.register(PontEspace::enOrbite);
            try {
                retirer = Class.forName(API).getMethod("unregisterSatellite", int.class, String.class);
                XSatelliteRegistry.DESCENDED.register(PontEspace::redescendu);
            } catch (NoSuchMethodException ancien) {
                // geoMods antérieur au 23/11 : la descente n'est pas transmise
            }
            Constants.LOG.info("[GeoNTM] Satellites reliés à la course à l'espace (multi-astres)");
        } catch (ReflectiveOperationException | LinkageError e) {
            Constants.LOG.info("[GeoNTM] Course à l'espace non reliée : {}", e.toString());
        }
    }

    /**
     * Relie les stations orbitales ({@code *_orbit}) à leur astre sous-jacent afin qu'un
     * satellite lancé depuis une station orbitale rejoigne bien l'orbite de cet astre, sans modifier
     * le comportement par défaut des mondes de surface.
     */
    private static void relierStationsOrbitales() {
        if (stationsReliees) return;
        stationsReliees = true;
        Environment.SATELLITES.register(new Environment.Satellites() {
            @Override
            public @Nullable ServerLevel satellites(ServerLevel level, @Nullable BlockPos pos, ItemStack launched) {
                return mondeSurfacePourOrbite(level);
            }

            @Override
            public @Nullable List<ServerLevel> levels(ServerLevel level, @Nullable BlockPos pos) {
                ServerLevel surface = mondeSurfacePourOrbite(level);
                return surface != null && surface != level ? List.of(surface, level) : null;
            }
        });
    }

    private static @Nullable ServerLevel mondeSurfacePourOrbite(ServerLevel level) {
        Identifier surface = surfacePourOrbite(level.dimension().identifier());
        return surface == null ? null : level.getServer().getLevel(ResourceKey.create(Registries.DIMENSION, surface));
    }

    /**
     * Dimension de surface d'une dimension d'orbite ({@code ad_astra:glacio_orbit} -> {@code ad_astra:glacio}),
     * ou nul si ce n'est pas une orbite. La Terre ({@code earth_orbit}, {@code overworld_orbit}) revient au monde principal.
     */
    public static @Nullable Identifier surfacePourOrbite(Identifier dimension) {
        String path = dimension.getPath().toLowerCase(Locale.ROOT);
        if (!path.endsWith("_orbit")) return null;
        String body = path.substring(0, path.length() - "_orbit".length());
        if ("earth".equals(body) || "overworld".equals(body)) return Identifier.fromNamespaceAndPath("minecraft", "overworld");
        return Identifier.fromNamespaceAndPath(dimension.getNamespace(), body);
    }

    /** Noms des astres dans la course à l'espace (GeoMods, GeoFactions) : ceux d'avant GeoSpace, pour garder les données. */
    private static final java.util.Map<String, String> ASTRES = java.util.Map.of(
            "mun", "moon", "duna", "mars", "eve", "venus", "moho", "mercury", "thatmo", "glacio");
    private static final java.util.Set<String> CONNUS = java.util.Set.of(
            "moon", "mars", "venus", "mercury", "glacio", "minmus", "ike", "dres", "laythe", "tekto");

    /**
     * L'astre d'une dimension ({@code Level.dimension().identifier()}) : {@code geospace:duna} -> {@code mars}, les astres
     * sans ancien équivalent gardent leur nom ({@code minmus}, {@code ike}, {@code dres}, {@code laythe}, {@code tekto}),
     * et tout le reste est la Terre ({@code earth}).
     */
    public static String astreDOrbite(@Nullable Identifier dimension) {
        if (dimension == null) return "earth";
        String path = dimension.getPath().toLowerCase(Locale.ROOT);
        if (path.endsWith("_orbit")) path = path.substring(0, path.length() - "_orbit".length());
        String astre = ASTRES.getOrDefault(path, path);
        return CONNUS.contains(astre) ? astre : "earth";
    }

    /** Appelé par les pas de tir juste avant de confier le satellite à la fusée. */
    public static void marquerLanceur(ItemStack satellite, @Nullable UUID lanceur) {
        if (lanceur != null && !satellite.isEmpty())
            net.minecraft.world.item.component.CustomData.update(net.minecraft.core.component.DataComponents.CUSTOM_DATA, satellite, tag -> tag.store(CLE_LANCEUR, net.minecraft.core.UUIDUtil.CODEC, lanceur));
    }

    /** Le lanceur inscrit par {@link #marquerLanceur}, ou {@code null}. */
    public static @Nullable UUID lanceur(ItemStack satellite) {
        return satellite.getOrDefault(net.minecraft.core.component.DataComponents.CUSTOM_DATA, net.minecraft.world.item.component.CustomData.EMPTY).copyTag().read(CLE_LANCEUR, net.minecraft.core.UUIDUtil.CODEC).orElse(null);
    }

    /** Le dernier opérateur d'un pas de tir ne compte que s'il a agi dans les 10 dernières minutes de jeu. */
    public static final long FENETRE_OPERATEUR_TICKS = 10L * 60L * 20L;
    /** Repli : joueur le plus proche du pas de tir dans ce rayon (blocs). */
    public static final double RAYON_REPLI = 32.0D;

    /**
     * Ordre de choix du lanceur : dernier opérateur (interface ouverte ou lancement ordonné dans la fenêtre) ->
     * poseur du bloc -> joueur le plus proche ({@code plusProche}, évalué en dernier) -> nul. Pure.
     */
    public static @Nullable UUID choisirLanceur(@Nullable UUID operateur, long tickOperateur, long maintenant,
                                                @Nullable UUID placer, Supplier<UUID> plusProche) {
        long ecoule = maintenant - tickOperateur;
        if (operateur != null && ecoule >= 0 && ecoule <= FENETRE_OPERATEUR_TICKS) return operateur;
        if (placer != null) return placer;
        return plusProche.get();
    }

    /**
     * Appelé par chaque pas de tir juste avant de confier le satellite à la fusée : choisit le lanceur
     * ({@link #choisirLanceur}) puis le marque sur le satellite (sans lanceur trouvé, la marque éventuelle du satellite reste).
     */
    public static void marquerLanceur(ItemStack satellite, TileEntityLoadedBase pas, Level level) {
        if (satellite.isEmpty()) return;
        BlockPos pos = pas.getBlockPos();
        marquerLanceur(satellite, choisirLanceur(pas.operateur(), pas.operateurTick(), level.getGameTime(), pas.placer(), () -> {
            Player proche = level.getNearestPlayer(pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, RAYON_REPLI, true);
            return proche == null ? null : proche.getUUID();
        }));
    }

    /** Satellite redescendu : retiré de la liste du plugin sur son astre d'orbite (ou toutes orbites si ancien). */
    private static void redescendu(int frequence, Satellite satellite) {
        if (retirer == null) return;
        String astre = satellite.extra != null && satellite.extra.contains(CLE_ORBITE)
                ? satellite.extra.getStringOr(CLE_ORBITE, null) : null;
        try {
            retirer.invoke(null, frequence, (astre == null || astre.isBlank()) ? null : astre);
        } catch (ReflectiveOperationException | RuntimeException e) {
            Constants.LOG.warn("[GeoNTM] Retrait du satellite {} non transmis : {}", frequence, e.toString());
        }
    }

    private static void enOrbite(ServerLevel level, ItemStack stack, int frequence, Satellite satellite) {
        UUID lanceur = lanceur(stack);
        String astre = astreDOrbite(level.dimension().identifier());
        if (satellite.extra != null) {
            satellite.extra.putString(CLE_ORBITE, astre);
        }
        if (inscrire == null) return;
        String orbitDim = astre + "_orbit";
        String payload = "{\"frequence\":" + frequence
                + ",\"body\":\"" + astre + "\""
                + ",\"dimension\":\"" + level.dimension().identifier() + "\""
                + ",\"satId\":\"" + satellite.type().name() + "\"}";
        try {
            Object resultat = inscrire.invoke(null, lanceur, null, satellite.getType(), orbitDim, payload);
            if (!(boolean) resultat.getClass().getMethod("ok").invoke(resultat)) {
                Constants.LOG.warn("[GeoNTM] Satellite non inscrit : {}",
                        resultat.getClass().getMethod("message").invoke(resultat));
            }
        } catch (ReflectiveOperationException | RuntimeException e) {
            Constants.LOG.error("[GeoNTM] Inscription du satellite impossible", e);
        }
    }
}
