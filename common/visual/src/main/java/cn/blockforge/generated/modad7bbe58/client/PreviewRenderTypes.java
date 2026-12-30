package cn.blockforge.generated.modad7bbe58.client;

import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.renderpearl.api.pipeline.DepthStencilState;
import com.mojang.renderpearl.api.pipeline.CompareOp;
import net.minecraft.client.renderer.pipeline.RenderPipelines;
import net.minecraft.client.renderer.pipeline.variant.LineRenderPipelineVariant;
import net.minecraft.client.renderer.rendertype.RenderSetup;
import net.minecraft.client.renderer.rendertype.RenderType;

/** Three depth policies, all color-only so one preview pass cannot mask another. */
final class PreviewRenderTypes {
    private static final RenderPipeline DEPTH_LINES_PIPELINE = createLines("chain_preview_depth_lines", CompareOp.LESS_THAN_OR_EQUAL);
    static final RenderType DEPTH_LINES = RenderType.create("chain_preview_depth_lines", RenderSetup.nonOitBuilder(DEPTH_LINES_PIPELINE).createRenderSetup());
    private static final RenderPipeline XRAY_LINES_PIPELINE = createLines("chain_preview_xray_lines", CompareOp.ALWAYS_PASS);
    static final RenderType XRAY_LINES = RenderType.create("chain_preview_xray_lines", RenderSetup.nonOitBuilder(XRAY_LINES_PIPELINE).createRenderSetup());
    private static final RenderPipeline OCCLUDED_LINES_PIPELINE = createLines("chain_preview_occluded_lines", CompareOp.GREATER_THAN);
    static final RenderType OCCLUDED_LINES = RenderType.create("chain_preview_occluded_lines", RenderSetup.nonOitBuilder(OCCLUDED_LINES_PIPELINE).createRenderSetup());

    private PreviewRenderTypes() { }

    private static RenderPipeline createLines(String name, CompareOp depthTest) {
        var base = LineRenderPipelineVariant.TRANSLUCENT_NO_DEPTH_WRITE;
        var variant = new LineRenderPipelineVariant(name, base.nonOitColorTargetState(),
                new DepthStencilState(depthTest, false), false);
        return RenderPipelines.lines(new RenderPipelines.LinesParameters(variant, null));
    }
}
