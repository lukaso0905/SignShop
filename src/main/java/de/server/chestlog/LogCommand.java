package de.server.chestlog;

import org.bukkit.NamespacedKey;
import org.bukkit.block.Block;
import org.bukkit.block.Container;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.persistence.PersistentDataType;

public class LogCommand implements CommandExecutor {

    private final ChestLogPlugin plugin;
    private final NamespacedKey ownerKey;

    public LogCommand(ChestLogPlugin plugin) {
        this.plugin = plugin;
        this.ownerKey = new NamespacedKey(plugin, "owner");
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player player)) {
            sender.sendMessage("Nur Spieler können diesen Befehl nutzen.");
            return true;
        }

        Block targetBlock = player.getTargetBlockExact(5);
        if (targetBlock == null || !(targetBlock.getState() instanceof Container container)) {
            player.sendMessage("§cDu schaust auf keinen gültigen Container!");
            return true;
        }

        if (command.getName().equalsIgnoreCase("lock")) {
            if (container.getPersistentDataContainer().has(ownerKey, PersistentDataType.STRING)) {
                player.sendMessage("§cDieser Container ist bereits gesperrt.");
                return true;
            }
            container.getPersistentDataContainer().set(ownerKey, PersistentDataType.STRING, player.getUniqueId().toString());
            container.update();
            plugin.applyToDoubleChest(container, target -> {
                target.getPersistentDataContainer().set(ownerKey, PersistentDataType.STRING, player.getUniqueId().toString());
                target.update();
            });
            player.sendMessage("§aContainer erfolgreich gesperrt.");
            return true;
        }

        if (command.getName().equalsIgnoreCase("unlock")) {
            if (!container.getPersistentDataContainer().has(ownerKey, PersistentDataType.STRING)) {
                player.sendMessage("§cDieser Container ist nicht gesperrt.");
                return true;
            }
            String ownerUuid = container.getPersistentDataContainer().get(ownerKey, PersistentDataType.STRING);
            if (!player.getUniqueId().toString().equals(ownerUuid) && !player.hasPermission("chestlog.admin")) {
                player.sendMessage("§cDu bist nicht der Besitzer dieses Containers.");
                return true;
            }
            container.getPersistentDataContainer().remove(ownerKey);
            container.update();
            plugin.applyToDoubleChest(container, target -> {
                target.getPersistentDataContainer().remove(ownerKey);
                target.update();
            });
            player.sendMessage("§aContainer erfolgreich entsperrt.");
            return true;
        }

        return false;
    }
}
