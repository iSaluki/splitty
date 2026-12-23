package net.mehdinoui.veggiesdelight.block;

import java.util.function.Supplier;

import net.minecraft.world.item.Item;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.CropBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.IntegerProperty;

/** A crop with six growth stages. */
public class ShortCropBlock extends CropBlock {
	private static final IntegerProperty AGE = BlockStateProperties.AGE_5;
	private final Supplier<Item> seeds;

	public ShortCropBlock(Properties properties, Supplier<Item> seeds) {
		super(properties);
		this.seeds = seeds;
	}

	@Override
	protected ItemLike getBaseSeedId() {
		return seeds.get();
	}

	@Override
	protected IntegerProperty getAgeProperty() {
		return AGE;
	}

	@Override
	public int getMaxAge() {
		return 5;
	}

	@Override
	protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
		builder.add(AGE);
	}
}
