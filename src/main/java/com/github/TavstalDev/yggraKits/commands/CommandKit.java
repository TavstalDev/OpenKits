package com.github.TavstalDev.yggraKits.commands;

import com.cryptomorin.xseries.XMaterial;
import com.github.TavstalDev.yggraKits.KitsPlugin;
import com.github.TavstalDev.yggraKits.config.KitsPluginConfiguration;
import com.github.TavstalDev.yggraKits.database.models.Kit;
import com.github.TavstalDev.yggraKits.database.models.KitCooldown;
import com.github.TavstalDev.yggraKits.gui.KitsGUI;
import com.github.TavstalDev.yggraKits.services.economy.IEconomyService;
import com.github.TavstalDev.yggraKits.services.kits.ICooldownService;
import com.github.TavstalDev.yggraKits.services.kits.IKitService;
import com.github.TavstalDev.yggraKits.util.TimeUtil;
import com.github.TavstalDev.yggraLib.api.localization.ITranslationService;
import com.github.TavstalDev.yggraLib.api.scheduler.IScheduler;
import com.github.TavstalDev.yggraLib.api.scheduler.YggraTask;
import com.github.TavstalDev.yggraLib.api.utils.MapUtil;
import com.github.TavstalDev.yggraLib.bukkit.commands.CommandBase;
import com.github.TavstalDev.yggraLib.bukkit.commands.SubCommand;
import com.github.TavstalDev.yggraLib.bukkit.gui.IGuiService;
import com.github.TavstalDev.yggraLib.bukkit.items.IItemSerializer;
import com.github.TavstalDev.yggraLib.bukkit.services.IChatService;
import com.github.TavstalDev.yggraLib.bukkit.utils.AdventureUtils;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.event.ClickEvent;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.command.ConsoleCommandSender;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.NotNull;

import java.util.*;
import java.util.stream.Collectors;

/**
 * Handles the {@code /kit} (and aliases) command and its subcommands.
 */
public class CommandKit extends CommandBase {
    private final KitsPlugin plugin;
    private final KitsPluginConfiguration config;
    private final IChatService chat;
    private final ITranslationService translator;
    private final IItemSerializer itemSerializer;
    private final IGuiService gui;
    private final IEconomyService economyService;
    private final IKitService kitService;
    private final ICooldownService cooldownService;
    private final IScheduler scheduler;

