package alabaster.crabbersdelight.client;

import net.minecraft.client.animation.AnimationChannel;
import net.minecraft.client.animation.AnimationChannel.Interpolations;
import net.minecraft.client.animation.AnimationChannel.Targets;
import net.minecraft.client.animation.AnimationDefinition;
import net.minecraft.client.animation.Keyframe;

import static net.minecraft.client.animation.KeyframeAnimations.degreeVec;
import static net.minecraft.client.animation.KeyframeAnimations.posVec;
import static net.minecraft.client.animation.KeyframeAnimations.scaleVec;

/** Exported from Blockbench. */
final class CrabAnimations {
	static final AnimationDefinition IDLE = AnimationDefinition.Builder.withLength(1.5F).looping()
			.addAnimation("llegs", new AnimationChannel(Targets.ROTATION,
					new Keyframe(0.0F, degreeVec(0.0F, 0.0F, 0.0F), Interpolations.LINEAR),
					new Keyframe(0.7F, degreeVec(0.0F, 0.0F, 1.875F), Interpolations.LINEAR),
					new Keyframe(1.5F, degreeVec(0.0F, 0.0F, 0.0F), Interpolations.LINEAR)))
			.addAnimation("llegs", new AnimationChannel(Targets.POSITION,
					new Keyframe(0.0F, posVec(0.0F, 0.0F, 0.0F), Interpolations.LINEAR),
					new Keyframe(0.7F, posVec(0.0F, 0.125F, 0.0F), Interpolations.LINEAR),
					new Keyframe(1.5F, posVec(0.0F, 0.0F, 0.0F), Interpolations.LINEAR)))
			.addAnimation("llegs", new AnimationChannel(Targets.SCALE,
					new Keyframe(0.0F, scaleVec(1.0F, 1.0F, 1.0F), Interpolations.LINEAR)))
			.addAnimation("bigclaw", new AnimationChannel(Targets.ROTATION,
					new Keyframe(0.0F, degreeVec(0.0F, 0.0F, 0.0F), Interpolations.LINEAR),
					new Keyframe(0.7F, degreeVec(-1.8821F, -1.2393F, -1.7114F), Interpolations.LINEAR),
					new Keyframe(1.5F, degreeVec(0.0F, 0.0F, 0.0F), Interpolations.LINEAR)))
			.addAnimation("antenna", new AnimationChannel(Targets.ROTATION,
					new Keyframe(0.0F, degreeVec(0.0F, 0.0F, 0.0F), Interpolations.LINEAR),
					new Keyframe(0.7F, degreeVec(1.25F, 0.0F, 0.0F), Interpolations.LINEAR),
					new Keyframe(1.5F, degreeVec(0.0F, 0.0F, 0.0F), Interpolations.LINEAR)))
			.addAnimation("antenna", new AnimationChannel(Targets.POSITION,
					new Keyframe(0.0F, posVec(0.0F, 0.0F, 0.0F), Interpolations.LINEAR),
					new Keyframe(0.7F, posVec(0.0F, 0.125F, 0.0F), Interpolations.LINEAR),
					new Keyframe(1.5F, posVec(0.0F, 0.0F, 0.0F), Interpolations.LINEAR)))
			.addAnimation("eye", new AnimationChannel(Targets.ROTATION,
					new Keyframe(0.0F, degreeVec(0.0F, 0.0F, 0.01F), Interpolations.LINEAR)))
			.addAnimation("eye", new AnimationChannel(Targets.POSITION,
					new Keyframe(0.0F, posVec(0.0F, 0.0F, 0.0F), Interpolations.LINEAR),
					new Keyframe(0.7F, posVec(0.0F, 0.125F, 0.0F), Interpolations.LINEAR),
					new Keyframe(1.5F, posVec(0.0F, 0.0F, 0.0F), Interpolations.LINEAR)))
			.addAnimation("smallclaw", new AnimationChannel(Targets.ROTATION,
					new Keyframe(0.0F, degreeVec(0.0F, 0.0F, 0.0F), Interpolations.LINEAR),
					new Keyframe(0.8F, degreeVec(-3.2975F, -0.6625F, 2.7125F), Interpolations.LINEAR),
					new Keyframe(1.5F, degreeVec(0.0F, 0.0F, 0.0F), Interpolations.LINEAR)))
			.addAnimation("rlegs", new AnimationChannel(Targets.ROTATION,
					new Keyframe(0.0F, degreeVec(0.0F, 0.0F, 0.0F), Interpolations.LINEAR),
					new Keyframe(0.8F, degreeVec(0.0F, 0.0F, -1.875F), Interpolations.LINEAR),
					new Keyframe(1.5F, degreeVec(0.0F, 0.0F, 0.0F), Interpolations.LINEAR)))
			.addAnimation("rlegs", new AnimationChannel(Targets.POSITION,
					new Keyframe(0.0F, posVec(0.0F, 0.0F, 0.0F), Interpolations.LINEAR),
					new Keyframe(0.8F, posVec(0.0F, 0.125F, 0.0F), Interpolations.LINEAR),
					new Keyframe(1.5F, posVec(0.0F, 0.0F, 0.0F), Interpolations.LINEAR)))
			.addAnimation("rlegs", new AnimationChannel(Targets.SCALE,
					new Keyframe(0.0F, scaleVec(1.0F, 1.0F, 1.0F), Interpolations.LINEAR)))
			.addAnimation("bodybase", new AnimationChannel(Targets.POSITION,
					new Keyframe(0.0F, posVec(0.0F, 0.0F, 0.0F), Interpolations.LINEAR),
					new Keyframe(0.8F, posVec(0.0F, 0.125F, 0.0F), Interpolations.LINEAR),
					new Keyframe(1.5F, posVec(0.0F, 0.0F, 0.0F), Interpolations.LINEAR)))
			.addAnimation("bigclawtop", new AnimationChannel(Targets.ROTATION,
					new Keyframe(0.0F, degreeVec(0.0F, 0.0F, 0.0F), Interpolations.LINEAR),
					new Keyframe(0.7F, degreeVec(-1.2453F, -0.1088F, -1.2453F), Interpolations.LINEAR),
					new Keyframe(1.5F, degreeVec(0.0F, 0.0F, 0.0F), Interpolations.LINEAR)))
			.addAnimation("bigclawtop", new AnimationChannel(Targets.SCALE,
					new Keyframe(0.0F, scaleVec(1.0F, 1.0F, 1.0F), Interpolations.LINEAR)))
			.build();

