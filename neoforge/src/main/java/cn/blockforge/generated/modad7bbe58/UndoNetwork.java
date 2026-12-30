package cn.blockforge.generated.modad7bbe58;

import cn.blockforge.generated.modad7bbe58.server.ChainUndo;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.Connection;
import net.neoforged.neoforge.network.connection.ConnectionPhase;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlerEvent;
import net.neoforged.neoforge.network.registration.NetworkRegistry;

public final class UndoNetwork {
    public static final String UNDO_KEY_ID = "key.onekeyminer_addons.undo";
    private static final ResourceLocation ID = new ResourceLocation(GeneratedMod.MOD_ID, "undo");

    private UndoNetwork() { }

    static void register(RegisterPayloadHandlerEvent event) {
        event.registrar(GeneratedMod.MOD_ID).versioned("1").optional().play(ID, buf -> new UndoRequest(),
                handler -> handler.server((request, context) -> context.workHandler().submitAsync(() ->
                        context.player().ifPresent(player -> {
                            if (player instanceof ServerPlayer sender) ChainUndo.rewind(sender);
                        }))));
    }

    public static boolean isSupported(Connection connection) {
        return connection.isMemoryConnection() || NetworkRegistry.getInstance().isConnected(connection, ConnectionPhase.PLAY, ID);
    }

    public static void request() {
        PacketDistributor.SERVER.noArg().send(new UndoRequest());
    }

    private record UndoRequest() implements CustomPacketPayload {
        public ResourceLocation id() { return ID; }
        public void write(FriendlyByteBuf buf) { }
    }
}
