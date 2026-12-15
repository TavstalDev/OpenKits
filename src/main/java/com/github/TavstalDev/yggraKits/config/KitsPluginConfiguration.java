package com.github.TavstalDev.yggraKits.config;

import com.github.TavstalDev.yggraKits.KitsPlugin;
import com.github.TavstalDev.yggraKits.config.models.GeneralConfig;
import com.github.TavstalDev.yggraKits.config.models.KitsConfig;
import com.github.TavstalDev.yggraKits.config.models.StorageConfig;
import com.github.TavstalDev.yggraLib.bootstrap.YggraConfig;
import lombok.Getter;
import org.bukkit.Material;

import java.util.List;

public class KitsPluginConfiguration extends YggraConfig {
    public KitsPluginConfiguration(KitsPlugin plugin) {
        super(plugin, "config.yml", null);
    }

    @Getter
    private GeneralConfig general;

    @Getter
    private StorageConfig storage;

    @Getter
    private KitsConfig kits;
    
    
    @Override
    protected void loadDefaults() {
        general = new GeneralConfig(this);
        storage = new StorageConfig(this);
        kits = new KitsConfig(this);
    }
}
