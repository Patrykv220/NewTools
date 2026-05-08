package pl.stagemc.stagetools.commands;

import dev.rollczi.litecommands.annotations.argument.Arg;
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

public class MessageCommand {

    private static final Map<UUID, UUID> replyMap = new HashMap<>();

    @Command(name = "msg", aliases = {"m", "tell", "w"})
    @Permission("stagetools.player")
    public static class MsgCmd {
        @Execute
        public void execute(@Context Player player, @Arg("nick") Player target, @Join("wiadomość") String message) {
            if (target.equals(player)) {
                player.sendMessage(color("&8[&4&l!&8] &cNie możesz wysłać wiadomości do siebie!"));
                return;
            }

            if (IgnoreCommand.isIgnored(target.getUniqueId(), player.getUniqueId())) {
                player.sendMessage(color("&8[&4&l!&8] &cTa osoba Cię ignoruje!"));
                return;
            }
            if (IgnoreCommand.isIgnored(player.getUniqueId(), target.getUniqueId())) {
                player.sendMessage(color("&8[&4&l!&8] &cPo co piszesz do tej osoby jak ją ignorujesz?"));
                return;
            }

            sendPrivateMessage(player, target, message);
        }
    }

    @Command(name = "reply", aliases = {"r"})
    @Permission("stagetools.player")
    public static class ReplyCmd {
        @Execute
        public void execute(@Context Player player, @Join("wiadomość") String message) {
            UUID targetId = replyMap.get(player.getUniqueId());
            if (targetId == null) {
                player.sendMessage(color("&8[&4&l!&8] &cNie masz komu odpisać!"));
                return;
            }

            Player target = Bukkit.getPlayer(targetId);
            if (target == null) {
                player.sendMessage(color("&8[&4&l!&8] &cGracz, do którego próbujesz napisać, nie jest już online!"));
                return;
            }

            if (IgnoreCommand.isIgnored(target.getUniqueId(), player.getUniqueId())) {
                player.sendMessage(color("&8[&4&l!&8] &cOsoba której odpowiadasz Cię ignoruje!"));
                return;
            }
            if (IgnoreCommand.isIgnored(player.getUniqueId(), target.getUniqueId())) {
                player.sendMessage(color("&8[&4&l!&8] &cPo co odpisujesz osobie jak ją ignorujesz?"));
                return;
            }

            sendPrivateMessage(player, target, message);
        }
    }

    private static void sendPrivateMessage(Player sender, Player target, String message) {
        replyMap.put(sender.getUniqueId(), target.getUniqueId());
        replyMap.put(target.getUniqueId(), sender.getUniqueId());

        sender.sendMessage(color("&8[&6Ja &e-> &6" + target.getName() + "&8] &e" + message));
        target.sendMessage(color("&8[&6" + sender.getName() + " &e-> &6Ja&8] &e" + message));
    }

    private static Component color(String text) {
        return LegacyComponentSerializer.legacyAmpersand().deserialize(text);
    }
}