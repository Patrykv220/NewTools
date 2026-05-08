package pl.stagemc.stagetools.commands;

import dev.rollczi.litecommands.annotations.argument.Arg;
import dev.rollczi.litecommands.annotations.command.Command;
import dev.rollczi.litecommands.annotations.context.Context;
import dev.rollczi.litecommands.annotations.execute.Execute;
import dev.rollczi.litecommands.annotations.permission.Permission;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer;
import org.bukkit.Bukkit;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.block.BlockPlaceEvent;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.event.player.PlayerMoveEvent;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Command(name = "freeze")
@Permission("stagetools.freeze")
public class FreezeCommand implements Listener {

    private static long freezeUntil = 0L;

    @Execute
    public void execute(@Context CommandSender sender, @Arg("czas/0") String timeStr) {
        long addTime = parseTime(timeStr);

        if (addTime == 0L) {
            freezeUntil = 0L;
            Bukkit.broadcast(color("&8[&6&l!&8] &7Serwer został &aodmrożony &7przez administrację!"));
            return;
        }

        if (addTime == -1L) {
            sender.sendMessage(color("&8[&4&l!&8] &cPodano nieprawidłowy format czasu! Użyj np. 10m, 1h, 30s."));
            return;
        }

        freezeUntil = System.currentTimeMillis() + addTime;
        Bukkit.broadcast(color("&8[&6&l!&8] &7Serwer został &czamrożony &7przez administrację!"));
        sender.sendMessage(color("&8[&6&l!&8] &7Ustawiłeś zamrożenie na podany czas."));
    }

    private boolean isFrozen() {
        return freezeUntil > 0 && System.currentTimeMillis() < freezeUntil;
    }

    @EventHandler
    public void onMove(PlayerMoveEvent event) {
        if (isFrozen() && !event.getPlayer().hasPermission("stagetools.freeze.bypass")) {
            if (event.getFrom().getX() != event.getTo().getX() || event.getFrom().getZ() != event.getTo().getZ()) {
                event.getPlayer().teleport(event.getFrom());
            }
        }
    }

    @EventHandler
    public void onBlockBreak(BlockBreakEvent event) {
        if (isFrozen() && !event.getPlayer().hasPermission("stagetools.freeze.bypass")) {
            event.setCancelled(true);
        }
    }

    @EventHandler
    public void onBlockPlace(BlockPlaceEvent event) {
        if (isFrozen() && !event.getPlayer().hasPermission("stagetools.freeze.bypass")) {
            event.setCancelled(true);
        }
    }

    @EventHandler
    public void onInteract(PlayerInteractEvent event) {
        if (isFrozen() && !event.getPlayer().hasPermission("stagetools.freeze.bypass")) {
            event.setCancelled(true);
        }
    }

    @EventHandler
    public void onDamage(EntityDamageEvent event) {
        if (isFrozen()) {
            if (event.getEntity() instanceof Player player) {
                if (!player.hasPermission("stagetools.freeze.bypass")) {
                    event.setCancelled(true);
                }
            } else {
                event.setCancelled(true);
            }
        }
    }

    private long parseTime(String time) {
        if (time.equals("0") || time.equalsIgnoreCase("off")) {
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

    private Component color(String text) {
        return LegacyComponentSerializer.legacyAmpersand().deserialize(text);
    }
}