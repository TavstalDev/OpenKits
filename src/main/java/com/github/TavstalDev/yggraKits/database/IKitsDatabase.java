package com.github.TavstalDev.yggraKits.database;

import com.github.TavstalDev.yggraKits.database.models.Kit;
import com.github.TavstalDev.yggraKits.database.models.KitCooldown;
import com.github.TavstalDev.yggraLib.api.database.repositories.IRepository;
import org.jetbrains.annotations.NotNull;

import java.util.UUID;

public interface IKitsDatabase extends com.github.TavstalDev.yggraLib.api.database.IDatabase{

    @NotNull IRepository<UUID, Kit> kits();

    @NotNull IRepository<UUID, KitCooldown> cooldowns();
}
