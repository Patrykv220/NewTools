package pl.stagemc.stagetools.commands;

import dev.rollczi.litecommands.annotations.command.Command;
import dev.rollczi.litecommands.annotations.context.Context;
import dev.rollczi.litecommands.annotations.execute.Execute;
import dev.rollczi.litecommands.annotations.permission.Permission;
import net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;

@Command(name = "kosz", aliases = {"bin", "smietnik"})
@Permission("stagetools.player")
public class BinCommand {

    @Execute
    public void execute(@Context Player player) {
        Inventory kosz = Bukkit.createInventory(null, 54, LegacyComponentSerializer.legacyAmpersand().deserialize("&6Smietnik"));
        player.openInventory(kosz);
    }
}