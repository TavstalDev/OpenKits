package com.github.TavstalDev.yggraKits.database.models;

import com.cryptomorin.xseries.XMaterial;
import com.github.TavstalDev.yggraKits.KitsPlugin;
import com.github.TavstalDev.yggraLib.api.database.annotations.Column;
import com.github.TavstalDev.yggraLib.api.database.annotations.Table;
import com.github.TavstalDev.yggraLib.api.database.enums.EColumnKind;
import com.github.TavstalDev.yggraLib.bukkit.items.IItemSerializer;
import lombok.Getter;
import lombok.Setter;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.Map;
import java.util.UUID;


@Table("kits")
public class Kit {
    @Getter
    @Column(value = "id", kind = EColumnKind.PRIMARY)
    private UUID id;

    @Getter
    @Setter
    @Column(value = "name", kind = EColumnKind.UNIQUE, nullable = false)
    private String name;

    @Setter
    @Column(value = "icon")
    private @Nullable String icon;

    @Getter
    @Setter
    @Column(value = "price", nullable = false)
    private Double price;

    @Getter
    @Setter
    @Column(value = "requirePermission", nullable = false)
    private boolean requirePermission;

    @Getter
    @Setter
    @Column(value = "permission")
    private @Nullable String permission;

    @Getter
    @Setter
    @Column(value = "cooldown", nullable = false)
    private long cooldown;

    @Getter
    @Setter
    @Column(value = "isOneTime", nullable = false)
    private boolean isOneTime;

    @Getter
    @Setter
    @Column(value = "enabled", nullable = false)
    private boolean enabled;

    @Getter
    @Setter
    @Column(value = "data", nullable = false)
    private byte[] items;

    public Kit() {
    }

    public Kit(UUID id, String name, @Nullable String icon, Double price, boolean requirePermission, @Nullable String permission, long cooldown, boolean isOneTime, boolean enabled, byte[] items) {
        this.id = id;
        this.name = name;
        this.icon = icon;
        this.price = price;
        this.requirePermission = requirePermission;
        this.permission = permission;
        this.cooldown = cooldown;
        this.isOneTime = isOneTime;
        this.enabled = enabled;
        this.items = items;
    }

    public Material getIcon() {
        try
        {
            if (icon == null || icon.isEmpty())
                return KitsPlugin.instance.config().getKits().getDefaultIcon();
            Material iconMat = XMaterial.valueOf(icon).get();
            return iconMat == null ? KitsPlugin.instance.config().getKits().getDefaultIcon() : iconMat;
        }
        catch (Exception ex) {
            KitsPlugin.instance.logger().error("Failed to get kit icon.", ex);
            return XMaterial.WOODEN_SWORD.get();
        }
    }

    private List<ItemStack> _itemsCache = null;
    public List<ItemStack> getItems(IItemSerializer serializer) {
        if (_itemsCache != null)
            return _itemsCache;
        _itemsCache = serializer.deserializeItemStackListFromBytes(items);
        return _itemsCache;
    }

    public boolean give(Player player, IItemSerializer serializer) {
        try {
            List<ItemStack> items = getItems(serializer);
            for (ItemStack item : items) {
                Map<Integer, ItemStack> remainingItems = player.getInventory().addItem(item);
                if (!KitsPlugin.instance.config().getKits().isDropItemsOnFullInventory())
                    continue;

                if (remainingItems.isEmpty())
                    continue;

                for (ItemStack remainingItem : remainingItems.values()) {
                    player.getWorld().dropItem(player.getLocation(), remainingItem);
                }
            }
            return true;
        }
        catch (Exception ex) {
            KitsPlugin.instance.logger().error(String.format("Failed to give the '%s' kit to the player.", name), ex);
            return false;
        }
    }
}
