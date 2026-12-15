package com.github.TavstalDev.yggraKits.gui;

import com.cryptomorin.xseries.XMaterial;
import com.github.TavstalDev.yggraKits.KitsPlugin;
import com.github.TavstalDev.yggraKits.database.models.Kit;
import com.github.TavstalDev.yggraKits.database.models.KitCooldown;
import com.github.TavstalDev.yggraKits.services.kits.ICooldownService;
import com.github.TavstalDev.yggraKits.services.kits.IKitService;
import com.github.TavstalDev.yggraKits.util.TimeUtil;
import com.github.TavstalDev.yggraLib.api.localization.ITranslationService;
import com.github.TavstalDev.yggraLib.api.scheduler.IScheduler;
import com.github.TavstalDev.yggraLib.api.scheduler.YggraTask;
import com.github.TavstalDev.yggraLib.api.utils.ListUtil;
import com.github.TavstalDev.yggraLib.api.utils.MapUtil;
import com.github.TavstalDev.yggraLib.bukkit.gui.GuiBase;
import com.github.TavstalDev.yggraLib.bukkit.gui.GuiButton;
import com.github.TavstalDev.yggraLib.bukkit.gui.IGuiService;
import com.github.TavstalDev.yggraLib.bukkit.items.IItemStackAccessor;
import com.github.TavstalDev.yggraLib.bukkit.utils.AdventureUtils;
import dev.triumphteam.gui.guis.BaseGui;
import dev.triumphteam.gui.guis.GuiItem;
import net.kyori.adventure.text.Component;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.NotNull;

import java.util.*;

/**
 * GUI that lists available kits and allows players to claim or preview them.
 */
public class KitsGUI extends GuiBase {
    /** Menu identifier used when registering and opening this GUI. */
    public static final String ID = "kits";
    private final ITranslationService translator;
    private final IItemStackAccessor itemStackAccessor;
    private final IGuiService gui;
    private final IKitService kitService;
    private final ICooldownService cooldownService;
    private final IScheduler scheduler;

    private static final HashMap<UUID, Integer> playerPages = new HashMap<>();

