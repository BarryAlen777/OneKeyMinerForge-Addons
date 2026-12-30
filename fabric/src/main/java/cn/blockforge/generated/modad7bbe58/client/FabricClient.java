package cn.blockforge.generated.modad7bbe58.client;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;

public final class FabricClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        KeyBindingHelper.registerKeyBinding(KeyBindings.OPEN_CONFIG_KEY);
        KeyBindingHelper.registerKeyBinding(KeyBindings.SHOW_INTERACTION_KEY);
        ClientTickEvents.START_CLIENT_TICK.register(ChainScanner::beforeMainTick);
        ClientTickEvents.END_CLIENT_TICK.register(mc -> ClientVisualEvents.clientTick());
    }
}
