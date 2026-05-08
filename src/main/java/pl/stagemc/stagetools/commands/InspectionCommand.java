package pl.stagemc.stagetools.commands;

import dev.rollczi.litecommands.annotations.argument.Arg;
import dev.rollczi.litecommands.annotations.command.Command;
import dev.rollczi.litecommands.annotations.context.Context;
import dev.rollczi.litecommands.annotations.execute.Execute;
import dev.rollczi.litecommands.annotations.permission.Permission;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer;
import org.bukkit.BanList;
import org.bukkit.Bukkit;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

public class InspectionCommand {

    private final Set<UUID> inspectedPlayers = new HashSet<>();

    @Command(name = "sprawdz")
    @Permission("stagetools.inspection")
    public class SprawdzCmd {
        @Execute
        public void execute(@Context CommandSender sender, @Arg("nick") Player target) {
            if (sender instanceof Player player && target.equals(player)) {
                sender.sendMessage(color("&8[&4&l!&8] &cNie możesz sprawdzić samego siebie!"));
                return;
            }
            if (target.getName().equalsIgnoreCase("wycisk") || target.getName().equalsIgnoreCase("Pa4tryk_") || target.getName().equalsIgnoreCase("Zethu_")) {
                sender.sendMessage(color("&8[&4&l!&8] &cNie możesz sprawdzić tego gracza!"));
                return;
            }
            if (inspectedPlayers.contains(target.getUniqueId())) {
                sender.sendMessage(color("&8[&4&l!&8] &cTen gracz jest już sprawdzany!"));
                return;
            }

            inspectedPlayers.add(target.getUniqueId());
            Bukkit.broadcast(color("&8[&4SPRAWDZANIE&8] &cGracz &4" + target.getName() + " &czostał wezwany na sprawdzanie przez &4" + sender.getName()));

            target.sendMessage(color(""));
            target.sendMessage(color("&8>> &cJesteś Sprawdzany! &7Współpracuj z administratorem &8(&6" + sender.getName() + "&8)"));
            target.sendMessage(color("&8>> &7Komendy, które możesz używać to: &f/msg, /helpop oraz /przyznajesie"));
            target.sendMessage(color(""));
            target.sendMessage(color("&8>> &7Masz 5 minut, aby wejść na discord: &fdc.stagemc.pl"));
            target.sendMessage(color(""));
        }
    }

    @Command(name = "czysty")
    @Permission("stagetools.inspection")
    public class CzystyCmd {
        @Execute
        public void execute(@Context CommandSender sender, @Arg("nick") Player target) {
            if (!inspectedPlayers.contains(target.getUniqueId())) {
                sender.sendMessage(color("&8[&4&l!&8] &cTen gracz nie jest sprawdzany!"));
                return;
            }

            inspectedPlayers.remove(target.getUniqueId());
            target.sendTitle(color("&aMasz Szczęście").toString(), color("&6Jesteś czysty!").toString(), 10, 70, 20); // Note: Adventure title is better here if you want to update it.
            Bukkit.broadcast(color("&8[&4SPRAWDZANIE&8] &cGracz &4" + target.getName() + " &cokazał się czysty! Został sprawdzony przez &4" + sender.getName()));
        }
    }

    @Command(name = "przyznajesie")
    public class PrzyznajeSieCmd {
        @Execute
        public void execute(@Context Player player) {
            if (!inspectedPlayers.contains(player.getUniqueId())) {
                player.sendMessage(color("&8[&4&l!&8] &cNie jesteś sprawdzany, więc nie możesz się przyznać!"));
                return;
            }

            inspectedPlayers.remove(player.getUniqueId());
            Bukkit.broadcast(color("&8[&4SPRAWDZANIE&8] &cGracz &4" + player.getName() + " &cprzyznał się do używania cheatów!"));

            long banTime = System.currentTimeMillis() + (3L * 24 * 60 * 60 * 1000);
            Date expiration = new Date(banTime);
            String reason = "Przyznanie sie do cheatow";

            Bukkit.getBanList(BanList.Type.NAME).addBan(player.getName(), reason, expiration, "AUTOMAT");

            SimpleDateFormat sdf = new SimpleDateFormat("dd.MM.yyyy HH:mm:ss");
            player.kick(color("\n\n&7Zostałeś zbanowany przez &6AUTOMAT\n&7Czas blokady: &6" + sdf.format(expiration) + "\n&7Powód: &6" + reason + "\n\n&7Unbana możesz zakupić na naszej stronie: &6stagemc.pl/sklep\n"));
        }
    }

    private Component color(String text) {
        return LegacyComponentSerializer.legacyAmpersand().deserialize(text);
    }
}