    /**
     * Creates the kits list GUI.
     *
     * @param plugin            the plugin instance
     * @param translator        translation service used for localized GUI text
     * @param itemStackAccessor item stack accessor used to modify GUI item meta
     * @param guiService        GUI service used to open, close, and refresh menus
     * @param kitService        service used to load kits
     * @param cooldownService   service used to load player kit cooldowns
     * @param scheduler         scheduler used for menu refresh/update tasks
     */
    public KitsGUI(KitsPlugin plugin, ITranslationService translator, IItemStackAccessor itemStackAccessor,
                   IGuiService guiService, IKitService kitService, ICooldownService cooldownService,
                   IScheduler scheduler) {
        super(ID, plugin, "kits.yml",
                "gui.kits.title",
                true,
                6,
                new LinkedHashMap<String, List<String>>() {{
                    put("kits_slots", new ArrayList<String>() {{
                        add("10-16");
                        add("19-25");
                        add("28-34");
                        add("37-43");
                    }});
                }},
                new LinkedHashSet<GuiButton>() {{
                    // Placeholder
                    add(new GuiButton(null,"§r ", false, null, false,
                            ListUtil.of("0-9", "17-18", "26-27", "35-36", "44", "46-47", "51-53"),
                            XMaterial.BLACK_STAINED_GLASS_PANE.parseItem()));
                    // Back button
                    add(new GuiButton("BACK", "gui.common.back", true, null, false, ListUtil.of("45"),
                            XMaterial.SPRUCE_DOOR.parseItem()));
                    // Previous button
                    add(new GuiButton("PREVIOUS_PAGE","gui.common.previous-page",
                            true, null, false, ListUtil.of("48"),
                            XMaterial.ARROW.parseItem()));
                    // Current Page button
                    add(new GuiButton("CURRENT_PAGE","gui.common.current-page",
                            true, null, false, ListUtil.of("49"),
                            XMaterial.PAPER.parseItem()));
                    // Next Page button
                    add(new GuiButton("NEXT_PAGE", "gui.common.next-page",
                            true, null, false, ListUtil.of("50"),
                            XMaterial.ARROW.parseItem()));
                }});
        this.translator = translator;
        this.itemStackAccessor = itemStackAccessor;
        this.gui = guiService;
        this.kitService = kitService;
        this.cooldownService = cooldownService;
        this.scheduler = scheduler;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public void refresh(@NotNull Player player, @NotNull BaseGui menu) {
        UUID playerId = player.getUniqueId();

        scheduler.runAsync(new YggraTask() {
            @Override
            public void run() {
                List<Kit> kits = kitService.getAll();
                if (kits == null)
                    kits = new ArrayList<>();

                int currentPage = playerPages.getOrDefault(playerId, 1);
                List<Integer> dimSlots = dynamicSlots.getOrDefault("kits_slots", new ArrayList<>());
                int kitsSize = kits.size();

                String yesText = translator.localize(playerId, "commands.common.yes-txt");
                String noText = translator.localize(playerId, "commands.common.no-txt");
                String freeText = translator.localize(playerId, "commands.common.free");
                String currency = translator.localize(playerId, "general.currency");

                List<KitCooldown> cooldowns = cooldownService.get(playerId, KitsPlugin.instance.config().getStorage().getContext());
                if (cooldowns == null)
                    cooldowns = new ArrayList<>();

                List<Kit> finalKits = kits;
                List<KitCooldown> finalCooldowns = cooldowns;
                scheduler.run(new YggraTask() {
                    @Override
                    public void run() {
                        // Apply page button
                        Component pageComp = AdventureUtils.parse(translator.localize(playerId, "gui.common.current-page", MapUtil.of(
                                "page", currentPage
                        )));
                        for (GuiButton btn : buttons) {
                            if (Objects.equals(btn.getAction(), "CURRENT_PAGE")) {
                                for (Integer slot : btn.getSlots()) {
                                    GuiItem guiItem = menu.getGuiItem(slot);
                                    if (guiItem == null)
                                        continue;

                                    ItemStack icon = guiItem.getItemStack();
                                    itemStackAccessor.setDisplayName(icon, pageComp);
                                }
                            }
                        }

                        // Apply dynamic buttons
                        for (int i = 0; i < dimSlots.size(); i++) {
                            int slot = dimSlots.get(i);
                            int index = i + (currentPage - 1) * dimSlots.size();

                            if (index >= kitsSize) {
                                menu.removeItem(slot);
                                continue;
                            }

                            Kit kit = finalKits.get(index);
                            Material material = kit.getIcon();
                            ItemStack item = new ItemStack(material);

                            List<Component> loreList = new ArrayList<>();

                            String enabledText = kit.isEnabled() ? yesText : noText;
                            String priceText = kit.getPrice() == 0 ? freeText : String.format("%.2f", kit.getPrice());
                            String cooldownText = TimeUtil.formatDuration(kit.getCooldown());
                            String oneTimeText = kit.isOneTime() ? yesText : noText;
                            String canGetText = (kit.isRequirePermission() && !player.hasPermission(kit.getPermission())) || finalCooldowns.stream().anyMatch(
                                    y -> Objects.equals(y.getKitId(), kit.getId()) && (y.getExpiresAt() > System.currentTimeMillis())) ? noText : yesText;
                            String currencySingularText = kit.getPrice() == 0 ? "" : currency;

                            for (String rawLore : translator.localizeList(playerId, "gui.kits.lore")) {
                                String lore = rawLore
                                        .replace("%enabled%", enabledText)
                                        .replace("%price%", priceText)
                                        .replace("%cooldown%", cooldownText)
                                        .replace("%onetime%", oneTimeText)
                                        .replace("%canget%", canGetText)
                                        .replace("%currency%", currencySingularText);
                                loreList.add(AdventureUtils.parse(lore, true));
                            }

                            itemStackAccessor.setDisplayName(item, translator.localize(playerId, "gui.kits.name",
                                    MapUtil.of("kit", kit.getName())));
                            itemStackAccessor.setLoreComp(item, loreList);

                            menu.setItem(slot, new GuiItem(item, event -> {
                                event.setCancelled(true);

                                // Handle left-click events: request the kit
                                if (event.isLeftClick()) {
                                    player.performCommand("kit " + kit.getName());
                                    BaseGui menu = gui.getMenu(player, ID);
                                    if (menu == null)
                                        return;
                                    refresh(player, menu);
                                    return;
                                }

                                // Handle right-click events: preview the kit
                                if (event.isRightClick()) {
                                    gui.close(player, true);
                                    gui.open(player, PreviewGUI.ID, kit);
                                }
                            }));
                        }
                        menu.update();
                    }
                });
            }
        });
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public void executeCommand(Player player, String action, InventoryClickEvent event) {
        UUID playerId = player.getUniqueId();
        switch (action.toUpperCase()) {
            case "NEXT_PAGE": {
                int arraySize = dynamicSlots.getOrDefault("kits_slots", new ArrayList<>()).size();
                if (arraySize == 0) // prevent divide with zero
                    arraySize = 1;

                int finalArraySize = arraySize;
                scheduler.runAsync(new YggraTask() {
                    @Override
                    public void run() {
                        List<Kit> kits = kitService.getAll();
                        if (kits == null)
                            return;
                        scheduler.run(new YggraTask() {
                            @Override
                            public void run() {
                                int maxPage = 1 + (kits.size() / finalArraySize);

                                int page = playerPages.getOrDefault(playerId, 1) + 1;
                                if (page > maxPage)
                                    return;
                                playerPages.put(playerId, page);

                                BaseGui menu = gui.getMenu(player, ID);
                                if (menu == null)
                                    return;
                                refresh(player, menu);
                            }
                        });
                    }
                });
                break;
            }
            case "PREVIOUS_PAGE": {
                int page = playerPages.getOrDefault(playerId, 1) - 1;
                if (page <= 0)
                    break;
                playerPages.put(playerId, page);

                BaseGui menu = gui.getMenu(player, ID);
                if (menu == null)
                    break;
                refresh(player, menu);
                break;
            }
            case "CLOSE": {
                gui.close(player, false);
                break;
            }
        }
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public void onOpen(@NotNull Player player, Object... args) {
        BaseGui menu = gui.getMenu(player, ID);
        if (menu == null)
            return;

        playerPages.put(player.getUniqueId(), 1);
        refresh(player, menu);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public void onClose(@NotNull Player player) {
        playerPages.remove(player.getUniqueId());
    }
}