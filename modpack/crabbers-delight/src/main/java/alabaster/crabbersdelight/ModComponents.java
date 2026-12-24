package alabaster.crabbersdelight;

import java.util.List;

import alabaster.crabbersdelight.fishing.FishSize;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.netty.buffer.ByteBuf;
import net.minecraft.core.Registry;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.ItemStack;
import org.jspecify.annotations.Nullable;

public final class ModComponents {
	public static final int MAX_NOTE_LENGTH = 255;
	public static final int MAX_TITLE_LENGTH = 16;

	public static final DataComponentType<Note> NOTE = register("note_content", Note.CODEC, Note.STREAM_CODEC);
	public static final DataComponentType<SignedNote> SIGNED_NOTE =
			register("signed_note_content", SignedNote.CODEC, SignedNote.STREAM_CODEC);
	public static final DataComponentType<Contents> TACKLE_BOX_CONTENTS =
			register("tackle_box_contents", Contents.CODEC, Contents.STREAM_CODEC);
	public static final DataComponentType<Contents> CRAB_TRAP_CONTENTS =
			register("crab_trap_contents", Contents.CODEC, Contents.STREAM_CODEC);
	public static final DataComponentType<Reward> BOTTLED_NOTE_REWARD =
			register("bottled_note_reward", Reward.CODEC, Reward.STREAM_CODEC);
	public static final DataComponentType<FishSize> FISH_SIZE = register("fish_size", FishSize.CODEC, FishSize.STREAM_CODEC);

	private ModComponents() {
	}

	static void init() {
	}

	/** Keeps filled boxes and traps out of each other, so that items can't nest without end. */
	public static boolean canStore(ItemStack stack) {
		return !stack.has(TACKLE_BOX_CONTENTS) && !stack.has(CRAB_TRAP_CONTENTS)
				&& stack.getItem().canFitInsideContainerItems();
	}

	private static <T> DataComponentType<T> register(String name, Codec<T> codec,
			StreamCodec<? super RegistryFriendlyByteBuf, T> streamCodec) {
		return Registry.register(BuiltInRegistries.DATA_COMPONENT_TYPE, CrabbersDelight.id(name),
				DataComponentType.<T>builder().persistent(codec).networkSynchronized(streamCodec).build());
	}

	public record Note(String text) {
		public static final Note EMPTY = new Note("");
		static final Codec<Note> CODEC = Codec.STRING.xmap(Note::new, Note::text);
		static final StreamCodec<ByteBuf, Note> STREAM_CODEC = ByteBufCodecs.STRING_UTF8.map(Note::new, Note::text);
	}

	/** Generations count up from the original over the copy and its copy to a tattered note, which can't be copied. */
	public record SignedNote(String title, String text, String author, int generation) {
		public static final Codec<SignedNote> CODEC = RecordCodecBuilder.create(instance -> instance.group(
				Codec.STRING.fieldOf("title").forGetter(SignedNote::title),
				Codec.STRING.fieldOf("text").forGetter(SignedNote::text),
				Codec.STRING.fieldOf("author").forGetter(SignedNote::author),
				Codec.INT.fieldOf("generation").forGetter(SignedNote::generation)
		).apply(instance, SignedNote::new));
		static final StreamCodec<ByteBuf, SignedNote> STREAM_CODEC = StreamCodec.composite(
				ByteBufCodecs.STRING_UTF8, SignedNote::title,
				ByteBufCodecs.STRING_UTF8, SignedNote::text,
				ByteBufCodecs.STRING_UTF8, SignedNote::author,
				ByteBufCodecs.VAR_INT, SignedNote::generation,
				SignedNote::new);

		public @Nullable SignedNote copy() {
			return generation < 0 || generation >= 3 ? null : new SignedNote(title, text, author, generation + 1);
		}
	}

	/** What a crab trap or tackle box holds, by slot, empty slots included. */
	public record Contents(List<ItemStack> items) {
		static final Codec<Contents> CODEC = ItemStack.OPTIONAL_CODEC.listOf().xmap(Contents::new, Contents::items);
		static final StreamCodec<RegistryFriendlyByteBuf, Contents> STREAM_CODEC =
				ItemStack.OPTIONAL_LIST_STREAM_CODEC.map(Contents::new, Contents::items);

		public ItemStack get(int slot) {
			return slot < items.size() ? items.get(slot) : ItemStack.EMPTY;
		}

		@Override
		public boolean equals(Object other) {
			return other instanceof Contents contents && ItemStack.listMatches(items, contents.items);
		}

		@Override
		public int hashCode() {
			return ItemStack.hashStackList(items);
		}
	}

	public record Reward(ItemStack item) {
		static final Codec<Reward> CODEC = ItemStack.OPTIONAL_CODEC.xmap(Reward::new, Reward::item);
		static final StreamCodec<RegistryFriendlyByteBuf, Reward> STREAM_CODEC =
				ItemStack.OPTIONAL_STREAM_CODEC.map(Reward::new, Reward::item);

		@Override
		public boolean equals(Object other) {
			return other instanceof Reward reward && ItemStack.matches(item, reward.item);
		}

		@Override
		public int hashCode() {
			return ItemStack.hashItemAndComponents(item);
		}
	}
}
