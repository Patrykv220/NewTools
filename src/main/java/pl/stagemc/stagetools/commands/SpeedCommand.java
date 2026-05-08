package pl.stagemc.stagetools.commands;

import dev.rollczi.litecommands.annotations.argument.Arg;
import dev.rollczi.litecommands.annotations.command.Command;
import dev.rollczi.litecommands.annotations.context.Context;
import dev.rollczi.litecommands.annotations.execute.Execute;
import dev.rollczi.litecommands.annotations.permission.Permission;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer;
import org.bukkit.entity.Player;

@Command(name = "speed")
@Permission("stagetools.speed")
public class SpeedCommand {

    @Execute
    public void execute(@Context Player player, @Arg("prędkość (1-10)") double speed) {
        if (speed < 1.0 || speed > 10.0) {
            player.sendMessage(color("&8[&4&l!&8] &cPodana wartość musi być między 1 a 10!"));
            return;
        }

        float finalSpeed = (float) (speed / 10.0);

        if (player.isFlying()) {
            player.setFlySpeed(finalSpeed);
            player.sendMessage(color("&8[&6&l!&8] &7Prędkość latania została ustawiona na: &6" + speed));
        } else {
            player.setWalkSpeed(finalSpeed);
            player.sendMessage(color("&8[&6&l!&8] &7Prędkość chodzenia została ustawiona na: &6" + speed));
        }
    }

    private Component color(String text) {
        return LegacyComponentSerializer.legacyAmpersand().deserialize(text);
    }
}