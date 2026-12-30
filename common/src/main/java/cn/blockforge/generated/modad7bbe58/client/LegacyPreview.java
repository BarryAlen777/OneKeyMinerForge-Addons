package cn.blockforge.generated.modad7bbe58.client;

import net.minecraft.util.math.BlockPos;
import org.lwjgl.opengl.GL11;

import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

final class LegacyPreview {
    private static Method active;
    private static Method[] readers;
    private static boolean unavailable;
    private static List<BlockPos> positions = Collections.emptyList();

    // Fabric maintains a local preview. Forge synchronizes three lists by player UUID.
    @SuppressWarnings("unchecked")
    static void update(String uuid) {
        if (unavailable) return;
        if (uuid == null) {
            positions = Collections.emptyList();
            MergedOutline.reset();
            return;
        }
        try {
            if (readers == null) {
                if (uuid.isEmpty()) {
                    Class<?> api = Class.forName("org.xiyu.onekeyminer.api.OneKeyMinerAPI");
                    readers = new Method[] { api.getMethod("getPreviewBlocks") };
                } else {
                    Class<?> api = Class.forName("org.xiyu.yee.onekeyminer.api.ChainPositionStore");
                    active = api.getMethod("isChainModeActive", String.class);
                    readers = new Method[] {
                        api.getMethod("getMiningPositions", String.class),
                        api.getMethod("getInteractionPositions", String.class),
                        api.getMethod("getPlantingPositions", String.class)
                    };
                }
            }
            List<BlockPos> next = Collections.emptyList();
            if (active == null || Boolean.TRUE.equals(active.invoke(null, uuid))) {
                for (Method reader : readers) {
                    List<BlockPos> candidate = (List<BlockPos>) (active == null ? reader.invoke(null) : reader.invoke(null, uuid));
                    // Match the count selected by OKM's ChainPreviewHud.
                    if (candidate.size() > next.size()) next = candidate;
                }
            }
            accept(next);
        } catch (ReflectiveOperationException e) {
            unavailable = true;
            positions = Collections.emptyList();
            Logger.getLogger("onekeyminer_addons").log(Level.WARNING, "Cannot read OKM preview", e);
        }
    }

    static void accept(List<BlockPos> next) {
        if (!positions.equals(next)) positions = new ArrayList<>(next);
    }

    static MergedOutline.Data outline() {
        return MergedOutline.get(positions);
    }

    static void draw(double x, double y, double z) {
        if (positions.size() < 2) return;
        MergedOutline.Data data = outline();
        GL11.glPushAttrib(GL11.GL_ENABLE_BIT | GL11.GL_LINE_BIT | GL11.GL_CURRENT_BIT | GL11.GL_DEPTH_BUFFER_BIT);
        GL11.glPushMatrix();
        try {
            GL11.glTranslated(data.ox - x, data.oy - y, data.oz - z);
            GL11.glDisable(GL11.GL_TEXTURE_2D);
            GL11.glDisable(GL11.GL_LIGHTING);
            GL11.glDepthMask(false);
            GL11.glLineWidth(2);
            GL11.glColor4f(0.2f, 0.9f, 1, 1);
            GL11.glBegin(GL11.GL_LINES);
            for (int i = 0; i < data.core.length; i += 3) {
                GL11.glVertex3f(data.core[i], data.core[i + 1], data.core[i + 2]);
            }
            GL11.glEnd();
        } finally {
            GL11.glPopMatrix();
            GL11.glPopAttrib();
        }
    }
}
