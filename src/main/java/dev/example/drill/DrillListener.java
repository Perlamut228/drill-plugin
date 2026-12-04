package dev.example.drill;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.GameMode;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.Sound;
import org.bukkit.SoundCategory;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.ItemStack;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.util.RayTraceResult;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

public class DrillListener implements Listener {

    private final DrillPlugin plugin;
    private final Enchantment drill;
    private final NamespacedKey disabledKey;
    private final Set<UUID> working = new HashSet<>();

    public DrillListener(DrillPlugin plugin, Enchantment drill) {
        this.plugin = plugin;
        this.drill = drill;
        this.disabledKey = new NamespacedKey(plugin, "drill_disabled");
    }

    @EventHandler(priority = EventPriority.HIGH)
    public void onInteract(PlayerInteractEvent event) {
        if (event.getHand() != EquipmentSlot.HAND) return;
        if (event.getAction() != Action.RIGHT_CLICK_AIR
                && event.getAction() != Action.RIGHT_CLICK_BLOCK) return;

        Player player = event.getPlayer();
        if (!player.isSneaking()) return;

        ItemStack tool = player.getInventory().getItemInMainHand();
        if (tool.isEmpty() || !tool.containsEnchantment(drill)) return;

        event.setCancelled(true);

        boolean nowDisabled = !isDisabled(tool);
        tool.editMeta(meta -> {
            if (nowDisabled) {
                meta.getPersistentDataContainer().set(disabledKey, PersistentDataType.BYTE, (byte) 1);
            } else {
                meta.getPersistentDataContainer().remove(disabledKey);
            }
        });
        player.getInventory().setItemInMainHand(tool);

        if (nowDisabled) {
            player.sendActionBar(Component.text("Бур: ", NamedTextColor.GRAY)
                    .append(Component.text("ВЫКЛ", NamedTextColor.RED)));
            player.playSound(player.getLocation(), Sound.BLOCK_LEVER_CLICK, SoundCategory.PLAYERS, 0.8f, 0.7f);
        } else {
            player.sendActionBar(Component.text("Бур: ", NamedTextColor.GRAY)
                    .append(Component.text("ВКЛ", NamedTextColor.GREEN)));
            player.playSound(player.getLocation(), Sound.BLOCK_LEVER_CLICK, SoundCategory.PLAYERS, 0.8f, 1.2f);
        }
    }

    private boolean isDisabled(ItemStack tool) {
        return tool.getItemMeta()
                .getPersistentDataContainer()
                .has(disabledKey, PersistentDataType.BYTE);
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onBreak(BlockBreakEvent event) {
        Player player = event.getPlayer();
        if (working.contains(player.getUniqueId())) return;

        ItemStack tool = player.getInventory().getItemInMainHand();
        if (tool.isEmpty() || !tool.containsEnchantment(drill)) return;
        if (isDisabled(tool)) return;

        Block origin = event.getBlock();

        RayTraceResult ray = player.rayTraceBlocks(7);
        if (ray == null || ray.getHitBlockFace() == null) return;
        BlockFace face = ray.getHitBlockFace();

        working.add(player.getUniqueId());
        try {
            for (Block target : getPlane(origin, face)) {
                if (target.equals(origin)) continue;
                if (!canDrill(target, tool)) continue;

                BlockBreakEvent sub = new BlockBreakEvent(target, player);
                plugin.getServer().getPluginManager().callEvent(sub);
                if (sub.isCancelled()) continue;

                if (player.getGameMode() == GameMode.CREATIVE) {
                    target.setType(Material.AIR);
                } else {
                    target.breakNaturally(tool, true);
                    player.damageItemStack(tool, 1);
                    if (tool.isEmpty()) break;
                }
            }
        } finally {
            working.remove(player.getUniqueId());
        }
    }

    private boolean canDrill(Block block, ItemStack tool) {
        if (block.isEmpty() || block.isLiquid()) return false;
        if (block.getType().getHardness() < 0) return false;
        return block.isPreferredTool(tool);
    }

    private Set<Block> getPlane(Block center, BlockFace face) {
        Set<Block> blocks = new HashSet<>();
        for (int a = -1; a <= 1; a++) {
            for (int b = -1; b <= 1; b++) {
                switch (face) {
                    case UP, DOWN -> blocks.add(center.getRelative(a, 0, b));
                    case NORTH, SOUTH -> blocks.add(center.getRelative(a, b, 0));
                    case EAST, WEST -> blocks.add(center.getRelative(0, a, b));
                    default -> { }
                }
            }
        }
        return blocks;
    }
}
