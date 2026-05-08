package pl.stagemc.stagetools.commands;

import dev.rollczi.litecommands.annotations.argument.Arg;
import dev.rollczi.litecommands.annotations.command.Command;
import dev.rollczi.litecommands.annotations.context.Context;
import dev.rollczi.litecommands.annotations.execute.Execute;
import dev.rollczi.litecommands.annotations.permission.Permission;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer;
import org.bukkit.entity.Player;

@Command(name = "invsee", aliases = {"inv"})
@Permission("stagetools.invsee")
public class InvseeCommand {

    @Execute
    public void execute(@Context Player player, @Arg("typ(eq/ec)") String type, @Arg("nick") Player target) {
        String lowerType = type.toLowerCase();

        if (lowerType.equals("eq")) {
            player.openInventory(target.getInventory());
            player.sendMessage(color("&8[&6&l!&8] &7Otworzono ekwipunek gracza &6" + target.getName()));
            return;
        }

        if (lowerType.equals("ec")) {
            player.openInventory(target.getEnderChest());
            player.sendMessage(color("&8[&6&l!&8] &7Otworzono enderchest gracza &6" + target.getName()));
            return;
        }

        player.sendMessage(color("&8[&4&l!&8] &cPoprawne użycie: &4/invsee <eq/ec> <nick>"));
    }

    private Component color(String text) {
        return LegacyComponentSerializer.legacyAmpersand().deserialize(text);
    }
}