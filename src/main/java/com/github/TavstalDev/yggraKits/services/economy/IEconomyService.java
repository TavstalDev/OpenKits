package com.github.TavstalDev.yggraKits.services.economy;

import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

/**
 * Abstraction over the economy provider used for kit purchases.
 */
public interface IEconomyService {

    /**
     * Checks whether the backing economy provider is available.
     *
     * @return {@code true} if the economy service is usable
     */
    boolean enabled();

    /**
     * Gets the player's current balance.
     *
     * @param player the player
     * @return the player's balance
     */
    double getBalance(@NotNull Player player);

    /**
     * Checks whether the player has at least the given amount.
     *
     * @param player the player
     * @param amount the required amount
     * @return {@code true} if the player can afford the amount
     */
    boolean has(@NotNull Player player, double amount);

    /**
     * Withdraws the given amount from the player.
     *
     * @param player the player
     * @param amount the amount to withdraw
     * @return {@code true} if the withdrawal succeeded
     */
    boolean withdraw(@NotNull Player player, double amount);

    /**
     * Deposits the given amount to the player.
     *
     * @param player the player
     * @param amount the amount to deposit
     * @return {@code true} if the deposit succeeded
     */
    boolean deposit(@NotNull Player player, double amount);

    /**
     * Gets the singular currency name.
     *
     * @return the singular currency name, or an empty string if not applicable
     */
    String getCurrencySingular();

    /**
     * Gets the plural currency name.
     *
     * @return the plural currency name, or an empty string if not applicable
     */
    String getCurrencyPlural();
}
