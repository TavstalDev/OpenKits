package com.github.TavstalDev.yggraKits.services.kits;

import com.github.TavstalDev.yggraKits.database.models.Kit;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.UUID;

/**
 * Service contract for managing kit definitions.
 */
public interface IKitService {
    /**
     * Gets a kit by its name.
     *
     * @param name the kit name
     * @return the kit, or {@code null} if not found or on failure
     */
    @Nullable Kit get(String name);

    /**
     * Gets all kits.
     *
     * @return the list of kits, or {@code null} if none were found or on failure
     */
    @Nullable List<Kit> getAll();

    /**
     * Adds a new kit.
     *
     * @param newKit the kit to add
     * @return {@code true} if added, {@code false} if not added, or {@code null} on failure
     */
    @Nullable Boolean add(Kit newKit);

    /**
     * Updates an existing kit.
     *
     * @param id      the kit id
     * @param newData the updated kit data
     * @return {@code true} if updated, {@code false} if not updated, or {@code null} on failure
     */
    @Nullable Boolean update(UUID id, Kit newData);

    /**
     * Removes a kit by id.
     *
     * @param id the kit id
     * @return {@code true} if removed, {@code false} if not removed, or {@code null} on failure
     */
    @Nullable Boolean remove(UUID id);

    /**
     * Removes a kit by name.
     *
     * @param name the kit name
     * @return {@code true} if removed, {@code false} if not removed, or {@code null} on failure
     */
    @Nullable Boolean remove(String name);
}
