package com.azox.nuke.command;

import com.azox.nuke.AzoxNukePlugin;
import lombok.NoArgsConstructor;
import org.bukkit.FluidCollisionMode;
import org.bukkit.Location;
import org.bukkit.block.Block;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Arrow;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.Player;
import org.bukkit.entity.minecart.ExplosiveMinecart;
import org.bukkit.util.Vector;
import org.jetbrains.annotations.NotNull;

@NoArgsConstructor
public final class NukeMinecartCommand implements CommandExecutor {

    private static final int SPAWN_COUNT = 555;
    private static final int DELAY_TICKS = 40;

    @Override
    public boolean onCommand(
            final @NotNull CommandSender commandSender,
            final @NotNull Command command,
            final @NotNull String label,
            final String @NotNull [] arguments
    ) {
        if (!(commandSender instanceof final Player player)) {
            commandSender.sendMessage("Only players can use this command.");
            return true;
        }

        final Block targetBlock = player.getTargetBlockExact(150, FluidCollisionMode.NEVER);
        if (targetBlock == null) {
            player.sendMessage("No target block found in sight range.");
            return true;
        }

        final Location spawnLocation = targetBlock.getLocation().add(0.5D, 1.0D, 0.5D);
        for (int spawnIndex = 0; spawnIndex < SPAWN_COUNT; spawnIndex++) {
            final ExplosiveMinecart explosiveMinecart = (ExplosiveMinecart) player.getWorld().spawnEntity(spawnLocation, EntityType.TNT_MINECART);
            explosiveMinecart.setFuseTicks(-1);
        }

        player.sendMessage("Spawned " + SPAWN_COUNT + " TNT minecarts. Launching arrow in 2 seconds...");

        final AzoxNukePlugin azoxNukePlugin = AzoxNukePlugin.getInstance();
        if (azoxNukePlugin == null) {
            player.sendMessage("Plugin instance is unavailable.");
            return true;
        }

        azoxNukePlugin.getServer().getScheduler().runTaskLater(azoxNukePlugin, () -> {
            final Location playerEyeLocation = player.getEyeLocation();
            final Vector arrowDirection = spawnLocation.toVector().subtract(playerEyeLocation.toVector()).normalize();
            final Arrow arrow = player.getWorld().spawnArrow(playerEyeLocation, arrowDirection, 3.5F, 0.0F);
            arrow.setFireTicks(20 * 30);
        }, DELAY_TICKS);

        return true;
    }
}
