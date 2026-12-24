package alabaster.crabbersdelight.block;

import alabaster.crabbersdelight.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.Containers;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.MobBucketItem;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import org.jspecify.annotations.Nullable;

public class FishPlaqueBlockEntity extends BlockEntity {
	private @Nullable EntityType<?> entityType;
	private CompoundTag entityData = new CompoundTag();
	private ItemStack sourceBucket = ItemStack.EMPTY;
	private int dataVersion;

	public FishPlaqueBlockEntity(BlockPos pos, BlockState state) {
		super(ModBlockEntities.FISH_PLAQUE, pos, state);
	}

	public @Nullable EntityType<?> getEntityType() {
		return entityType;
	}

	public CompoundTag getEntityData() {
		return entityData;
	}

	/** Changes whenever the fish does, for the renderer's cache. */
	public int getDataVersion() {
		return dataVersion;
	}

	void setFish(EntityType<?> type, ItemStack bucket) {
		entityType = type;
		entityData = bucket.getOrDefault(DataComponents.BUCKET_ENTITY_DATA, CustomData.EMPTY).copyTag();
		sourceBucket = bucket;
		sync();
	}

	ItemStack takeFish() {
		ItemStack bucket = getBucket();
		entityType = null;
		entityData = new CompoundTag();
		sourceBucket = ItemStack.EMPTY;
		sync();
		return bucket;
	}

	private ItemStack getBucket() {
		if (!sourceBucket.isEmpty() || entityType == null) {
			return sourceBucket;
		}
		ItemStack bucket = new ItemStack(BuiltInRegistries.ITEM.stream()
				.filter(item -> item instanceof MobBucketItem mob && mob.type == entityType)
				.findFirst().orElse(Items.WATER_BUCKET));
		if (!entityData.isEmpty()) {
			bucket.set(DataComponents.BUCKET_ENTITY_DATA, CustomData.of(entityData));
		}
		return bucket;
	}

	private void sync() {
		dataVersion++;
		setChanged();
		if (level != null) {
			level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), 3);
		}
	}

	@Override
	public void preRemoveSideEffects(BlockPos pos, BlockState state) {
		super.preRemoveSideEffects(pos, state);
		if (level != null && entityType != null) {
			Containers.dropItemStack(level, pos.getX(), pos.getY(), pos.getZ(), getBucket());
		}
	}

	@Override
	protected void saveAdditional(ValueOutput output) {
		super.saveAdditional(output);
		if (entityType != null) {
			output.store("EntityType", BuiltInRegistries.ENTITY_TYPE.byNameCodec(), entityType);
			if (!entityData.isEmpty()) {
				output.store("EntityData", CompoundTag.CODEC, entityData);
			}
			if (!sourceBucket.isEmpty()) {
				output.store("SourceBucket", ItemStack.CODEC, sourceBucket);
			}
		}
	}

	@Override
	protected void loadAdditional(ValueInput input) {
		super.loadAdditional(input);
		dataVersion++;
		entityType = input.read("EntityType", BuiltInRegistries.ENTITY_TYPE.byNameCodec()).orElse(null);
		entityData = input.read("EntityData", CompoundTag.CODEC).orElseGet(CompoundTag::new);
		sourceBucket = input.read("SourceBucket", ItemStack.CODEC).orElse(ItemStack.EMPTY);
	}

	@Override
	public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
		return saveCustomOnly(registries);
	}

	@Override
	public Packet<ClientGamePacketListener> getUpdatePacket() {
		return ClientboundBlockEntityDataPacket.create(this);
	}
}
