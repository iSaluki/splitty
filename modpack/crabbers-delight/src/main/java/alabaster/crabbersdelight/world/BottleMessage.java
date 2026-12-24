package alabaster.crabbersdelight.world;

import java.util.Optional;

import alabaster.crabbersdelight.CrabbersDelight;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.ItemStack;

/** A message from {@code data/<namespace>/crabbersdelight/bottle_message}. */
public record BottleMessage(String text, String author, Optional<String> title, Optional<Identifier> rewardItem, int rewardCount) {
	public static final ResourceKey<Registry<BottleMessage>> REGISTRY =
			ResourceKey.createRegistryKey(CrabbersDelight.id("bottle_message"));
	public static final Codec<BottleMessage> CODEC = RecordCodecBuilder.create(instance -> instance.group(
			Codec.STRING.fieldOf("text").forGetter(BottleMessage::text),
			Codec.STRING.fieldOf("author").forGetter(BottleMessage::author),
			Codec.STRING.optionalFieldOf("title").forGetter(BottleMessage::title),
			Identifier.CODEC.optionalFieldOf("reward_item").forGetter(BottleMessage::rewardItem),
			Codec.INT.optionalFieldOf("reward_count", 1).forGetter(BottleMessage::rewardCount)
	).apply(instance, BottleMessage::new));

	/** Empty when the item is from a mod that isn't there. */
	public ItemStack createReward() {
		return rewardItem.flatMap(BuiltInRegistries.ITEM::getOptional)
				.map(item -> new ItemStack(item, Math.max(1, rewardCount))).orElse(ItemStack.EMPTY);
	}
}
