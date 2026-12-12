package net.neoforged.neoforge.event.tick;

import net.neoforged.bus.api.Event;

/** Fabric 移植期事件兼容壳：服务端 tick。 */
public class ServerTickEvent extends Event {
    public static final class Pre extends ServerTickEvent {
    }

    public static final class Post extends ServerTickEvent {
    }
}
