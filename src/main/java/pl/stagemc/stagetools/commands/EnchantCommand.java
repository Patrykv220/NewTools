package pl.stagemc.stagetools.commands;

import dev.rollczi.litecommands.annotations.argument.Arg;
import dev.rollczi.litecommands.annotations.command.Command;
import dev.rollczi.litecommands.annotations.context.Context;
import dev.rollczi.litecommands.annotations.execute.Execute;
import dev.rollczi.litecommands.annotations.permission.Permission;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

@Command(name = "enchant")
@Permission("stagetools.enchant")
public class EnchantCommand {

    @Execute
    public void execute(@Context Player player, @Arg("enchant") String enchantName, @Arg("poziom") int level) {
        ItemStack item = player.getInventory().getItemInMainHand();
        if (item.getType() == Material.AIR) {
            player.sendMessage(color("&8[&4&l!&8] &cNie masz żadnego przedmiotu w ręce!"));
            return;
        }

        String formattedName = enchantName.toUpperCase().replace("-", "_");
        Enchantment enchant = Enchantment.getByKey(NamespacedKey.minecraft(formattedName.toLowerCase()));

        if (enchant == null) {
            enchant = Enchantment.getByName(formattedName);
        }

        if (enchant == null) {
            player.sendMessage(color("&8[&4&l!&8] &cNie znaleziono podanego enchantu! Użyj oficjalnych nazw z Minecrafta."));
            return;
        }

        item.addUnsafeEnchantment(enchant, level);
        player.sendMessage(color("&8[&a&l!&8] &aPomyślnie zenchantowano przedmiot!"));
    }

    private Component color(String text) {
        return LegacyComponentSerializer.legacyAmpersand().deserialize(text);
    }
}