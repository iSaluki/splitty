package alabaster.crabbersdelight.item;

import java.util.List;

import alabaster.crabbersdelight.CrabbersDelight;
import alabaster.crabbersdelight.ModComponents;
import alabaster.crabbersdelight.ModItems;
import alabaster.crabbersdelight.world.BottleMessage;
import alabaster.crabbersdelight.world.BottledNotes;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;

/** Holds a treasure map, a note thrown by a player or a written message. */
public class MessageBottleItem extends TooltipItem {
	private static final ResourceKey<LootTable> TREASURE_MAP =
			ResourceKey.create(Registries.LOOT_TABLE, CrabbersDelight.id("gameplay/message_bottle_map"));
	private static final float MAP_CHANCE = 0.1F;

	public MessageBottleItem(Properties properties) {
		super(properties, "item.crabbersdelight.message_bottle.desc");
	}

	@Override
	public InteractionResult use(Level level, Player player, InteractionHand hand) {
		if (!player.isShiftKeyDown()) {
			return InteractionResult.PASS;
		}
		if (level instanceof ServerLevel server) {
			player.getItemInHand(hand).consume(1, player);
			player.handleExtraItemsCreatedOnUse(new ItemStack(Items.GLASS_BOTTLE));
			open(server, player).stream().filter(item -> !item.isEmpty()).forEach(player::handleExtraItemsCreatedOnUse);
			level.playSound(null, player.blockPosition(), SoundEvents.BOTTLE_EMPTY, SoundSource.PLAYERS, 1.0F, 1.0F);
		}
		return InteractionResult.SUCCESS;
	}

	private static List<ItemStack> open(ServerLevel level, Player player) {
		RandomSource random = level.getRandom();
		if (random.nextFloat() < MAP_CHANCE) {
			List<ItemStack> map = level.getServer().reloadableRegistries().getLootTable(TREASURE_MAP).getRandomItems(
					new LootParams.Builder(level).withParameter(LootContextParams.ORIGIN, player.position())
							.withOptionalParameter(LootContextParams.THIS_ENTITY, player).create(LootContextParamSets.CHEST));
			// Worlds without buried treasure give no map.
			if (!map.isEmpty()) {
				return map;
			}
		}
		List<BottleMessage> messages = level.registryAccess().lookupOrThrow(BottleMessage.REGISTRY).stream().toList();
		BottledNotes thrown = BottledNotes.get(level);
		if (messages.size() + thrown.size() == 0) {
			return List.of(signedNote(new ModComponents.SignedNote("", "...", "Unknown", 0)));
		}
		int index = random.nextInt(messages.size() + thrown.size());
		if (index >= messages.size()) {
			BottledNotes.Entry entry = thrown.take(index - messages.size());
			return List.of(signedNote(entry.note()), entry.reward());
		}
		BottleMessage message = messages.get(index);
		return List.of(signedNote(new ModComponents.SignedNote(message.title().orElse(""),
				message.text().replace("%player%", player.getPlainTextName()), message.author(), 0)), message.createReward());
	}

	private static ItemStack signedNote(ModComponents.SignedNote note) {
		ItemStack stack = new ItemStack(ModItems.SIGNED_NOTE);
		stack.set(ModComponents.SIGNED_NOTE, note);
		return stack;
	}
}
