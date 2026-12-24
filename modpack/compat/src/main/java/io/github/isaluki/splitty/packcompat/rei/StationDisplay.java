package io.github.isaluki.splitty.packcompat.rei;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.List;
import java.util.Optional;
import me.shedaniel.rei.api.common.category.CategoryIdentifier;
import me.shedaniel.rei.api.common.display.Display;
import me.shedaniel.rei.api.common.display.DisplaySerializer;
import me.shedaniel.rei.api.common.display.basic.BasicDisplay;
import me.shedaniel.rei.api.common.entry.EntryIngredient;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentSerialization;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.Identifier;

final class StationDisplay extends BasicDisplay {
	static final DisplaySerializer<StationDisplay> SERIALIZER = DisplaySerializer.of(
		RecordCodecBuilder.mapCodec(instance -> instance.group(
			Codec.STRING.fieldOf("station").forGetter(display -> display.station.name()),
			EntryIngredient.codec().listOf().fieldOf("inputs").forGetter(BasicDisplay::getInputEntries),
			EntryIngredient.codec().listOf().fieldOf("outputs").forGetter(BasicDisplay::getOutputEntries),
			Identifier.CODEC.optionalFieldOf("location").forGetter(BasicDisplay::getDisplayLocation),
			ComponentSerialization.CODEC.fieldOf("note").forGetter(display -> display.note)
		).apply(instance, StationDisplay::new)),
		StreamCodec.composite(
			ByteBufCodecs.STRING_UTF8, display -> display.station.name(),
			EntryIngredient.streamCodec().apply(ByteBufCodecs.list()), BasicDisplay::getInputEntries,
			EntryIngredient.streamCodec().apply(ByteBufCodecs.list()), BasicDisplay::getOutputEntries,
			ByteBufCodecs.optional(Identifier.STREAM_CODEC), BasicDisplay::getDisplayLocation,
			ComponentSerialization.STREAM_CODEC, display -> display.note,
			StationDisplay::new));

	final Station station;
	final Component note;

	StationDisplay(String station, List<EntryIngredient> inputs, List<EntryIngredient> outputs,
			Optional<Identifier> location, Component note) {
		super(inputs, outputs, location);
		this.station = Station.byName(station);
		this.note = note;
	}

	@Override
	public CategoryIdentifier<?> getCategoryIdentifier() {
		return station.category();
	}

	@Override
	public DisplaySerializer<? extends Display> getSerializer() {
		return SERIALIZER;
	}
}
