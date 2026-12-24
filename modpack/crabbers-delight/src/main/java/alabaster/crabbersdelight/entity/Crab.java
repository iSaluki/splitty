package alabaster.crabbersdelight.entity;

import alabaster.crabbersdelight.ModEntities;
import alabaster.crabbersdelight.ModItems;
import alabaster.crabbersdelight.ModTags;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.RandomSource;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.AnimationState;
import net.minecraft.world.entity.Bucketable;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.BreedGoal;
import net.minecraft.world.entity.ai.goal.FollowParentGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.PanicGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.RandomStrollGoal;
import net.minecraft.world.entity.ai.goal.TemptGoal;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import org.jspecify.annotations.Nullable;

public class Crab extends Animal implements Bucketable {
	private static final EntityDataAccessor<Boolean> FROM_BUCKET = SynchedEntityData.defineId(Crab.class, EntityDataSerializers.BOOLEAN);
	private static final EntityDataAccessor<Integer> VARIANT = SynchedEntityData.defineId(Crab.class, EntityDataSerializers.INT);
	private static final EntityDataAccessor<Byte> FLAGS = SynchedEntityData.defineId(Crab.class, EntityDataSerializers.BYTE);
	/** The saved number of a variant is its place in the alphabet. */
	private static final DyeColor[] VARIANTS = {DyeColor.BLACK, DyeColor.BLUE, DyeColor.BROWN, DyeColor.CYAN, DyeColor.GRAY,
			DyeColor.GREEN, DyeColor.LIGHT_BLUE, DyeColor.LIGHT_GRAY, DyeColor.LIME, DyeColor.MAGENTA, DyeColor.ORANGE,
			DyeColor.PINK, DyeColor.PURPLE, DyeColor.RED, DyeColor.WHITE, DyeColor.YELLOW};

	public final AnimationState idleAnimation = new AnimationState();
	private int idleTimeout;

	public Crab(EntityType<? extends Crab> type, Level level) {
		super(type, level);
	}

	public static AttributeSupplier.Builder createAttributes() {
		return Animal.createAnimalAttributes()
				.add(Attributes.MAX_HEALTH, 10.0)
				.add(Attributes.MOVEMENT_SPEED, 0.2)
				.add(Attributes.ATTACK_KNOCKBACK, 1.5)
				.add(Attributes.KNOCKBACK_RESISTANCE, 0.5)
				.add(Attributes.ATTACK_DAMAGE, 3.0)
				.add(Attributes.FOLLOW_RANGE, 24.0)
				.add(Attributes.WATER_MOVEMENT_EFFICIENCY, 1.0);
	}

	public static boolean checkSpawnRules(EntityType<Crab> type, ServerLevelAccessor level, EntitySpawnReason reason,
			BlockPos pos, RandomSource random) {
		return level.getBlockState(pos.below()).is(ModTags.CRAB_SPAWN_ON);
	}

	@Override
	protected void registerGoals() {
		goalSelector.addGoal(0, new RandomLookAroundGoal(this));
		goalSelector.addGoal(1, new PanicGoal(this, 2.0));
		goalSelector.addGoal(2, new BreedGoal(this, 1.0));
		goalSelector.addGoal(3, new TemptGoal(this, 0.75, this::isFood, false));
		goalSelector.addGoal(4, new FollowParentGoal(this, 1.1));
		goalSelector.addGoal(5, new LookAtPlayerGoal(this, Player.class, 6.0F));
		goalSelector.addGoal(6, new RandomStrollGoal(this, 1.0));
	}

	@Override
	protected void defineSynchedData(SynchedEntityData.Builder data) {
		super.defineSynchedData(data);
		data.define(VARIANT, 0);
		data.define(FROM_BUCKET, false);
		data.define(FLAGS, (byte) 0);
	}

	/** Crabs breathe on land and under water. */
	@Override
	public void baseTick() {
		super.baseTick();
		setAirSupply(getMaxAirSupply());
	}

	@Override
	public void tick() {
		super.tick();
		if (level().isClientSide() && --idleTimeout < 0) {
			idleTimeout = 60;
			idleAnimation.start(tickCount);
		}
	}

	@Override
	public void aiStep() {
		super.aiStep();
		if (!level().isClientSide()) {
			setClimbing(Direction.Plane.HORIZONTAL.stream()
					.anyMatch(side -> level().getBlockState(blockPosition().relative(side)).isSolid()));
		}
	}

	@Override
	protected void doPush(Entity entity) {
		super.doPush(entity);
		if (entity instanceof Crab) {
			setClimbing(horizontalCollision);
		}
	}

