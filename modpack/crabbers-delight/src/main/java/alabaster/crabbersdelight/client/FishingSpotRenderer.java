package alabaster.crabbersdelight.client;

import alabaster.crabbersdelight.entity.FishingSpot;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.util.ARGB;
import net.minecraft.util.LightCoordsUtil;
import net.minecraft.util.Mth;

/** Pixelated ripples on the water with dark fish circling below. */
class FishingSpotRenderer extends EntityRenderer<FishingSpot, FishingSpotRenderer.State> {
	private static final float PIXEL = 0.05F;
	private static final float FADE_IN_TICKS = 20.0F;

	private static final int RIPPLES = 3;
	private static final int RIPPLE_TICKS = 90;
	private static final float RIPPLE_SPREAD = 0.55F;
	private static final float RIPPLE_RADIUS = 0.85F;
	private static final float RIPPLE_THICKNESS = 0.15F;
	private static final float RIPPLE_ALPHA = 0.7F;

	private static final int FISH = 12;
	private static final int FISH_CYCLE_TICKS = 240;
	private static final int FISH_VISIBLE_TICKS = 140;
	private static final int FISH_FADE_TICKS = 20;
	private static final int FISH_DART_TICKS = 12;
	private static final float FISH_DART_DISTANCE = 4.0F;
	private static final float FISH_ALPHA = 0.85F;
	private static final float FISH_MIN_DEPTH = 0.3F;
	private static final float FISH_MAX_DEPTH = 3.0F;
	/** From head to tail. */
	private static final String[] FISH_SHAPE = {"  #  ", " ### ", "#####", "#####", "  #  ", "## ##", "#   #"};

	static class State extends EntityRenderState {
		int id;
		float radius;
		float age;
		float fadeTime;
		boolean disturbed;
	}

	FishingSpotRenderer(EntityRendererProvider.Context context) {
		super(context);
	}

	@Override
	public State createRenderState() {
		return new State();
	}

	@Override
	public void extractRenderState(FishingSpot spot, State state, float partialTick) {
		super.extractRenderState(spot, state, partialTick);
		state.id = spot.getId();
		state.age = spot.tickCount + partialTick;
		state.fadeTime = spot.getFadeTime(partialTick);
		state.disturbed = spot.isDisturbed();
		state.radius = spot.getRadius() * smooth(state.age / FADE_IN_TICKS) * (1.0F - smooth(state.fadeTime / FishingSpot.FADE_TICKS));
	}

	@Override
	protected boolean affectedByCulling(FishingSpot spot) {
		return false;
	}

	@Override
	public void submit(State state, PoseStack pose, SubmitNodeCollector collector, CameraRenderState camera) {
		pose.pushPose();
		pose.translate(0.0F, 0.05F, 0.0F);
		collector.submitCustomGeometry(pose, RenderTypes.debugQuads(), (last, buffer) -> {
			for (int i = 0; i < FISH; i++) {
				addFish(state, last, buffer, i);
			}
			for (int i = 0; i < RIPPLES; i++) {
				addRipple(state, last, buffer, i);
			}
		});
		pose.popPose();
		super.submit(state, pose, collector, camera);
	}

	private static void addFish(State state, PoseStack.Pose pose, VertexConsumer buffer, int index) {
		float shiftedAge = state.age + (float) FISH_CYCLE_TICKS / FISH * index;
		float time = shiftedAge % FISH_CYCLE_TICKS;
		if (time >= FISH_VISIBLE_TICKS) {
			return;
		}
		float alpha = FISH_ALPHA * smooth(time / FISH_FADE_TICKS) * smooth((FISH_VISIBLE_TICKS - time) / FISH_FADE_TICKS);
		float dart = 1.0F;
		if (state.disturbed) {
			alpha *= 1.0F - smooth(state.fadeTime / FishingSpot.FADE_TICKS);
			dart += smooth(state.fadeTime / FISH_DART_TICKS) * FISH_DART_DISTANCE;
		}
		long seed = state.id * 1000003L + index * 613L + (long) (shiftedAge / FISH_CYCLE_TICKS) * 2862933555777941757L;
		float angle = orbitAngle(seed, time);
		float radius = orbitRadius(state, seed, time);
		float nextAngle = orbitAngle(seed, time + 1.0F);
		float nextRadius = orbitRadius(state, seed, time + 1.0F);
		float x = Mth.cos(angle) * radius;
		float z = Mth.sin(angle) * radius;
		float heading = (float) Mth.atan2(Mth.sin(nextAngle) * nextRadius - z, Mth.cos(nextAngle) * nextRadius - x);
		float y = 0.1F * Mth.sin(time * (0.015F + random(seed, 10) * 0.025F) + random(seed, 11) * Mth.TWO_PI)
				- Mth.lerp(random(seed, 12), FISH_MIN_DEPTH, FISH_MAX_DEPTH);
		float dx = Mth.cos(heading) * PIXEL;
		float dz = Mth.sin(heading) * PIXEL;
		int color = ARGB.colorFromFloat(alpha, 0.0F, 0.0F, 0.0F);
		x *= dart;
		z *= dart;
		for (int column = 0; column < FISH_SHAPE.length; column++) {
			float front = FISH_SHAPE.length / 2.0F - column;
			for (int row = 0; row < FISH_SHAPE[column].length(); row++) {
				if (FISH_SHAPE[column].charAt(row) == '#') {
					float top = y + (FISH_SHAPE[column].length() / 2.0F - row) * PIXEL;
					float x0 = x + dx * (front - 1.0F);
					float x1 = x + dx * front;
					float z0 = z + dz * (front - 1.0F);
					float z1 = z + dz * front;
					buffer.addVertex(pose, x0, top - PIXEL, z0).setColor(color);
					buffer.addVertex(pose, x1, top - PIXEL, z1).setColor(color);
					buffer.addVertex(pose, x1, top, z1).setColor(color);
					buffer.addVertex(pose, x0, top, z0).setColor(color);
				}
			}
		}
	}

