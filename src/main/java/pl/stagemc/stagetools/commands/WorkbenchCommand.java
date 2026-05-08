package pl.stagemc.stagetools.commands;

import dev.rollczi.litecommands.annotations.command.Command;
import dev.rollczi.litecommands.annotations.context.Context;
import dev.rollczi.litecommands.annotations.execute.Execute;
import dev.rollczi.litecommands.annotations.permission.Permission;
import org.bukkit.entity.Player;

@Command(name = "workbench", aliases = {"wb", "crafting"})
@Permission("stagetools.workbench")
public class WorkbenchCommand {

    @Execute
    public void execute(@Context Player player) {
        player.openWorkbench(null, true);
    }
}