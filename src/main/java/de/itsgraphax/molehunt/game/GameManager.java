package de.itsgraphax.molehunt.game;

import de.itsgraphax.molehunt.Utils;
import de.itsgraphax.molehunt.data.GameData;
import de.itsgraphax.molehunt.data.RoleConfiguration;
import net.kyori.adventure.key.Key;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.title.Title;
import org.bukkit.Bukkit;

import java.time.Duration;
import java.util.ArrayList;

import static de.itsgraphax.molehunt.Molehunt.mhp;

public class GameManager {
    public static final int COUNTDOWN_SECONDS = 5;

    public static void startGame() {
        PlayerPreparer.preparePlayers(new ArrayList<>(Bukkit.getOnlinePlayers()), 0);
    }

    public static void endGame(RoleConfiguration winner) {
        for (var pI : Bukkit.getOnlinePlayers()) mhp.settings.getRole("spectator").onGet(pI);

        mhp.wm.deleteAllWorlds();

        Utils.playGlobalSound(Key.key("entity.wither.death"), 1, 1);
        Utils.onlineAudience().showTitle(Title.title(
                winner.getName().append(Component.text("s")),
                Component.text("win the game!"),
                Title.Times.times(Duration.ofSeconds(1), Duration.ofSeconds(2), Duration.ofSeconds(1))
        ));

        mhp.data = null;
    }


    public static void countdown(int remaining) {
        if (remaining <= 0) {
            beginGame();
            return;
        }

        Utils.onlineAudience().showTitle(Title.title(
                Component.text(remaining, NamedTextColor.RED),
                Component.text("Game starting in"),
                Title.Times.times(
                        Duration.ZERO,
                        Duration.ofSeconds(2),
                        Duration.ZERO
                )
        ));

        Utils.playGlobalSound(
                Key.key("entity.wither.shoot"),
                0.5f,
                1.4f - remaining * 0.1f
        );

        Bukkit.getScheduler().runTaskLater(
                mhp,
                task -> countdown(remaining - 1),
                20L
        );
    }

    private static void beginGame() {
        Utils.playGlobalSound(Key.key("entity.wither.spawn"), 1f, 1f);

        mhp.data = new GameData();

        for (var player : Bukkit.getOnlinePlayers()) {
            mhp.data.announceRole(player);
        }
    }
}
