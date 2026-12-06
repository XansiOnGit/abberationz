package net.xansidev.client;

import dev.cammiescorner.icarus.client.models.WingEntityModel;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.model.*;
import net.minecraft.client.render.entity.model.EntityModelLayer;
import net.minecraft.entity.LivingEntity;
import net.minecraft.util.math.MathHelper;
import net.xansidev.Abberationz;

@Environment(EnvType.CLIENT)
public class FairyWingsModel<T extends LivingEntity> extends WingEntityModel<T> {
    public static final EntityModelLayer LAYER =
            new EntityModelLayer(Abberationz.id("fairy_wings"), "main");

    // Tweak these if the wings sit wrong in-game don't touch if you don't know what the fuck you are doing!!!!
    private static final float HINGE_X = 1.0f;     // distance of each hinge from the spine
    private static final float HINGE_Y = 5.0f;     // height of hinge below the shoulder line
    private static final float BACK_PUSH = 2.0f;   // pushes wings further behind the body

    private final ModelPart leftLowerPanel;
    private final ModelPart rightLowerPanel;

    public FairyWingsModel(ModelPart root) {
        super(root);
        this.leftLowerPanel = this.leftWing.getChild("leftLower").getChild("lowerPanel");
        this.rightLowerPanel = this.rightWing.getChild("rightLower").getChild("lowerPanel");
    }

    public static TexturedModelData getLayerDefinition() {
        ModelData data = new ModelData();
        ModelPartData root = data.getRoot();

        // RIGHT wing (hinge at x = -1)
        ModelPartData right = root.addChild("rightWing", ModelPartBuilder.create(),
                ModelTransform.pivot(-HINGE_X, HINGE_Y, BACK_PUSH));
        ModelPartData rightUpper = right.addChild("rightUpper", ModelPartBuilder.create(),
                ModelTransform.NONE);
        rightUpper.addChild("upperPanel", ModelPartBuilder.create()
                        .uv(0, 0).cuboid(-14.1574F, -16.5675F, 0.0F, 15.0F, 17.0F, 0.0F),
                ModelTransform.of(0.0F, -1.0F, -1.0F, 0.0F, 0.0F, -0.2182F));
        ModelPartData rightLower = right.addChild("rightLower", ModelPartBuilder.create(),
                ModelTransform.NONE);
        rightLower.addChild("lowerPanel", ModelPartBuilder.create()
                        .uv(30, 0).cuboid(-9.0F, 0.0F, -1.0F, 10.0F, 11.0F, 0.0F),
                ModelTransform.of(0.0F, 2.0F, 0.0F, 0.0F, 0.0F, 0.4363F));

        // LEFT wing (hinge at x = +1)
        ModelPartData left = root.addChild("leftWing", ModelPartBuilder.create(),
                ModelTransform.pivot(HINGE_X, HINGE_Y, BACK_PUSH));
        ModelPartData leftUpper = left.addChild("leftUpper", ModelPartBuilder.create(),
                ModelTransform.NONE);
        leftUpper.addChild("upperPanel", ModelPartBuilder.create()
                        .uv(0, 17).cuboid(-1.0F, -17.0F, -1.0F, 15.0F, 17.0F, 0.0F),
                ModelTransform.of(0.1574F, -0.5675F, 0.0F, 0.0F, 0.0F, 0.2182F));
        ModelPartData leftLower = left.addChild("leftLower", ModelPartBuilder.create(),
                ModelTransform.NONE);
        leftLower.addChild("lowerPanel", ModelPartBuilder.create()
                        .uv(30, 11).cuboid(-1.0F, 0.0F, -1.0F, 10.0F, 11.0F, 0.0F),
                ModelTransform.of(0.0F, 2.0F, 0.0F, 0.0F, 0.0F, -0.4363F));

        return TexturedModelData.of(data, 64, 64);
    }

    // NOT an override. Called from the mixin right after the base animation,
    // and replaces the base class's hinge position and rotation with ours.
    public void animate(T entity, float ageInTicks) {
        float sway = MathHelper.sin(ageInTicks * 0.15f);
        float sweep;  // how far the wings swing back around the vertical axis
        float tilt;   // how far the tops lean back
        float hingeY = HINGE_Y;

        if (this.state == WingEntityModel.State.FLYING) {
            sweep = 0.8f + MathHelper.sin(ageInTicks * 0.6f) * 0.12f;
            tilt = -0.25f;
        } else if (this.state == WingEntityModel.State.CROUCHING) {
            sweep = 0.35f + sway * 0.04f;
            tilt = -0.5f;
            hingeY += 1.5f;
        } else {
            sweep = 0.2f + sway * 0.1f;
            tilt = -0.12f;
        }

        this.leftWing.pivotX = HINGE_X;
        this.leftWing.pivotY = hingeY;
        this.leftWing.pivotZ = BACK_PUSH;
        this.leftWing.pitch = tilt;
        this.leftWing.yaw = -sweep;
        this.leftWing.roll = 0.0f;

        this.rightWing.pivotX = -HINGE_X;
        this.rightWing.pivotY = hingeY;
        this.rightWing.pivotZ = BACK_PUSH;
        this.rightWing.pitch = tilt;
        this.rightWing.yaw = sweep;
        this.rightWing.roll = 0.0f;

        // Lower wings flutter slightly out of phase with the upper ones
        float flutter = MathHelper.sin(ageInTicks * 0.2f + 1.0f) * 0.08f;
        this.leftLowerPanel.roll = -0.4363f - flutter;
        this.rightLowerPanel.roll = 0.4363f + flutter;
    }
}