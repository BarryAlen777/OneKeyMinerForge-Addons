package cn.blockforge.generated.modad7bbe58.client;

import cn.blockforge.generated.modad7bbe58.GeneratedMod;
import com.mojang.blaze3d.pipeline.BlendFunction;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.platform.DepthTestFunction;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.client.event.RegisterRenderPipelinesEvent;

/** Three depth policies, all color-only so one preview pass cannot mask another. */
final class PreviewRenderTypes {
    private static final RenderPipeline DEPTH_LINES_PIPELINE = createPipeline("chain_preview_depth_lines", DepthTestFunction.LEQUAL_DEPTH_TEST);
    static final RenderType DEPTH_LINES = RenderType.create("chain_preview_depth_lines", 4096, DEPTH_LINES_PIPELINE, RenderType.CompositeState.builder().createCompositeState(false));
    private static final RenderPipeline XRAY_LINES_PIPELINE = createPipeline("chain_preview_xray_lines", DepthTestFunction.NO_DEPTH_TEST);
    static final RenderType XRAY_LINES = RenderType.create("chain_preview_xray_lines", 4096, XRAY_LINES_PIPELINE, RenderType.CompositeState.builder().createCompositeState(false));
    private static final RenderPipeline OCCLUDED_LINES_PIPELINE = createPipeline("chain_preview_occluded_lines", DepthTestFunction.GREATER_DEPTH_TEST);
    static final RenderType OCCLUDED_LINES = RenderType.create("chain_preview_occluded_lines", 4096, OCCLUDED_LINES_PIPELINE, RenderType.CompositeState.builder().createCompositeState(false));

    private PreviewRenderTypes() { }

    static void register(RegisterRenderPipelinesEvent event) {
        event.registerPipeline(DEPTH_LINES_PIPELINE);
        event.registerPipeline(XRAY_LINES_PIPELINE);
        event.registerPipeline(OCCLUDED_LINES_PIPELINE);
    }

    private static RenderPipeline createPipeline(String name, DepthTestFunction depthTest) {
        return RenderPipeline.builder(RenderPipelines.LINES_SNIPPET)
                .withLocation(ResourceLocation.fromNamespaceAndPath(GeneratedMod.MOD_ID, "pipeline/" + name))
                .withDepthTestFunction(depthTest)
                .withDepthWrite(false)
                .withBlend(BlendFunction.TRANSLUCENT)
                .build();
    }
}
