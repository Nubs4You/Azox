package com.azox.nuke;

import com.azox.nuke.command.NukeCrystalCommand;
import com.azox.nuke.command.NukeMinecartCommand;
import org.bukkit.command.PluginCommand;
import org.bukkit.plugin.java.JavaPlugin;

public final class AzoxNukePlugin extends JavaPlugin {

    private static AzoxNukePlugin instance;

    public static AzoxNukePlugin getInstance() {
        return instance;
    }

    @Override
    public void onEnable() {
        instance = this;
        this.registerCommands();
        this.getLogger().info("AzoxNukePlugin enabled.");
    }

    @Override
    public void onDisable() {
        this.getLogger().info("AzoxNukePlugin disabled.");
    }

    private void registerCommands() {
        final PluginCommand nukeMinecartCommand = this.getCommand("nukeminecart");
        if (nukeMinecartCommand != null) {
            nukeMinecartCommand.setExecutor(new NukeMinecartCommand());
        } else {
            this.getLogger().severe("Command 'nukeminecart' is missing in plugin.yml.");
        }

        final PluginCommand nukeCrystalCommand = this.getCommand("nukecrystal");
        if (nukeCrystalCommand != null) {
            nukeCrystalCommand.setExecutor(new NukeCrystalCommand());
        } else {
            this.getLogger().severe("Command 'nukecrystal' is missing in plugin.yml.");
        }
    }
}