	private static float orbitAngle(long seed, float time) {
		float wobble = 0.9F * Mth.sin(time * (0.03F + random(seed, 6) * 0.05F) + random(seed, 7) * Mth.TWO_PI);
		return random(seed, 3) * Mth.TWO_PI + (time * 0.09F + wobble) * (random(seed, 5) > 0.5F ? 1.0F : -1.0F);
	}

	private static float orbitRadius(State state, long seed, float time) {
		float wobble = 0.35F * Mth.sin(time * (0.02F + random(seed, 8) * 0.04F) + random(seed, 9) * Mth.TWO_PI);
		return state.radius * (0.25F + random(seed, 4) * 0.5F) * (1.0F + wobble);
	}

	private static void addRipple(State state, PoseStack.Pose pose, VertexConsumer buffer, int index) {
		float shiftedAge = state.age + (float) RIPPLE_TICKS / RIPPLES * index;
		float progress = shiftedAge % RIPPLE_TICKS / RIPPLE_TICKS;
		long seed = state.id * 1000003L + index * 97L + (long) (shiftedAge / RIPPLE_TICKS) * 6364136223846793005L;
		float angle = random(seed, 1) * Mth.TWO_PI;
		float distance = random(seed, 2) * state.radius * RIPPLE_SPREAD;
		float centerX = Mth.cos(angle) * distance;
		float centerZ = Mth.sin(angle) * distance;

		float size = smooth(progress);
		float middle = size * state.radius * RIPPLE_RADIUS;
		float inner = Math.max(0.0F, middle - size * RIPPLE_THICKNESS / 2.0F);
		float outer = middle + size * RIPPLE_THICKNESS / 2.0F;
		float light = Math.max(LightCoordsUtil.sky(state.lightCoords), LightCoordsUtil.block(state.lightCoords)) / 15.0F;
		int color = ARGB.colorFromFloat(RIPPLE_ALPHA, light, light, light);
		int extent = Mth.ceil(outer / PIXEL);
		for (int gridX = -extent; gridX <= extent; gridX++) {
			for (int gridZ = -extent; gridZ <= extent; gridZ++) {
				float fromCenter = Mth.sqrt(gridX * gridX + gridZ * gridZ) * PIXEL;
				// Pixels disappear at random while the ripple spreads.
				if (fromCenter < inner || fromCenter > outer || progress > hash(gridX * 2654435761L + gridZ * 40503L + seed * 6364136223846793005L)) {
					continue;
				}
				float x = centerX + (gridX - 0.5F) * PIXEL;
				float z = centerZ + (gridZ - 0.5F) * PIXEL;
				buffer.addVertex(pose, x, 0.0F, z).setColor(color);
				buffer.addVertex(pose, x + PIXEL, 0.0F, z).setColor(color);
				buffer.addVertex(pose, x + PIXEL, 0.0F, z + PIXEL).setColor(color);
				buffer.addVertex(pose, x, 0.0F, z + PIXEL).setColor(color);
			}
		}
	}

	private static float random(long seed, int salt) {
		return hash(seed * 2862933555777941757L + salt * 3935559000370003845L);
	}

	private static float hash(long value) {
		return (int) ((value ^ value >>> 33) & 0x7FFFFFFFL) % 10000 / 10000.0F;
	}

	private static float smooth(float value) {
		float x = Mth.clamp(value, 0.0F, 1.0F);
		return x * x * (3.0F - 2.0F * x);
	}
}
