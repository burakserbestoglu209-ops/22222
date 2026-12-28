package com.ruhdas.client;

import com.ruhdas.RuhdasMod;
import com.ruhdas.TrainerEntity;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.HumanoidMobRenderer;
import net.minecraft.resources.ResourceLocation;

public class TrainerRenderer extends HumanoidMobRenderer<TrainerEntity, HumanoidModel<TrainerEntity>> {
    private static final ResourceLocation TEXTURE =
            new ResourceLocation(RuhdasMod.ID, "textures/entity/egitmen.png");

    public TrainerRenderer(EntityRendererProvider.Context context) {
        super(context, new HumanoidModel<>(context.bakeLayer(ModelLayers.PLAYER)), 0.5F);
    }

    @Override
    public ResourceLocation getTextureLocation(TrainerEntity entity) {
        return TEXTURE;
    }
}
