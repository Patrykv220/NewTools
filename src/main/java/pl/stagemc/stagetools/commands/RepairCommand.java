package pl.stagemc.stagetools.commands;

import dev.rollczi.litecommands.annotations.command.Command;
import dev.rollczi.litecommands.annotations.context.Context;
import dev.rollczi.litecommands.annotations.execute.Execute;
import dev.rollczi.litecommands.annotations.permission.Permission;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.Damageable;
import org.bukkit.inventory.meta.ItemMeta;

public class RepairCommand {

    @Command(name = "repair")
    @Permission("stagetools.repair")
    public static class RepairCmd {
        @Execute
        public void executeRepair(@Context Player player) {
            ItemStack item = player.getInventory().getItemInMainHand();

            if (!canRepair(item)) {
                player.sendMessage(color("&8[&4&l!&8] &cTego przedmiotu nie mozesz naprawic!"));
                return;
            }
            if (item.getEnchantmentLevel(Enchantment.DIG_SPEED) == 6) {
                player.sendMessage(color("&8[&4&l!&8] &cTen przedmiot możesz naprawić tylko przez: &4/naprawkilof"));
                return;
            }

            Damageable meta = (Damageable) item.getItemMeta();
            if (meta.getDamage() == 0) {
                player.sendMessage(color("&8[&4&l!&8] &cTen przedmiot jest już naprawiony"));
                return;
            }

            meta.setDamage(0);
            item.setItemMeta((ItemMeta) meta);

            player.playSound(player.getLocation(), Sound.BLOCK_ANVIL_USE, 1.0F, 1.0F);
            player.sendTitle(color("&6REPAIR").toString(), color("&fPomyślnie naprawiono przedmiot!").toString(), 10, 70, 20);
        }

        @Execute(name = "all")
        @Permission("stagetools.repairall")
        public void executeRepairAll(@Context Player player) {
            boolean repaired = false;

            for (ItemStack content : player.getInventory().getContents()) {
                if (canRepair(content)) {
                    Damageable meta = (Damageable) content.getItemMeta();
                    if (meta.getDamage() > 0) {
                        meta.setDamage(0);
                        content.setItemMeta((ItemMeta) meta);
                        repaired = true;
                    }
                }
            }

            if (repaired) {
                player.updateInventory();
                player.playSound(player.getLocation(), Sound.BLOCK_ANVIL_USE, 1.0F, 1.0F);
                player.sendTitle(color("&6REPAIR").toString(), color("&fNaprawiono wszystkie twoje przedmioty").toString(), 10, 70, 20);
            } else {
                player.sendMessage(color("&8[&4&l!&8] &cŻadne twoje przedmioty nie wymagały naprawy."));
            }
        }
    }

    @Command(name = "naprawkilof")
    @Permission("stagetools.player")
    public static class NaprawKilofCmd {
        @Execute
        public void executeNaprawKilof(@Context Player player) {
            ItemStack item = player.getInventory().getItemInMainHand();

            if (item.getType() != Material.DIAMOND_PICKAXE) {
                player.sendMessage(color("&8[&4&l!&8] &cNie trzymasz diamentowego kilofa w ręce"));
                return;
            }

            Damageable meta = (Damageable) item.getItemMeta();
            if (meta.getDamage() == 0) {
                player.sendMessage(color("&8[&4&l!&8] &cTwój kilof nie jest zniszczony!"));
                return;
            }

            if (item.getEnchantmentLevel(Enchantment.DIG_SPEED) == 6) {
                if (!player.getInventory().containsAtLeast(new ItemStack(Material.DIAMOND_BLOCK), 24) || !player.getInventory().containsAtLeast(new ItemStack(Material.GOLD_BLOCK), 16)) {
                    player.sendMessage(color("&8[&4&l!&8] &cAby naprawić kilof potrzebujesz: &424x Diamentowe bloki, 16x Złote bloki"));
                    return;
                }
                player.getInventory().removeItem(new ItemStack(Material.DIAMOND_BLOCK, 24));
                player.getInventory().removeItem(new ItemStack(Material.GOLD_BLOCK, 16));

                meta.setDamage(0);
                item.setItemMeta((ItemMeta) meta);

                player.playSound(player.getLocation(), Sound.BLOCK_ANVIL_USE, 1.0F, 1.0F);
                player.sendTitle(color("&6NAPRAWKILOF").toString(), color("&fTwój kilof 6/3/3 został naprawiony!").toString(), 10, 70, 20);
                return;
            }

            if (!player.getInventory().containsAtLeast(new ItemStack(Material.DIAMOND_BLOCK), 5) || !player.getInventory().containsAtLeast(new ItemStack(Material.EMERALD_BLOCK), 5)) {
                player.sendMessage(color("&8[&4&l!&8] &cAby naprawić kilof potrzebujesz: &45x Diamentowe bloki, 5x Szmaragdowe bloki"));
                return;
            }

            player.getInventory().removeItem(new ItemStack(Material.DIAMOND_BLOCK, 5));
            player.getInventory().removeItem(new ItemStack(Material.EMERALD_BLOCK, 5));

            meta.setDamage(0);
            item.setItemMeta((ItemMeta) meta);

            player.playSound(player.getLocation(), Sound.BLOCK_ANVIL_USE, 1.0F, 1.0F);
            player.sendTitle(color("&6NAPRAWKILOF").toString(), color("&fTwój kilof został naprawiony!").toString(), 10, 70, 20);
        }
    }

    private static boolean canRepair(ItemStack item) {
        if (item == null || item.getType() == Material.AIR) {
            return false;
        }
        return item.getItemMeta() instanceof Damageable && item.getType().getMaxDurability() > 0;
    }

    private static Component color(String text) {
        return LegacyComponentSerializer.legacyAmpersand().deserialize(text);
    }
}