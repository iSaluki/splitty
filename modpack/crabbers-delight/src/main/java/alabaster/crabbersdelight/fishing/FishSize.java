package alabaster.crabbersdelight.fishing;

import alabaster.crabbersdelight.ModComponents;
import com.mojang.serialization.Codec;
import io.netty.buffer.ByteBuf;
import net.minecraft.ChatFormatting;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.tags.ItemTags;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.ItemStack;
import org.jspecify.annotations.Nullable;

/** Scales what a caught fish feeds and how much a cutting board makes from it. */
public enum FishSize implements StringRepresentable {
	TINY("tiny", 0.25F, ChatFormatting.RED),
	SMALL("small", 0.5F, ChatFormatting.YELLOW),
	REGULAR("regular", 1.0F, ChatFormatting.WHITE),
	LARGE("large", 1.5F, ChatFormatting.GREEN),
	HUGE("huge", 2.0F, ChatFormatting.GOLD);

	public static final Codec<FishSize> CODEC = StringRepresentable.fromEnum(FishSize::values);
	public static final StreamCodec<ByteBuf, FishSize> STREAM_CODEC =
			ByteBufCodecs.VAR_INT.map(id -> values()[Math.floorMod(id, values().length)], FishSize::ordinal);

	/** The size of the fish on the cutting board that is being used. Only for the server thread. */
	public static @Nullable FishSize onCuttingBoard;

	private final String name;
	private final float multiplier;
	private final ChatFormatting color;

	FishSize(String name, float multiplier, ChatFormatting color) {
		this.name = name;
		this.multiplier = multiplier;
		this.color = color;
	}

	@Override
	public String getSerializedName() {
		return name;
	}

	public Component getTooltip() {
		return Component.translatable("tooltip.crabbersdelight.fish_size." + name).withStyle(color);
	}

	public void scaleCount(ItemStack stack) {
		stack.setCount(Math.max(1, Math.round(stack.getCount() * multiplier)));
	}

	/** For a stack that has no size yet. */
	public void applyTo(ItemStack stack) {
		if (this == REGULAR || !stack.is(ItemTags.FISHES)) {
			return;
		}
		stack.set(ModComponents.FISH_SIZE, this);
		FoodProperties food = stack.get(DataComponents.FOOD);
		if (food != null) {
			stack.set(DataComponents.FOOD, new FoodProperties(Math.round(food.nutrition() * multiplier),
					food.saturation() * multiplier, food.canAlwaysEat()));
		}
	}

	/** Likely regular, and larger with more luck. */
	static FishSize roll(Player player) {
		double center = REGULAR.ordinal() + player.getLuck() / 3.0;
		double[] weights = new double[values().length];
		double total = 0.0;
		for (FishSize size : values()) {
			double weight = Math.max(0.01, 1.0 - Math.abs(size.ordinal() - center) * 0.3);
			weights[size.ordinal()] = weight;
			total += weight;
		}
		double roll = player.getRandom().nextDouble() * total;
		for (FishSize size : values()) {
			roll -= weights[size.ordinal()];
			if (roll < 0.0) {
				return size;
			}
		}
		return REGULAR;
	}
}
