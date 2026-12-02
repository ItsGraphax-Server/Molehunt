package de.itsgraphax.molehunt.game;

import org.bukkit.Bukkit;
import org.bukkit.HeightMap;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.entity.Player;

import java.util.List;
import java.util.function.Consumer;

import static de.itsgraphax.molehunt.Molehunt.mhp;

public class PlayerPreparer {
    public static void preparePlayers(List<? extends Player> players, int i) {
        if (i >= players.size()) {
            WorldPreparer.prepareWorlds();
            return;
        }

        var pI = players.get(i);

        GameUtils.resetPlayer(pI);

        getAndLoadPlayerSpawnAsync(i, players.size(), spawn -> {
            spawn.getBlock().setType(Material.BEDROCK);
            spawn.add(0, 1, 0);

            pI.setRespawnLocation(spawn);

            pI.teleportAsync(spawn).thenAccept(success ->
                    Bukkit.getScheduler().runTask(mhp, task -> {
                        if (!success) mhp.getComponentLogger().warn("Failed to tp {}", pI.getName());

                        preparePlayers(players, i + 1);
                    })
            );
        });
    }

    private static void getAndLoadPlayerSpawnAsync(int i, int n, Consumer<Location> then) {
        var world = mhp.wm.overworld;

        double angle = 2 * Math.PI * i / n;

        int x = (int) Math.round(mhp.settings.spawnRadius * Math.cos(angle));
        int z = (int) Math.round(mhp.settings.spawnRadius * Math.sin(angle));

        world.getChunkAtAsync(x >> 4, z >> 4, true, _ -> {
            int y = world.getHighestBlockYAt(x, z, HeightMap.MOTION_BLOCKING);

            var spawn = new Location(world, x + 0.5, y, z + 0.5);
            then.accept(spawn);
        });
    }
}
