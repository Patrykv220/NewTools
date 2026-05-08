package pl.stagemc.stagetools;

import dev.rollczi.litecommands.LiteCommands;
import dev.rollczi.litecommands.bukkit.LiteBukkitFactory;
import org.bukkit.command.CommandSender;
import org.bukkit.plugin.java.JavaPlugin;
import pl.stagemc.stagetools.commands.*;
import pl.stagemc.stagetools.listeners.CommandListener;
import pl.stagemc.stagetools.runnables.AutoClearItemsRunnable;

public final class StageTools extends JavaPlugin {

    private LiteCommands<CommandSender> liteCommands;

    @Override
    public void onEnable() {
        getServer().getMessenger().registerOutgoingPluginChannel(this, "BungeeCord");

        ChatCommand chatCommand = new ChatCommand();
        FreezeCommand freezeCommand = new FreezeCommand();
        GodCommand godCommand = new GodCommand();
        MuteCommand muteCommand = new MuteCommand();
        VanishCommand vanishCommand = new VanishCommand(this);

        InspectionCommand inspectionCommand = new InspectionCommand();
        SpawnCommand spawnCommand = new SpawnCommand(this);
        TpaCommand tpaCommand = new TpaCommand(this);

        this.liteCommands = LiteBukkitFactory.builder("stagemc-tools", this)
                .commands(
                        new AdminChatCommand(),
                        new BanCommand.BanCmd(),
                        new BanCommand.UnbanCmd(),
                        new BanCommand.BanInfoCmd(),
                        new BinCommand(),
                        new BroadcastCommand(this),
                        chatCommand,
                        new ClearCommand(),
                        new DayCommand(),
                        new EnchantCommand(),
                        new EnderChestCommand(),
                        new FlyCommand(),
                        freezeCommand,
                        new GameModeCommand(),
                        godCommand,
                        new HealCommand(),
                        new HelpOPCommand(),
                        new IgnoreCommand(),
                        inspectionCommand.new SprawdzCmd(),
                        inspectionCommand.new CzystyCmd(),
                        inspectionCommand.new PrzyznajeSieCmd(),
                        new InvseeCommand(),
                        new ItemShopCommand(),
                        new KickCommand.KickCmd(),
                        new KickCommand.KickAllCmd(),
                        new LobbyCommand(this),
                        new MessageCommand.MsgCmd(),
                        new MessageCommand.ReplyCmd(),
                        new MuteCommand.MuteCmd(),
                        new MuteCommand.UnmuteCmd(),
                        new RepairCommand.RepairCmd(),
                        new RepairCommand.NaprawKilofCmd(),
                        spawnCommand.new SpawnCmd(),
                        spawnCommand.new SetSpawnCmd(),
                        new SpeedCommand(),
                        new TeleportCommand.TpCmd(),
                        new TeleportCommand.TpPosCmd(),
                        new TeleportCommand.TpHereCmd(),
                        tpaCommand.new TpaCmd(),
                        tpaCommand.new TpAcceptCmd(),
                        vanishCommand,
                        new WorkbenchCommand()
                )
                .build();

        new AutoClearItemsRunnable(this);

        getServer().getPluginManager().registerEvents(new CommandListener(), this);
        getServer().getPluginManager().registerEvents(chatCommand, this);
        getServer().getPluginManager().registerEvents(freezeCommand, this);
        getServer().getPluginManager().registerEvents(godCommand, this);
        getServer().getPluginManager().registerEvents(muteCommand, this);
        getServer().getPluginManager().registerEvents(vanishCommand, this);

        getLogger().info("Plugin StageTools zostal pomyslnie wlaczony!");
    }

    @Override
    public void onDisable() {
        if (this.liteCommands != null) {
            this.liteCommands.unregister();
        }

        getLogger().info("Plugin StageTools zostal wylaczony!");
    }
}