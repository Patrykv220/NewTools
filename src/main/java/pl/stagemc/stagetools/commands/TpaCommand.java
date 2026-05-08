package pl.stagemc.stagetools.commands;

import dev.rollczi.litecommands.annotations.argument.Arg;
import dev.rollczi.litecommands.annotations.command.Command;
import dev.rollczi.litecommands.annotations.context.Context;
import dev.rollczi.litecommands.annotations.execute.Execute;
import dev.rollczi.litecommands.annotations.permission.Permission;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.bukkit.plugin.Plugin;
import org.bukkit.scheduler.BukkitRunnable;

import java.util.*;

public class TpaCommand {

    private final Map<UUID, List<UUID>> requests = new HashMap<>();
    private final Plugin plugin;

    public TpaCommand(Plugin plugin) {
        this.plugin = plugin;
    }

    @Command(name = "tpa")
    @Permission("stagetools.player")
    public class TpaCmd {
        @Execute
        public void execute(@Context Player player, @Arg("nick") Player target) {
            if (target.equals(player)) {
                player.sendMessage(color("&8[&4&l!&8] &cNie możesz wysłać prośby o teleport sam do siebie!"));
                return;
            }

            requests.putIfAbsent(target.getUniqueId(), new ArrayList<>());
            List<UUID> targetRequests = requests.get(target.getUniqueId());

            if (targetRequests.contains(player.getUniqueId())) {
                player.sendMessage(color("&8[&4&l!&8] &cWysłałeś już prośbę o teleportacje do gracza &4" + target.getName()));
                return;
            }

            targetRequests.add(player.getUniqueId());
            target.sendMessage(color("&8[&a&l!&8] &aOtrzymałeś prośbę o teleportacje od gracza &2" + player.getName() + "\n&8[&a&l!&8] &aAby zaakceptować prośbę o teleportacje wpisz: &2/tpaccept " + player.getName()));
            player.sendMessage(color("&8[&a&l!&8] &aWysłano prośbe o teleportacje do gracza: &2" + target.getName()));
        }
    }

    @Command(name = "tpaccept")
    @Permission("stagetools.player")
    public class TpAcceptCmd {
        @Execute
        public void executePlayer(@Context Player player, @Arg("nick/all") String arg) {
            List<UUID> myRequests = requests.getOrDefault(player.getUniqueId(), new ArrayList<>());

            if (myRequests.isEmpty()) {
                player.sendMessage(color("&8[&4&l!&8] &cNie posiadasz żadnej prośby o teleportacje!"));
                return;
            }

            if (arg.equalsIgnoreCase("all") || arg.equals("*")) {
                for (UUID uuid : new ArrayList<>(myRequests)) {
                    Player requester = Bukkit.getPlayer(uuid);
                    if (requester != null) {
                        requester.sendMessage(color("&8[&a&l!&8] &aGracz &2" + player.getName() + " &azaakceptował twoją prośbę o teleportacje!"));
                        teleportWithDelay(requester, player.getLocation(), 5);
                    }
                }
                myRequests.clear();
                player.sendMessage(color("&8[&a&l!&8] &aZaakceptowano wszystkie prośby o teleportacje!"));
                return;
            }

            Player target = Bukkit.getPlayerExact(arg);
            if (target == null) {
                player.sendMessage(color("&8[&4&l!&8] &cGracz &4" + arg + " &cnie został znaleziony!"));
                return;
            }
            if (!myRequests.contains(target.getUniqueId())) {
                player.sendMessage(color("&8[&4&l!&8] &cNie posiadasz prośby o teleportacje od gracza &4" + target.getName()));
                return;
            }

            myRequests.remove(target.getUniqueId());
            player.sendMessage(color("&8[&a&l!&8] &aZaakceptowałeś prośbę o teleport gracza: &2" + target.getName()));
            target.sendMessage(color("&8[&a&l!&8] &aGracz &2" + player.getName() + " &azaakceptował twoją prośbę o teleportacje!"));

            teleportWithDelay(target, player.getLocation(), 5);
        }
    }

    private void teleportWithDelay(Player player, Location targetLocation, int delaySeconds) {
        player.sendMessage(color("&8[&6&l!&8] &7Teleportacja nastąpi za &6" + delaySeconds + " &7sekund. Nie ruszaj się!"));
        Location startLoc = player.getLocation().clone();

        new BukkitRunnable() {
            @Override
            public void run() {
                if (player.getLocation().distanceSquared(startLoc) > 0.5) {
                    player.sendMessage(color("&8[&4&l!&8] &cPoruszyłeś się! Teleportacja anulowana."));
                    return;
                }
                player.teleport(targetLocation);
                player.sendMessage(color("&8[&a&l!&8] &aPrzeteleportowano!"));
            }
        }.runTaskLater(plugin, delaySeconds * 20L);
    }

    private Component color(String text) {
        return LegacyComponentSerializer.legacyAmpersand().deserialize(text);
    }
}