package com.github.TavstalDev.yggraKits.services.kits;

import com.github.TavstalDev.yggraKits.KitsPlugin;
import com.github.TavstalDev.yggraKits.database.IKitsDatabase;
import com.github.TavstalDev.yggraKits.database.models.Kit;
import com.github.TavstalDev.yggraLib.api.database.QueryCondition;
import com.github.TavstalDev.yggraLib.api.logger.YggraLogger;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.UUID;

/**
 * Default {@link IKitService} implementation backed by {@link IKitsDatabase}.
 */
public class KitService implements IKitService {
    private final YggraLogger logger;
    private final IKitsDatabase database;

    /**
     * Creates a new kit service.
     *
     * @param plugin   the plugin instance
     * @param database the database used for kit persistence
     */
    public KitService(KitsPlugin plugin, IKitsDatabase database) {
        this.logger = plugin.logger().withModule(KitService.class);
        this.database = database;
    }

    /** {@inheritDoc} */
    @Override
    public @Nullable Kit get(String name) {
        try
        {
            List<Kit> kits = database.kits().findByCriteria(name, QueryCondition.eq("name", name));
            if (kits == null || kits.isEmpty())
                return null;
            return kits.get(0);
        }
        catch (Exception ex) {
            logger.error("Failed to get kit.", ex);
            return null;
        }
    }

    /** {@inheritDoc} */
    @Override
    public @Nullable List<Kit> getAll() {
        try
        {
            List<Kit> kits = database.kits().findByCriteria("all", QueryCondition.ne("id", "0"));
            if (kits == null || kits.isEmpty())
                return null;
            return kits;
        }
        catch (Exception ex) {
            logger.error("Failed to get all kits.", ex);
            return null;
        }
    }

    /** {@inheritDoc} */
    @Override
    public @Nullable Boolean add(Kit newKit) {
        try
        {
            return database.kits().add(newKit);
        }
        catch (Exception ex) {
            logger.error("Failed to add kit.", ex);
            return null;
        }
    }

    /** {@inheritDoc} */
    @Override
    public @Nullable Boolean update(UUID id, Kit newData) {
        try
        {
            return database.kits().update(id, newData);
        }
        catch (Exception ex) {
            logger.error("Failed to update kit.", ex);
            return null;
        }
    }

    /** {@inheritDoc} */
    @Override
    public @Nullable Boolean remove(UUID id) {
        try
        {
            if (!database.cooldowns().deleteByCriteria(QueryCondition.eq("kitId", id))){
                logger.error("Failed to delete kit cooldowns, skipping deletion...");
                return false;
            }
            return database.kits().deleteById(id);
        }
        catch (Exception ex) {
            logger.error("Failed to delete kit by id.", ex);
            return null;
        }
    }

    /** {@inheritDoc} */
    @Override
    public @Nullable Boolean remove(String name) {
        try
        {
            List<Kit> kits = database.kits().findByCriteria(name, QueryCondition.eq("name", name));
            if (kits == null || kits.isEmpty())
                return null;
            Kit kit = kits.get(0);

            if (!database.cooldowns().deleteByCriteria(QueryCondition.eq("kitId", kit.getId()))){
                logger.error("Failed to delete kit cooldowns, skipping deletion...");
                return false;
            }
            return database.kits().deleteById(kit.getId());
        }
        catch (Exception ex) {
            logger.error("Failed to delete kit by id.", ex);
            return null;
        }
    }
}
