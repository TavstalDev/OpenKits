package com.github.TavstalDev.yggraKits.database.models;

import com.github.TavstalDev.yggraLib.api.database.annotations.Column;
import com.github.TavstalDev.yggraLib.api.database.annotations.Table;
import com.github.TavstalDev.yggraLib.api.database.enums.EColumnKind;
import lombok.Getter;

import java.util.UUID;

@Table("cooldowns")
@Getter
public class KitCooldown {
    @Column(value = "id", kind = EColumnKind.PRIMARY)
    private UUID id;

    @Column(value = "playerId", nullable = false)
    private UUID playerId;

    @Column(value = "kitId", nullable = false)
    private UUID kitId;

    @Column(value = "context", nullable = false)
    private String context;

    @Column(value = "expiresAt", nullable = false)
    private long expiresAt;

    public KitCooldown() {

    }

    public KitCooldown(UUID id, UUID playerId, UUID kitId, String context, long expiresAt) {
        this.id = id;
        this.playerId = playerId;
        this.kitId = kitId;
        this.context = context;
        this.expiresAt = expiresAt;
    }
}
