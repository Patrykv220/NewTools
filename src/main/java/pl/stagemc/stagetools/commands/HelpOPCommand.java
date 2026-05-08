package pl.stagemc.stagetools.commands;

import dev.rollczi.litecommands.annotations.command.Command;
import dev.rollczi.litecommands.annotations.context.Context;
import dev.rollczi.litecommands.annotations.execute.Execute;
import dev.rollczi.litecommands.annotations.join.Join;
import dev.rollczi.litecommands.annotations.permission.Permission;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

@Command(name = "helpop")
@Permission("stagetools.player")
public class HelpOPCommand {

    private final Map<UUID, Long> cooldowns = new HashMap<>();

    @Execute
    public void execute(@Context Player player, @Join("wiadomość") String message) {
        if (!player.hasPermission("stagetools.bypass")) {
            long cooldownTime = cooldowns.getOrDefault(player.getUniqueId(), 0L);
            if (cooldownTime > System.currentTimeMillis()) {
                long secondsLeft = (cooldownTime - System.currentTimeMillis()) / 1000;
                player.sendMessage(color("&8[&4&l!&8] &cNastępną wiadomość możesz wysłać za &4" + secondsLeft + "s"));
                return;
            }
        }

        cooldowns.put(player.getUniqueId(), System.currentTimeMillis() + 60000L);
        player.sendMessage(color("&8[&a&l!&8] &aPomyślnie wysłano wiadomość do administracji!"));

        Component format = color("&8[&4&lHELPOP &8| &c" + player.getName() + "&8] &8>> &6" + message);

        for (Player online : Bukkit.getOnlinePlayers()) {
            if (online.hasPermission("stagetools.helpop.admin")) {
                online.sendMessage(format);
            }
        }
        Bukkit.getConsoleSender().sendMessage(format);
    }

    private Component color(String text) {
        return LegacyComponentSerializer.legacyAmpersand().deserialize(text);
    }
}