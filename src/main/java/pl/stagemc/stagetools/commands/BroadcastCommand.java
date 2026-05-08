package pl.stagemc.stagetools.commands;

import dev.rollczi.litecommands.annotations.argument.Arg;
import dev.rollczi.litecommands.annotations.command.Command;
import dev.rollczi.litecommands.annotations.execute.Execute;
import dev.rollczi.litecommands.annotations.join.Join;
import dev.rollczi.litecommands.annotations.permission.Permission;
import net.kyori.adventure.bossbar.BossBar;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer;
import net.kyori.adventure.title.Title;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitRunnable;
import pl.stagemc.stagetools.StageTools;

import java.time.Duration;

@Command(name = "broadcast", aliases = {"bc", "alert"})
@Permission("stagetools.broadcast")
public class BroadcastCommand {

    private final StageTools plugin;

    public BroadcastCommand(StageTools plugin) {
        this.plugin = plugin;
    }

    @Execute(name = "chat")
    public void executeChat(@Join("wiadomość") String message) {
        Bukkit.broadcast(color(message));
    }

    @Execute(name = "title")
    public void executeTitle(@Join("wiadomość") String message) {
        Component mainTitle = color("&4ALERT");
        Component subTitle = color(message);

        Title.Times times = Title.Times.times(Duration.ofMillis(500), Duration.ofMillis(3500), Duration.ofMillis(1000));
        Title title = Title.title(mainTitle, subTitle, times);

        for (Player player : Bukkit.getOnlinePlayers()) {
            player.showTitle(title);
        }
    }

    @Execute(name = "actionbar")
    public void executeActionbar(@Arg("czas") int seconds, @Join("wiadomość") String message) {
        Component component = color(message);

        new BukkitRunnable() {
            int ticks = seconds * 20;

            @Override
            public void run() {
                if (ticks <= 0) {
                    this.cancel();
                    return;
                }
                for (Player player : Bukkit.getOnlinePlayers()) {
                    player.sendActionBar(component);
                }
                ticks -= 20;
            }
        }.runTaskTimer(plugin, 0L, 20L);
    }

    @Execute(name = "bossbar")
    public void executeBossbar(@Arg("czas") int seconds, @Join("wiadomość") String message) {
        Component component = color(message);
        BossBar bossBar = BossBar.bossBar(component, 1.0f, BossBar.Color.RED, BossBar.Overlay.PROGRESS);

        for (Player player : Bukkit.getOnlinePlayers()) {
            player.showBossBar(bossBar);
        }

        if (seconds > 0) {
            Bukkit.getScheduler().runTaskLater(plugin, () -> {
                for (Player player : Bukkit.getOnlinePlayers()) {
                    player.hideBossBar(bossBar);
                }
            }, seconds * 20L);
        }
    }

    private Component color(String text) {
        return LegacyComponentSerializer.legacyAmpersand().deserialize(text);
    }
}