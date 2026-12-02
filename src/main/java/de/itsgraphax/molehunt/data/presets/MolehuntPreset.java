package de.itsgraphax.molehunt.data.presets;

import de.itsgraphax.molehunt.data.goals.Any;
import de.itsgraphax.molehunt.data.goals.Hunt;
import de.itsgraphax.molehunt.data.goals.KillEnderDragon;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.Bukkit;

import static de.itsgraphax.molehunt.Molehunt.mhp;

public class MolehuntPreset implements Preset {
    @Override
    public void apply() {
        mhp.settings.clear();

        mhp.settings.advancements = false;
        mhp.settings.deathMessages = false;
        mhp.settings.bedBombs = false;
        mhp.settings.announceRoles = false;

        var runner = Preset.defaultRunner("mole");
        runner.description = Component.text("Defeat the Ender Dragon or eliminate all the ")
                .append(Component.text("Moles", NamedTextColor.RED))
                .append(Component.text("!"));
        runner.goal = new Any();
        runner.goal.addSubGoal(new KillEnderDragon());
        runner.goal.addSubGoal(new Hunt("mole"));
        runner.locatorBarEnabled = false;
        runner.anonymous = true;
        runner.invertBlacklist = true;

        var mole = Preset.defaultHunter("runner");
        mole.id = "mole";
        mole.name = Component.text("Mole");
        mole.hardcore = true;
        mole.anonymous = true;
        mole.chatBlacklist.add("runner");

        mhp.settings.addRole(runner);
        mhp.settings.addRole(mole);

        mhp.settings.getDistribution().defaultRole = "runner";
        mhp.settings.getDistribution().amount.put("mole", (int) Math.ceil(Bukkit.getOnlinePlayers().size() / 5f));
    }
}
