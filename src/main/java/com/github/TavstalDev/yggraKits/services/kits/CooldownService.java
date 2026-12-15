package com.github.TavstalDev.yggraKits.services.kits;

import com.github.TavstalDev.yggraKits.KitsPlugin;
import com.github.TavstalDev.yggraKits.database.IKitsDatabase;
import com.github.TavstalDev.yggraKits.database.models.KitCooldown;
import com.github.TavstalDev.yggraLib.api.database.QueryCondition;
import com.github.TavstalDev.yggraLib.api.logger.YggraLogger;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.UUID;

/**
 * Default {@link ICooldownService} implementation backed by {@link IKitsDatabase}.
 */
public class CooldownService implements ICooldownService {
    private final YggraLogger logger;
    private final IKitsDatabase database;

    /**
     * Creates a new cooldown service.
     *
     * @param plugin   the plugin instance
     * @param database the database used for cooldown persistence
     */
    public CooldownService(KitsPlugin plugin, IKitsDatabase database) {
        this.logger = plugin.logger().withModule(CooldownService.class);
        this.database = database;
    }

    /** {@inheritDoc} */
    @Override
    public @Nullable KitCooldown get(UUID kitId, UUID playerId, String context) {
        try
        {
            String cacheKey = "q:" + kitId + "_" + playerId + "_" + context;
            List<KitCooldown> cooldowns = database.cooldowns().findByCriteria(cacheKey,
                    QueryCondition.eq("kitId", kitId),
                    QueryCondition.eq("playerId", playerId),
                    QueryCondition.eq("context", context));
            if (cooldowns == null || cooldowns.isEmpty())
                return null;
            return cooldowns.get(0);
        }
        catch (Exception ex) {
            logger.error("Failed to get kit cooldown.", ex);
            return null;
        }
    }

    /** {@inheritDoc} */
    @Override
    public @Nullable List<KitCooldown> get(UUID playerId, String context) {
        try
        {
            String cacheKey = "q:" + playerId + "_" + context;
            List<KitCooldown> cooldowns = database.cooldowns().findByCriteria(cacheKey,
                    QueryCondition.eq("playerId", playerId),
                    QueryCondition.eq("context", context));
            if (cooldowns == null || cooldowns.isEmpty())
                return null;
            return cooldowns;
        }
        catch (Exception ex) {
            logger.error("Failed to get kit cooldown.", ex);
            return null;
        }
    }

    /** {@inheritDoc} */
    @Override
    public @Nullable Boolean add(KitCooldown newCooldown) {
        try
        {
            // Delete existing cooldowns
            database.cooldowns().deleteByCriteria(QueryCondition.eq("kitId", newCooldown.getKitId()),
                    QueryCondition.eq("playerId", newCooldown.getPlayerId()),
                    QueryCondition.eq("context", newCooldown.getContext()));
            return database.cooldowns().add(newCooldown);
        }
        catch (Exception ex) {
            logger.error("Failed to add kit cooldown.", ex);
            return null;
        }
    }

    /** {@inheritDoc} */
    @Override
    public @Nullable Boolean update(UUID id, KitCooldown newData) {
        try
        {
            return database.cooldowns().update(id, newData);
        }
        catch (Exception ex) {
            logger.error("Failed to update kit cooldown.", ex);
            return null;
        }
    }

    /** {@inheritDoc} */
    @Override
    public @Nullable Boolean remove(UUID id) {
        try
        {
            return database.cooldowns().deleteById(id);
        }
        catch (Exception ex) {
            logger.error("Failed to delete kit cooldown by id.", ex);
            return null;
        }
    }
}
