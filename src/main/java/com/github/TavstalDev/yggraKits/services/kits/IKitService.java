package com.github.TavstalDev.yggraKits.services.kits;

import com.github.TavstalDev.yggraKits.database.models.Kit;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;

public interface IKitService {
    @Nullable Kit get(String name);

    @Nullable List<Kit> getAll();

    @Nullable Boolean add(Kit newKit);

    @Nullable Boolean update(UUID id, Kit newData);

    @Nullable Boolean remove(UUID id);

    @Nullable Boolean remove(String name);
}
