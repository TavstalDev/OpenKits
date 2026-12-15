package com.github.TavstalDev.yggraKits.util;

import com.github.TavstalDev.yggraLib.api.localization.ITranslationService;
import com.github.TavstalDev.yggraLib.api.utils.MapUtil;
import org.bukkit.entity.Player;

import java.util.UUID;

/**
 * Utility methods for formatting time durations.
 */
public final class TimeUtil {

    private TimeUtil() {
        // Utility class
    }

    /**
     * Formats a duration (in seconds) as {@code DD:HH:MM:SS}-style clock text.
     *
     * @param seconds the duration in seconds
     * @return the formatted duration string
     */
    public static String formatDuration(long seconds) {
        long days = seconds / 86400; // Calculate the number of days
        long hours = (seconds % 86400) / 3600; // Calculate the number of hours
        long minutes = (seconds % 3600) / 60; // Calculate the number of minutes
        long secs = seconds % 60; // Calculate the remaining seconds

        StringBuilder sb = new StringBuilder();
        if (days > 0) {
            // Append localized days string if days are greater than 0
            sb.append(getNum(days)).append(":");
        }
        if (hours > 0 || days > 0) {
            // Append localized hours string if hours or days are greater than 0
            sb.append(getNum(hours)).append(":");
        }
        else
            sb.append("00:");
        if (minutes > 0 || hours > 0 || days > 0) {
            // Append localized minutes string if minutes, hours, or days are greater than 0
            sb.append(getNum(minutes)).append(":");
        }
        else
            sb.append("00:");
        if (secs > 0) {
            // Append localized seconds string if seconds are greater than 0
            sb.append(getNum(secs));
        }
        else
            sb.append("00");

        // Return the formatted string, trimmed of any trailing spaces
        return sb.toString().trim();
    }

    /**
     * Formats a duration (in seconds) into a localized string representation.
     * <p>
     * The formatted string includes days, hours, minutes, and seconds,
     * depending on the duration provided. Each time unit is localized
     * using the provided translation service.
     *
     * @param translator the translation service used for localized time units
     * @param player     the player whose locale is used for localization
     * @param seconds    the duration in seconds to be formatted
     * @return a localized string representing the formatted duration
     */
    public static String formatDuration(final ITranslationService translator, Player player, long seconds) {
        long days = seconds / 86400; // Calculate the number of days
        long hours = (seconds % 86400) / 3600; // Calculate the number of hours
        long minutes = (seconds % 3600) / 60; // Calculate the number of minutes
        long secs = seconds % 60; // Calculate the remaining seconds

        UUID playerId = player.getUniqueId();
        StringBuilder sb = new StringBuilder();
        if (days > 0) {
            // Append localized days string if days are greater than 0
            sb.append(translator.localize(playerId, "time.days",
                    MapUtil.of("%value%", String.valueOf(days)))).append(" ");
        }
        if (hours > 0 || days > 0) {
            // Append localized hours string if hours or days are greater than 0
            sb.append(translator.localize(playerId, "time.hours",
                    MapUtil.of("%value%", String.valueOf(hours)))).append(" ");
        }
        if (minutes > 0 || hours > 0 || days > 0) {
            // Append localized minutes string if minutes, hours, or days are greater than 0
            sb.append(translator.localize(playerId, "time.minutes",
                    MapUtil.of("%value%", String.valueOf(minutes)))).append(" ");
        }
        if (secs > 0) {
            // Append localized seconds string if seconds are greater than 0
            sb.append(translator.localize(playerId, "time.seconds",
                    MapUtil.of("%value%", String.valueOf(secs)))).append(" ");
        }

        // Return the formatted string, trimmed of any trailing spaces
        return sb.toString().trim();
    }

    private static String getNum(long num) {
        if (num > 9 || num < -9)
            return String.valueOf(num);
        return "0" + num;
    }
}