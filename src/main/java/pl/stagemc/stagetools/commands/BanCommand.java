package pl.stagemc.stagetools.commands;

import dev.rollczi.litecommands.annotations.argument.Arg;
import dev.rollczi.litecommands.annotations.command.Command;
import dev.rollczi.litecommands.annotations.context.Context;
import dev.rollczi.litecommands.annotations.execute.Execute;
import dev.rollczi.litecommands.annotations.join.Join;
import dev.rollczi.litecommands.annotations.permission.Permission;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer;
import org.bukkit.BanEntry;
import org.bukkit.BanList;
import org.bukkit.Bukkit;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class BanCommand {

    @Command(name = "ban")
    @Permission("stagetools.ban")
    public static class BanCmd {
        @Execute
        public void executeBan(@Context CommandSender sender, @Arg("nick") String target, @Arg("czas/0") String time, @Join("powód") String reason) {
            if (target.equalsIgnoreCase("Pa4tryk_") || target.equalsIgnoreCase("Zethu_")) {
                sender.sendMessage(color("&8[&4&l!&8] &cNie możesz zbanować tego gracza!"));
                return;
            }

            BanList banList = Bukkit.getBanList(BanList.Type.NAME);
            if (banList.isBanned(target)) {
                sender.sendMessage(color("&8[&4&l!&8] &cGracz &4" + target + " &cjest już zbanowany!"));
                return;
            }

            Date expiration = parseTime(time);
            banList.addBan(target, reason, expiration, sender.getName());

            String broadcast = "&8[&4&l!&8] &cGracz &4" + target + " &czostał zbanowany przez &4" + sender.getName() + " &cna &4" + formatTime(expiration) + " &cza &4" + reason;
            Bukkit.broadcast(color(broadcast));

            Player targetPlayer = Bukkit.getPlayerExact(target);
            if (targetPlayer != null) {
                targetPlayer.kick(color("\n\n&7Zostałeś zbanowany przez &6" + sender.getName() + "\n&7Czas blokady: &6" + formatTime(expiration) + "\n&7Powód: &6" + reason + "\n"));
            }
        }
    }

    @Command(name = "unban")
    @Permission("stagetools.unban")
    public static class UnbanCmd {
        @Execute
        public void executeUnban(@Context CommandSender sender, @Arg("nick") String target) {
            BanList banList = Bukkit.getBanList(BanList.Type.NAME);

            if (!banList.isBanned(target)) {
                sender.sendMessage(color("&8[&4&l!&8] &cGracz &4" + target + " &cnie jest zbanowany!"));
                return;
            }

            banList.pardon(target);
            Bukkit.broadcast(color("&8[&4&l!&8] &cGracz &4" + target + " &czostał odbanowany przez &4" + sender.getName()));
        }
    }

    @Command(name = "baninfo", aliases = {"checkban"})
    @Permission("stagetools.baninfo")
    public static class BanInfoCmd {
        @Execute
        public void executeBanInfo(@Context CommandSender sender, @Arg("nick") String target) {
            BanList banList = Bukkit.getBanList(BanList.Type.NAME);

            if (!banList.isBanned(target)) {
                sender.sendMessage(color("&8[&4&l!&8] &cGracz &4" + target + " &cnie jest zbanowany!"));
                return;
            }

            BanEntry entry = banList.getBanEntry(target);
            if (entry.getExpiration() != null && entry.getExpiration().before(new Date())) {
                sender.sendMessage(color("&8[&4&l!&8] &cBlokada podanego gracza zakończyła się!"));
                return;
            }

            sender.sendMessage(color(""));
            sender.sendMessage(color("&8&m--------&8[ &6BanInfo &8]&8&m--------"));
            sender.sendMessage(color(""));
            sender.sendMessage(color("&8>> &7Zbanowany: &6" + entry.getTarget()));
            sender.sendMessage(color("&8>> &7Przez: &6" + entry.getSource()));
            sender.sendMessage(color("&8>> &7Serwer: &6Wszystkie"));
            sender.sendMessage(color("&8>> &7Na: &6" + formatTime(entry.getExpiration())));
            sender.sendMessage(color("&8>> &7Powód: &6" + entry.getReason()));
            sender.sendMessage(color(""));
        }
    }

    private static Component color(String text) {
        return LegacyComponentSerializer.legacyAmpersand().deserialize(text);
    }

    private static Date parseTime(String time) {
        if (time.equals("0")) {
            return null;
        }
        long totalTime = 0L;
        Matcher m = Pattern.compile("(\\d+)([smhd])").matcher(time.toLowerCase());
        boolean found = false;

        while (m.find()) {
            long val = Long.parseLong(m.group(1));
            String unit = m.group(2);
            if (unit.equals("s")) totalTime += val * 1000L;
            else if (unit.equals("m")) totalTime += val * 60000L;
            else if (unit.equals("h")) totalTime += val * 3600000L;
            else if (unit.equals("d")) totalTime += val * 86400000L;
            found = true;
        }

        if (!found) return null;
        return new Date(System.currentTimeMillis() + totalTime);
    }

    private static String formatTime(Date date) {
        if (date == null) return "Na zawsze";
        return new SimpleDateFormat("dd.MM.yyyy HH:mm:ss").format(date);
    }
}