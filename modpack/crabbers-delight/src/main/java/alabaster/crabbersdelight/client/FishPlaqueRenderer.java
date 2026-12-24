package alabaster.crabbersdelight.client;

import java.util.Map;
import java.util.WeakHashMap;

import alabaster.crabbersdelight.ModEntities;
import alabaster.crabbersdelight.block.FishPlaqueBlock;
import alabaster.crabbersdelight.block.FishPlaqueBlockEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.entity.EntityRenderDispatcher;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.state.AxolotlRenderState;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.Direction;
import net.minecraft.util.ProblemReporter;
import net.minecraft.world.entity.Bucketable;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.animal.fish.Pufferfish;
import net.minecraft.world.level.storage.TagValueInput;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

/** Hangs the fish on the plaque: a puffed up pufferfish, the head of an axolotl, anything else on its side. */
class FishPlaqueRenderer implements BlockEntityRenderer<FishPlaqueBlockEntity, FishPlaqueRenderer.State> {
	private static final float SCALE = 0.53125F;
	private static final Map<EntityType<?>, Placement> PLACEMENTS = Map.of(
			EntityTypes.COD, new Placement(0.0F, 0.0F, 0.0F, 0.0625F, -0.0625F, -0.25F),
			EntityTypes.SALMON, new Placement(0.0F, 0.0F, 0.0F, 0.0625F, 0.0F, -0.1875F),
			EntityTypes.TROPICAL_FISH, new Placement(0.0F, 0.0F, 0.0F, 0.0625F, -0.0625F, -0.25F),
			EntityTypes.TADPOLE, new Placement(0.0F, 180.0F, 0.0F, -0.125F, -0.0625F, -0.08F),
			ModEntities.CRAB, new Placement(-90.0F, 180.0F, -90.0F, -0.125F, -0.125F, -0.125F));

	private record Placement(float yaw, float roll, float pitch, float up, float right, float forward) {
		private static final Placement DEFAULT = new Placement(0.0F, 0.0F, 0.0F, 0.0625F, -0.0625F, -0.25F);
	}

	private record CachedFish(int version, @Nullable Entity entity) {
	}

	static class State extends BlockEntityRenderState {
		@Nullable EntityRenderState fish;
		Direction facing = Direction.NORTH;
		float scale;
	}

	private final EntityRenderDispatcher entityRenderer;
	private final ModelPart axolotlHead;
	private final ModelPart babyAxolotlHead;
	private final Map<FishPlaqueBlockEntity, CachedFish> cache = new WeakHashMap<>();

	FishPlaqueRenderer(BlockEntityRendererProvider.Context context) {
		entityRenderer = context.entityRenderer();
		axolotlHead = context.bakeLayer(ModelLayers.AXOLOTL).getChild("body").getChild("head");
		babyAxolotlHead = context.bakeLayer(ModelLayers.AXOLOTL_BABY).getChild("root").getChild("body").getChild("head");
		babyAxolotlHead.z = axolotlHead.z;
	}

	@Override
	public State createRenderState() {
		return new State();
	}

	@Override
	public void extractRenderState(FishPlaqueBlockEntity plaque, State state, float partialTick, Vec3 camera,
			ModelFeatureRenderer.@Nullable CrumblingOverlay breakProgress) {
		BlockEntityRenderer.super.extractRenderState(plaque, state, partialTick, camera, breakProgress);
		state.facing = plaque.getBlockState().getValue(FishPlaqueBlock.FACING);
		state.fish = null;
		Entity fish = getFish(plaque);
		if (fish != null) {
			state.fish = entityRenderer.extractEntity(fish, 0.0F);
			state.fish.lightCoords = state.lightCoords;
			state.fish.shadowPieces.clear();
			state.scale = SCALE * 1.5F / Math.max(1.0F, Math.max(fish.getBbWidth(), fish.getBbHeight()));
		}
	}

