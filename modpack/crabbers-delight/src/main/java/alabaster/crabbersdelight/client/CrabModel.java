package alabaster.crabbersdelight.client;

import alabaster.crabbersdelight.CrabbersDelight;
import net.minecraft.client.animation.KeyframeAnimation;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.util.Mth;

class CrabModel extends EntityModel<CrabRenderer.State> {
	static final ModelLayerLocation LAYER = new ModelLayerLocation(CrabbersDelight.id("crab"), "main");

	private final ModelPart crab;
	private final KeyframeAnimation walk;
	private final KeyframeAnimation idle;

	CrabModel(ModelPart root) {
		super(root);
		crab = root.getChild("crab");
		walk = CrabAnimations.WALK.bake(root);
		idle = CrabAnimations.IDLE.bake(root);
	}

	static LayerDefinition createLayer() {
		MeshDefinition mesh = new MeshDefinition();
		PartDefinition root = mesh.getRoot();
		PartDefinition crab = root.addOrReplaceChild("crab", CubeListBuilder.create(), PartPose.offset(0.0F, 21.0F, 0.5F));
		PartDefinition fullbody = crab.addOrReplaceChild("fullbody", CubeListBuilder.create(), PartPose.offset(-3.0F, -1.5F, -3.5F));
		fullbody.addOrReplaceChild("eye", CubeListBuilder.create().texOffs(5, 4).addBox(5.5F, -1.5F, 0.0F, 1.0F, 1.0F, 0.01F)
				.texOffs(5, 5).addBox(-0.5F, -1.5F, 0.0F, 1.0F, 1.0F, 0.01F), PartPose.offset(0.0F, 0.0F, 0.0F));
		PartDefinition bigclaw = fullbody.addOrReplaceChild("bigclaw", CubeListBuilder.create(), PartPose.offset(8.5165F, 0.0121F, 4.7325F));
		PartDefinition bigclawbottom = bigclaw.addOrReplaceChild("bigclawbottom", CubeListBuilder.create(), PartPose.offset(0.2405F, -0.0456F, -0.4621F));
		bigclawbottom.addOrReplaceChild("bigclawbottom_r1", CubeListBuilder.create().texOffs(16, 15).addBox(-1.9052F, 0.1072F, -6.8775F, 4.0F, 3.0F, 7.0F), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -0.1835F, -0.5658F, 0.0179F));
		PartDefinition bigclawtop = bigclaw.addOrReplaceChild("bigclawtop", CubeListBuilder.create(), PartPose.offset(0.0F, 0.0F, 0.0F));
		bigclawtop.addOrReplaceChild("bigclawtop_r1", CubeListBuilder.create().texOffs(0, 22).addBox(-1.9506F, -2.8472F, -7.3965F, 4.0F, 3.0F, 7.0F), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -0.1835F, -0.5658F, 0.0179F));
		PartDefinition smallclaw = fullbody.addOrReplaceChild("smallclaw", CubeListBuilder.create(), PartPose.offset(-2.5396F, 1.2184F, 4.2473F));
		smallclaw.addOrReplaceChild("smallclaw_r1", CubeListBuilder.create().texOffs(0, 12).addBox(-1.2717F, -1.1118F, -4.1902F, 3.0F, 3.0F, 4.0F), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -0.1835F, 0.5658F, -0.0179F));
		PartDefinition antenna = fullbody.addOrReplaceChild("antenna", CubeListBuilder.create(), PartPose.offset(4.0F, -0.0231F, -0.1503F));
		PartDefinition rantenna = antenna.addOrReplaceChild("rantenna", CubeListBuilder.create(), PartPose.offset(-2.0F, 0.0F, 0.0F));
		rantenna.addOrReplaceChild("rantenna_r1", CubeListBuilder.create().texOffs(4, 2).addBox(-0.5F, -1.0F, -0.2F, 1.0F, 2.0F, 0.0F), PartPose.offsetAndRotation(0.0F, 0.0231F, 0.1503F, -0.3054F, 0.0F, 0.0F));
		PartDefinition rantenna2 = antenna.addOrReplaceChild("rantenna2", CubeListBuilder.create(), PartPose.offset(0.0F, 0.0F, 0.0F));
		rantenna2.addOrReplaceChild("rantenna2_r1", CubeListBuilder.create().texOffs(4, 2).addBox(-0.5F, -1.0F, -0.2F, 1.0F, 2.0F, 0.0F), PartPose.offsetAndRotation(0.0F, 0.0231F, 0.1503F, -0.3054F, 0.0F, 0.0F));
		fullbody.addOrReplaceChild("bodybase", CubeListBuilder.create().texOffs(0, 1).mirror().addBox(-4.5F, -2.0F, -3.5F, 9.0F, 4.0F, 7.0F).mirror(false), PartPose.offset(3.0F, 1.5F, 3.5F));
		PartDefinition legs = crab.addOrReplaceChild("legs", CubeListBuilder.create(), PartPose.offset(-4.9759F, 2.5095F, 0.0F));
		PartDefinition rlegs = legs.addOrReplaceChild("rlegs", CubeListBuilder.create(), PartPose.offset(0.0F, 0.0F, 0.0F));
		PartDefinition rleg1 = rlegs.addOrReplaceChild("rleg1", CubeListBuilder.create(), PartPose.offset(1.0F, -1.0F, -2.0F));
		rleg1.addOrReplaceChild("rleg1_r1", CubeListBuilder.create().texOffs(-1, 0).addBox(-2.4129F, -0.0617F, -0.5F, 2.0F, 0.0F, 1.0F), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, -0.829F));
		PartDefinition rleg2 = rlegs.addOrReplaceChild("rleg2", CubeListBuilder.create(), PartPose.offset(1.0F, -1.0F, 0.0F));
		rleg2.addOrReplaceChild("rleg2_r1", CubeListBuilder.create().texOffs(-1, 1).addBox(-2.4129F, -0.0617F, -0.5F, 2.0F, 0.0F, 1.0F), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, -0.829F));
		PartDefinition rleg3 = rlegs.addOrReplaceChild("rleg3", CubeListBuilder.create(), PartPose.offset(1.0F, -1.0F, 2.0F));
		rleg3.addOrReplaceChild("rleg3_r1", CubeListBuilder.create().texOffs(-1, 0).addBox(-2.4129F, -0.0617F, -0.5F, 2.0F, 0.0F, 1.0F), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, -0.829F));
		PartDefinition llegs = legs.addOrReplaceChild("llegs", CubeListBuilder.create(), PartPose.offset(9.9518F, 0.0F, 0.0F));
		PartDefinition lleg1 = llegs.addOrReplaceChild("lleg1", CubeListBuilder.create(), PartPose.offset(-1.0F, -1.0F, -2.0F));
		lleg1.addOrReplaceChild("lleg1_r1", CubeListBuilder.create().texOffs(-1, 0).addBox(0.4129F, -0.0617F, -0.5F, 2.0F, 0.0F, 1.0F), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.829F));
		PartDefinition lleg2 = llegs.addOrReplaceChild("lleg2", CubeListBuilder.create(), PartPose.offset(-1.0F, -1.0F, 0.0F));
		lleg2.addOrReplaceChild("lleg2_r1", CubeListBuilder.create().texOffs(-1, 1).addBox(0.4129F, -0.0617F, -0.5F, 2.0F, 0.0F, 1.0F), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.829F));
		PartDefinition lleg3 = llegs.addOrReplaceChild("lleg3", CubeListBuilder.create(), PartPose.offset(-1.0F, -1.0F, 2.0F));
		lleg3.addOrReplaceChild("lleg3_r1", CubeListBuilder.create().texOffs(-1, 0).addBox(0.4129F, -0.0617F, -0.5F, 2.0F, 0.0F, 1.0F), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.829F));
		return LayerDefinition.create(mesh, 64, 64);
	}

	@Override
	public void setupAnim(CrabRenderer.State state) {
		super.setupAnim(state);
		crab.yRot = Mth.clamp(state.yRot, -30.0F, 30.0F) * Mth.DEG_TO_RAD;
		crab.xRot = Mth.clamp(state.xRot, -25.0F, 45.0F) * Mth.DEG_TO_RAD;
		walk.applyWalk(state.walkAnimationPos, state.walkAnimationSpeed, 2.0F, 5.0F);
		idle.apply(state.idleAnimation, state.ageInTicks);
	}
}
