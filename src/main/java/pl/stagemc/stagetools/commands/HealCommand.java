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
import org.bukkit.potion.PotionEffect;

@Command(name = "heal")
@Permission("stagetools.heal")
public class HealCommand {

    @Execute
    public void executeSelf(@Context Player player) {
        healPlayer(player);
        player.sendMessage(color("&8[&a&l!&8] &aZostałeś uleczony!"));
    }

    @Execute
    public void executeOther(@Context CommandSender sender, @Arg("nick") Player target) {
        healPlayer(target);
        sender.sendMessage(color("&8[&a&l!&8] &aUleczyłeś gracza &2" + target.getName() + "!"));
        target.sendMessage(color("&8[&a&l!&8] &aZostałeś uleczony!"));
    }

    private void healPlayer(Player player) {
        player.setHealth(20.0);
        player.setFoodLevel(20);
        for (PotionEffect effect : player.getActivePotionEffects()) {
            player.removePotionEffect(effect.getType());
        }
    }

    private Component color(String text) {
        return LegacyComponentSerializer.legacyAmpersand().deserialize(text);
    }
}