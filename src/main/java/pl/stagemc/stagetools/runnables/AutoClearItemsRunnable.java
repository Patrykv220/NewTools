package pl.stagemc.stagetools.runnables;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer;
import org.bukkit.Bukkit;
import org.bukkit.World;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Item;
import org.bukkit.plugin.Plugin;
import org.bukkit.scheduler.BukkitRunnable;

public class AutoClearItemsRunnable extends BukkitRunnable {

    private int clearItemTime = 600;

    public AutoClearItemsRunnable(Plugin plugin) {
        this.runTaskTimer(plugin, 20L, 20L);
    }

    @Override
    public void run() {
        clearItemTime--;

        if (clearItemTime == 30 || clearItemTime == 15 || clearItemTime == 10 || (clearItemTime <= 5 && clearItemTime > 0)) {
            Bukkit.broadcast(color("&8>> &7Przedmioty z ziemi zostaną usunięte za &6" + clearItemTime + " &7sekund"));
        } else if (clearItemTime <= 0) {
            for (World world : Bukkit.getWorlds()) {
                for (Entity entity : world.getEntities()) {
                    if (entity instanceof Item) {
                        entity.remove();
                    }
                }
            }
            clearItemTime = 600;
            Bukkit.broadcast(color("&8>> &aPrzedmioty z ziemi zostały usunięte!"));
        }
    }

    private Component color(String text) {
        return LegacyComponentSerializer.legacyAmpersand().deserialize(text);
    }
}