	static final AnimationDefinition WALK = AnimationDefinition.Builder.withLength(1.0F).looping()
			.addAnimation("bigclaw", new AnimationChannel(Targets.ROTATION,
					new Keyframe(0.0F, degreeVec(0.0F, 0.0F, 0.0F), Interpolations.LINEAR),
					new Keyframe(0.5F, degreeVec(-7.5283F, -4.9571F, -6.8457F), Interpolations.LINEAR),
					new Keyframe(1.0F, degreeVec(0.0F, 0.0F, 0.0F), Interpolations.LINEAR)))
			.addAnimation("bigclawtop", new AnimationChannel(Targets.ROTATION,
					new Keyframe(0.0F, degreeVec(0.0F, 0.0F, 0.0F), Interpolations.LINEAR),
					new Keyframe(0.5F, degreeVec(-4.9811F, -0.4352F, -4.9811F), Interpolations.LINEAR),
					new Keyframe(1.0F, degreeVec(0.0F, 0.0F, 0.0F), Interpolations.LINEAR)))
			.addAnimation("smallclaw", new AnimationChannel(Targets.ROTATION,
					new Keyframe(0.0F, degreeVec(0.0F, 0.0F, 0.0F), Interpolations.LINEAR),
					new Keyframe(0.5F, degreeVec(-13.19F, -2.65F, 10.85F), Interpolations.LINEAR),
					new Keyframe(1.0F, degreeVec(0.0F, 0.0F, 0.0F), Interpolations.LINEAR)))
			.addAnimation("smallclaw", new AnimationChannel(Targets.POSITION,
					new Keyframe(0.0F, posVec(0.0F, 0.0F, 0.0F), Interpolations.LINEAR),
					new Keyframe(0.5F, posVec(0.0F, 0.0F, 0.0F), Interpolations.LINEAR),
					new Keyframe(1.0F, posVec(0.0F, 0.0F, 0.0F), Interpolations.LINEAR)))
			.addAnimation("smallclaw", new AnimationChannel(Targets.SCALE,
					new Keyframe(0.0F, scaleVec(1.0F, 1.0F, 1.0F), Interpolations.LINEAR),
					new Keyframe(0.5F, scaleVec(1.0F, 1.0F, 1.0F), Interpolations.LINEAR),
					new Keyframe(1.0F, scaleVec(1.0F, 1.0F, 1.0F), Interpolations.LINEAR)))
			.addAnimation("rleg1", new AnimationChannel(Targets.ROTATION,
					new Keyframe(0.0F, degreeVec(0.0F, 0.0F, 0.0F), Interpolations.LINEAR),
					new Keyframe(0.25F, degreeVec(0.0F, -20.0F, 0.0F), Interpolations.LINEAR),
					new Keyframe(0.5F, degreeVec(0.0F, 0.0F, 0.0F), Interpolations.LINEAR),
					new Keyframe(0.75F, degreeVec(0.0F, -20.0F, 0.0F), Interpolations.LINEAR),
					new Keyframe(1.0F, degreeVec(0.0F, 0.0F, 0.0F), Interpolations.LINEAR)))
			.addAnimation("rleg1", new AnimationChannel(Targets.POSITION,
					new Keyframe(0.0F, posVec(0.0F, 0.0F, 0.0F), Interpolations.LINEAR)))
			.addAnimation("rleg2", new AnimationChannel(Targets.ROTATION,
					new Keyframe(0.0F, degreeVec(0.0F, 0.0F, 0.0F), Interpolations.LINEAR),
					new Keyframe(0.25F, degreeVec(0.0F, 20.0F, 0.0F), Interpolations.LINEAR),
					new Keyframe(0.5F, degreeVec(0.0F, 0.0F, 0.0F), Interpolations.LINEAR),
					new Keyframe(0.75F, degreeVec(0.0F, -20.0F, 0.0F), Interpolations.LINEAR),
					new Keyframe(1.0F, degreeVec(0.0F, 0.0F, 0.0F), Interpolations.LINEAR)))
			.addAnimation("rleg2", new AnimationChannel(Targets.POSITION,
					new Keyframe(0.0F, posVec(0.0F, 0.0F, 0.0F), Interpolations.LINEAR)))
			.addAnimation("rleg3", new AnimationChannel(Targets.ROTATION,
					new Keyframe(0.0F, degreeVec(0.0F, 0.0F, 0.0F), Interpolations.LINEAR),
					new Keyframe(0.25F, degreeVec(0.0F, 20.0F, 0.0F), Interpolations.LINEAR),
					new Keyframe(0.5F, degreeVec(0.0F, 0.0F, 0.0F), Interpolations.LINEAR),
					new Keyframe(0.75F, degreeVec(0.0F, 20.0F, 0.0F), Interpolations.LINEAR),
					new Keyframe(1.0F, degreeVec(0.0F, 0.0F, 0.0F), Interpolations.LINEAR)))
			.addAnimation("rleg3", new AnimationChannel(Targets.POSITION,
					new Keyframe(0.0F, posVec(0.0F, 0.0F, 0.0F), Interpolations.LINEAR)))
			.addAnimation("lleg1", new AnimationChannel(Targets.ROTATION,
					new Keyframe(0.0F, degreeVec(0.0F, 0.0F, 0.0F), Interpolations.LINEAR),
					new Keyframe(0.25F, degreeVec(0.0F, 20.0F, 0.0F), Interpolations.LINEAR),
					new Keyframe(0.5F, degreeVec(0.0F, 0.0F, 0.0F), Interpolations.LINEAR),
					new Keyframe(0.75F, degreeVec(0.0F, 20.0F, 0.0F), Interpolations.LINEAR),
					new Keyframe(1.0F, degreeVec(0.0F, 0.0F, 0.0F), Interpolations.LINEAR)))
			.addAnimation("lleg1", new AnimationChannel(Targets.POSITION,
					new Keyframe(0.0F, posVec(0.0F, 0.0F, 0.0F), Interpolations.LINEAR)))
			.addAnimation("lleg2", new AnimationChannel(Targets.ROTATION,
					new Keyframe(0.0F, degreeVec(0.0F, 0.0F, 0.0F), Interpolations.LINEAR),
					new Keyframe(0.25F, degreeVec(0.0F, -20.0F, 0.0F), Interpolations.LINEAR),
					new Keyframe(0.5F, degreeVec(0.0F, 0.0F, 0.0F), Interpolations.LINEAR),
					new Keyframe(0.75F, degreeVec(0.0F, 20.0F, 0.0F), Interpolations.LINEAR),
					new Keyframe(1.0F, degreeVec(0.0F, 0.0F, 0.0F), Interpolations.LINEAR)))
			.addAnimation("lleg2", new AnimationChannel(Targets.POSITION,
					new Keyframe(0.0F, posVec(0.0F, 0.0F, 0.0F), Interpolations.LINEAR)))
			.addAnimation("lleg3", new AnimationChannel(Targets.ROTATION,
					new Keyframe(0.0F, degreeVec(0.0F, 0.0F, 0.0F), Interpolations.LINEAR),
					new Keyframe(0.25F, degreeVec(0.0F, -20.0F, 0.0F), Interpolations.LINEAR),
					new Keyframe(0.5F, degreeVec(0.0F, 0.0F, 0.0F), Interpolations.LINEAR),
					new Keyframe(0.75F, degreeVec(0.0F, -20.0F, 0.0F), Interpolations.LINEAR),
					new Keyframe(1.0F, degreeVec(0.0F, 0.0F, 0.0F), Interpolations.LINEAR)))
			.addAnimation("lleg3", new AnimationChannel(Targets.POSITION,
					new Keyframe(0.0F, posVec(0.0F, 0.0F, 0.0F), Interpolations.LINEAR)))
			.build();

	private CrabAnimations() {
	}
}
