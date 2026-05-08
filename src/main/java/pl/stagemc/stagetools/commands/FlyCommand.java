package pl.stagemc.stagetools.commands;

import dev.rollczi.litecommands.annotations.argument.Arg;
import dev.rollczi.litecommands.annotations.command.Command;
import dev.rollczi.litecommands.annotations.context.Context;
import dev.rollczi.litecommands.annotations.execute.Execute;
import dev.rollczi.litecommands.annotations.permission.Permission;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

@Command(name = "fly")
@Permission("stagetools.fly")
public class FlyCommand {

    @Execute
    public void executeSelf(@Context Player player) {
        boolean newState = !player.getAllowFlight();
        player.setAllowFlight(newState);
        player.sendMessage(color("&8[&6&l!&8] &7Tryb latania został: " + (newState ? "&awłączony!" : "&cwyłączony!")));
    }

    @Execute
    public void executeOther(@Context CommandSender sender, @Arg("nick") Player target) {
        boolean newState = !target.getAllowFlight();
        target.setAllowFlight(newState);

        sender.sendMessage(color("&8[&6&l!&8] &7Tryb latania dla &6" + target.getName() + " &7został zmieniony!"));
        target.sendMessage(color("&8[&6&l!&8] &7Tryb latania został: " + (newState ? "&awłączony!" : "&cwyłączony!")));
    }

    private Component color(String text) {
        return LegacyComponentSerializer.legacyAmpersand().deserialize(text);
    }
}