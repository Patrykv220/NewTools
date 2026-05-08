package pl.stagemc.stagetools.commands;

import dev.rollczi.litecommands.annotations.argument.Arg;
import dev.rollczi.litecommands.annotations.command.Command;
import dev.rollczi.litecommands.annotations.context.Context;
import dev.rollczi.litecommands.annotations.execute.Execute;
import dev.rollczi.litecommands.annotations.permission.Permission;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer;
import org.bukkit.Location;
import org.bukkit.entity.Player;

public class TeleportCommand {

    @Command(name = "tp", aliases = {"teleport"})
    @Permission("stagetools.teleport")
    public static class TpCmd {
        @Execute
        public void executePlayer(@Context Player player, @Arg("nick") Player target) {
            player.teleport(target);
            player.sendMessage(color("&8[&a&l!&8] &aPrzeteleportowano do gracza &2" + target.getName()));
        }
    }

    @Command(name = "tppos", aliases = {"tpcords"})
    @Permission("stagetools.teleport")
    public static class TpPosCmd {
        @Execute
        public void executePos(@Context Player player, @Arg("x") double x, @Arg("y") double y, @Arg("z") double z) {
            Location loc = new Location(player.getWorld(), x, y, z, player.getLocation().getYaw(), player.getLocation().getPitch());
            player.teleport(loc);
            player.sendMessage(color("&8[&a&l!&8] &aZostałeś przeteleportowany na kordy: &6X: &f" + x + ", &6Y: &f" + y + ", &6Z: &f" + z));
        }
    }

    @Command(name = "tphere", aliases = {"stp"})
    @Permission("stagetools.tphere")
    public static class TpHereCmd {
        @Execute
        public void executeHere(@Context Player player, @Arg("nick") Player target) {
            target.teleport(player);
            player.sendMessage(color("&8[&a&l!&8] &aPrzeteleportowałeś do siebie gracza: &2" + target.getName()));
        }
    }

    private static Component color(String text) {
        return LegacyComponentSerializer.legacyAmpersand().deserialize(text);
    }
}