package de.itsgraphax.molehunt.game;

import org.bukkit.GameRules;
import org.bukkit.HeightMap;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.bukkit.block.data.type.EndPortalFrame;

import static de.itsgraphax.molehunt.Molehunt.mhp;

public class WorldPreparer {
    private static void setupWorld(World world) {
        world.setGameRule(GameRules.SHOW_ADVANCEMENT_MESSAGES, mhp.settings.advancements);
        world.setGameRule(GameRules.SHOW_DEATH_MESSAGES, mhp.settings.deathMessages);
        world.setGameRule(GameRules.IMMEDIATE_RESPAWN, true);
        world.setDifficulty(mhp.settings.difficulty);
        world.getWorldBorder().setSize(mhp.settings.worldBorder);
    }

    private static void buildEndPortal() {
        var world = mhp.wm.overworld;

        world.getChunkAtAsync(0, 0, true, _ -> {
            int y = world.getHighestBlockYAt(0, 0, HeightMap.MOTION_BLOCKING) + 1;

            for (int i = -1; i <= 1; i++) {
                setPortalFrame(i, y, -2, BlockFace.SOUTH);
                setPortalFrame(i, y, 2, BlockFace.NORTH);
                setPortalFrame(-2, y, i, BlockFace.EAST);
                setPortalFrame(2, y, i, BlockFace.WEST);
            }
        });
    }

    private static void setPortalFrame(int x, int y, int z, BlockFace facing) {
        Block block = mhp.wm.overworld.getBlockAt(x, y, z);
        block.setType(Material.END_PORTAL_FRAME);

        EndPortalFrame data = (EndPortalFrame) block.getBlockData();
        data.setFacing(facing);

        block.setBlockData(data);
    }

    public static void prepareWorlds() {
        setupWorld(mhp.wm.overworld);
        setupWorld(mhp.wm.nether);
        setupWorld(mhp.wm.end);

        buildEndPortal();

        GameManager.countdown(GameManager.COUNTDOWN_SECONDS);
    }
}
