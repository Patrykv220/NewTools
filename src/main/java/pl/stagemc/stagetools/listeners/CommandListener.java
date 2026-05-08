package pl.stagemc.stagetools.listeners;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerCommandPreprocessEvent;
import org.bukkit.help.HelpTopic;

import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;

public class CommandListener implements Listener {

    private final Set<String> blockedCommands = new HashSet<>(Arrays.asList(
            "/bukkit:version", "/bukkit:ver", "/bukkit:about", "/bukkit:help", "/bukkit:?",
            "/pl", "/plugins", "/?", "/version", "/ver", "/about", "/help",
            "/bukkit:pl", "/bukkit:plugins", "/minecraft:help", "/icanhasbukkit"
    ));

    @EventHandler
    public void onPlayerCommandPreProcess(PlayerCommandPreprocessEvent event) {
        if (event.isCancelled()) return;

        Player player = event.getPlayer();
        String command = event.getMessage().split(" ")[0].toLowerCase();

        if (blockedCommands.contains(command)) {
            if (!player.hasPermission("stagetools.plugins")) {
                event.setCancelled(true);
                player.sendMessage(color("&8>> &7Nieznana komenda, wpisz &e/pomoc&7, aby uzyskać więcej informacji!"));
                return;
            }
        }

        HelpTopic helpTopic = Bukkit.getServer().getHelpMap().getHelpTopic(command);
        if (helpTopic == null) {
            event.setCancelled(true);
            player.sendMessage(color("&8>> &7Nieznana komenda, wpisz &e/pomoc&7, aby uzyskać więcej informacji!"));
        }
    }

    private Component color(String text) {
        return LegacyComponentSerializer.legacyAmpersand().deserialize(text);
    }
}