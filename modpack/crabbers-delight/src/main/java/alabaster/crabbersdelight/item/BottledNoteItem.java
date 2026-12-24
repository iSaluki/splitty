package alabaster.crabbersdelight.item;

import alabaster.crabbersdelight.ModComponents;
import alabaster.crabbersdelight.entity.ThrownBottledNote;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.stats.Stats;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

public class BottledNoteItem extends Item {
	public BottledNoteItem(Properties properties) {
		super(properties);
	}

	@Override
	public InteractionResult use(Level level, Player player, InteractionHand hand) {
		ItemStack stack = player.getItemInHand(hand);
		if (!stack.has(ModComponents.SIGNED_NOTE)) {
			return InteractionResult.PASS;
		}
		if (level instanceof ServerLevel server) {
			Projectile.spawnProjectileFromRotation(ThrownBottledNote::new, server, stack.copyWithCount(1), player, -20.0F, 0.5F, 1.0F);
			level.playSound(null, player.blockPosition(), SoundEvents.BOTTLE_EMPTY, SoundSource.PLAYERS, 0.5F, 0.9F);
		}
		player.awardStat(Stats.ITEM_USED.get(this));
		stack.consume(1, player);
		return InteractionResult.SUCCESS;
	}
}
