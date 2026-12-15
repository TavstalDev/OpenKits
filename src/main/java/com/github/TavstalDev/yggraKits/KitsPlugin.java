package com.github.TavstalDev.yggraKits;

import com.github.TavstalDev.yggraKits.commands.CommandKit;
import com.github.TavstalDev.yggraKits.commands.CommandKits;
import com.github.TavstalDev.yggraKits.config.KitsPluginConfiguration;
import com.github.TavstalDev.yggraKits.config.models.RedisConfig;
import com.github.TavstalDev.yggraKits.database.IKitsDatabase;
import com.github.TavstalDev.yggraKits.database.MySqlDatabase;
import com.github.TavstalDev.yggraKits.database.PostgreDatabase;
import com.github.TavstalDev.yggraKits.database.SqLiteDatabase;
import com.github.TavstalDev.yggraKits.events.PlayerEventListener;
import com.github.TavstalDev.yggraKits.gui.KitsGUI;
import com.github.TavstalDev.yggraKits.gui.PreviewGUI;
import com.github.TavstalDev.yggraKits.services.economy.IEconomyService;
import com.github.TavstalDev.yggraKits.services.economy.PlayerPointsService;
import com.github.TavstalDev.yggraKits.services.economy.VaultEconomyService;
import com.github.TavstalDev.yggraKits.services.kits.CooldownService;
import com.github.TavstalDev.yggraKits.services.kits.ICooldownService;
import com.github.TavstalDev.yggraKits.services.kits.IKitService;
import com.github.TavstalDev.yggraKits.services.kits.KitService;
import com.github.TavstalDev.yggraKits.services.nbt.NbtAccessor;
import com.github.TavstalDev.yggraKits.tasks.DatabaseCleanTask;
import com.github.TavstalDev.yggraLib.api.cache.ICache;
import com.github.TavstalDev.yggraLib.api.cache.impl.MemoryCache;
import com.github.TavstalDev.yggraLib.api.cache.impl.RedisCache;
import com.github.TavstalDev.yggraLib.api.localization.ITranslationService;
import com.github.TavstalDev.yggraLib.api.scheduler.IScheduler;
import com.github.TavstalDev.yggraLib.api.scheduler.ITask;
import com.github.TavstalDev.yggraLib.bootstrap.YggraPlugin;
import com.github.TavstalDev.yggraLib.bootstrap.models.LibraryInfo;
import com.github.TavstalDev.yggraLib.bukkit.gui.GuiService;
import com.github.TavstalDev.yggraLib.bukkit.gui.IGuiService;
import com.github.TavstalDev.yggraLib.bukkit.items.IItemSerializer;
import com.github.TavstalDev.yggraLib.bukkit.items.IItemStackAccessor;
import com.github.TavstalDev.yggraLib.bukkit.items.INbtAccessor;
import com.github.TavstalDev.yggraLib.bukkit.utils.VersionUtils;
import org.bukkit.Bukkit;
import org.bukkit.plugin.PluginManager;

/**
 * Main plugin entry point for yggraKits.
 */
public class KitsPlugin extends YggraPlugin<KitsPluginConfiguration> {

    /** Global plugin instance. */
    public static KitsPlugin instance;
    /** Shared Bukkit plugin manager reference. */
    public static final PluginManager pluginManager = Bukkit.getPluginManager();
    private ITask databaseCleanTask;

    /**
     * {@inheritDoc}
     */
    @Override
    public String downloadUrl() {
        return "https://api.github.com/repos/TavstalDev/yggraKits/releases/latest";
    }

