package cn.blockforge.generated.modad7bbe58.client;

import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.VertexFormat;
import net.minecraft.client.renderer.RenderStateShard;
import net.minecraft.client.renderer.RenderType;

import java.util.OptionalDouble;

/** Builds line layers; shards are exposed only inside this subclass. */
final class PreviewRenderTypes extends RenderStateShard {
    static final RenderType DEPTH_LINES = createLines(false);
    static final RenderType XRAY_LINES = createLines(true);

    private PreviewRenderTypes() {
        super("chain_preview", () -> { }, () -> { });
    }

    private static RenderType createLines(boolean xray) {
        RenderType.CompositeState state = RenderType.CompositeState.builder()
                .setShaderState(RENDERTYPE_LINES_SHADER)
                .setTextureState(NO_TEXTURE)
                .setTransparencyState(TRANSLUCENT_TRANSPARENCY)
                .setDepthTestState(xray ? NO_DEPTH_TEST : LEQUAL_DEPTH_TEST)
                .setCullState(NO_CULL)
                .setWriteMaskState(COLOR_WRITE)
                // LINES expands each segment in the vanilla shader, using this screen-space width.
                .setLineState(new LineStateShard(OptionalDouble.of(2.0D)))
                .setOutputState(MAIN_TARGET)
                .createCompositeState(false);
        return RenderType.create(xray ? "chain_preview_xray_lines" : "chain_preview_depth_lines",
                DefaultVertexFormat.POSITION_COLOR_NORMAL, VertexFormat.Mode.LINES,
                4096, false, false, state);
    }
}
