package cn.blockforge.generated.modad7bbe58.client;

import net.minecraft.client.gui.screens.Screen;

final class PreviewCompat {
    // Newer OKM lists can include the origin in addition to the derived targets.
    static final int MAX_TARGETS = 8192;
    static final int MAX_POSITIONS = 8192;

    static boolean shiftDown() {
        return Screen.hasShiftDown();
    }
}
