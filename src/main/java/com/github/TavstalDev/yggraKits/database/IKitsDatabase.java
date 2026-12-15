package com.github.TavstalDev.yggraKits.database;

import com.github.TavstalDev.yggraKits.database.models.Kit;
import com.github.TavstalDev.yggraKits.database.models.KitCooldown;
import com.github.TavstalDev.yggraLib.api.database.repositories.IRepository;
import org.jetbrains.annotations.NotNull;

import java.util.UUID;

/**
 * Database contract for yggraKits persistence.
 * <p>
 * Provides access to repositories for kits and per-player kit cooldowns.
 */
public interface IKitsDatabase extends com.github.TavstalDev.yggraLib.api.database.IDatabase {

    /**
     * Returns the repository used for kit records.
     *
     * @return the kits repository
     */
    @NotNull IRepository<UUID, Kit> kits();

    /**
     * Returns the repository used for kit cooldown records.
     *
     * @return the cooldowns repository
     */
    @NotNull IRepository<UUID, KitCooldown> cooldowns();
}
