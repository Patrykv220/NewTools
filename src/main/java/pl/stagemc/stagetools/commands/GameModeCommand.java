package pl.stagemc.stagetools.commands;

import dev.rollczi.litecommands.annotations.argument.Arg;
import dev.rollczi.litecommands.annotations.command.Command;
import dev.rollczi.litecommands.annotations.context.Context;
import dev.rollczi.litecommands.annotations.execute.Execute;
import dev.rollczi.litecommands.annotations.permission.Permission;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer;
import org.bukkit.GameMode;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

@Command(name = "gamemode", aliases = {"gm"})
@Permission("stagetools.gamemode")
public class GameModeCommand {

    @Execute
    public void executeSelf(@Context Player player, @Arg("tryb") String modeStr) {
        GameMode gameMode = parseGameMode(modeStr);
        if (gameMode == null) {
            player.sendMessage(color("&8[&4&l!&8] &cNieznany tryb gry! Użyj: 0, 1, 2, 3 lub survival, creative, adventure, spectator."));
            return;
        }

        if (player.getGameMode() == gameMode) {
            player.sendMessage(color("&8[&4&l!&8] &cNie możesz zmienić trybu gry na ten sam!"));
            return;
        }

        player.setGameMode(gameMode);
        player.sendMessage(color("&8[&6&l!&8] &7Ustawiono tryb gry na: &6" + gameMode.name()));
    }

    @Execute
    public void executeOther(@Context CommandSender sender, @Arg("tryb") String modeStr, @Arg("nick") Player target) {
        GameMode gameMode = parseGameMode(modeStr);
        if (gameMode == null) {
            sender.sendMessage(color("&8[&4&l!&8] &cNieznany tryb gry! Użyj: 0, 1, 2, 3 lub survival, creative, adventure, spectator."));
            return;
        }

        if (target.getGameMode() == gameMode) {
            sender.sendMessage(color("&8[&4&l!&8] &cGracz ma już ten tryb gry!"));
            return;
        }

        target.setGameMode(gameMode);
        sender.sendMessage(color("&8[&6&l!&8] &7Ustawiono tryb gry na &6" + gameMode.name() + " &7dla &6" + target.getName()));
        target.sendMessage(color("&8[&6&l!&8] &7Twój tryb gry został zmieniony na: &6" + gameMode.name()));
    }

    private GameMode parseGameMode(String arg) {
        return switch (arg.toLowerCase()) {
            case "0", "s", "survival" -> GameMode.SURVIVAL;
            case "1", "c", "creative" -> GameMode.CREATIVE;
            case "2", "a", "adventure" -> GameMode.ADVENTURE;
            case "3", "sp", "spectator" -> GameMode.SPECTATOR;
            default -> null;
        };
    }

    private Component color(String text) {
        return LegacyComponentSerializer.legacyAmpersand().deserialize(text);
    }
}