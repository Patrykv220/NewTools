package pl.stagemc.stagetools.commands;

import dev.rollczi.litecommands.annotations.command.Command;
import dev.rollczi.litecommands.annotations.context.Context;
import dev.rollczi.litecommands.annotations.execute.Execute;
import dev.rollczi.litecommands.annotations.permission.Permission;
import io.papermc.paper.event.player.AsyncChatEvent;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer;
import org.bukkit.Bukkit;
import org.bukkit.command.CommandSender;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;

@Command(name = "chat")
@Permission("stagetools.chat")
public class ChatCommand implements Listener {

    private static boolean chatEnabled = true;

    @Execute(name = "on")
    public void executeOn(@Context CommandSender sender) {
        if (chatEnabled) {
            sender.sendMessage(color("&8[&4&l!&8] &cChat serwerowy jest już &4włączony!"));
            return;
        }
        sendEmptyLines(30);
        chatEnabled = true;
        Bukkit.broadcast(color("&8[&4&l!&8] &cChat serwerowy został &4włączony &cprzez &4administracje!"));
    }

    @Execute(name = "off")
    public void executeOff(@Context CommandSender sender) {
        if (!chatEnabled) {
            sender.sendMessage(color("&8[&4&l!&8] &cChat serwerowy jest już &4wyłączony!"));
            return;
        }
        sendEmptyLines(30);
        chatEnabled = false;
        Bukkit.broadcast(color("&8[&4&l!&8] &cChat serwerowy został &4wyłączony &cprzez &4administracje!"));
    }

    @Execute(name = "clear")
    public void executeClear() {
        sendEmptyLines(80);
        Bukkit.broadcast(color("&8[&4&l!&8] &cChat serwerowy został &4wyczyszczony &cprzez &4administracje!"));
    }

    private void sendEmptyLines(int amount) {
        for (int i = 0; i < amount; i++) {
            Bukkit.broadcast(Component.empty());
        }
    }

    @EventHandler
    public void onPlayerChat(AsyncChatEvent event) {
        if (!chatEnabled && !event.getPlayer().hasPermission("stagetools.chat.bypass")) {
            event.setCancelled(true);
            event.getPlayer().sendMessage(color("&8[&4&l!&8] &cChat serwerowy jest aktualnie wyłączony!"));
        }
    }

    private Component color(String text) {
        return LegacyComponentSerializer.legacyAmpersand().deserialize(text);
    }
}