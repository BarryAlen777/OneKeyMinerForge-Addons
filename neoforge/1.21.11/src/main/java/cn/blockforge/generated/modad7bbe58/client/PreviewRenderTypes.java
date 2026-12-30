package cn.blockforge.generated.modad7bbe58.client;

import cn.blockforge.generated.modad7bbe58.GeneratedMod;
import com.mojang.blaze3d.pipeline.BlendFunction;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.platform.DepthTestFunction;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.renderer.rendertype.RenderSetup;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.resources.Identifier;
import net.neoforged.neoforge.client.event.RegisterRenderPipelinesEvent;

/** Three depth policies, all color-only so one preview pass cannot mask another. */
final class PreviewRenderTypes {
    static final RenderType DEPTH_LINES = createLines("chain_preview_depth_lines", DepthTestFunction.LEQUAL_DEPTH_TEST);
    static final RenderType XRAY_LINES = createLines("chain_preview_xray_lines", DepthTestFunction.NO_DEPTH_TEST);
    static final RenderType OCCLUDED_LINES = createLines("chain_preview_occluded_lines", DepthTestFunction.GREATER_DEPTH_TEST);

    private PreviewRenderTypes() { }

    static void register(RegisterRenderPipelinesEvent event) {
        event.registerPipeline(DEPTH_LINES.pipeline());
        event.registerPipeline(XRAY_LINES.pipeline());
        event.registerPipeline(OCCLUDED_LINES.pipeline());
    }

    private static RenderType createLines(String name, DepthTestFunction depthTest) {
        RenderPipeline pipeline = RenderPipeline.builder(RenderPipelines.LINES_SNIPPET)
                .withLocation(Identifier.fromNamespaceAndPath(GeneratedMod.MOD_ID, "pipeline/" + name))
                .withDepthTestFunction(depthTest)
                .withDepthWrite(false)
                .withBlend(BlendFunction.TRANSLUCENT)
                .build();
        return RenderType.create(name, RenderSetup.builder(pipeline).bufferSize(4096).createRenderSetup());
    }
}
