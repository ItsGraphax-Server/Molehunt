package de.itsgraphax.molehunt.misc;

import org.bukkit.Bukkit;
import org.bukkit.GameMode;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;

import static de.itsgraphax.molehunt.Molehunt.mhp;

public class JoinListener implements Listener {
    @EventHandler
    void onJoin(PlayerJoinEvent event) {
        Player player = event.getPlayer();

        if (mhp.data == null) {
            player.setGameMode(GameMode.ADVENTURE);
            player.setHealth(20);
        } else {
            var role = mhp.settings.getRole(player);
            role.onGet(player);

            if (role.anonymous) event.joinMessage(null);

            for (var pI : Bukkit.getOnlinePlayers()) {
                if (role.anonymous) player.unlistPlayer(pI);
            }
        }
    }

    @EventHandler
    void onLeave(PlayerQuitEvent event) {
        Player player = event.getPlayer();

        if (mhp.data != null) {
            var role = mhp.settings.getRole(player);

            if (role.anonymous) event.quitMessage(null);
        }
    }
}
