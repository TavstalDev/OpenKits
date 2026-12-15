package com.github.TavstalDev.yggraKits.config.models;

import com.github.TavstalDev.yggraLib.bootstrap.YggraConfig;
import lombok.Getter;

/**
 * Typed representation of Redis cache configuration settings.
 */
@Getter
public class RedisConfig {
    /** Whether Redis caching is enabled. */
    private final boolean enabled;
    /** Redis server port. */
    private final int port;
    /** Redis server host. */
    private final String host;
    /** Redis username (if required by the server/setup). */
    private final String username;
    /** Redis password (if required by the server/setup). */
    private final String password;

    /**
     * Loads Redis settings from the provided configuration.
     *
     * @param parent the parent configuration source
     */
    public RedisConfig(YggraConfig parent) {
        enabled = parent.resolveGet("storage.redis.enable", false);
        parent.resolveComments("storage.redis.enable",
                "If true, Redis caching will be used.");

        host = parent.resolveGet("storage.redis.host", "localhost");
        parent.resolveComments("storage.redis.host",
                "Redis server host.");

        port = parent.resolveGet("storage.redis.port", 6379);
        parent.resolveComments("storage.redis.port",
                "Redis server port.");

        username = parent.resolveGet("storage.redis.username", "root");
        parent.resolveComments("storage.redis.username",
                "Redis username, if required by your Redis setup.");

        password = parent.resolveGet("storage.redis.password", "ascent");
        parent.resolveComments("storage.redis.password",
                "Redis password, if required by your Redis setup.");
    }

    /**
     * Creates a Redis configuration model with explicit values.
     *
     * @param enabled  whether Redis is enabled
     * @param port     Redis server port
     * @param host     Redis server host
     * @param username Redis username
     * @param password Redis password
     */
    public RedisConfig(boolean enabled, int port, String host, String username, String password) {
        this.enabled = enabled;
        this.port = port;
        this.host = host;
        this.username = username;
        this.password = password;
    }
}
