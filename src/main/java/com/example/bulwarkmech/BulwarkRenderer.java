package com.example.bulwarkmech;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.cache.object.BakedGeoModel;
import software.bernie.geckolib.model.DefaultedEntityGeoModel;
import software.bernie.geckolib.renderer.GeoEntityRenderer;

public class BulwarkRenderer extends GeoEntityRenderer<BulwarkEntity> {
    public BulwarkRenderer(EntityRendererProvider.Context context) {
        super(context, new DefaultedEntityGeoModel<>(new ResourceLocation(BulwarkMod.MODID, "bulwark")));
        shadowRadius = 1.6F;
    }

    @Override
    public void preRender(PoseStack pose, BulwarkEntity mech, BakedGeoModel model, MultiBufferSource buffers,
                          VertexConsumer buffer, boolean isReRender, float partialTick, int light, int overlay,
                          float red, float green, float blue, float alpha) {
        Minecraft mc = Minecraft.getInstance();
        // Hide the cab in first person so the pilot can see out.
        boolean inCab = mc.player != null && mc.player.getVehicle() == mech
                && mc.options.getCameraType().isFirstPerson();
        model.getBone("cab").ifPresent(bone -> bone.setHidden(inCab));
        model.getBone("hull").ifPresent(bone -> bone.setHidden(inCab));
        model.getBone("pod").ifPresent(bone -> bone.setHidden(inCab));
        model.getBone("gun_right").ifPresent(bone -> bone.setHidden(mech.weapon() != BulwarkEntity.ROTARY));
        model.getBone("gun_cannon").ifPresent(bone -> bone.setHidden(mech.weapon() != BulwarkEntity.CANNON));
        super.preRender(pose, mech, model, buffers, buffer, isReRender, partialTick, light, overlay,
                red, green, blue, alpha);
    }
}
