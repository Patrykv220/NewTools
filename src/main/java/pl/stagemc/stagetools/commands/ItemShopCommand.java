package pl.stagemc.stagetools.commands;

import dev.rollczi.litecommands.annotations.argument.Arg;
import dev.rollczi.litecommands.annotations.command.Command;
import dev.rollczi.litecommands.annotations.context.Context;
import dev.rollczi.litecommands.annotations.execute.Execute;
import dev.rollczi.litecommands.annotations.optional.OptionalArg;
import dev.rollczi.litecommands.annotations.permission.Permission;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer;
import org.bukkit.BanList;
import org.bukkit.Bukkit;
import org.bukkit.command.CommandSender;

@Command(name = "itemshop", aliases = {"is"})
@Permission("stagetools.itemshop")
public class ItemShopCommand {

    @Execute
    public void execute(@Context CommandSender sender, @Arg("typ(vip/mvip/champion/case/egg/unban)") String type, @Arg("nick") String target, @OptionalArg("ilość") Integer optionalAmount) {
        String lowerType = type.toLowerCase();
        int amount = optionalAmount != null ? optionalAmount : 1;

        switch (lowerType) {
            case "vip" -> {
                Bukkit.dispatchCommand(Bukkit.getConsoleSender(), "lp user " + target + " parent add vip");
                broadcastPurchase(target, "&7range &eVIP&7!");
            }
            case "mvip" -> {
                Bukkit.dispatchCommand(Bukkit.getConsoleSender(), "lp user " + target + " parent add mvip");
                broadcastPurchase(target, "&7range &5MVIP&7!");
            }
            case "champion" -> {
                Bukkit.dispatchCommand(Bukkit.getConsoleSender(), "lp user " + target + " parent add champion");
                broadcastPurchase(target, "&6CHAMPION&7!");
            }
            case "case" -> {
                Bukkit.dispatchCommand(Bukkit.getConsoleSender(), "give " + target + " chest " + amount);
                broadcastPurchase(target, "&6Magiczne Skrzynie x" + amount + "&7!");
            }
            case "egg" -> {
                Bukkit.dispatchCommand(Bukkit.getConsoleSender(), "give " + target + " dragon_egg " + amount);
                broadcastPurchase(target, "&6Magiczne Jajko x" + amount + "&7!");
            }
            case "unban" -> {
                Bukkit.getBanList(BanList.Type.NAME).pardon(target);
                broadcastPurchase(target, "&6UNBANA&7!");
            }
            default -> sender.sendMessage(color("&8[&4&l!&8] &cPoprawne użycie: &4/itemshop <vip/mvip/champion/case/egg/unban> <nick> [ilość]"));
        }
    }

    private void broadcastPurchase(String playerName, String message) {
        Bukkit.broadcast(color(""));
        Bukkit.broadcast(color("&7Gracz &e" + playerName + " &7zakupił " + message));
        Bukkit.broadcast(color("&aNasz ItemShop dostępny jest pod adresem &2www.stagemc.pl"));
        Bukkit.broadcast(color(""));
    }

    private Component color(String text) {
        return LegacyComponentSerializer.legacyAmpersand().deserialize(text);
    }
}