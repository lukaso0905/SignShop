package de.server.chestlog;

import org.bukkit.Location;
import org.bukkit.block.BlockState;
import org.bukkit.block.Chest;
import org.bukkit.block.Container;
import org.bukkit.block.DoubleChest;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.function.Consumer;

public class ChestLogPlugin extends JavaPlugin {

    private File logFile;

    @Override
    public void onEnable() {
        if (!getDataFolder().exists()) {
            getDataFolder().mkdirs();
        }
        logFile = new File(getDataFolder(), "chest_log.txt");
        if (!logFile.exists()) {
            try {
                logFile.createNewFile();
            } catch (IOException e) {
                getLogger().severe("Konnte chest_log.txt nicht erstellen: " + e.getMessage());
            }
        }

        getServer().getPluginManager().registerEvents(new ChestLogListener(this), this);
        LogCommand logCommand = new LogCommand(this);
        getCommand("lock").setExecutor(logCommand);
        getCommand("unlock").setExecutor(logCommand);

        getLogger().info("ChestLog aktiviert!");
    }

    @Override
    public void onDisable() {
        getLogger().info("ChestLog deaktiviert!");
    }

    public void logActivity(Player player, Location location, String action) {
        String timestamp = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(new Date());
        String worldName = location.getWorld() != null ? location.getWorld().getName() : "unknown";
        String logEntry = String.format("[%s] Player %s %s a chest at X:%d Y:%d Z:%d in world '%s'",
                timestamp,
                player.getName(),
                action,
                location.getBlockX(),
                location.getBlockY(),
                location.getBlockZ(),
                worldName);

        getLogger().info(logEntry);

        getServer().getScheduler().runTaskAsynchronously(this, () -> {
            try (FileWriter fw = new FileWriter(logFile, true);
                 PrintWriter pw = new PrintWriter(fw)) {
                pw.println(logEntry);
            } catch (IOException e) {
                getLogger().severe("Fehler beim Schreiben in chest_log.txt: " + e.getMessage());
            }
        });
    }

    public void applyToDoubleChest(Container container, Consumer<Container> action) {
        if (container instanceof Chest chest) {
            if (chest.getInventory().getHolder() instanceof DoubleChest doubleChest) {
                BlockState left = (BlockState) doubleChest.getLeftSide();
                BlockState right = (BlockState) doubleChest.getRightSide();

                if (left instanceof Container leftContainer && !leftContainer.getLocation().equals(container.getLocation())) {
                    action.accept(leftContainer);
                }
                if (right instanceof Container rightContainer && !rightContainer.getLocation().equals(container.getLocation())) {
                    action.accept(rightContainer);
                }
            }
        }
    }
}
