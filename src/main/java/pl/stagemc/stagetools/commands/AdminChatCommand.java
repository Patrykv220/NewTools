package pl.stagemc.stagetools.commands;

import dev.rollczi.litecommands.annotations.command.Command;
import dev.rollczi.litecommands.annotations.context.Context;
import dev.rollczi.litecommands.annotations.execute.Execute;
import dev.rollczi.litecommands.annotations.join.Join;
import dev.rollczi.litecommands.annotations.permission.Permission;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer;
import org.bukkit.Bukkit;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

@Command(name = "adminchat", aliases = {"ac"})
@Permission("stagetools.adminchat")
public class AdminChatCommand {

    @Execute
    public void execute(@Context CommandSender sender, @Join("wiadomość") String message) {
        String format = "&8[&4&lADMINCHAT&8] &c" + sender.getName() + " &8>> &6" + message;
        Component formattedMessage = LegacyComponentSerializer.legacyAmpersand().deserialize(format);

        for (Player onlinePlayer : Bukkit.getOnlinePlayers()) {
            if (onlinePlayer.hasPermission("stagetools.adminchat")) {
                onlinePlayer.sendMessage(formattedMessage);
            }
        }

        Bukkit.getConsoleSender().sendMessage(formattedMessage);
    }
}