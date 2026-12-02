package de.itsgraphax.molehunt.misc;

import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockExplodeEvent;

import static de.itsgraphax.molehunt.Molehunt.mhp;

public class DisableBedBombs implements Listener {
    @EventHandler
    void onBlockExplode(BlockExplodeEvent event) {
        if (mhp.settings.bedBombs) return;
        if (event.getBlock().getType().toString().contains("BED")) event.setCancelled(true);
    }
}
