package pl.stagemc.stagetools.commands;

import dev.rollczi.litecommands.annotations.command.Command;
import dev.rollczi.litecommands.annotations.context.Context;
import dev.rollczi.litecommands.annotations.execute.Execute;
import dev.rollczi.litecommands.annotations.permission.Permission;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.entity.Player;
import org.bukkit.plugin.Plugin;
import org.bukkit.scheduler.BukkitRunnable;

public class SpawnCommand {

    private final Plugin plugin;

    public SpawnCommand(Plugin plugin) {
        this.plugin = plugin;
    }

    @Command(name = "spawn")
    @Permission("stagetools.player")
    public class SpawnCmd {
        @Execute
        public void execute(@Context Player player) {
            World world = Bukkit.getWorlds().get(0);
            Location spawnLocation = world.getSpawnLocation();
            spawnLocation.setX(spawnLocation.getBlockX() + 0.5);
            spawnLocation.setZ(spawnLocation.getBlockZ() + 0.5);

            teleportWithDelay(player, spawnLocation, 5);
        }
    }

    @Command(name = "setspawn")
    @Permission("stagetools.setspawn")
    public class SetSpawnCmd {
        @Execute
        public void execute(@Context Player player) {
            Location loc = player.getLocation();
            player.getWorld().setSpawnLocation(loc.getBlockX(), loc.getBlockY(), loc.getBlockZ());

            player.sendMessage(color("&8[&a&l!&8] &aUstawiłeś spawn serwera! &8(&6X: &f" + loc.getBlockX() + " &8| &6Y: &f" + loc.getBlockY() + " &8| &6Z: &f" + loc.getBlockZ() + "&8)"));
            player.sendTitle("", color("&cZaktualizowano miejsce spawnu!").toString(), 10, 70, 20);
        }
    }

    private void teleportWithDelay(Player player, Location targetLocation, int delaySeconds) {
        player.sendMessage(color("&8[&6&l!&8] &7Teleportacja nastąpi za &6" + delaySeconds + " &7sekund. Nie ruszaj się!"));
        Location startLoc = player.getLocation().clone();

        new BukkitRunnable() {
            @Override
            public void run() {
                if (player.getLocation().distanceSquared(startLoc) > 0.5) {
                    player.sendMessage(color("&8[&4&l!&8] &cPoruszyłeś się! Teleportacja anulowana."));
                    return;
                }
                player.teleport(targetLocation);
                player.sendMessage(color("&8[&a&l!&8] &aPrzeteleportowano na spawn!"));
            }
        }.runTaskLater(plugin, delaySeconds * 20L);
    }

    private Component color(String text) {
        return LegacyComponentSerializer.legacyAmpersand().deserialize(text);
    }
}