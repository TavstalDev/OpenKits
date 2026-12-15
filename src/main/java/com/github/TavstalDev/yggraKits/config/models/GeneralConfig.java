package com.github.TavstalDev.yggraKits.config.models;

import com.github.TavstalDev.yggraLib.bootstrap.YggraConfig;
import lombok.Getter;

/**
 * Typed representation of the {@code general} configuration section.
 */
@Getter
public class GeneralConfig {
    /** Default locale identifier used by the plugin. */
    private final String locale;
    /** Whether player-specific locales should be used when available. */
    private final boolean usePlayerLocale;
    /** Whether update checks are enabled on startup. */
    private final boolean checkForUpdates;
    /** Whether debug logging is enabled. */
    private final boolean debug;
    /** Message prefix used by plugin messages. */
    private final String prefix;

    /**
     * Loads general settings from the provided configuration.
     *
     * @param parent the parent configuration source
     */
    public GeneralConfig(YggraConfig parent) {
        locale = parent.resolveGet("general.locale", "eng");
        parent.resolveComments("general.locale",
                "The default locale to use. If 'use-player-locale' is true, this will be used as a fallback.",
                "Default locales: eng, hun");

        usePlayerLocale = parent.resolveGet("general.use-player-locale", true);
        parent.resolveComments("general.use-player-locale",
                "If true, the plugin will attempt to use the player's locale for messages.",
                "If the player's locale is not supported, the default 'locale' will be used.");

        checkForUpdates = parent.resolveGet("general.check-updates", true);
        parent.resolveComments("general.check-updates",
                "If true, the plugin will check for updates on startup and notify server admins if a new version is available.");

        debug = parent.resolveGet("general.debug-mode", false);
        parent.resolveComments("general.debug-mode",
                "If true, the plugin will output additional debug information to the console.");

        prefix = parent.resolveGet("general.prefix", "&byggra&3Kits &8»&7");
        parent.resolveComments("general.prefix",
                "The prefix to be appended to messages.");
    }
}
