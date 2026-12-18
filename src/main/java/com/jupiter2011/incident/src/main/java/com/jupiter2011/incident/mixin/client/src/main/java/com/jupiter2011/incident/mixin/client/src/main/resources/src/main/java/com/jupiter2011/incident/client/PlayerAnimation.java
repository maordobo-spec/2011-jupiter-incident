package com.jupiter2011.incident.client;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.model.ModelPart;
import net.minecraft.util.MathHelper;

@Environment(EnvType.CLIENT)
public final class PlayerAnimation {

    private PlayerAnimation() {
    }

    public static void apply(
        ModelPart head,
        ModelPart body,
        ModelPart rightArm,
        ModelPart leftArm,
        ModelPart rightLeg,
        ModelPart leftLeg,
        float limbAngle,
        float limbDistance,
        float age,
        boolean sprinting,
        boolean sneaking
    ) {
        float sway = MathHelper.sin(age * 0.12F) * 0.04F;
        body.roll += sway;
        head.roll += MathHelper.cos(age * 0.25F) * 0.05F;

        if (sprinting) {
            rightArm.pitch += MathHelper.sin(age * 0.5F) * 0.15F;
            leftArm.pitch -= MathHelper.sin(age * 0.5F) * 0.15F;
            rightLeg.pitch += limbDistance * 0.12F;
            leftLeg.pitch -= limbDistance * 0.12F;
        }

        if (sneaking) {
            body.pitch += 0.12F;
            rightArm.pitch -= 0.1F;
            leftArm.pitch -= 0.1F;
        }
    }
}
