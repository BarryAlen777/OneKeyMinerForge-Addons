package cn.blockforge.generated.modad7bbe58;

import cn.blockforge.generated.modad7bbe58.server.ChainUndo;
import net.minecraft.network.Connection;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkDirection;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.simple.SimpleChannel;

public final class UndoNetwork {
    public static final String UNDO_KEY_ID = "key.onekeyminer_addons.undo";
    private static final String VERSION = "1";
    private static final SimpleChannel CHANNEL = NetworkRegistry.newSimpleChannel(
            new ResourceLocation(GeneratedMod.MOD_ID, "undo"), () -> VERSION,
            NetworkRegistry.acceptMissingOr(VERSION), NetworkRegistry.acceptMissingOr(VERSION));

    private UndoNetwork() { }

    static void register() {
        CHANNEL.messageBuilder(UndoRequest.class, 0, NetworkDirection.PLAY_TO_SERVER)
                .encoder((request, buffer) -> { })
                .decoder(buffer -> new UndoRequest())
                .consumer((request, context) -> {
                    ServerPlayer player = context.get().getSender();
                    if (player != null) context.get().enqueueWork(() -> ChainUndo.rewind(player));
                    context.get().setPacketHandled(true);
                })
                .add();
    }

    public static boolean isSupported(Connection connection) {
        return connection.isMemoryConnection() || CHANNEL.isRemotePresent(connection);
    }

    public static void request() {
        CHANNEL.sendToServer(new UndoRequest());
    }

    // The request carries no block, inventory, or player data. The server owns the record.
    private record UndoRequest() { }
}
