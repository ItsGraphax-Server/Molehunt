package de.itsgraphax.molehunt.data.goals;

import net.kyori.adventure.text.Component;

public class KilledByPlayer extends Goal {
    @Override
    public boolean reachedGoal() {
        return false; // TODO
    }

    @Override
    public Component asComponent() {
        return Component.text("Get killed by any player");
    }
}
