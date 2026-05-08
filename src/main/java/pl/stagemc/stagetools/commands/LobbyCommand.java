package pl.stagemc.stagetools.commands;

import dev.rollczi.litecommands.annotations.command.Command;
import dev.rollczi.litecommands.annotations.context.Context;
import dev.rollczi.litecommands.annotations.execute.Execute;
import dev.rollczi.litecommands.annotations.permission.Permission;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer;
import org.bukkit.entity.Player;
import org.bukkit.plugin.Plugin;

import java.io.ByteArrayOutputStream;
import java.io.DataOutputStream;
import java.io.IOException;

@Command(name = "lobby", aliases = {"hub"})
@Permission("stagetools.player")
public class LobbyCommand {

    private final Plugin plugin;

    public LobbyCommand(Plugin plugin) {
        this.plugin = plugin;
    }

    @Execute
    public void execute(@Context Player player) {
        try {
            ByteArrayOutputStream b = new ByteArrayOutputStream();
            DataOutputStream out = new DataOutputStream(b);
            out.writeUTF("Connect");
            out.writeUTF("lobby");
            player.sendPluginMessage(plugin, "BungeeCord", b.toByteArray());
        } catch (IOException e) {
            player.sendMessage(color("&8[&4&l!&8] &cWystąpił błąd podczas łączenia z lobby!"));
            e.printStackTrace();
        }
    }

    private Component color(String text) {
        return LegacyComponentSerializer.legacyAmpersand().deserialize(text);
    }
}