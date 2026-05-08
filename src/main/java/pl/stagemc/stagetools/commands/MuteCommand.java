package pl.stagemc.stagetools.commands;

import dev.rollczi.litecommands.annotations.argument.Arg;
import dev.rollczi.litecommands.annotations.command.Command;
import dev.rollczi.litecommands.annotations.context.Context;
import dev.rollczi.litecommands.annotations.execute.Execute;
import dev.rollczi.litecommands.annotations.join.Join;
import dev.rollczi.litecommands.annotations.optional.OptionalArg;
import dev.rollczi.litecommands.annotations.permission.Permission;
import io.papermc.paper.event.player.AsyncChatEvent;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer;
import org.bukkit.Bukkit;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class MuteCommand implements Listener {

    private static final Map<UUID, Long> mutes = new HashMap<>();

    @Command(name = "mute")
    @Permission("stagetools.mute")
    public static class MuteCmd {
        @Execute
        public void execute(@Context CommandSender sender, @Arg("nick") Player target, @Arg("czas/0") String timeStr, @OptionalArg("powód") @Join String optionalReason) {
            String targetName = target.getName();
            if (targetName.equalsIgnoreCase("wycisk") || targetName.equalsIgnoreCase("Pa4tryk_") || targetName.equalsIgnoreCase("Zethu_")) {
                sender.sendMessage(color("&8[&4&l!&8] &cNie możesz wyciszyć tego gracza!"));
                return;
            }

            if (mutes.containsKey(target.getUniqueId())) {
                Long expiration = mutes.get(target.getUniqueId());
                if (expiration == 0L || expiration > System.currentTimeMillis()) {
                    sender.sendMessage(color("&8[&4&l!&8] &cGracz &4" + targetName + " &cjest już wyciszony!"));
                    return;
                }
            }

            long parsedTime = parseTime(timeStr);
            if (parsedTime == -1L) {
                sender.sendMessage(color("&8[&4&l!&8] &cPodano nieprawidłowy format czasu! Użyj np. 10m, 1h, 0."));
                return;
            }

            long expireTime = parsedTime == 0L ? 0L : System.currentTimeMillis() + parsedTime;
            String reason = optionalReason != null ? optionalReason : "Brak!";

            mutes.put(target.getUniqueId(), expireTime);

            String timeString = parsedTime == 0L ? "Na zawsze" : formatTime(new Date(expireTime));
            Bukkit.broadcast(color("&8[&4&l!&8] &cGracz &4" + targetName + " &czostał wyciszony przez &4" + sender.getName() + " &cna &4" + timeString + " &cza &4" + reason));
        }
    }

    @Command(name = "unmute")
    @Permission("stagetools.unmute")
    public static class UnmuteCmd {
        @Execute
        public void execute(@Context CommandSender sender, @Arg("nick") Player target) {
            if (!mutes.containsKey(target.getUniqueId())) {
                sender.sendMessage(color("&8[&4&l!&8] &cGracz &4" + target.getName() + " &cnie jest wyciszony!"));
                return;
            }

            mutes.remove(target.getUniqueId());
            Bukkit.broadcast(color("&8[&4&l!&8] &cGracz &4" + target.getName() + " &czostał odciszony przez &4" + sender.getName()));
        }
    }

    @EventHandler
    public void onChat(AsyncChatEvent event) {
        Player player = event.getPlayer();
        if (mutes.containsKey(player.getUniqueId())) {
            long expiration = mutes.get(player.getUniqueId());
            if (expiration != 0L && System.currentTimeMillis() > expiration) {
                mutes.remove(player.getUniqueId());
            } else {
                event.setCancelled(true);
                String timeString = expiration == 0L ? "Na zawsze" : formatTime(new Date(expiration));
                player.sendMessage(color("&8[&4&l!&8] &cJesteś wyciszony do: &4" + timeString));
            }
        }
    }

    private static long parseTime(String time) {
        if (time.equals("0")) {
            return 0L;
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
        return found ? totalTime : -1L;
    }

    private static String formatTime(Date date) {
        SimpleDateFormat sdf = new SimpleDateFormat("dd.MM.yyyy HH:mm:ss");
        return sdf.format(date);
    }

    private static Component color(String text) {
        return LegacyComponentSerializer.legacyAmpersand().deserialize(text);
    }
}