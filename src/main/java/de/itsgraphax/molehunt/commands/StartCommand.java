
package de.itsgraphax.molehunt.commands;

import de.itsgraphax.molehunt.game.GameManager;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.strokkur.commands.Command;
import net.strokkur.commands.Executes;
import net.strokkur.commands.paper.RequiresOP;
import org.bukkit.Bukkit;
import org.bukkit.command.CommandSender;

import java.util.ArrayList;

import static de.itsgraphax.molehunt.Molehunt.mhp;

@Command("start")
@RequiresOP
public class StartCommand {
    @Executes
    void start(CommandSender s) {
        if (mhp.data != null) {
            s.sendMessage(Component.text("A game is already running! Stop it using /mh stopgame", NamedTextColor.RED));
            return;
        }

        var players = new ArrayList<>(Bukkit.getOnlinePlayers());

        int assignedRoles = mhp.settings.getDistribution().amount.values()
                .stream()
                .mapToInt(Integer::intValue)
                .sum();

        if (assignedRoles > players.size()) {
            s.sendMessage(Component.text("There are more assigned roles than online players!", NamedTextColor.RED));
            return;
        }

        Bukkit.broadcast(Component.text(
                "Generating worlds and finding spawnpoints. The server might lag briefly.",
                NamedTextColor.GRAY
        ));

        mhp.wm.makeNewWorlds(GameManager::startGame);
    }

}
