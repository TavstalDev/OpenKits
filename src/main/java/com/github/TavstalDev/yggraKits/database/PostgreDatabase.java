package com.github.TavstalDev.yggraKits.database;

import com.github.TavstalDev.yggraKits.KitsPlugin;
import com.github.TavstalDev.yggraKits.config.KitsPluginConfiguration;
import com.github.TavstalDev.yggraKits.config.models.StorageConfig;
import com.github.TavstalDev.yggraKits.database.models.Kit;
import com.github.TavstalDev.yggraKits.database.models.KitCooldown;
import com.github.TavstalDev.yggraLib.api.database.repositories.IRepository;
import com.github.TavstalDev.yggraLib.api.database.repositories.impl.PostgreSqlRepository;
import com.github.TavstalDev.yggraLib.api.logger.YggraLogger;
import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;
import org.jetbrains.annotations.NotNull;

import java.util.UUID;

public class PostgreDatabase implements IKitsDatabase {
    private final KitsPlugin plugin;
    private final YggraLogger logger;
    private final KitsPluginConfiguration config;
    private HikariDataSource dataSource;
    private PostgreSqlRepository<UUID, Kit> kits;
    private PostgreSqlRepository<UUID, KitCooldown> cooldowns;

    public PostgreDatabase(KitsPlugin plugin) {

        this.plugin = plugin;
        config = plugin.config();
        logger = this.plugin.logger().withModule(MySqlDatabase.class);
    }

    /** {@inheritDoc} */
    @Override
    public void load() {
        String tablePrefix = config.getStorage().getTablePrefix();
        dataSource = createDataSource();
        kits = new PostgreSqlRepository<>(plugin, Kit.class, dataSource, 300, tablePrefix);
        cooldowns = new PostgreSqlRepository<>(plugin, KitCooldown.class, dataSource, 60, tablePrefix);
    }

    /** {@inheritDoc} */
    @Override
    public void unload() {
        if (dataSource != null) {
            if (!dataSource.isClosed())
                dataSource.close();
        }
    }

    public HikariDataSource createDataSource() {
        try {
            HikariConfig config = new HikariConfig();
            StorageConfig sc = this.config.getStorage();
            config.setJdbcUrl(String.format("jdbc:postgresql://%s:%s/%s", sc.getHost(), sc.getPort(), sc.getDatabase()));
            config.setUsername(sc.getUsername());
            config.setPassword(sc.getPassword());
            config.setDriverClassName("org.postgresql.Driver");
            config.setMaximumPoolSize(sc.getPool());
            config.setMaxLifetime(sc.getMaxLifeTime());
            config.setConnectionTimeout(sc.getConnectionTimeout());
            return new HikariDataSource(config);
        } catch (Exception ex) {
            logger.error("Unknown error happened during the creation of database connection..", ex);
            return null;
        }
    }

    /** {@inheritDoc} */
    @Override
    public void checkSchema() {
        kits.checkSchema();
        cooldowns.checkSchema();
    }

    /** {@inheritDoc} */
    @Override
    public @NotNull IRepository<UUID, Kit> kits() {
        return kits;
    }

    /** {@inheritDoc} */
    @Override
    public @NotNull IRepository<UUID, KitCooldown> cooldowns() {
        return cooldowns;
    }
}
