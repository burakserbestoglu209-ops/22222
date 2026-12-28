package com.ruhdas.client;

import com.ruhdas.RuhEntity;
import net.minecraft.client.model.HierarchicalModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.util.Mth;

import java.util.ArrayList;
import java.util.List;

/** Animates any species from the list of moving parts in its geometry file. */
public class RuhModel extends HierarchicalModel<RuhEntity> {
    private final ModelPart root;
    private final float hover;
    private final List<RuhModels.Anim> anims;
    private final List<ModelPart> moving = new ArrayList<>();

    public RuhModel(ModelPart root, String id) {
        this.root = root;
        this.hover = RuhModels.hover(id);
        this.anims = RuhModels.anims(id);
        for (RuhModels.Anim anim : anims) {
            ModelPart part = root;
            for (String name : anim.path().split("/")) {
                part = part.getChild(name);
            }
            moving.add(part);
        }
    }

    @Override
    public ModelPart root() {
        return root;
    }

    @Override
    public void setupAnim(RuhEntity entity, float swing, float amount, float age, float headYaw, float headPitch) {
        root.getAllParts().forEach(ModelPart::resetPose);
        float time = age + entity.getId() * 7;
        float walk = Mth.cos(swing * 0.6662F) * amount;
        float flap = Mth.sin(time * (amount > 0.1F ? 0.8F : 0.15F)) * (amount > 0.1F ? 0.6F : 0.2F);
        if (hover > 0.0F) {
            root.y -= hover * 0.6F + Mth.sin(time * 0.1F) * 1.1F;
        }
        for (int i = 0; i < moving.size(); i++) {
            ModelPart part = moving.get(i);
            float phase = anims.get(i).phase();
            switch (anims.get(i).type()) {
                case "head" -> {
                    part.yRot += headYaw * Mth.DEG_TO_RAD * 0.7F;
                    part.xRot += headPitch * Mth.DEG_TO_RAD * 0.6F;
                    part.y += Mth.sin(time * 0.1F) * 0.2F;
                }
                case "ear" -> part.zRot += (phase == 0.0F ? 4.0F : -4.0F) * Math.max(0.0F, Mth.sin(time * 0.07F) - 0.95F);
                case "legA" -> part.xRot += walk;
                case "legB" -> part.xRot -= walk;
                case "armA" -> {
                    part.xRot -= walk * 0.6F;
                    part.zRot -= Mth.sin(time * 0.09F) * 0.07F;
                }
                case "armB" -> {
                    part.xRot += walk * 0.6F;
                    part.zRot += Mth.sin(time * 0.09F) * 0.07F;
                }
                case "wingL" -> part.zRot -= flap;
                case "wingR" -> part.zRot += flap;
                case "flutter" -> part.yRot += (part.x > 0.0F ? 0.7F : -0.7F) * Mth.sin(time * 0.45F);
                case "tail" -> part.yRot += Mth.sin(time * 0.12F - phase * 0.8F) * 0.2F;
                case "wave" -> {
                    part.xRot += Mth.sin(time * 0.15F + phase) * 0.22F;
                    part.zRot += Mth.cos(time * 0.12F + phase) * 0.14F;
                }
                case "flame" -> part.yScale = 1.0F + Mth.sin(time * 0.7F + phase) * 0.1F;
                case "bob" -> part.y += Mth.sin(time * 0.12F + phase) * 0.8F;
                case "spin" -> part.yRot = time * 0.45F + phase * 2.0F;
                case "spin_z" -> part.zRot = time * 0.04F;
                case "mane" -> {
                    part.xScale = 1.0F + Mth.sin(time * 0.2F) * 0.03F;
                    part.yScale = part.xScale;
                }
                case "twitch" -> part.zRot += Mth.sin(time * 0.1F) * 0.12F;
                default -> {
                }
            }
        }
    }
}