    /**
     * Creates the plugin instance and declares bundled libraries.
     */
    public KitsPlugin() {
        super(27764,
                new LibraryInfo[]{
                        new LibraryInfo(
                                "com{}zaxxer",
                                "HikariCP",
                                "4.0.3",
                                null
                        )
                }
        );
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public boolean onPrePluginEnable() {
        instance = this;
        _config = new KitsPluginConfiguration(this);
        _config.load();

        if (!pluginManager.isPluginEnabled("NBTAPI")) {
            _logger.error("NBTAPI is not installed, unloading...");
            pluginManager.disablePlugin(this);
            return false;
        }

        _serviceCollection.put(INbtAccessor.class, new NbtAccessor());
        return true;
    }


    /**
     * {@inheritDoc}
     */
    @Override
    public void onPluginEnable() {
        _logger.info("Loading...");
        if (!VersionUtils.isAtLeast(1, 8)) {
            _logger.error("The plugin is not compatible with legacy versions of Minecraft. Please use a newer version of the game.");
            pluginManager.disablePlugin(this);
            return;
        }

        ITranslationService translator = getService(ITranslationService.class);
        if (translator == null) {
            _logger.error("Failed to load localizations... Unloading...");
            pluginManager.disablePlugin(this);
            return;
        }


        // Register economy integration
        _logger.debug("Setting up economy...");
        IEconomyService economyService = pluginManager.isPluginEnabled("PlayerPoints") ?
                new PlayerPointsService(this) : new VaultEconomyService(this);

        _serviceCollection.put(IEconomyService.class, economyService);
        if (!economyService.enabled())
        {
            _logger.warn("Economy plugin not found. Unloading...");
            pluginManager.disablePlugin(this);
            return;
        }

        // Setup cache
        ICache cacheService;
        RedisConfig redis = config().getStorage().getRedis();
        if (redis.isEnabled()) {
            cacheService = new RedisCache(
                    redis.getHost(),
                    redis.getPort(),
                    redis.getUsername(),
                    redis.getPassword()
            );
        } else {
            cacheService = new MemoryCache(logger().withModule(MemoryCache.class));
        }
        _serviceCollection.put(ICache.class, cacheService);

        // Initialize database based on configuration
        IKitsDatabase database;
        String databaseType = config().getStorage().getType();
        if (databaseType == null)
            databaseType = "sqlite";
        switch (databaseType.toLowerCase()) {
            case "mysql":
            case "mariadb": {
                try
                {
                    database = new MySqlDatabase(this);
                }
                catch (Exception ex) {
                    _logger.error("Failed to construct mysql/mariadb database. Unloading...", ex);
                    Bukkit.getPluginManager().disablePlugin(this);
                    return;
                }
                break;
            }
            case "postgre":
            case "postgres":
            case "postgresql": {
                try {
                    database = new PostgreDatabase(this);
                }
                catch (Exception ex) {
                    _logger.error("Failed to construct postgres database. Unloading...", ex);
                    Bukkit.getPluginManager().disablePlugin(this);
                    return;
                }
                break;
            }
            case "sqlite":
            default: {
                try {
                    database = new SqLiteDatabase(this);
                }
                catch (Exception ex) {
                    _logger.error("Failed to construct sqlite database. Unloading...", ex);
                    Bukkit.getPluginManager().disablePlugin(this);
                    return;
                }
                break;
            }
        }
        database.load();
        database.checkSchema();
        _serviceCollection.put(IKitsDatabase.class, database);
        IKitService kitService = new KitService(this, database);
        _serviceCollection.put(IKitService.class, kitService);
        ICooldownService cooldownService = new CooldownService(this, database);
        _serviceCollection.put(ICooldownService.class, cooldownService);

        // Register event listeners
        IItemSerializer itemSerializer = getService(IItemSerializer.class);
        IItemStackAccessor itemStackAccessor = getService(IItemStackAccessor.class);
        IScheduler scheduler = getService(IScheduler.class);
        new PlayerEventListener(this, kitService, cooldownService, itemSerializer, scheduler);

        // Initialize SpiGUI
        _logger.debug("Initializing gui...");
        IGuiService guiService = new GuiService(this, cacheService);
        _serviceCollection.put(IGuiService.class, guiService);
        guiService.register(new KitsGUI(this, translator, itemStackAccessor, guiService, kitService,
                cooldownService, scheduler));
        guiService.register(new PreviewGUI(this, translator, itemStackAccessor, guiService));

        // Register commands
        _logger.debug("Registering commands...");
        try {
            new CommandKit(this);
            new CommandKits(this);
        }
        catch (Exception ex) {
            _logger.error("Failed to register commands.", ex);
        }

        assert scheduler != null;
        databaseCleanTask = scheduler.runRepeatingAsync(new DatabaseCleanTask(), 60L, _config.getStorage().getAutoClean());

        _logger.ok("Successfully loaded.");

        // Check for updates if enabled in configuration
        if (config().getGeneral().isCheckForUpdates()) {
            isUpToDate().thenAccept(upToDate -> {
                if (upToDate == null)
                    return;

                if (upToDate) {
                    _logger.ok("Plugin is up to date!");
                    return;
                }

                _logger.warn("A new version of the plugin is available at: " + downloadUrl());
            }).exceptionally(e -> {
                _logger.error("Failed to determine update status: " + e.toString());
                return null;
            });
        }
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public void onPluginDisable() {
        if (databaseCleanTask != null && !databaseCleanTask.isCancelled())
           databaseCleanTask.cancel();
        _logger.info("Successfully unloaded.");
    }

    /**
     * Reloads the plugin configuration and services.
     */
    public void reload() {
        if (VersionUtils.isPaper() || VersionUtils.isFolia()) {
            onPrePluginDisable();
            onPluginDisable();
            if (onPrePluginEnable())
                onPluginEnable();
            return;
        }
        pluginManager.disablePlugin(this);
        pluginManager.enablePlugin(this);
    }
}