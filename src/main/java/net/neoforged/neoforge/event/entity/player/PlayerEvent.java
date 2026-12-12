package net.neoforged.neoforge.event.entity.player;

import net.neoforged.bus.api.Event;

public class PlayerEvent extends Event {
    public static final class PlayerLoggedInEvent extends PlayerEvent {
        public net.minecraft.world.entity.player.Player getEntity() {
            return null;
        }
    }
}
