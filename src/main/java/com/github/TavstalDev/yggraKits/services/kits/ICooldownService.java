package com.github.TavstalDev.yggraKits.services.kits;

import com.github.TavstalDev.yggraKits.database.models.KitCooldown;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.UUID;

/**
 * Service contract for managing kit cooldown records.
 */
public interface ICooldownService {
    /**
     * Gets the cooldown record for a specific kit, player, and storage context.
     *
     * @param kitId    the kit id
     * @param playerId the player id
     * @param context  the storage context
     * @return the cooldown record, or {@code null} if not found or on failure
     */
    @Nullable KitCooldown get(UUID kitId, UUID playerId, String context);

    /**
     * Gets all cooldown records for a player in the given storage context.
     *
     * @param playerId the player id
     * @param context  the storage context
     * @return the cooldown records, or {@code null} if none were found or on failure
     */
    @Nullable List<KitCooldown> get(UUID playerId, String context);

    /**
     * Adds a cooldown record.
     *
     * @param newCooldown the cooldown record to add
     * @return {@code true} if added, {@code false} if not added, or {@code null} on failure
     */
    @Nullable Boolean add(KitCooldown newCooldown);

    /**
     * Updates an existing cooldown record.
     *
     * @param id      the cooldown record id
     * @param newData the updated cooldown data
     * @return {@code true} if updated, {@code false} if not updated, or {@code null} on failure
     */
    @Nullable Boolean update(UUID id, KitCooldown newData);

    /**
     * Removes a cooldown record by id.
     *
     * @param id the cooldown record id
     * @return {@code true} if removed, {@code false} if not removed, or {@code null} on failure
     */
    @Nullable Boolean remove(UUID id);
}
