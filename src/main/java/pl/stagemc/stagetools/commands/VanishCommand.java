package pl.stagemc.stagetools.commands;

import dev.rollczi.litecommands.annotations.command.Command;
import dev.rollczi.litecommands.annotations.context.Context;
import dev.rollczi.litecommands.annotations.execute.Execute;
import dev.rollczi.litecommands.annotations.permission.Permission;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer;
import net.kyori.adventure.title.Title;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.plugin.Plugin;

import java.time.Duration;
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

@Command(name = "vanish", aliases = {"v"})
@Permission("stagetools.vanish")
public class VanishCommand implements Listener {

    private final Set<UUID> vanished = new HashSet<>();
    private final Plugin plugin;

    public VanishCommand(Plugin plugin) {
        this.plugin = plugin;
    }

    @Execute
    public void execute(@Context Player player) {
        UUID uuid = player.getUniqueId();
        Title.Times times = Title.Times.times(Duration.ofMillis(500), Duration.ofMillis(3500), Duration.ofMillis(1000));

        if (vanished.contains(uuid)) {
            vanished.remove(uuid);
            player.showTitle(Title.title(color("&6VANISH"), color("&aJesteś już widoczny"), times));

            for (Player online : Bukkit.getOnlinePlayers()) {
                online.showPlayer(plugin, player);
                if (online.hasPermission("stagetools.vanish")) {
                    online.sendMessage(color("&8[&b&lV&8] &7Administrator &6" + player.getName() + " &7zszedł z &bvanisha!"));
                }
            }
        } else {
            vanished.add(uuid);
            player.showTitle(Title.title(color("&6VANISH"), color("&aZostałeś niewidzialny"), times));

            for (Player online : Bukkit.getOnlinePlayers()) {
                if (!online.hasPermission("stagetools.vanish")) {
                    online.hidePlayer(plugin, player);
                } else {
                    online.sendMessage(color("&8[&b&lV&8] &7Administrator &6" + player.getName() + " &7wszedł na &bvanisha!"));
                }
            }
        }
    }

    @EventHandler
    public void onJoin(PlayerJoinEvent event) {
        Player joined = event.getPlayer();
        for (UUID uuid : vanished) {
            Player vanishedPlayer = Bukkit.getPlayer(uuid);
            if (vanishedPlayer != null && !joined.hasPermission("stagetools.vanish")) {
                joined.hidePlayer(plugin, vanishedPlayer);
            }
        }
    }

    private Component color(String text) {
        return LegacyComponentSerializer.legacyAmpersand().deserialize(text);
    }
}