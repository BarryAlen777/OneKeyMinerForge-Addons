package cn.blockforge.generated.modad7bbe58.client;

import cn.blockforge.generated.modad7bbe58.GeneratedMod;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.renderpearl.api.pipeline.DepthStencilState;
import com.mojang.renderpearl.api.pipeline.CompareOp;
import net.minecraft.client.renderer.RenderPassLayouts;
import net.minecraft.client.renderer.pipeline.RenderPipelines;
import net.minecraft.client.renderer.pipeline.variant.LineRenderPipelineVariant;
import net.minecraft.client.renderer.rendertype.RenderSetup;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.resources.Identifier;
import net.neoforged.neoforge.client.event.RegisterRenderPipelinesEvent;

/** Three depth policies, all color-only so one preview pass cannot mask another. */
final class PreviewRenderTypes {
    private static final RenderPipeline DEPTH_LINES_PIPELINE = createLines("chain_preview_depth_lines", CompareOp.LESS_THAN_OR_EQUAL);
    static final RenderType DEPTH_LINES = RenderType.create("chain_preview_depth_lines", RenderSetup.nonOitBuilder(DEPTH_LINES_PIPELINE).createRenderSetup());
    private static final RenderPipeline XRAY_LINES_PIPELINE = createLines("chain_preview_xray_lines", CompareOp.ALWAYS_PASS);
    static final RenderType XRAY_LINES = RenderType.create("chain_preview_xray_lines", RenderSetup.nonOitBuilder(XRAY_LINES_PIPELINE).createRenderSetup());
    private static final RenderPipeline OCCLUDED_LINES_PIPELINE = createLines("chain_preview_occluded_lines", CompareOp.GREATER_THAN);
    static final RenderType OCCLUDED_LINES = RenderType.create("chain_preview_occluded_lines", RenderSetup.nonOitBuilder(OCCLUDED_LINES_PIPELINE).createRenderSetup());

    private PreviewRenderTypes() { }

    static void register(RegisterRenderPipelinesEvent event) {
        event.registerStaticPipeline(DEPTH_LINES_PIPELINE, RenderPassLayouts.COLOR_DEPTH);
        event.registerStaticPipeline(XRAY_LINES_PIPELINE, RenderPassLayouts.COLOR_DEPTH);
        event.registerStaticPipeline(OCCLUDED_LINES_PIPELINE, RenderPassLayouts.COLOR_DEPTH);
    }

    private static RenderPipeline createLines(String name, CompareOp depthTest) {
        return RenderPipelines.lines(new RenderPipelines.LinesParameters(
                LineRenderPipelineVariant.TRANSLUCENT_NO_DEPTH_WRITE, null)).toBuilder()
                .withLocation(Identifier.fromNamespaceAndPath(GeneratedMod.MOD_ID, "pipeline/" + name))
                .withDepthStencilState(new DepthStencilState(depthTest, false))
                .build();
    }
}
