package com.github.TavstalDev.yggraKits.commands;

import com.github.TavstalDev.yggraKits.KitsPlugin;
import com.github.TavstalDev.yggraKits.database.models.Kit;
import com.github.TavstalDev.yggraKits.database.models.KitCooldown;
import com.github.TavstalDev.yggraKits.services.kits.ICooldownService;
import com.github.TavstalDev.yggraKits.services.kits.IKitService;
import com.github.TavstalDev.yggraKits.util.TimeUtil;
import com.github.TavstalDev.yggraLib.api.localization.ITranslationService;
import com.github.TavstalDev.yggraLib.api.scheduler.IScheduler;
import com.github.TavstalDev.yggraLib.api.scheduler.YggraTask;
import com.github.TavstalDev.yggraLib.api.utils.MapUtil;
import com.github.TavstalDev.yggraLib.bukkit.commands.CommandBase;
import com.github.TavstalDev.yggraLib.bukkit.services.IChatService;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.command.ConsoleCommandSender;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

import java.util.*;

/**
 * Handles the {@code /kits} command, which lists available kits in chat.
 */
public class CommandKits extends CommandBase {
    private final KitsPlugin plugin;
    private final IChatService chat;
    private final ITranslationService translator;
    private final IKitService kitService;
    private final ICooldownService cooldownService;
    private final IScheduler scheduler;

    /**
     * Creates and registers the kits list command handler.
     *
     * @param plugin the plugin instance
     * @throws IllegalAccessException if command registration fails in the base class
     */
    public CommandKits(KitsPlugin plugin) throws IllegalAccessException {
        super(plugin, "yggrakits", "yggrakits.commands.kits", new ArrayList<>());
        this.plugin = plugin;
        this.chat = plugin.getService(IChatService.class);
        this.translator = plugin.getService(ITranslationService.class);
        this.kitService = plugin.getService(IKitService.class);
        this.cooldownService = plugin.getService(ICooldownService.class);
        this.scheduler = plugin.getService(IScheduler.class);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public boolean onCommand(@NotNull CommandSender sender, @NotNull Command command, @NotNull String label, String @NotNull [] args) {
        // Handle console sender
        if (sender instanceof ConsoleCommandSender) {
            chat.sendCommandReply(sender, "commands.error.console-caller");
            return true;
        }

        // Handle player sender
        Player player = (Player) sender;
        if (!player.hasPermission("yggrakits.commands.kits")) {
            chat.sendLocalizedMsg(player, "general.error.no-permission");
            return true;
        }

        UUID playerId = player.getUniqueId();
        String message = translator.localize(playerId, "commands.kits.format");
        StringBuilder kitSb = new StringBuilder();

        scheduler.runAsync(new YggraTask() {
            @Override
            public void run() {
                List<KitCooldown> cooldowns = cooldownService.get(playerId, plugin.config().getStorage().getContext());
                if (cooldowns == null)
                    cooldowns = new ArrayList<>();
                List<Kit> kits = kitService.getAll();
                if (kits == null)
                    kits = new ArrayList<>();

                if (kits.isEmpty()) {
                    chat.sendLocalizedMsg(player, "commands.list.none");
                    return;
                }

                String currency = translator.localize(playerId, "general.currency");
                for (Kit kit : kits) {
                    if (!kitSb.toString().isEmpty())
                        kitSb.append(translator.localize(playerId,"commands.kits.separator"));

                    if (kit.isRequirePermission() && !player.hasPermission(kit.getPermission())) {
                        kitSb.append(translator.localize(playerId,"commands.kits.unavailable",
                                MapUtil.of("kit", kit.getName())));
                        continue;
                    }

                    if (!cooldowns.isEmpty()) {
                        Optional<KitCooldown> cooldown = cooldowns.stream().filter(z -> Objects.equals(z.getKitId(), kit.getId())).findAny();
                        if (cooldown.isPresent()) {
                            long expiresAt = cooldown.get().getExpiresAt() - System.currentTimeMillis();
                            if (expiresAt > 0) {
                                kitSb.append(translator.localize(playerId, "commands.kits.cooldown",
                                        MapUtil.of(
                                                "kit", kit.getName(),
                                                "cooldown", TimeUtil.formatDuration(expiresAt / 1000)
                                        )
                                ));
                                continue;
                            }
                        }
                    }

                    if (kit.getPrice() > 0)
                        kitSb.append(translator.localize(playerId, "commands.kits.paid",
                                        MapUtil.of(
                                                "kit", kit.getName(),
                                                "price", String.format("%.2f", kit.getPrice()),
                                                "currency", currency
                                        )
                                )
                        );
                    else
                        kitSb.append(translator.localize(playerId, "commands.kits.free",
                                MapUtil.of(
                                        "kit", kit.getName()
                                )
                        ));
                }

                chat.sendRichMsg(player, message,
                        MapUtil.of(
                                "kits", kitSb.toString(),
                                "count", String.valueOf(kits.size())
                        )
                );
            }
        });
        return true;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {
        return Collections.emptyList();
    }
}
