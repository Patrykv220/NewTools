package pl.stagemc.stagetools.commands;

import dev.rollczi.litecommands.annotations.argument.Arg;
import dev.rollczi.litecommands.annotations.command.Command;
import dev.rollczi.litecommands.annotations.context.Context;
import dev.rollczi.litecommands.annotations.execute.Execute;
import dev.rollczi.litecommands.annotations.permission.Permission;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer;
import org.bukkit.entity.Player;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

@Command(name = "ignore")
@Permission("stagetools.player")
public class IgnoreCommand {

    private static final Map<UUID, Set<UUID>> ignoredPlayersMap = new HashMap<>();

    @Execute
    public void execute(@Context Player player, @Arg("nick") Player target) {
        if (target.equals(player)) {
            player.sendMessage(color("&8[&4&l!&8] &cNie możesz siebie zignorować!"));
            return;
        }

        if (target.getName().equalsIgnoreCase("Pa4tryk_") || target.getName().equalsIgnoreCase("Zethu_")) {
            player.sendMessage(color("&8[&4&l!&8] &cNie możesz tej osoby zignorować!"));
            return;
        }

        ignoredPlayersMap.putIfAbsent(player.getUniqueId(), new HashSet<>());
        Set<UUID> myIgnored = ignoredPlayersMap.get(player.getUniqueId());

        if (myIgnored.contains(target.getUniqueId())) {
            myIgnored.remove(target.getUniqueId());
            player.sendMessage(color("&8[&a&l!&8] &aPrzestajesz ignorować gracza: &2" + target.getName()));
        } else {
            myIgnored.add(target.getUniqueId());
            player.sendMessage(color("&8[&a&l!&8] &aOd teraz ignorujesz gracza: &2" + target.getName()));
        }
    }

    public static boolean isIgnored(UUID playerWhoIgnores, UUID targetPlayer) {
        Set<UUID> ignored = ignoredPlayersMap.get(playerWhoIgnores);
        return ignored != null && ignored.contains(targetPlayer);
    }

    private Component color(String text) {
        return LegacyComponentSerializer.legacyAmpersand().deserialize(text);
    }
}