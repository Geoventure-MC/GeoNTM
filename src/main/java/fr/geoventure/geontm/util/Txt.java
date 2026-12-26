package fr.geoventure.geontm.util;

import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;

import java.util.Locale;

/**
 * Translated player-facing text. {@link #s} resolves a key to a string and is for client display only (a server
 * always resolves to English); {@link #nom} translates an English text kept in an enum, a registry or a packet, by a
 * key derived from the text itself, and falls back to that text when no key exists.
 */
public final class Txt {

    private static final int MAX_SLUG = 40;

    private Txt() {}

    public static String s(String key, Object... args) {
        return Component.translatable(key, args).getString();
    }

    public static MutableComponent nom(String text) {
        if (text == null) return Component.empty();
        if (text.isBlank()) return Component.literal(text);
        return Component.translatableWithFallback("geontm.nom." + slug(text), text.replace("%", "%%"));
    }

    public static String noms(String text) {
        return text == null ? null : nom(text).getString();
    }

    /** Translates {@code line} whole, or only its leading label when one of {@code prefixes} starts it. */
    public static String ligne(String line, String... prefixes) {
        for (String prefix : prefixes) {
            if (line.startsWith(prefix) && line.length() > prefix.length()) return noms(prefix) + line.substring(prefix.length());
        }
        return noms(line);
    }

    private static String slug(String text) {
        String slug = text.toLowerCase(Locale.ROOT).replaceAll("[^a-z0-9]+", "_").replaceAll("^_|_$", "");
        if (slug.length() <= MAX_SLUG && !slug.isEmpty()) return slug;
        return slug.substring(0, Math.min(MAX_SLUG, slug.length())) + "_" + Integer.toHexString(text.hashCode());
    }
}
