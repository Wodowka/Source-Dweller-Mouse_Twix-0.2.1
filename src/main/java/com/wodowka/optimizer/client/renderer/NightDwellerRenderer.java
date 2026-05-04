package com.wodowka.optimizer.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.wodowka.optimizer.WodowkaOptimizer;
import com.wodowka.optimizer.client.model.NightDwellerModel;
import com.wodowka.optimizer.entity.NightDweller;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.ResourceLocation;

public class NightDwellerRenderer extends MobRenderer<NightDweller, NightDwellerModel> {
    private static final ResourceLocation TEXTURE =
            new ResourceLocation(WodowkaOptimizer.MOD_ID, "textures/entity/night_dweller.png");

    public NightDwellerRenderer(EntityRendererProvider.Context context) {
        super(context, new NightDwellerModel(context.bakeLayer(NightDwellerModel.LAYER_LOCATION)), 0.55F);
    }

    @Override
    public ResourceLocation getTextureLocation(NightDweller entity) {
        return TEXTURE;
    }

    @Override
    protected void scale(NightDweller entity, PoseStack poseStack, float partialTickTime) {
        poseStack.scale(1.05F, 1.05F, 1.05F);
    }
}
