package dev.senzifox.foxyfriends.client.inventory;

import net.minecraft.client.model.animal.fox.AdultFoxModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.entity.state.FoxRenderState;
import net.minecraft.util.Mth;

public class FoxSaddlebagsModel extends AdultFoxModel {
	private static final String SADDLEBAGS = "saddlebags";
	private static final int TEXTURE_WIDTH = 64;
	private static final int TEXTURE_HEIGHT = 32;
	private static final float BODY_X_ROT = Mth.HALF_PI;
	private static final float STRAP_LIFT = 0.05F;
	private final ModelPart saddlebags;

	public FoxSaddlebagsModel(ModelPart root) {
		super(root);
		saddlebags = body.getChild(SADDLEBAGS);
	}

	public static LayerDefinition createSmallLayer() {
		MeshDefinition mesh = foxSkeleton();
		saddlebagsPart(mesh, CubeListBuilder.create()
			.texOffs(0, 0).addBox(-5.05F, 0.0F, -2.5F, 2.0F, 4.0F, 5.0F)
			.texOffs(16, 0).addBox(3.05F, 0.0F, -2.5F, 2.0F, 4.0F, 5.0F)
			.texOffs(0, 12).addBox(-5.0F, -1.0F, -1.0F, 10.0F, 1.0F, 2.0F, new CubeDeformation(STRAP_LIFT)));
		return LayerDefinition.create(mesh, TEXTURE_WIDTH, TEXTURE_HEIGHT);
	}

	public static LayerDefinition createLargeLayer() {
		MeshDefinition mesh = foxSkeleton();
		saddlebagsPart(mesh, CubeListBuilder.create()
			.texOffs(0, 0).addBox(-6.05F, -1.0F, -3.5F, 3.0F, 6.0F, 7.0F)
			.texOffs(20, 0).addBox(3.05F, -1.0F, -3.5F, 3.0F, 6.0F, 7.0F)
			.texOffs(0, 14).addBox(-6.0F, -1.0F, -1.0F, 12.0F, 1.0F, 2.0F, new CubeDeformation(STRAP_LIFT))
			.texOffs(40, 0).addBox(-3.0F, -3.0F, -2.0F, 6.0F, 2.0F, 4.0F));
		return LayerDefinition.create(mesh, TEXTURE_WIDTH, TEXTURE_HEIGHT);
	}

	@Override
	public void setupAnim(FoxRenderState state) {
		super.setupAnim(state);
		saddlebags.visible = !state.isSleeping;
		saddlebags.xRot = -body.xRot;
	}

	private static MeshDefinition foxSkeleton() {
		MeshDefinition mesh = new MeshDefinition();
		PartDefinition root = mesh.getRoot();
		root.addOrReplaceChild("head", CubeListBuilder.create(), PartPose.offset(-1.0F, 16.5F, -3.0F));
		PartDefinition body = root.addOrReplaceChild("body", CubeListBuilder.create(), PartPose.offsetAndRotation(0.0F, 16.0F, -6.0F, BODY_X_ROT, 0.0F, 0.0F));
		body.addOrReplaceChild("tail", CubeListBuilder.create(), PartPose.offsetAndRotation(-4.0F, 15.0F, -1.0F, -0.05235988F, 0.0F, 0.0F));
		root.addOrReplaceChild("right_hind_leg", CubeListBuilder.create(), PartPose.offset(-5.0F, 17.5F, 7.0F));
		root.addOrReplaceChild("left_hind_leg", CubeListBuilder.create(), PartPose.offset(-1.0F, 17.5F, 7.0F));
		root.addOrReplaceChild("right_front_leg", CubeListBuilder.create(), PartPose.offset(-5.0F, 17.5F, 0.0F));
		root.addOrReplaceChild("left_front_leg", CubeListBuilder.create(), PartPose.offset(-1.0F, 17.5F, 0.0F));
		return mesh;
	}

	private static void saddlebagsPart(MeshDefinition mesh, CubeListBuilder cubes) {
		mesh.getRoot().getChild("body").addOrReplaceChild(SADDLEBAGS, cubes, PartPose.offsetAndRotation(0.0F, 9.5F, 2.0F, -BODY_X_ROT, 0.0F, 0.0F));
	}
}
