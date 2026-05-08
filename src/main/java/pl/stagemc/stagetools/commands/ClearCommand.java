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

@Command(name = "clear", aliases = {"ci"})
@Permission("stagetools.clear")
public class ClearCommand {

    @Execute
    public void executeSelf(@Context Player player) {
        player.getInventory().clear();
        player.getInventory().setArmorContents(null);
        player.sendMessage(color("&8[&a&l!&8] &aTwój ekwipunek został wyczyszczony!"));
    }

    @Execute
    public void executeOther(@Context CommandSender sender, @Arg("nick") Player target) {
        target.getInventory().clear();
        target.getInventory().setArmorContents(null);
        sender.sendMessage(color("&8[&a&l!&8] &aWyczyściłeś ekwipunek dla &2" + target.getName()));
    }

    private Component color(String text) {
        return LegacyComponentSerializer.legacyAmpersand().deserialize(text);
    }
}