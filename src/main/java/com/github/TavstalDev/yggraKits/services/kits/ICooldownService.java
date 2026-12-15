package com.github.TavstalDev.yggraKits.services.kits;

import com.github.TavstalDev.yggraKits.database.models.KitCooldown;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;

public interface ICooldownService {
    @Nullable KitCooldown get(UUID kitId, UUID playerId, String context);

    @Nullable List<KitCooldown> get(UUID playerId, String context);

    @Nullable Boolean add(KitCooldown newCooldown);

    @Nullable Boolean update(UUID id, KitCooldown newData);

    @Nullable Boolean remove(UUID id);
}
