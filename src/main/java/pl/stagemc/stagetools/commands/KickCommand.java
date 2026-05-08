package pl.stagemc.stagetools.commands;

import dev.rollczi.litecommands.annotations.argument.Arg;
import dev.rollczi.litecommands.annotations.command.Command;
import dev.rollczi.litecommands.annotations.context.Context;
import dev.rollczi.litecommands.annotations.execute.Execute;
import dev.rollczi.litecommands.annotations.join.Join;
import dev.rollczi.litecommands.annotations.optional.OptionalArg;
import dev.rollczi.litecommands.annotations.permission.Permission;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer;
import org.bukkit.Bukkit;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

public class KickCommand {

    @Command(name = "kick")
    @Permission("stagetools.kick")
    public static class KickCmd {
        @Execute
        public void execute(@Context CommandSender sender, @Arg("nick") Player target, @OptionalArg("powód") @Join String optionalReason) {
            if (sender instanceof Player player && target.equals(player)) {
                sender.sendMessage(color("&8[&4&l!&8] &cNie możesz wyrzucić samego siebie!"));
                return;
            }

            String reason = optionalReason != null ? optionalReason : "Brak!";
            String senderName = sender.getName();

            target.kick(color("\n\n&7Zostałeś wyrzucony przez &6" + senderName + "\n&7Powód: &6" + reason + "\n"));
            sender.sendMessage(color("&8[&6&l!&8] &7Wyrzuciłeś gracza &6" + target.getName() + " &7za &6" + reason));
        }
    }

    @Command(name = "kickall")
    @Permission("stagetools.kickall")
    public static class KickAllCmd {
        @Execute
        public void execute(@Context CommandSender sender, @OptionalArg("powód") @Join String optionalReason) {
            String reason = optionalReason != null ? optionalReason : "Brak!";
            String senderName = sender.getName();
            Component kickMessage = color("\n\n&7Zostałeś wyrzucony przez &6" + senderName + "\n&7Powód: &6" + reason + "\n");

            for (Player target : Bukkit.getOnlinePlayers()) {
                if (!target.hasPermission("stagetools.kickall.bypass") && !target.equals(sender)) {
                    target.kick(kickMessage);
                }
            }

            sender.sendMessage(color("&8[&a&l!&8] &aWyrzuciłeś wszystkich z serwera!"));
        }
    }

    private static Component color(String text) {
        return LegacyComponentSerializer.legacyAmpersand().deserialize(text);
    }
}