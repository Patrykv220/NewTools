package pl.stagemc.stagetools.commands;

import dev.rollczi.litecommands.annotations.command.Command;
import dev.rollczi.litecommands.annotations.context.Context;
import dev.rollczi.litecommands.annotations.execute.Execute;
import dev.rollczi.litecommands.annotations.permission.Permission;
import dev.triumphteam.gui.builder.item.ItemBuilder;
import dev.triumphteam.gui.guis.Gui;
import dev.triumphteam.gui.guis.GuiItem;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer;
import org.bukkit.Material;
import org.bukkit.entity.Player;

@Command(name = "menu")
@Permission("stagetools.player")
public class MenuCommand {

    @Execute
    public void execute(@Context Player player) {
        Gui gui = Gui.gui()
                .title(color("&6&lMENU SERWERA"))
                .rows(3)
                .disableAllInteractions()
                .create();

        GuiItem survivalItem = ItemBuilder.from(Material.DIAMOND_SWORD)
                .name(color("&a&lSURVIVAL"))
                .lore(color("&7Kliknij, aby dolaczyc!"))
                .asGuiItem(event -> {
                    player.performCommand("spawn");
                    player.sendMessage(color("&aTeleportacja..."));
                    gui.close(player);
                });

        GuiItem closeItem = ItemBuilder.from(Material.BARRIER)
                .name(color("&c&lZAMKNIJ"))
                .asGuiItem(event -> gui.close(player));

        gui.setItem(13, survivalItem);
        gui.setItem(26, closeItem);

        gui.open(player);
    }

    private Component color(String text) {
        return LegacyComponentSerializer.legacyAmpersand().deserialize(text);
    }
}