	private void setClimbing(boolean climbing) {
		entityData.set(FLAGS, (byte) (climbing ? 1 : 0));
	}

	@Override
	public boolean onClimbable() {
		return (entityData.get(FLAGS) & 1) != 0;
	}

	@Override
	public boolean causeFallDamage(double distance, float multiplier, DamageSource source) {
		return false;
	}

	@Override
	public boolean isAffectedByFluids() {
		return false;
	}

	@Override
	public boolean isPushedByFluid() {
		return false;
	}

	@Override
	public boolean requiresCustomPersistence() {
		return super.requiresCustomPersistence() || fromBucket();
	}

	public DyeColor getVariant() {
		return VARIANTS[Math.floorMod(entityData.get(VARIANT), VARIANTS.length)];
	}

	private void setVariant(DyeColor color) {
		for (int i = 0; i < VARIANTS.length; i++) {
			if (VARIANTS[i] == color) {
				entityData.set(VARIANT, i);
			}
		}
	}

	@Override
	public SpawnGroupData finalizeSpawn(ServerLevelAccessor level, DifficultyInstance difficulty, EntitySpawnReason reason,
			@Nullable SpawnGroupData groupData) {
		Holder<Biome> biome = level.getBiome(blockPosition());
		if (biome.is(Biomes.BEACH)) {
			setVariant(DyeColor.RED);
		} else if (biome.is(Biomes.SWAMP)) {
			setVariant(DyeColor.GREEN);
		} else if (biome.is(Biomes.STONY_SHORE)) {
			setVariant(DyeColor.LIGHT_GRAY);
		} else if (biome.is(Biomes.SNOWY_BEACH)) {
			setVariant(DyeColor.WHITE);
		} else {
			setVariant(DyeColor.BLUE);
		}
		return super.finalizeSpawn(level, difficulty, reason, groupData);
	}

	@Override
	protected void addAdditionalSaveData(ValueOutput output) {
		super.addAdditionalSaveData(output);
		output.putInt("Variant", entityData.get(VARIANT));
		output.putBoolean("FromBucket", fromBucket());
	}

	@Override
	protected void readAdditionalSaveData(ValueInput input) {
		super.readAdditionalSaveData(input);
		entityData.set(VARIANT, input.getIntOr("Variant", 0));
		setFromBucket(input.getBooleanOr("FromBucket", false));
	}

	@Override
	public boolean isFood(ItemStack stack) {
		return stack.is(ModTags.CRAB_TEMPT_ITEM);
	}

	@Override
	public @Nullable Crab getBreedOffspring(ServerLevel level, AgeableMob partner) {
		Crab baby = ModEntities.CRAB.create(level, EntitySpawnReason.BREEDING);
		if (baby != null && partner instanceof Crab other) {
			baby.setVariant(DyeColor.getMixedColor(level, getVariant(), other.getVariant()));
		}
		return baby;
	}

	@Override
	public InteractionResult mobInteract(Player player, InteractionHand hand) {
		ItemStack stack = player.getItemInHand(hand);
		DyeColor dye = stack.get(DataComponents.DYE);
		if (dye != null && dye != getVariant()) {
			if (!level().isClientSide()) {
				setVariant(dye);
				stack.consume(1, player);
			}
			return InteractionResult.SUCCESS;
		}
		return Bucketable.bucketMobPickup(player, hand, this).orElseGet(() -> super.mobInteract(player, hand));
	}

	@Override
	public boolean fromBucket() {
		return entityData.get(FROM_BUCKET);
	}

	@Override
	public void setFromBucket(boolean fromBucket) {
		entityData.set(FROM_BUCKET, fromBucket);
	}

	@Override
	@SuppressWarnings("deprecation")
	public void saveToBucketTag(ItemStack bucket) {
		Bucketable.saveDefaultDataToBucketTag(this, bucket);
		CustomData.update(DataComponents.BUCKET_ENTITY_DATA, bucket, tag -> {
			tag.putInt("Age", getAge());
			tag.putInt("Variant", entityData.get(VARIANT));
		});
	}

	@Override
	@SuppressWarnings("deprecation")
	public void loadFromBucketTag(CompoundTag tag) {
		Bucketable.loadDefaultDataFromBucketTag(this, tag);
		tag.getInt("Age").ifPresent(this::setAge);
		tag.getInt("Variant").ifPresent(variant -> entityData.set(VARIANT, variant));
	}

	@Override
	public ItemStack getBucketItemStack() {
		return new ItemStack(ModItems.CRAB_BUCKET);
	}

	@Override
	public SoundEvent getPickupSound() {
		return SoundEvents.BUCKET_FILL_AXOLOTL;
	}
}
