package com.github.TavstalDev.yggraKits.config.models;

import com.cryptomorin.xseries.XMaterial;
import com.github.TavstalDev.yggraKits.KitsPlugin;
import com.github.TavstalDev.yggraLib.bootstrap.YggraConfig;
import lombok.Getter;
import org.bukkit.Material;
import org.jetbrains.annotations.Nullable;

@Getter
public class KitsConfig {
    private final boolean dropItemsOnFullInventory;
    private final boolean allowPreviewingKits;
    private final boolean requirePermissionForPreview;

    private final @Nullable String permissionToPreview;
    private final @Nullable String firstJoinKit;

    private final double defaultPrice;
    private final int defaultCooldown;
    private final String defaultPermission;
    private final Material defaultIcon;
    private final boolean defaultRequirePermission;
    private final boolean defaultOneTimeUse;

    public KitsConfig(YggraConfig parent) {
        dropItemsOnFullInventory = parent.resolveGet("kits.drop-items-on-full-inventory", true);
        parent.resolveComments("kits.drop-items-on-full-inventory",
                "If true, when a player redeems a kit and their inventory is full, the items will be dropped on the ground.",
                "If false, the items will not be given if there is no space in the inventory.");

        allowPreviewingKits = parent.resolveGet("kits.allow-previewing-", true);
        parent.resolveComment("kits.allow-previewing",
                "If true, players can preview kits in a GUI before redeeming them.");

        requirePermissionForPreview = parent.resolveGet("kits.require-permission.for-preview", false);
        parent.resolveComment("kits.require-permission.for-preview",
                "If true, players will need a specific permission to preview kits.");

        permissionToPreview = parent.resolveGet("kits.permission-to-preview", "yggrakits.preview");
        parent.resolveComment("kits.permission-to-preview",
                "The permission node required to preview kits if 'requirePermissionForPreview' is true.");

        firstJoinKit = parent.resolveGet("kits.give-on-first.join", "none");
        parent.resolveComments("kits.give-on-first.join",
                "The kit that will be automatically given to players when they join for the first time.",
                "Set to 'none' to disable this feature.");



        defaultPrice = parent.resolveGet("kits.defaults.price", 0.0);
        defaultCooldown = parent.resolveGet("kits.defaults.cooldown", 1800);
        defaultRequirePermission = parent.resolveGet("kits.defaults.require-permission", false);
        defaultPermission = parent.resolveGet("kits.defaults.permission", "yggrakits.kit.%kit%");
        String temp = parent.resolveGet("kits.defaults.icon", "WOODEN_SWORD");
        Material tempMat = XMaterial.valueOf(temp).get();
        if (tempMat == null) {
            KitsPlugin.instance.logger().warn("Invalid material for default kit icon: " + temp + ". Using WOODEN_SWORD instead.");
            defaultIcon = XMaterial.WOODEN_SWORD.get();
        }
        else
            defaultIcon = tempMat;
        defaultOneTimeUse = parent.resolveGet("kits.defaults.one-time-use", false);

        parent.resolveComments("kits.defaults",
                "Default values applied to kits if not explicitly set.",
                "These can be overridden on a per-kit basis.");
    }
}
