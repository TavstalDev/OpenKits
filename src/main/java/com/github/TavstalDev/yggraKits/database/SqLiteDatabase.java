package com.github.TavstalDev.yggraKits.database;

import com.github.TavstalDev.yggraKits.KitsPlugin;
import com.github.TavstalDev.yggraKits.config.KitsPluginConfiguration;
import com.github.TavstalDev.yggraKits.database.models.Kit;
import com.github.TavstalDev.yggraKits.database.models.KitCooldown;
import com.github.TavstalDev.yggraLib.api.database.repositories.IRepository;
import com.github.TavstalDev.yggraLib.api.database.repositories.impl.SqLiteRepository;
import com.github.TavstalDev.yggraLib.api.logger.YggraLogger;
import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;
import org.jetbrains.annotations.NotNull;

import java.util.UUID;

/**
 * Represents the SQLite database implementation for managing cooldowns and other data.
 */
public class SqLiteDatabase implements IKitsDatabase {
    private final KitsPlugin plugin;
    private final YggraLogger logger;
    private final KitsPluginConfiguration config;
    private SqLiteRepository<UUID, Kit> kits;
    private SqLiteRepository<UUID, KitCooldown> cooldowns;

    public SqLiteDatabase(KitsPlugin plugin) throws ClassNotFoundException {
        this.plugin = plugin;
        this.logger = this.plugin.logger().withModule(SqLiteDatabase.class);
        this.config = plugin.config();
        Class.forName("org.sqlite.JDBC");
    }

    /** {@inheritDoc} */
    @Override
    public void load() {
        String tablePrefix = config.getStorage().getTablePrefix();
        HikariDataSource dataSource = createDataSource();
        kits = new SqLiteRepository<>(plugin, Kit.class, dataSource, 300, tablePrefix);
        cooldowns = new SqLiteRepository<>(plugin, KitCooldown.class, dataSource, 60, tablePrefix);
    }

    /** {@inheritDoc} */
    @Override
    public void unload() {}

    public HikariDataSource createDataSource() {
        try {
            HikariConfig config = new HikariConfig();
            config.setJdbcUrl(String.format("jdbc:sqlite:plugins/%s/%s.db", plugin.name(), plugin.name()));
            config.setMaximumPoolSize(4);

            // Disable features and validation checks unsupported by older SQLite JDBC drivers
            config.setConnectionTestQuery("SELECT 1");
            config.setInitializationFailTimeout(-1);
            config.validate();

            config.setConnectionInitSql(
                    "PRAGMA journal_mode=WAL; PRAGMA synchronous=NORMAL; PRAGMA busy_timeout=5000;"
            );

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