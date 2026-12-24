package alabaster.crabbersdelight.item;

import java.util.Optional;

import alabaster.crabbersdelight.CrabbersDelight;
import alabaster.crabbersdelight.ModComponents;
import alabaster.crabbersdelight.ModItems;
import alabaster.crabbersdelight.block.NoteBlockEntity;
import com.mojang.datafixers.util.Either;
import io.netty.buffer.ByteBuf;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.core.BlockPos;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;

public final class NoteNetworking {
	private static final StreamCodec<ByteBuf, InteractionHand> HAND_CODEC = ByteBufCodecs.BOOL.map(
			main -> main ? InteractionHand.MAIN_HAND : InteractionHand.OFF_HAND, hand -> hand == InteractionHand.MAIN_HAND);

	private NoteNetworking() {
	}

	/** Writes the note in a hand or at a position, and signs it when there is a title. */
	public record WriteNote(Either<InteractionHand, BlockPos> target, String text, Optional<String> title) implements CustomPacketPayload {
		public static final Type<WriteNote> TYPE = new Type<>(CrabbersDelight.id("write_note"));
		static final StreamCodec<ByteBuf, WriteNote> STREAM_CODEC = StreamCodec.composite(
				ByteBufCodecs.either(HAND_CODEC, BlockPos.STREAM_CODEC), WriteNote::target,
				ByteBufCodecs.stringUtf8(ModComponents.MAX_NOTE_LENGTH), WriteNote::text,
				ByteBufCodecs.optional(ByteBufCodecs.stringUtf8(ModComponents.MAX_TITLE_LENGTH)), WriteNote::title,
				WriteNote::new);

		@Override
		public Type<WriteNote> type() {
			return TYPE;
		}
	}

	public static void init() {
		PayloadTypeRegistry.serverboundPlay().register(WriteNote.TYPE, WriteNote.STREAM_CODEC);
		ServerPlayNetworking.registerGlobalReceiver(WriteNote.TYPE, (payload, context) -> {
			ServerPlayer player = context.player();
			payload.target.ifLeft(hand -> writeItem(player, hand, payload)).ifRight(pos -> writeBlock(player, pos, payload));
		});
	}

	private static ModComponents.SignedNote sign(ServerPlayer player, WriteNote payload, String title) {
		return new ModComponents.SignedNote(title, payload.text, player.getPlainTextName(), 0);
	}

	private static void writeItem(ServerPlayer player, InteractionHand hand, WriteNote payload) {
		ItemStack held = player.getItemInHand(hand);
		if (!held.is(ModItems.NOTE)) {
			return;
		}
		ItemStack written = new ItemStack(payload.title.isPresent() ? ModItems.SIGNED_NOTE : ModItems.NOTE);
		payload.title.ifPresentOrElse(title -> written.set(ModComponents.SIGNED_NOTE, sign(player, payload, title)),
				() -> written.set(ModComponents.NOTE, new ModComponents.Note(payload.text)));
		held.shrink(1);
		if (held.isEmpty()) {
			player.setItemInHand(hand, written);
		} else {
			player.handleExtraItemsCreatedOnUse(written);
		}
	}

	private static void writeBlock(ServerPlayer player, BlockPos pos, WriteNote payload) {
		if (player.blockPosition().distSqr(pos) > 64 || !player.mayBuild()
				|| !(player.level().getBlockEntity(pos) instanceof NoteBlockEntity note) || note.isSigned()) {
			return;
		}
		payload.title.ifPresentOrElse(title -> note.sign(sign(player, payload, title)), () -> note.write(payload.text));
	}
}
