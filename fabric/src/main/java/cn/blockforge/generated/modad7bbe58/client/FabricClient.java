package cn.blockforge.generated.modad7bbe58.client;

import net.fabricmc.api.ClientModInitializer;
import net.legacyfabric.fabric.api.client.event.lifecycle.v1.ClientTickEvents;

public final class FabricClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        ClientTickEvents.END_CLIENT_TICK.register(client ->
                LegacyPreview.update(client.player == null || client.world == null ? null : ""));
    }
}
