package dev.example.drill;

import io.papermc.paper.plugin.bootstrap.BootstrapContext;
import io.papermc.paper.plugin.bootstrap.PluginBootstrap;
import io.papermc.paper.plugin.lifecycle.event.types.LifecycleEvents;
import io.papermc.paper.registry.RegistryKey;
import io.papermc.paper.registry.data.EnchantmentRegistryEntry;
import io.papermc.paper.registry.event.RegistryEvents;
import io.papermc.paper.registry.keys.EnchantmentKeys;
import io.papermc.paper.registry.keys.tags.EnchantmentTagKeys;
import io.papermc.paper.registry.keys.tags.ItemTypeTagKeys;
import io.papermc.paper.tag.TagEntry;
import net.kyori.adventure.key.Key;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.inventory.EquipmentSlotGroup;

import java.util.Set;

@SuppressWarnings("UnstableApiUsage")
public class DrillBootstrap implements PluginBootstrap {

    public static final Key DRILL_KEY = Key.key("drill", "drill");

    @Override
    public void bootstrap(BootstrapContext context) {
        context.getLifecycleManager().registerEventHandler(
            RegistryEvents.ENCHANTMENT.compose().newHandler(event -> {
                event.registry().register(
                    EnchantmentKeys.create(DRILL_KEY),
                    builder -> builder
                        .description(Component.text("Бур", NamedTextColor.GOLD))
                        .supportedItems(event.getOrCreateTag(ItemTypeTagKeys.PICKAXES))
                        .primaryItems(event.getOrCreateTag(ItemTypeTagKeys.PICKAXES))
                        .weight(2)
                        .maxLevel(1)
                        .minimumCost(EnchantmentRegistryEntry.EnchantmentCost.of(30, 0))
                        .maximumCost(EnchantmentRegistryEntry.EnchantmentCost.of(60, 0))
                        .anvilCost(4)
                        .activeSlots(EquipmentSlotGroup.MAINHAND)
                );
            })
        );

        context.getLifecycleManager().registerEventHandler(
            LifecycleEvents.TAGS.postFlatten(RegistryKey.ENCHANTMENT),
            event -> event.registrar().addToTag(
                EnchantmentTagKeys.IN_ENCHANTING_TABLE,
                Set.of(TagEntry.valueEntry(EnchantmentKeys.create(DRILL_KEY)))
            )
        );
    }
}
