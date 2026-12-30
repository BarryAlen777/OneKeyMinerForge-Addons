package cn.blockforge.generated.modad7bbe58.client;

import net.minecraft.client.Minecraft;
import net.minecraft.entity.Entity;
import net.minecraftforge.client.event.RenderWorldLastEvent;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;

@Mod(modid = "onekeyminer_addons", name = "OneKeyMiner Addons", version = "2.0.0",
        clientSideOnly = true, acceptableRemoteVersions = "*", dependencies = "required-after:onekeyminer")
public final class ForgeClient {
    public ForgeClient() {
        MinecraftForge.EVENT_BUS.register(this);
    }

    @SubscribeEvent
    public void tick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;
        Minecraft mc = Minecraft.getMinecraft();
        LegacyPreview.update(mc.player == null || mc.world == null ? null : mc.player.getUniqueID().toString());
    }

    @SubscribeEvent
    public void draw(RenderWorldLastEvent event) {
        Minecraft mc = Minecraft.getMinecraft();
        Entity e = mc.getRenderViewEntity();
        if (e == null || mc.gameSettings.hideGUI) return;
        float delta = event.getPartialTicks();
        LegacyPreview.draw(e.lastTickPosX + (e.posX - e.lastTickPosX) * delta,
                e.lastTickPosY + (e.posY - e.lastTickPosY) * delta,
                e.lastTickPosZ + (e.posZ - e.lastTickPosZ) * delta);
    }
}
