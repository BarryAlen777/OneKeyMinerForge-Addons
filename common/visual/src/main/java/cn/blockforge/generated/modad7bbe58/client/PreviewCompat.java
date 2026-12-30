package cn.blockforge.generated.modad7bbe58.client;

import net.minecraft.client.Minecraft;

final class PreviewCompat {
    // Newer OKM lists can include the origin in addition to the derived targets.
    static final int MAX_TARGETS = 10_240;
    static final int MAX_POSITIONS = 10_241;

    static boolean shiftDown() {
        return Minecraft.getInstance().hasShiftDown();
    }
}
