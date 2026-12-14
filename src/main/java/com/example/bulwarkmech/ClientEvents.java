package com.example.bulwarkmech;

import net.minecraft.client.Minecraft;
import net.minecraft.util.Mth;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.InputEvent;
import net.minecraftforge.client.event.RegisterGuiOverlaysEvent;
import net.minecraftforge.client.event.ViewportEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.client.event.RenderPlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

public class ClientEvents {
    @Mod.EventBusSubscriber(modid = BulwarkMod.MODID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
    public static class Setup {
        @SubscribeEvent
        public static void overlays(RegisterGuiOverlaysEvent event) {
            event.registerAboveAll("cockpit", Cockpit::render);
        }

        @SubscribeEvent
        public static void renderers(EntityRenderersEvent.RegisterRenderers event) {
            event.registerEntityRenderer(BulwarkMod.BULWARK.get(), BulwarkRenderer::new);
        }
    }

    @Mod.EventBusSubscriber(modid = BulwarkMod.MODID, value = Dist.CLIENT)
    public static class Game {
        @SubscribeEvent
        public static void controls(TickEvent.ClientTickEvent event) {
            Minecraft mc = Minecraft.getInstance();
            if (event.phase != TickEvent.Phase.END || mc.player == null || mc.isPaused()) return;
            if (!(mc.player.getVehicle() instanceof BulwarkEntity mech)) return;
            boolean free = mc.screen == null;
            mech.boosting = free && mc.options.keySprint.isDown();
            Network.CHANNEL.sendToServer(new Network.Input(
                    free && mc.options.keyAttack.isDown(),
                    free && mc.options.keyUse.isDown(),
                    mech.boosting));
        }

        // Mouse buttons drive the mech's weapons instead of the pilot's hands.
        @SubscribeEvent
        public static void noPunching(InputEvent.InteractionKeyMappingTriggered event) {
            Minecraft mc = Minecraft.getInstance();
            if (mc.player != null && mc.player.getVehicle() instanceof BulwarkEntity
                    && (event.isAttack() || event.isUseItem())) {
                event.setSwingHand(false);
                event.setCanceled(true);
            }
        }

        // Footfalls shake the cockpit.
        @SubscribeEvent
        public static void shake(ViewportEvent.ComputeCameraAngles event) {
            Minecraft mc = Minecraft.getInstance();
            if (mc.player == null || !(mc.player.getVehicle() instanceof BulwarkEntity mech)) return;
            float pt = (float) event.getPartialTick();
            float step = mech.walkAnimation.position(pt) * 0.6F;
            float power = Math.min(1.0F, mech.walkAnimation.speed(pt)) * (mech.boosting ? 1.6F : 1.0F);
            event.setRoll(event.getRoll() + Mth.sin(step) * 1.2F * power);
            event.setPitch(event.getPitch() + Math.abs(Mth.cos(step)) * 1.1F * power);
        }

        // The pilot is sealed inside the cab, so don't draw them.
        @SubscribeEvent
        public static void hidePilot(RenderPlayerEvent.Pre event) {
            if (event.getEntity().getVehicle() instanceof BulwarkEntity) {
                event.setCanceled(true);
            }
        }
    }
}
