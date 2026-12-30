package cn.blockforge.generated.modad7bbe58;

import cn.blockforge.generated.modad7bbe58.server.ChainUndo;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.common.extensions.ICommonPacketListener;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.registration.NetworkRegistry;

public final class UndoNetwork {
    public static final String UNDO_KEY_ID = "key.onekeyminer_addons.undo";
    private static final CustomPacketPayload.Type<UndoRequest> TYPE = new CustomPacketPayload.Type<>(
            ResourceLocation.fromNamespaceAndPath(GeneratedMod.MOD_ID, "undo"));

    private UndoNetwork() { }

    static void register(RegisterPayloadHandlersEvent event) {
        event.registrar("1").optional().playToServer(TYPE, StreamCodec.unit(UndoRequest.INSTANCE), (request, context) -> {
            if (context.player() instanceof ServerPlayer player) ChainUndo.rewind(player);
        });
    }

    public static boolean isSupported(ICommonPacketListener connection) {
        return NetworkRegistry.hasChannel(connection, TYPE.id());
    }

    public static void request() {
        PacketDistributor.sendToServer(UndoRequest.INSTANCE);
    }

    // The request carries no block, inventory, or player data. The server owns the record.
    private record UndoRequest() implements CustomPacketPayload {
        static final UndoRequest INSTANCE = new UndoRequest();

        @Override
        public Type<UndoRequest> type() {
            return TYPE;
        }
    }
}
