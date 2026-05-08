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
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageEvent;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

@Command(name = "god")
@Permission("stagetools.god")
public class GodCommand implements Listener {

    private final Set<UUID> godPlayers = new HashSet<>();

    @Execute
    public void executeSelf(@Context Player player) {
        toggleGodMode(player, player);
    }

    @Execute
    public void executeOther(@Context CommandSender sender, @Arg("nick") Player target) {
        toggleGodMode(target, sender);
    }

    private void toggleGodMode(Player target, CommandSender sender) {
        UUID uuid = target.getUniqueId();
        boolean isGod = godPlayers.contains(uuid);

        if (isGod) {
            godPlayers.remove(uuid);
        } else {
            godPlayers.add(uuid);
        }

        boolean newState = !isGod;

        if (sender.equals(target)) {
            sender.sendMessage(color("&8[&6&l!&8] &7Tryb godmode został: " + (newState ? "&awłączony!" : "&cwyłączony!")));
        } else {
            sender.sendMessage(color("&8[&6&l!&8] &7Tryb godmode dla &6" + target.getName() + " &7został: " + (newState ? "&awłączony!" : "&cwyłączony!")));
            target.sendMessage(color("&8[&6&l!&8] &7Tryb godmode został: " + (newState ? "&awłączony!" : "&cwyłączony!")));
        }
    }

    @EventHandler
    public void onDamage(EntityDamageEvent event) {
        if (event.getEntity() instanceof Player player) {
            if (godPlayers.contains(player.getUniqueId())) {
                event.setCancelled(true);
            }
        }
    }

    private Component color(String text) {
        return LegacyComponentSerializer.legacyAmpersand().deserialize(text);
    }
}