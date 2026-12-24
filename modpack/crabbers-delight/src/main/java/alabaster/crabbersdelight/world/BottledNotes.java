package alabaster.crabbersdelight.world;

import java.util.ArrayList;
import java.util.List;

import alabaster.crabbersdelight.CrabbersDelight;
import alabaster.crabbersdelight.ModComponents;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.datafix.DataFixTypes;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.level.saveddata.SavedDataType;

/** The notes players have thrown into water, waiting for someone to open a message bottle. */
public class BottledNotes extends SavedData {
	private static final int MAX_NOTES = 500;
	private static final Codec<BottledNotes> CODEC = Entry.CODEC.listOf().optionalFieldOf("Notes", List.of())
			.xmap(BottledNotes::new, notes -> notes.entries).codec();
	private static final SavedDataType<BottledNotes> TYPE = new SavedDataType<>(CrabbersDelight.id("bottled_notes"),
			() -> new BottledNotes(List.of()), CODEC, DataFixTypes.SAVED_DATA_COMMAND_STORAGE);

	private final List<Entry> entries;

	private BottledNotes(List<Entry> entries) {
		this.entries = new ArrayList<>(entries);
	}

	public static BottledNotes get(ServerLevel level) {
		return level.getServer().getDataStorage().computeIfAbsent(TYPE);
	}

	public int size() {
		return entries.size();
	}

	public Entry take(int index) {
		setDirty();
		return entries.remove(index);
	}

	public void add(Entry entry) {
		entries.add(entry);
		if (entries.size() > MAX_NOTES) {
			entries.removeFirst();
		}
		setDirty();
	}

	public record Entry(ModComponents.SignedNote note, ItemStack reward) {
		private static final Codec<Entry> CODEC = RecordCodecBuilder.create(instance -> instance.group(
				Codec.STRING.fieldOf("Title").forGetter(entry -> entry.note.title()),
				Codec.STRING.fieldOf("Text").forGetter(entry -> entry.note.text()),
				Codec.STRING.fieldOf("Author").forGetter(entry -> entry.note.author()),
				Codec.INT.fieldOf("Generation").forGetter(entry -> entry.note.generation()),
				ItemStack.OPTIONAL_CODEC.optionalFieldOf("Reward", ItemStack.EMPTY).forGetter(Entry::reward)
		).apply(instance, (title, text, author, generation, reward) ->
				new Entry(new ModComponents.SignedNote(title, text, author, generation), reward)));
	}
}
