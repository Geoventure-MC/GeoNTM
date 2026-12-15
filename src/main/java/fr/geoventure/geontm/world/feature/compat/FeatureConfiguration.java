package fr.geoventure.geontm.world.feature.compat;

/**
 * Marque des configurations de feature GeoNTM. Minecraft 26.3 a supprimé {@code FeatureConfiguration} : une feature y
 * porte elle-même sa configuration. GeoNTM garde la séparation type / configuration de l'amont (26.1) au moyen de
 * {@link LegacyFeature}.
 */
public interface FeatureConfiguration {
}
