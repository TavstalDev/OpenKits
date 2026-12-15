package com.github.TavstalDev.yggraKits.events;

import com.github.TavstalDev.yggraKits.KitsPlugin;
import com.github.TavstalDev.yggraKits.config.KitsPluginConfiguration;
import com.github.TavstalDev.yggraKits.database.models.Kit;
import com.github.TavstalDev.yggraKits.database.models.KitCooldown;
import com.github.TavstalDev.yggraKits.services.kits.ICooldownService;
import com.github.TavstalDev.yggraKits.services.kits.IKitService;
import com.github.TavstalDev.yggraLib.api.scheduler.IScheduler;
import com.github.TavstalDev.yggraLib.api.scheduler.YggraTask;
import com.github.TavstalDev.yggraLib.bukkit.items.IItemSerializer;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;

import java.util.HashSet;
import java.util.UUID;

/**
 * Event listener for handling player-related events.
 */
public class PlayerEventListener implements Listener {
    private final KitsPluginConfiguration config;
    private final IKitService kitService;
    private final ICooldownService cooldownService;
    private final IItemSerializer serializer;
    private final IScheduler scheduler;
    private final HashSet<UUID> playersUnderAsyncOp = new HashSet<>();

    public PlayerEventListener(KitsPlugin plugin, IKitService kitService,
                               ICooldownService cooldownService, IItemSerializer itemSerializer,
                               IScheduler scheduler) {
        this.config = plugin.config();
        this.kitService = kitService;
        this.cooldownService = cooldownService;
        this.serializer = itemSerializer;
        this.scheduler = scheduler;
        Bukkit.getPluginManager().registerEvents(this, plugin);
    }

    /**
     * Handles the event when a player joins the server for the first time.
     *
     * @param event The PlayerJoinEvent triggered when a player joins the server.
     */
    @EventHandler
    public void onPlayerJoin(PlayerJoinEvent event) {
        Player player = event.getPlayer();
        UUID playerId = player.getUniqueId();

        String kitName = config.getKits().getFirstJoinKit();
        if (kitName == null || kitName.isEmpty())
            return;

        if (playersUnderAsyncOp.contains(playerId))
            return;

        playersUnderAsyncOp.add(playerId);
        scheduler.runAsync(new YggraTask() {
            @Override
            public void run() {
                try {
                    Kit kit = kitService.get(kitName);
                    if (kit == null)
                        return;

                    String context = config.getStorage().getContext();
                    KitCooldown cooldown = cooldownService.get(kit.getId(), playerId, context);
                    if (cooldown != null && (cooldown.getExpiresAt() - System.currentTimeMillis() > 0))
                        return;

                    // Recheck, the player might have left the server since the task started
                    Player targetPlayer = Bukkit.getPlayer(playerId);
                    if (targetPlayer == null || !targetPlayer.isOnline())
                        return;

                    if (!kit.give(targetPlayer, serializer))
                        return;

                    long expiration = System.currentTimeMillis() + kit.getCooldown() * 1000;
                    KitCooldown newCooldown = new KitCooldown(UUID.randomUUID(), playerId, kit.getId(), context, expiration);

                    cooldownService.add(newCooldown);
                }
                finally {
                    playersUnderAsyncOp.remove(playerId);
                }
            }
        });
    }
}