	private @Nullable Entity getFish(FishPlaqueBlockEntity plaque) {
		CachedFish cached = cache.get(plaque);
		if (cached == null || cached.version != plaque.getDataVersion()) {
			cached = new CachedFish(plaque.getDataVersion(), createFish(plaque));
			cache.put(plaque, cached);
		}
		return cached.entity;
	}

	private static @Nullable Entity createFish(FishPlaqueBlockEntity plaque) {
		if (plaque.getEntityType() == null || plaque.getLevel() == null) {
			return null;
		}
		Entity fish = plaque.getEntityType().create(plaque.getLevel(), EntitySpawnReason.LOAD);
		if (fish != null) {
			// Renderers ask for it; the same one as for the entity in a spawner.
			fish.setId(-1);
		}
		if (fish instanceof Bucketable bucketable) {
			bucketable.loadFromBucketTag(plaque.getEntityData());
		} else if (fish != null && !plaque.getEntityData().isEmpty()) {
			fish.load(TagValueInput.create(ProblemReporter.DISCARDING, plaque.getLevel().registryAccess(), plaque.getEntityData()));
		}
		if (fish instanceof Pufferfish pufferfish) {
			pufferfish.setPuffState(Pufferfish.STATE_FULL);
		}
		return fish;
	}

	@Override
	public void submit(State state, PoseStack pose, SubmitNodeCollector collector, CameraRenderState camera) {
		if (state.fish == null) {
			return;
		}
		pose.pushPose();
		if (state.fish instanceof AxolotlRenderState axolotl) {
			submitHead(axolotl, state, pose, collector);
		} else {
			if (state.fish.entityType == EntityTypes.PUFFERFISH) {
				pose.translate(0.5, 0.155, 0.5);
				translate(pose, state.facing, -0.35F);
				pose.rotateDegrees(Axis.YP, -state.facing.toYRot());
			} else {
				placeOnSide(state, pose);
			}
			pose.scale(state.scale, state.scale, state.scale);
			entityRenderer.submit(state.fish, camera, 0.0, 0.0, 0.0, pose, collector);
		}
		pose.popPose();
	}

	private static void placeOnSide(State state, PoseStack pose) {
		Placement placement = PLACEMENTS.getOrDefault(state.fish.entityType, Placement.DEFAULT);
		pose.translate(0.5, state.scale / 1.5F + placement.up, 0.5);
		translate(pose, state.facing, placement.forward - 0.25F);
		translate(pose, state.facing.getClockWise(), placement.right);
		pose.rotateDegrees(Axis.YP, 270.0F - state.facing.toYRot() + placement.yaw);
		pose.rotateDegrees(Axis.ZP, 90.0F + placement.roll);
		pose.rotateDegrees(Axis.XP, placement.pitch);
		pose.translate(-0.125F, -0.16F, 0.125F);
	}

	private void submitHead(AxolotlRenderState axolotl, State state, PoseStack pose, SubmitNodeCollector collector) {
		if (!(entityRenderer.getRenderer(axolotl) instanceof LivingEntityRenderer<?, ? super AxolotlRenderState, ?> renderer)) {
			return;
		}
		pose.translate(0.5, 0.48, 0.5);
		translate(pose, state.facing, -0.9F);
		pose.rotateDegrees(Axis.YP, 180.0F - state.facing.toYRot());
		pose.rotateDegrees(Axis.ZP, 180.0F);
		pose.scale(state.scale, state.scale, state.scale);
		collector.submitModelPart(axolotl.isBaby ? babyAxolotlHead : axolotlHead, pose,
				RenderTypes.entityCutout(renderer.getTextureLocation(axolotl)), state.lightCoords, OverlayTexture.NO_OVERLAY, null);
	}

	private static void translate(PoseStack pose, Direction direction, float distance) {
		pose.translate(direction.getStepX() * distance, 0.0F, direction.getStepZ() * distance);
	}
}
