package de.server.chestlog;

import org.bukkit.NamespacedKey;
import org.bukkit.block.Block;
import org.bukkit.block.Container;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.block.DoubleChest;
import org.bukkit.event.block.Action;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.block.BlockPlaceEvent;
import org.bukkit.event.entity.EntityExplodeEvent;
import org.bukkit.event.block.BlockExplodeEvent;
import org.bukkit.event.inventory.InventoryMoveItemEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.persistence.PersistentDataType;

public class ChestLogListener implements Listener {

    private final ChestLogPlugin plugin;
    private final NamespacedKey ownerKey;

    public ChestLogListener(ChestLogPlugin plugin) {
        this.plugin = plugin;
        this.ownerKey = new NamespacedKey(plugin, "owner");
    }

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onInteract(PlayerInteractEvent event) {
        if (event.getAction() != Action.RIGHT_CLICK_BLOCK) return;

        Block block = event.getClickedBlock();
        if (block == null || !(block.getState() instanceof Container container)) return;

        Player player = event.getPlayer();
        if (container.getPersistentDataContainer().has(ownerKey, PersistentDataType.STRING)) {
            String ownerUuid = container.getPersistentDataContainer().get(ownerKey, PersistentDataType.STRING);
            if (!player.getUniqueId().toString().equals(ownerUuid) && !player.hasPermission("chestlog.admin")) {
                event.setCancelled(true);
                player.sendMessage("§cDieser Container ist gesperrt!");
            } else {
                plugin.logActivity(player, block.getLocation(), "opened locked");
            }
        }
    }

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onBlockBreak(BlockBreakEvent event) {
        Block block = event.getBlock();
        if (!(block.getState() instanceof Container container)) return;

        if (container.getPersistentDataContainer().has(ownerKey, PersistentDataType.STRING)) {
            Player player = event.getPlayer();
            String ownerUuid = container.getPersistentDataContainer().get(ownerKey, PersistentDataType.STRING);

            if (!player.getUniqueId().toString().equals(ownerUuid) && !player.hasPermission("chestlog.admin")) {
                event.setCancelled(true);
                player.sendMessage("§cDu kannst diesen gesperrten Container nicht abbauen!");
            }
        }
    }

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onInventoryMoveItem(InventoryMoveItemEvent event) {
        boolean sourceLocked = false;
        if (event.getSource().getHolder() instanceof Container container) {
             sourceLocked = container.getPersistentDataContainer().has(ownerKey, PersistentDataType.STRING);
        } else if (event.getSource().getHolder() instanceof DoubleChest doubleChest) {
             if (doubleChest.getLeftSide() instanceof Container left && left.getPersistentDataContainer().has(ownerKey, PersistentDataType.STRING)) sourceLocked = true;
             if (doubleChest.getRightSide() instanceof Container right && right.getPersistentDataContainer().has(ownerKey, PersistentDataType.STRING)) sourceLocked = true;
        }
        if (sourceLocked) event.setCancelled(true);

        boolean destLocked = false;
        if (event.getDestination().getHolder() instanceof Container container) {
             destLocked = container.getPersistentDataContainer().has(ownerKey, PersistentDataType.STRING);
        } else if (event.getDestination().getHolder() instanceof DoubleChest doubleChest) {
             if (doubleChest.getLeftSide() instanceof Container left && left.getPersistentDataContainer().has(ownerKey, PersistentDataType.STRING)) destLocked = true;
             if (doubleChest.getRightSide() instanceof Container right && right.getPersistentDataContainer().has(ownerKey, PersistentDataType.STRING)) destLocked = true;
        }
        if (destLocked) event.setCancelled(true);
    }

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onBlockPlace(BlockPlaceEvent event) {
        Block block = event.getBlock();
        if (!(block.getState() instanceof org.bukkit.block.Chest chest)) return;

        if (chest.getInventory().getHolder() instanceof DoubleChest doubleChest) {
            Container otherHalf = null;
            if (doubleChest.getLeftSide() instanceof Container left && !left.getLocation().equals(block.getLocation())) {
                otherHalf = left;
            } else if (doubleChest.getRightSide() instanceof Container right && !right.getLocation().equals(block.getLocation())) {
                otherHalf = right;
            }

            if (otherHalf != null && otherHalf.getPersistentDataContainer().has(ownerKey, PersistentDataType.STRING)) {
                event.setCancelled(true);
                event.getPlayer().sendMessage("§cDu kannst keine Truhe an eine gesperrte Truhe anbauen!");
            }
        }
    }

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onEntityExplode(EntityExplodeEvent event) {
        event.blockList().removeIf(block -> {
            if (block.getState() instanceof Container container) {
                return container.getPersistentDataContainer().has(ownerKey, PersistentDataType.STRING);
            }
            return false;
        });
    }

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onBlockExplode(BlockExplodeEvent event) {
        event.blockList().removeIf(block -> {
            if (block.getState() instanceof Container container) {
                return container.getPersistentDataContainer().has(ownerKey, PersistentDataType.STRING);
            }
            return false;
        });
    }
}