    /**
     * Creates and registers the kit command handler.
     *
     * @param plugin the plugin instance
     * @throws IllegalAccessException if command registration fails in the base class
     */
    public CommandKit(KitsPlugin plugin) throws IllegalAccessException {
        super(plugin, "yggrakit", "yggrakits.commands.kit", new ArrayList<SubCommand>() {
            {
                // HELP
                add(new SubCommand("help", "yggrakits.commands.kit", MapUtil.of(
                    "syntax", null,
                    "description", "commands.help.desc"
                )));
                // VERSION
                add(new SubCommand("version", "yggrakits.commands.kit", MapUtil.of(
                    "syntax",null,
                    "description", "commands.version.desc"
                )));
                // RELOAD
                add(new SubCommand("reload", "yggrakits.commands.kit.reload", MapUtil.of(
                    "syntax", null,
                    "description", "commands.reload.desc"
               )));
                // LIST
                add(new SubCommand("list", "yggrakits.commands.kit.list", MapUtil.of(
                    "syntax", "commands.list.syntax",
                    "description", "commands.list.desc"
               )));
                // INFO
                add(new SubCommand("info", "yggrakits.commands.kit.info", MapUtil.of(
                    "syntax", "commands.info.syntax",
                    "description", "commands.info.desc"
                )));
                // GET
                add(new SubCommand("", "", MapUtil.of(
                    "syntax", "commands.get.syntax",
                    "description", "commands.get.desc"
                )));
                // GIVE
                add(new SubCommand("give", "yggrakits.commands.kit.give", MapUtil.of(
                    "syntax", "commands.give.syntax",
                    "description", "commands.give.desc"
                )));
                // GUI
                add(new SubCommand("gui", "yggrakits.commands.kit.gui", MapUtil.of(
                    "syntax", null,
                    "description", "commands.gui.desc"
                )));
                // CREATE
                add(new SubCommand("create", "yggrakits.commands.kit.create", MapUtil.of(
                    "syntax", "commands.create.syntax",
                    "description", "commands.create.desc"
                )));
                // DELETE
                add(new SubCommand("delete", "yggrakits.commands.kit.delete", MapUtil.of(
                    "syntax", "commands.delete.syntax",
                    "description", "commands.delete.desc"
                )));
                // EDIT
                add(new SubCommand("edit", "yggrakits.commands.kit.edit", MapUtil.of(
                    "syntax", "commands.edit.syntax",
                    "description", "commands.edit.desc"
                )));
                // SET NAME
                add(new SubCommand("setname", "yggrakits.commands.kit.setname", MapUtil.of(
                    "syntax", "commands.set-name.syntax",
                    "description", "commands.set-name.desc"
                )));
                // SET ENABLED
                add(new SubCommand("setenabled", "yggrakits.commands.kit.setenabled", MapUtil.of(
                    "syntax", "commands.set-enabled.syntax",
                    "description", "commands.set-enabled.desc"
                )));
                // SET PRICE
                add(new SubCommand("setprice", "yggrakits.commands.kit.setprice", MapUtil.of(
                    "syntax", "commands.set-price.syntax",
                    "description", "commands.set-price.desc"
                )));
                // SET COOLDOWN
                add(new SubCommand("setcooldown", "yggrakits.commands.kit.setcooldown", MapUtil.of(
                    "syntax", "commands.set-cooldown.syntax",
                    "description", "commands.set-cooldown.desc"
                )));
                // SET PERMISSION
                add(new SubCommand("setpermission", "yggrakits.commands.kit.setpermission", MapUtil.of(
                    "syntax", "commands.set-permission.syntax",
                    "description", "commands.set-permission.desc"
                )));
                // SET ONE-TIME
                add(new SubCommand("setonetime", "yggrakits.commands.kit.setonetime", MapUtil.of(
                    "syntax", "commands.set-one-time.syntax",
                    "description", "commands.set-one-time.desc"
                )));
                // SET ICON
                add(new SubCommand("seticon", "yggrakits.commands.kit.seticon", MapUtil.of(
                    "syntax", "commands.set-icon.syntax",
                    "description", "commands.set-icon.desc"
                )));
            }
        });
        this.plugin = plugin;
        this.config = plugin.config();
        this.chat = plugin.getService(IChatService.class);
        this.translator = plugin.getService(ITranslationService.class);
        this.itemSerializer = plugin.getService(IItemSerializer.class);
        this.gui = plugin.getService(IGuiService.class);
        this.economyService = plugin.getService(IEconomyService.class);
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
        if (!player.hasPermission("yggrakits.commands.kit")) {
            chat.sendLocalizedMsg(player, "general.error.no-permission");
            return true;
        }

        UUID playerId = player.getUniqueId();
        if (args.length == 0) {
            sendHelp(player, 1);
            return true;
        }

        try {
            switch (args[0].toLowerCase()) {
                case "help":
                case "?": {
                    int page = 1;
                    if (args.length > 1) {
                        try {
                            page = Integer.parseInt(args[1]);
                        } catch (Exception ex) {
                            chat.sendLocalizedMsg(player, "commands.error.invalid-page");
                            return true;
                        }
                    }

                    sendHelp(player, page);
                    return true;
                }
                case "version": {
                    Map<String, Object> parameters = new HashMap<>();

                    parameters.put("version", plugin.version());
                    chat.sendLocalizedMsg(player, "commands.version.current", parameters);

                    plugin.isUpToDate().thenAccept(upToDate -> {
                        if (upToDate == null || upToDate) {
                            chat.sendLocalizedMsg(player, "commands.version.up-to-date");
                        } else {
                            chat.sendLocalizedMsg(player, "commands.version.outdated",
                                    MapUtil.of("link", plugin.downloadUrl()));
                        }
                    }).exceptionally(e -> {
                        chat.sendLocalizedMsg(player, "commands.error.unknown");
                        return null;
                    });
                    return true;
                }
                case "reload": {
                    if (!player.hasPermission("yggrakits.commands.kit.reload")) {
                        chat.sendLocalizedMsg(player, "general.error.no-permission");
                        return true;
                    }

                    plugin.reload();
                    chat.sendLocalizedMsg(player, "commands.reload.done");
                    return true;
                }
                case "list": {
                    if (!player.hasPermission("yggrakits.commands.kit.list")) {
                        chat.sendLocalizedMsg(player, "general.error.no-permission");
                        return true;
                    }

                    int page = 1;
                    if (args.length > 1) {
                        try {
                            page = Integer.parseInt(args[1]);
                        } catch (Exception ex) {
                            chat.sendLocalizedMsg(player, "commands.error.invalid-page");
                            return true;
                        }
                    }

                    int finalPage = page;
                    scheduler.runAsync(new YggraTask() {
                        @Override
                        public void run() {
                            List<Kit> kits = kitService.getAll();
                            if (kits == null) {
                                chat.sendLocalizedMsg(player, "commands.list.none");
                                return;
                            }

                            chat.sendLocalizedMsg(player, "commands.list.title");

                            boolean reachedEnd = false;
                            int maxPage = 1 + (kits.size() / 15);
                            int kitSentCount = 0;
                            for (int i = 0; i < 15; i++) {
                                int index = i + (finalPage - 1) * 15;

                                if (index >= kits.size()) {
                                    reachedEnd = true;
                                    break;
                                }

                                Kit kit = kits.get(index);
                                String msg = translator.localize(playerId, "commands.list.line",
                                        MapUtil.of("kit", kit.getName()));

                                Component result = chat.buildWithButtons(msg, MapUtil.of(
                                        "info_button",
                                        AdventureUtils.parse(translator.localize(playerId, "commands.list.info-button"), true)
                                                .clickEvent(ClickEvent.runCommand("/kit info " + kit.getName())),
                                        "get_button",
                                        AdventureUtils.parse(translator.localize(playerId, "commands.list.get-button"), true)
                                                .clickEvent(ClickEvent.runCommand("/kit " + kit.getName()))
                                ));

                                chat.send(player, result);
                                kitSentCount++;
                            }

                            if (kitSentCount == 0) {
                                chat.sendLocalizedMsg(player, "commands.list.none");
                                return;
                            }

                            // Bottom message
                            String previousBtn = translator.localize(playerId, "commands.list.previous-button");
                            String nextBtn = translator.localize(playerId, "commands.list.next-button");
                            String bottomMsg = translator.localize(playerId, "commands.list.bottom", MapUtil.of(
                                    "current_page", String.valueOf(finalPage),
                                    "max_page", String.valueOf(maxPage)
                            ));

                            Map<String, Component> bottomParams = new HashMap<>();
                            if (finalPage > 1)
                                bottomParams.put("previous_btn", AdventureUtils.parse(previousBtn, true)
                                        .clickEvent(ClickEvent.runCommand("/kit list " + (finalPage - 1))));
                            else
                                bottomParams.put("previous_btn", AdventureUtils.parse(previousBtn, true));

                            if (!reachedEnd && maxPage >= finalPage + 1)
                                bottomParams.put("next_btn", AdventureUtils.parse(nextBtn, true)
                                        .clickEvent(ClickEvent.runCommand("/kit list " + (finalPage + 1))));
                            else
                                bottomParams.put("next_btn", AdventureUtils.parse(nextBtn, true));

                            Component bottomComp = chat.buildWithButtons(bottomMsg, bottomParams);
                            chat.send(player, bottomComp);
                        }
                    });
                    return true;
                }
                case "info": {
                    if (!player.hasPermission("yggrakits.commands.kit.info")) {
                        chat.sendLocalizedMsg(player, "general.error.no-permission");
                        return true;
                    }

                    if (args.length != 2) {
                        chat.sendLocalizedMsg(player, "commands.info.usage");
                        return true;
                    }

                    scheduler.runAsync(new YggraTask() {
                        @Override
                        public void run() {
                            Kit kit = kitService.get(args[1]);
                            if (kit == null) {
                                chat.sendLocalizedMsg(player, "general.error.kit-not-found", MapUtil.of(
                                        "kit", args[1]
                                ));
                                return;
                            }

                            if (kit.isRequirePermission() && !player.hasPermission(kit.getPermission())) {
                                chat.sendLocalizedMsg(player, "general.error.kit-no-permission", MapUtil.of(
                                        "kit", kit.getName()
                                ));
                                return;
                            }

                            chat.sendLocalizedMsg(player, "commands.info.title", MapUtil.of(
                                    "kit", kit.getName()
                            ));

                            String yesText = translator.localize(playerId, "commands.common.yes-txt");
                            String noText = translator.localize(playerId, "commands.common.no-txt");

                            String kitPermission = noText;
                            if (kit.getPermission() != null && !kit.getPermission().isEmpty())
                                kitPermission = kit.getPermission();
                            String kitRequired = noText;
                            if (kit.isRequirePermission())
                                kitRequired = yesText;

                            String expiresAt = TimeUtil.formatDuration(translator, player, kit.getCooldown());

                                    chat.sendRichMsg(player, translator.localize(playerId, "commands.info.enabled",
                                    MapUtil.of("enabled", kit.isEnabled() ? yesText : noText)));

                            chat.sendRichMsg(player, translator.localize(playerId, "commands.info.price",
                                    MapUtil.of(
                                            "price", String.format("%.2f", kit.getPrice()),
                                            "currency", translator.localize(playerId, "general.currency")
                                    )));

                            chat.sendRichMsg(player, translator.localize(playerId, "commands.info.cooldown",
                                    MapUtil.of("cooldown", expiresAt)));

                            chat.sendRichMsg(player, translator.localize(playerId, "commands.info.permission",
                                    MapUtil.of("permission", kitPermission,
                                            "required", kitRequired)));

                            chat.sendRichMsg(player, translator.localize(playerId, "commands.info.one-time",
                                    MapUtil.of("onetime", kit.isOneTime() ? yesText : noText)));
                        }
                    });
                    return true;
                }
                case "gui": {
                    if (!player.hasPermission("yggrakits.commands.kit.gui")) {
                        chat.sendLocalizedMsg(player, "general.error.no-permission");
                        return true;
                    }
                    gui.open(player, KitsGUI.ID);
                    return true;
                }
                case "give": {
                    if (!player.hasPermission("yggrakits.commands.kit.give")) {
                        chat.sendLocalizedMsg(player, "general.error.no-permission");
                        return true;
                    }

                    if (args.length != 3) {
                        chat.sendLocalizedMsg(player, "commands.give.usage");
                        return true;
                    }

                    scheduler.runAsync(new YggraTask() {
                        @Override
                        public void run() {
                            Kit kit = kitService.get(args[1]);
                            if (kit == null) {
                                chat.sendLocalizedMsg(player, "general.error.kit-not-found", MapUtil.of(
                                        "kit", args[1]
                                ));
                                return;
                            }

                            if (!kit.isEnabled()) {
                                chat.sendLocalizedMsg(player, "commands.get.disabled", MapUtil.of(
                                        "kit", kit.getName()
                                ));
                                return;
                            }

                            Player target = KitsPlugin.instance.getServer().getPlayer(args[2]);
                            if (target == null) {
                                chat.sendLocalizedMsg(player, "general.error.player-not-found", MapUtil.of(
                                        "player", args[2]
                                ));
                                return;
                            }

                            scheduler.run(new YggraTask() {
                                @Override
                                public void run() {
                                    kit.give(target, itemSerializer);
                                    chat.sendLocalizedMsg(player, "commands.give.success", MapUtil.of(
                                            "kit", kit.getName(),
                                            "player", target.getName()
                                    ));
                                    chat.sendLocalizedMsg(target, "commands.get.success",
                                            MapUtil.of("kit", kit.getName()));
                                }
                            });
                        }
                    });
                    return true;
                }
                case "create": {
                    if (!player.hasPermission("yggrakits.commands.kit.create")) {
                        chat.sendLocalizedMsg(player, "general.error.no-permission");
                        return true;
                    }

                    if (args.length < 3 || args.length > 8) {
                        chat.sendLocalizedMsg(player, "commands.create.usage");
                        return true;
                    }

                    scheduler.runAsync(new YggraTask() {
                        @Override
                        public void run() {
                            Kit kit = kitService.get(args[1]);
                            if (kit != null) {
                                chat.sendLocalizedMsg(player, "commands.create.already-exists", MapUtil.of(
                                        "kit", args[1]
                                ));
                                return;
                            }

                            double price = config.getKits().getDefaultPrice();
                            long cooldown = config.getKits().getDefaultCooldown();
                            String permission = config.getKits().getDefaultPermission();
                            if (permission != null)
                                permission = permission.replace("%kit%", args[1]);
                            boolean requirePermission = config.getKits().isDefaultRequirePermission();
                            boolean isOneTime = config.getKits().isDefaultOneTimeUse();
                            Material icon;
                            try {
                                icon = XMaterial.valueOf(args[2].toUpperCase()).get();
                                if (icon == null) {
                                    chat.sendLocalizedMsg(player, "commands.error.invalid-material", MapUtil.of(
                                            "material", args[2]
                                    ));
                                    return;
                                }
                            } catch (Exception ex) {
                                chat.sendLocalizedMsg(player, "commands.error.invalid-material");
                                return;
                            }

                            if (args.length >= 4) {
                                try {
                                    cooldown = Long.parseLong(args[3]);
                                } catch (Exception ex) {
                                    chat.sendLocalizedMsg(player, "commands.error.invalid-cooldown");
                                    return;
                                }
                            }

                            if (args.length >= 5) {
                                try {
                                    price = Double.parseDouble(args[4]);
                                } catch (Exception ex) {
                                    chat.sendLocalizedMsg(player, "commands.error.invalid-price");
                                    return;
                                }
                            }

                            if (args.length >= 6) {
                                permission = args[5];
                                requirePermission = true;
                            }

                            if (args.length >= 7) {
                                switch (args[6].toLowerCase()) {
                                    case "yes":
                                    case "y":
                                    case "true":
                                    case "1":
                                    case "on": {
                                        isOneTime = true;
                                        break;
                                    }
                                    case "no":
                                    case "n":
                                    case "false":
                                    case "0":
                                    case "off": {
                                        isOneTime = false;
                                        break;
                                    }
                                    default: {
                                        chat.sendLocalizedMsg(player, "commands.error.invalid-boolean");
                                        return;
                                    }
                                }
                            }

                            if (args.length == 8) {
                                switch (args[7].toLowerCase()) {
                                    case "yes":
                                    case "y":
                                    case "true":
                                    case "1":
                                    case "on": {
                                        isOneTime = true;
                                        cooldown = 315576000000L;
                                        break;
                                    }
                                    case "no":
                                    case "n":
                                    case "false":
                                    case "0":
                                    case "off": {
                                        isOneTime = false;
                                        break;
                                    }
                                    default: {
                                        chat.sendLocalizedMsg(player, "commands.error.invalid-boolean");
                                        return;
                                    }
                                }
                            }

                            List<ItemStack> items = new ArrayList<>();
                            for (ItemStack itemStack : player.getInventory().getContents()) {
                                if (itemStack != null && itemStack.getType() != Material.AIR)
                                    items.add(itemStack);
                            }

                            Kit newKit = new Kit(UUID.randomUUID(), args[1], icon.name(), price, requirePermission,
                                    permission, cooldown, isOneTime, true, itemSerializer.serializeItemStackListToBytes(items));

                            Boolean result = kitService.add(newKit);
                            if (result == null || !result) {
                                chat.sendLocalizedMsg(player, "commands.error.unknown");
                                return;
                            }

                            chat.sendLocalizedMsg(player, "commands.create.success", MapUtil.of(
                                    "kit", args[1]
                            ));
                        }
                    });
                    return true;
                }
                case "delete": {
                    if (!player.hasPermission("yggrakits.commands.kit.delete")) {
                        chat.sendLocalizedMsg(player, "general.error.no-permission");
                        return true;
                    }

                    if (args.length != 2) {
                        chat.sendLocalizedMsg(player, "commands.delete.usage");
                        return true;
                    }

                    scheduler.runAsync(new YggraTask() {
                        @Override
                        public void run() {
                            Kit kit = kitService.get(args[1]);
                            if (kit == null) {
                                chat.sendLocalizedMsg(player, "general.error.kit-not-found", MapUtil.of(
                                        "kit", args[1]
                                ));
                                return;
                            }
                            Boolean result = kitService.remove(kit.getId());
                            if (result == null || !result) {
                                chat.sendLocalizedMsg(player, "commands.error.unknown");
                                return;
                            }

                            chat.sendLocalizedMsg(player, "commands.delete.success", MapUtil.of(
                                    "kit", kit.getName()
                            ));
                        }
                    });
                    return true;
                }
                case "edit": {
                    if (!player.hasPermission("yggrakits.commands.kit.edit")) {
                        chat.sendLocalizedMsg(player, "general.error.no-permission");
                        return true;
                    }

                    if (args.length != 2) {
                        chat.sendLocalizedMsg(player, "commands.edit.usage");
                        return true;
                    }

                    scheduler.runAsync(new YggraTask() {
                        @Override
                        public void run() {
                            Kit kit = kitService.get(args[1]);
                            if (kit == null) {
                                chat.sendLocalizedMsg(player, "general.error.kit-not-found", MapUtil.of(
                                        "kit", args[1]
                                ));
                                return;
                            }

                            ItemStack[] items = player.getInventory().getContents();
                            List<ItemStack> itemList = Arrays.stream(items).collect(Collectors.toList());
                            kit.setItems(itemSerializer.serializeItemStackListToBytes(itemList));

                            Boolean result = kitService.update(kit.getId(), kit);
                            if (result == null || !result) {
                                chat.sendLocalizedMsg(player, "commands.error.unknown");
                                return;
                            }

                            chat.sendLocalizedMsg(player, "commands.edit.success", MapUtil.of(
                                    "kit", kit.getName()
                            ));
                        }
                    });
                    return true;
                }
                case "setprice": {
                    if (!player.hasPermission("yggrakits.commands.kit.setprice")) {
                        chat.sendLocalizedMsg(player, "general.error.no-permission");
                        return true;
                    }

                    if (args.length != 3) {
                        chat.sendLocalizedMsg(player, "commands.set-price.usage");
                        return true;
                    }

                    scheduler.runAsync(new YggraTask() {
                        @Override
                        public void run() {
                            Kit kit = kitService.get(args[1]);
                            if (kit == null) {
                                chat.sendLocalizedMsg(player, "general.error.kit-not-found", MapUtil.of(
                                        "kit", args[1]
                                ));
                                return;
                            }

                            double price;
                            try {
                                price = Double.parseDouble(args[2]);
                            } catch (Exception ex) {
                                chat.sendLocalizedMsg(player, "commands.error.invalid-price");
                                return;
                            }
                            if (price < 0)
                                price = 0;

                            kit.setPrice(price);
                            Boolean result = kitService.update(kit.getId(), kit);
                            if (result == null || !result) {
                                chat.sendLocalizedMsg(player, "commands.error.unknown");
                                return;
                            }

                            chat.sendLocalizedMsg(player, "commands.set-price.success", MapUtil.of(
                                    "kit", kit.getName(),
                                    "price", String.format("%.2f", kit.getPrice()),
                                    "currency", translator.localize(playerId, "general.currency")
                            ));
                        }
                    });
                    return true;
                }
                case "setcooldown": {
                    if (!player.hasPermission("yggrakits.commands.kit.setcooldown")) {
                        chat.sendLocalizedMsg(player, "general.error.no-permission");
                        return true;
                    }

                    if (args.length != 3) {
                        chat.sendLocalizedMsg(player, "commands.set-cooldown.usage");
                        return true;
                    }

                    scheduler.runAsync(new YggraTask() {
                        @Override
                        public void run() {
                            Kit kit = kitService.get(args[1]);
                            if (kit == null) {
                                chat.sendLocalizedMsg(player, "general.error.kit-not-found", MapUtil.of(
                                        "kit", args[1]
                                ));
                                return;
                            }

                            long cooldown;
                            try {
                                cooldown = Long.parseLong(args[2]);
                            } catch (Exception ex) {
                                chat.sendLocalizedMsg(player, "commands.error.invalid-cooldown");
                                return;
                            }

                            if (cooldown < 0)
                                cooldown = 0;

                            kit.setCooldown(cooldown);
                            Boolean result = kitService.update(kit.getId(), kit);
                            if (result == null || !result) {
                                chat.sendLocalizedMsg(player, "commands.error.unknown");
                                return;
                            }

                            chat.sendLocalizedMsg(player, "commands.set-cooldown.success", MapUtil.of(
                                    "kit", kit.getName(),
                                    "cooldown", TimeUtil.formatDuration(translator, player, kit.getCooldown())
                            ));
                        }
                    });
                    return true;
                }
                case "setpermission": {
                    if (!player.hasPermission("yggrakits.commands.kit.setpermission")) {
                        chat.sendLocalizedMsg(player, "general.error.no-permission");
                        return true;
                    }

                    if (args.length < 3) {
                        chat.sendLocalizedMsg(player, "commands.set-permission.usage");
                        return true;
                    }

                    scheduler.runAsync(new YggraTask() {
                        @Override
                        public void run() {
                            Kit kit = kitService.get(args[1]);
                            if (kit == null) {
                                chat.sendLocalizedMsg(player, "general.error.kit-not-found", MapUtil.of(
                                        "kit", args[1]
                                ));
                                return;
                            }

                            String permission = args[2];
                            boolean requirePermission;
                            if (!args[2].equalsIgnoreCase("none")) {

                                if (args.length != 4) {
                                    chat.sendLocalizedMsg(player, "commands.set-permission.usage");
                                    return;
                                }

                                switch (args[3].toLowerCase()) {
                                    case "yes":
                                    case "y":
                                    case "true":
                                    case "1":
                                    case "on": {
                                        requirePermission = true;
                                        break;
                                    }
                                    case "no":
                                    case "n":
                                    case "false":
                                    case "0":
                                    case "off": {
                                        requirePermission = false;
                                        break;
                                    }
                                    default: {
                                        chat.sendLocalizedMsg(player, "commands.error.invalid-boolean");
                                        return;
                                    }
                                }
                            }
                            else {
                                permission = "";
                                requirePermission = false;
                            }

                            kit.setRequirePermission(requirePermission);
                            kit.setPermission(permission);
                            Boolean result = kitService.update(kit.getId(), kit);
                            if (result == null || !result) {
                                chat.sendLocalizedMsg(player, "commands.error.unknown");
                                return;
                            }

                            chat.sendLocalizedMsg(player, "commands.set-permission.success", MapUtil.of(
                                    "kit", kit.getName(),
                                    "permission", kit.getPermission()
                            ));
                        }
                    });
                    return true;
                }
                case "setonetime": {
                    if (!player.hasPermission("yggrakits.commands.kit.setonetime")) {
                        chat.sendLocalizedMsg(player, "general.error.no-permission");
                        return true;
                    }

                    if (args.length != 3) {
                        chat.sendLocalizedMsg(player, "commands.set-one-time.usage");
                        return true;
                    }

                    scheduler.runAsync(new YggraTask() {
                        @Override
                        public void run() {
                            Kit kit = kitService.get(args[1]);
                            if (kit == null) {
                                chat.sendLocalizedMsg(player, "general.error.kit-not-found", MapUtil.of(
                                        "kit", args[1]
                                ));
                                return;
                            }

                            boolean isOneTime;
                            switch (args[2].toLowerCase()) {
                                case "yes":
                                case "y":
                                case "true":
                                case "1":
                                case "on": {
                                    isOneTime = true;
                                    break;
                                }
                                case "no":
                                case "n":
                                case "false":
                                case "0":
                                case "off": {
                                    isOneTime = false;
                                    break;
                                }
                                default: {
                                    chat.sendLocalizedMsg(player, "commands.error.invalid-boolean");
                                    return;
                                }
                            }

                            kit.setOneTime(isOneTime);
                            Boolean result = kitService.update(kit.getId(), kit);
                            if (result == null || !result) {
                                chat.sendLocalizedMsg(player, "commands.error.unknown");
                                return;
                            }

                            chat.sendLocalizedMsg(player, "commands.set-one-time.success", MapUtil.of(
                                    "kit", kit.getName(),
                                    "onetime", translator.localize(playerId, isOneTime ?
                                            "commands.common.yes-txt" : "commands.common.no-txt")
                            ));
                        }
                    });
                    return true;
                }
                case "setenabled": {
                    if (!player.hasPermission("yggrakits.commands.kit.setenabled")) {
                        chat.sendLocalizedMsg(player, "general.error.no-permission");
                        return true;
                    }

                    if (args.length != 3) {
                        chat.sendLocalizedMsg(player, "commands.set-enabled.usage");
                        return true;
                    }

                    scheduler.runAsync(new YggraTask() {
                        @Override
                        public void run() {
                            Kit kit = kitService.get(args[1]);
                            if (kit == null) {
                                chat.sendLocalizedMsg(player, "general.error.kit-not-found", MapUtil.of(
                                        "kit", args[1]
                                ));
                                return;
                            }

                            boolean enabled;
                            switch (args[2].toLowerCase()) {
                                case "yes":
                                case "y":
                                case "true":
                                case "1":
                                case "on": {
                                    enabled = true;
                                    break;
                                }
                                case "no":
                                case "n":
                                case "false":
                                case "0":
                                case "off": {
                                    enabled = false;
                                    break;
                                }
                                default: {
                                    chat.sendLocalizedMsg(player, "commands.error.invalid-boolean");
                                    return;
                                }
                            }

                            kit.setEnabled(enabled);
                            Boolean result = kitService.update(kit.getId(), kit);
                            if (result == null || !result) {
                                chat.sendLocalizedMsg(player, "commands.error.unknown");
                                return;
                            }

                            chat.sendLocalizedMsg(player, "commands.set-enabled.success", MapUtil.of(
                                    "kit", kit.getName(),
                                    "enabled", translator.localize(playerId, enabled ? "commands.common.yes-txt" : "commands.common.no-txt")
                            ));
                        }
                    });
                    return true;
                }
                case "setname": {
                    if (!player.hasPermission("yggrakits.commands.kit.setname")) {
                        chat.sendLocalizedMsg(player, "general.error.no-permission");
                        return true;
                    }

                    if (args.length != 3) {
                        chat.sendLocalizedMsg(player, "commands.set-name.usage");
                        return true;
                    }

                    scheduler.runAsync(new YggraTask() {
                        @Override
                        public void run() {
                            Kit kit = kitService.get(args[1]);
                            if (kit == null) {
                                chat.sendLocalizedMsg(player, "general.error.kit-not-found", MapUtil.of(
                                        "kit", args[1]
                                ));
                                return;
                            }

                            Kit existingKit = kitService.get(args[2]);
                            if (existingKit != null) {
                                chat.sendLocalizedMsg(player, "commands.create.already-exists", MapUtil.of(
                                        "kit", args[2]
                                ));
                                return;
                            }

                            kit.setName(args[2]);
                            Boolean result = kitService.update(kit.getId(), kit);
                            if (result == null || !result) {
                                chat.sendLocalizedMsg(player, "commands.error.unknown");
                                return;
                            }

                            chat.sendLocalizedMsg(player, "commands.set-name.success", MapUtil.of(
                                    "kit", kit.getName(),
                                    "new_name", args[2]
                            ));
                        }
                    });
                    return true;
                }
                case "seticon": {
                    if (!player.hasPermission("yggrakits.commands.kit.seticon")) {
                        chat.sendLocalizedMsg(player, "general.error.no-permission");
                        return true;
                    }

                    if (args.length != 3) {
                        chat.sendLocalizedMsg(player, "commands.set-icon.usage");
                        return true;
                    }

                    scheduler.runAsync(new YggraTask() {
                        @Override
                        public void run() {
                            Kit kit = kitService.get(args[1]);
                            if (kit == null) {
                                chat.sendLocalizedMsg(player, "general.error.kit-not-found", MapUtil.of(
                                        "kit", args[1]
                                ));
                                return;
                            }

                            Material icon;
                            try {
                                icon = XMaterial.valueOf(args[2].toUpperCase()).get();
                                if (icon == null)
                                {
                                    chat.sendLocalizedMsg(player, "commands.error.invalid-material", MapUtil.of(
                                            "material", args[2]
                                    ));
                                    return;
                                }
                            } catch (Exception ex) {
                                chat.sendLocalizedMsg(player, "commands.error.invalid-material", MapUtil.of(
                                        "material", args[2]
                                ));
                                return;
                            }

                            kit.setIcon(icon.name());
                            Boolean result = kitService.update(kit.getId(), kit);
                            if (result == null || !result) {
                                chat.sendLocalizedMsg(player, "commands.error.unknown");
                                return;
                            }

                            chat.sendLocalizedMsg(player, "commands.set-icon.success", MapUtil.of(
                                    "kit", kit.getName(),
                                    "icon", icon.name()
                            ));
                        }
                    });
                    return true;
                }
            }

            scheduler.runAsync(new YggraTask() {
                @Override
                public void run() {
                    Kit kit = kitService.get(args[0]);
                    if (kit == null) {
                        chat.sendLocalizedMsg(player, "general.error.kit-not-found", MapUtil.of(
                                "kit", args[0]
                        ));
                        return;
                    }

                    if (!kit.isEnabled()) {
                        chat.sendLocalizedMsg(player, "commands.get.disabled", MapUtil.of(
                                "kit", kit.getName()
                        ));
                        return;
                    }

                    if (kit.isRequirePermission() && !player.hasPermission(kit.getPermission())) {
                        chat.sendLocalizedMsg(player, "general.error.kit-no-permission", MapUtil.of(
                                "kit", kit.getName()
                        ));
                        return;
                    }

                    KitCooldown cooldown = cooldownService.get(kit.getId(), playerId, config.getStorage().getContext());
                    if (cooldown != null) {
                        long duration = cooldown.getExpiresAt() - System.currentTimeMillis();
                        if (duration > 0) {
                            chat.sendLocalizedMsg(player, "commands.get.cooldown", MapUtil.of(
                                    "kit", kit.getName(),
                                    "time", TimeUtil.formatDuration(translator, player, duration / 1000)
                            ));
                            return;
                        }

                        if (kit.isOneTime()) {
                            chat.sendLocalizedMsg(player, "commands.get.one-time", MapUtil.of(
                                    "kit", kit.getName()
                            ));
                            return;
                        }
                    }

                    if (kit.getPrice() > 0 && !economyService.has(player, kit.getPrice())) {
                        chat.sendLocalizedMsg(player, "commands.get.no-money", MapUtil.of(
                                "kit", kit.getName()
                        ));
                        return;
                    }

                    scheduler.run(new YggraTask() {
                        @Override
                        public void run() {
                            if (!kit.give(player, itemSerializer))
                                return;
                            scheduler.runAsync(new YggraTask() {
                                @Override
                                public void run() {
                                    if (kit.getPrice() > 0) {
                                        economyService.withdraw(player, kit.getPrice());
                                        chat.sendLocalizedMsg(player, "commands.get.purchase", MapUtil.of(
                                                "kit", kit.getName(),
                                                "price", String.format("%.2f", kit.getPrice()),
                                                "currency", translator.localize(playerId, "general.currency")
                                        ));
                                    }
                                    else
                                        chat.sendLocalizedMsg(player, "commands.get.success", MapUtil.of(
                                                "kit", kit.getName()
                                        ));

                                    cooldownService.add(new KitCooldown(
                                            UUID.randomUUID(),
                                            playerId,
                                            kit.getId(),
                                            config.getStorage().getContext(),
                                            System.currentTimeMillis() + kit.getCooldown() * 1000
                                    ));
                                }
                            });
                        }
                    });
                }
            });
            return true;
        } catch (Exception ex) {
            chat.sendLocalizedMsg(player, "commands.error.unknown");
            plugin.logger().warn("Error while executing kits command.", ex);
        }

        return true;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {
        try {
            if (sender instanceof ConsoleCommandSender) {
                return null;
            }
            Player player = (Player) sender;
            List<String> commandList = new ArrayList<>();

            switch (args.length) {
                case 0:
                case 1: {
                    commandList.add("help");
                    commandList.add("version");
                    if (player.hasPermission("yggrakits.commands.kit.reload"))
                        commandList.add("reload");
                    if (player.hasPermission("yggrakits.commands.kit.list"))
                        commandList.add("list");
                    if (player.hasPermission("yggrakits.commands.kit.info"))
                        commandList.add("info");
                    if (player.hasPermission("yggrakits.commands.kit.give"))
                        commandList.add("give");
                    if (player.hasPermission("yggrakits.commands.kit.gui"))
                        commandList.add("gui");
                    if (player.hasPermission("yggrakits.commands.kit.create"))
                        commandList.add("create");
                    if (player.hasPermission("yggrakits.commands.kit.delete"))
                        commandList.add("delete");
                    if (player.hasPermission("yggrakits.commands.kit.edit"))
                        commandList.add("edit");
                    if (player.hasPermission("yggrakits.commands.kit.setname"))
                        commandList.add("setname");
                    if (player.hasPermission("yggrakits.commands.kit.setenabled"))
                        commandList.add("setenabled");
                    if (player.hasPermission("yggrakits.commands.kit.setpermission"))
                        commandList.add("setpermission");
                    if (player.hasPermission("yggrakits.commands.kit.setprice"))
                        commandList.add("setprice");
                    if (player.hasPermission("yggrakits.commands.kit.setcooldown"))
                        commandList.add("setcooldown");
                    if (player.hasPermission("yggrakits.commands.kit.setpermission"))
                        commandList.add("setpermission");
                    if (player.hasPermission("yggrakits.commands.kit.setonetime"))
                        commandList.add("setonetime");
                    if (player.hasPermission("yggrakits.commands.kit.seticon"))
                        commandList.add("seticon");


                    /*for (Kit kit : KitsPlugin.Database.getKits()) {
                        if (!kit.enabled)
                            continue;

                        if (!kit.requirePermission || player.hasPermission(kit.permission))
                            commandList.add(kit.name);
                    }*/

                    commandList.removeIf(cmd -> !cmd.toLowerCase().startsWith(args[0].toLowerCase()));
                    break;
                }
                case 2: {
                    switch (args[0].toLowerCase()) {
                        case "help":
                        case "list": {
                            commandList.add("1");
                            commandList.add("5");
                            commandList.add("10");
                            break;
                        }
                        case "info":
                        case "give":
                        case "delete":
                        case "edit":
                        case "setprice":
                        case "setcooldown":
                        case "setpermission":
                        case "setonetime":
                        case "seticon":
                        case "setname":
                        case "setenabled": {

                            /*for (Kit kit : KitsPlugin.Database.getKits()) {
                                if (!kit.enabled)
                                    continue;

                                if (!kit.requirePermission || player.hasPermission(kit.permission))
                                    commandList.add(kit.name);
                            }*/
                            //commandList.removeIf(cmd -> !cmd.toLowerCase().startsWith(args[1].toLowerCase()));
                            break;
                        }
                        case "create": {
                            commandList.add("<kit_name>");
                            commandList.removeIf(cmd -> !cmd.toLowerCase().startsWith(args[1].toLowerCase()));
                            break;
                        }
                    }

                    break;
                }
                case 3: {
                    switch (args[0].toLowerCase()) {
                        case "give": {
                            for (Player onlinePlayer : Bukkit.getOnlinePlayers()) {
                                commandList.add(onlinePlayer.getName());
                            }
                            commandList.removeIf(cmd -> !cmd.toLowerCase().startsWith(args[2].toLowerCase()));
                            break;
                        }
                        case "setprice": {
                            commandList.add("1.0");
                            commandList.add("5.0");
                            commandList.add("10.0");
                            break;
                        }
                        case "setcooldown": {
                            commandList.add("30");
                            commandList.add("60");
                            commandList.add("120");
                            break;
                        }
                        case "setpermission": {
                            String permission = config.getKits().getDefaultPermission();
                            if (permission != null)
                                commandList.add(permission.replace("%kit%", args[1].toLowerCase()));
                        }
                        case "setonetime":
                        case "setenabled":{
                            commandList.add("true");
                            commandList.add("false");
                            break;
                        }
                        case "create":
                        case "seticon":{
                            for (Material material : Material.values()) {
                                commandList.add(material.name());
                            }
                            commandList.removeIf(cmd -> !cmd.toLowerCase().startsWith(args[2].toLowerCase()));
                            break;
                        }
                    }
                    break;
                }
                case 4: {
                    switch (args[0].toLowerCase()) {
                        case "setpermission": {
                            commandList.add("none");
                            commandList.add("true");
                            commandList.add("false");
                        }
                        case "create": {
                            commandList.add("30");
                            commandList.add("60");
                            commandList.add("120");
                            break;
                        }
                    }
                    break;
                }
                case 5: {
                    if (args[0].equalsIgnoreCase("create")) {
                        commandList.add("1.0");
                        commandList.add("5.0");
                        commandList.add("10.0");
                    }
                    break;
                }
                case 6: {
                    if (args[0].equalsIgnoreCase("create")) {
                        String permission = config.getKits().getDefaultPermission();
                        if (permission != null)
                            commandList.add(permission.replace("%kit%", args[1].toLowerCase()));
                    }
                    break;
                }
                case 7: {
                    if (args[0].equalsIgnoreCase("create")) {
                        commandList.add("none");
                        commandList.add("true");
                        commandList.add("false");
                    }
                    break;
                }
                case 8: {
                    if (args[0].equalsIgnoreCase("create")) {
                        commandList.add("true");
                        commandList.add("false");
                    }
                    break;
                }
            }

            Collections.sort(commandList);
            return commandList;
        }
        catch (Exception ex) {
            plugin.logger().error("An error occurred while trying to tab complete the portallock command.", ex);
            return new ArrayList<>();
        }
    }
}
