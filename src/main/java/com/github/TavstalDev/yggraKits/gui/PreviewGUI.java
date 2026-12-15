package com.github.TavstalDev.yggraKits.gui;

import com.cryptomorin.xseries.XMaterial;
import com.github.TavstalDev.yggraKits.KitsPlugin;
import com.github.TavstalDev.yggraKits.database.models.Kit;
import com.github.TavstalDev.yggraLib.api.localization.ITranslationService;
import com.github.TavstalDev.yggraLib.api.utils.ListUtil;
import com.github.TavstalDev.yggraLib.api.utils.MapUtil;
import com.github.TavstalDev.yggraLib.bukkit.gui.GuiBase;
import com.github.TavstalDev.yggraLib.bukkit.gui.GuiButton;
import com.github.TavstalDev.yggraLib.bukkit.gui.IGuiService;
import com.github.TavstalDev.yggraLib.bukkit.items.IItemStackAccessor;
import com.github.TavstalDev.yggraLib.bukkit.utils.AdventureUtils;
import dev.triumphteam.gui.guis.BaseGui;
import dev.triumphteam.gui.guis.GuiItem;
import lombok.extern.slf4j.Slf4j;
import net.kyori.adventure.text.Component;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.NotNull;

import java.util.*;

/**
 * GUI that previews the contents of a selected kit.
 */
@Slf4j
public class PreviewGUI extends GuiBase {
    /** Menu identifier used when registering and opening this GUI. */
    public static final String ID = "kitspreview";
    private final ITranslationService translator;
    private final IItemStackAccessor itemStackAccessor;
    private final IGuiService gui;

    private static final HashMap<UUID, Kit> playerKits = new HashMap<>();
    private static final HashMap<UUID, Integer> playerPages = new HashMap<>();

    /**
     * Creates the kit preview GUI.
     *
     * @param plugin            the plugin instance
     * @param translator        translation service used for localized GUI text
     * @param itemStackAccessor item stack accessor used to modify GUI item meta
     * @param guiService        GUI service used to open, close, and refresh menus
     */
    public PreviewGUI(KitsPlugin plugin, ITranslationService translator, IItemStackAccessor itemStackAccessor,
                      IGuiService guiService) {
        super(ID, plugin, "preview.yml",
                "gui.preview.title",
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
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public void refresh(@NotNull Player player, @NotNull BaseGui menu) {
        UUID playerId = player.getUniqueId();
        Kit kit = playerKits.get(playerId);
        if (kit == null)
            return;

        // 1. Find page button
        int currentPage = playerPages.getOrDefault(playerId, 1);
        Component pageComp = AdventureUtils.parse(translator.localize(playerId,  "gui.common.current-page", MapUtil.of(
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

        // Handle dynamic slots
        List<Integer> dynamicSlots = this.dynamicSlots.getOrDefault("kits_slots", new ArrayList<>());
        List<ItemStack> items = new ArrayList<>(kit.getItems(itemSerializer));

        for (int i = 0; i < dynamicSlots.size(); i++) {
            int slot = dynamicSlots.get(i);
            int index = i + (currentPage - 1) * dynamicSlots.size();
            if (index >= items.size()) {
                menu.removeItem(slot);
                continue;
            }

            ItemStack item = items.get(index).clone();
            if (item == null) {
                continue;
            }

            menu.setItem(slot, new GuiItem(item));
        }
        menu.update();
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public void executeCommand(Player player, String action, InventoryClickEvent event) {
        UUID playerId = player.getUniqueId();
        switch (action.toUpperCase()) {
            case "NEXT_PAGE": {
                Kit kit = playerKits.get(playerId);
                int arraySize = dynamicSlots.getOrDefault("kits_slots", new ArrayList<>()).size();
                if (arraySize == 0) // prevent divide with zero
                    arraySize = 1;
                int maxPage = 1 + (kit.getItems(itemSerializer).size() / arraySize);
                int page = playerPages.getOrDefault(playerId, 1) + 1;
                if (page > maxPage)
                    break;
                playerPages.put(playerId, page);

                BaseGui menu = gui.getMenu(player, ID);
                if (menu == null)
                    break;
                refresh(player, menu);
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
            case "BACK": {
                gui.close(player, true);
                gui.open(player, KitsGUI.ID);
                break;
            }
        }
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public void onOpen(@NotNull Player player, Object... args) {
        if (args.length == 0)
            return;

        Kit kit = (Kit) args[0];
        if (kit == null)
            return;

        BaseGui menu = gui.getMenu(player, ID);
        if (menu == null)
            return;

        playerKits.put(player.getUniqueId(), kit);
        playerPages.put(player.getUniqueId(), 1);

        if (isTitleTranslated) {
            menu.updateTitle(AdventureUtils.parse(translator.localize(
                    player.getUniqueId(), menuTitle,
                    MapUtil.of("kit", kit.getName())
            ), true));
        }
        refresh(player, menu);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public void onClose(@NotNull Player player) {
        playerPages.remove(player.getUniqueId());
        playerKits.remove(player.getUniqueId());
    }
}