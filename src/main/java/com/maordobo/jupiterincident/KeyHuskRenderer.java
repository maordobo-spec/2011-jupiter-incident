package com.maordobo.jupiterincident;

import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.ResourceLocation;

public final class KeyHuskRenderer extends MobRenderer<KeyHusk, KeyHuskModel> {
    private static final ResourceLocation TEXTURE = ResourceLocation.fromNamespaceAndPath(
            JupiterIncidentMod.MOD_ID,
            "textures/entity/key_husk.png"
    );

    public KeyHuskRenderer(EntityRendererProvider.Context context) {
        super(context, new KeyHuskModel(context.bakeLayer(KeyHuskModel.LAYER_LOCATION)), 0.4F);
    }

    @Override
    public ResourceLocation getTextureLocation(KeyHusk entity) {
        return TEXTURE;
    }
}
