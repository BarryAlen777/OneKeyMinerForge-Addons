package cn.blockforge.generated.modad7bbe58.client;

import cn.blockforge.generated.modad7bbe58.GeneratedMod;
import com.mojang.renderpearl.api.pipeline.RenderPipeline;
import com.mojang.renderpearl.api.pipeline.DepthStencilState;
import com.mojang.renderpearl.api.pipeline.CompareOp;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.renderer.rendertype.RenderSetup;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.resources.Identifier;
import net.neoforged.neoforge.client.event.RegisterRenderPipelinesEvent;

/** Three depth policies, all color-only so one preview pass cannot mask another. */
final class PreviewRenderTypes {
    static final RenderType DEPTH_LINES = createLines("chain_preview_depth_lines", CompareOp.LESS_THAN_OR_EQUAL);
    static final RenderType XRAY_LINES = createLines("chain_preview_xray_lines", CompareOp.ALWAYS_PASS);
    static final RenderType OCCLUDED_LINES = createLines("chain_preview_occluded_lines", CompareOp.GREATER_THAN);

    private PreviewRenderTypes() { }

    static void register(RegisterRenderPipelinesEvent event) {
        event.registerPipeline(DEPTH_LINES.pipeline());
        event.registerPipeline(XRAY_LINES.pipeline());
        event.registerPipeline(OCCLUDED_LINES.pipeline());
    }

    private static RenderType createLines(String name, CompareOp depthTest) {
        RenderPipeline pipeline = RenderPipeline.builder(RenderPipelines.LINES_SNIPPET)
                .withLocation(Identifier.fromNamespaceAndPath(GeneratedMod.MOD_ID, "pipeline/" + name))
                .withDepthStencilState(new DepthStencilState(depthTest, false))
                .build();
        return RenderType.create(name, RenderSetup.builder(pipeline).createRenderSetup());
    }
}
