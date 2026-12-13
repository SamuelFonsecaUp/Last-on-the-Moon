package com.samtche.lastonthemoon.world.atmosphere;

import com.samtche.lastonthemoon.LunaDesolate;
import com.samtche.lastonthemoon.block.entity.OxygenSealerBlockEntity;
import net.minecraft.server.level.ServerLevel;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.level.LevelEvent;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;

/**
 * Drops the sealed-room registry when levels unload and when the server stops. Without this, rooms of a
 * world stayed in memory and made the same coordinates breathable in the next world opened in the same
 * singleplayer session (B-05).
 */
@EventBusSubscriber(modid = LunaDesolate.MODID)
public final class SealedRoomLifecycleEvents {
    private SealedRoomLifecycleEvents() {
    }

    @SubscribeEvent
    public static void onLevelUnload(LevelEvent.Unload event) {
        if (event.getLevel() instanceof ServerLevel level) {
            OxygenSealerBlockEntity.clearRooms(level.dimension());
        }
    }

    @SubscribeEvent
    public static void onServerStopped(ServerStoppedEvent event) {
        OxygenSealerBlockEntity.clearAllRooms();
    }
}
