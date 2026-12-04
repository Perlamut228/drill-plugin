package dev.example.drill;

import io.papermc.paper.registry.RegistryAccess;
import io.papermc.paper.registry.RegistryKey;
import io.papermc.paper.registry.keys.EnchantmentKeys;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.plugin.java.JavaPlugin;

public class DrillPlugin extends JavaPlugin {

    private Enchantment drill;

    @Override
    public void onEnable() {
        drill = RegistryAccess.registryAccess()
            .getRegistry(RegistryKey.ENCHANTMENT)
            .getOrThrow(EnchantmentKeys.create(DrillBootstrap.DRILL_KEY));

        getServer().getPluginManager().registerEvents(new DrillListener(this, drill), this);
        getLogger().info("Зачарование «Бур» загружено!");
    }
}
