package com.jupiter2011.incident.mixin.client;

import com.jupiter2011.incident.client.SpaceChickenAnimation;
import net.minecraft.client.model.ModelPart;
import net.minecraft.client.render.entity.model.ChickenEntityModel;
import net.minecraft.entity.Entity;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ChickenEntityModel.class)
public abstract class ChickenEntityModelMixin<T extends Entity> {

    @Shadow @Final private ModelPart head;
    @Shadow @Final private ModelPart body;
    @Shadow @Final private ModelPart rightWing;
    @Shadow @Final private ModelPart leftWing;
    @Shadow @Final private ModelPart rightLeg;
    @Shadow @Final private ModelPart leftLeg;

    @Inject(method = "setAngles", at = @At("TAIL"))
    private void onSetAngles(
        T entity,
        float limbAngle,
        float limbDistance,
        float animationProgress,
        float headYaw,
        float headPitch,
        CallbackInfo ci
    ) {
        boolean startled = entity.getWorld().getRegistryKey().getValue().getPath().equals("space");

        SpaceChickenAnimation.apply(
            this.head,
            this.body,
            this.rightWing,
            this.leftWing,
            this.rightLeg,
            this.leftLeg,
            limbAngle,
            limbDistance,
            animationProgress,
            headYaw,
            headPitch,
            startled
        );
    }
}
