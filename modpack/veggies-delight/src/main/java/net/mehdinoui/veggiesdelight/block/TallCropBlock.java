package net.mehdinoui.veggiesdelight.block;

import java.util.function.Supplier;

import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.CropBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import org.jspecify.annotations.Nullable;

/** A crop with eight growth stages, whose produce can optionally be picked without replanting. */
public class TallCropBlock extends CropBlock {
	private static final int AGE_AFTER_PICKING = 4;
	private final Supplier<Item> seeds;
	private final @Nullable Supplier<Item> picked;

	public TallCropBlock(Properties properties, Supplier<Item> seeds, @Nullable Supplier<Item> picked) {
		super(properties);
		this.seeds = seeds;
		this.picked = picked;
	}

	@Override
	protected ItemLike getBaseSeedId() {
		return seeds.get();
	}

	@Override
	protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
		if (picked == null || !isMaxAge(state)) {
			return super.useWithoutItem(state, level, pos, player, hit);
		}
		Block.popResource(level, pos, new ItemStack(picked.get(), 1 + level.getRandom().nextInt(2)));
		level.playSound(null, pos, SoundEvents.SWEET_BERRY_BUSH_PICK_BERRIES, SoundSource.BLOCKS, 1.0F,
				0.8F + level.getRandom().nextFloat() * 0.4F);
		level.setBlock(pos, state.setValue(AGE, AGE_AFTER_PICKING), Block.UPDATE_CLIENTS);
		return InteractionResult.SUCCESS;
	}
}
