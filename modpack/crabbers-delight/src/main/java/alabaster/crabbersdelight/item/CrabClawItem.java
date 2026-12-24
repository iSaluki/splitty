package alabaster.crabbersdelight.item;

import alabaster.crabbersdelight.CrabbersDelight;
import alabaster.crabbersdelight.ModItems;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.event.player.AttackEntityCallback;
import net.fabricmc.fabric.api.event.player.PlayerBlockBreakEvents;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.resources.Identifier;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ShearsItem;
import net.minecraft.world.phys.Vec3;

/** Shears that extend the player's reach in either hand, and wear out by using the extra reach. */
public class CrabClawItem extends ShearsItem {
	private static final AttributeModifier BLOCK_REACH =
			new AttributeModifier(CrabbersDelight.id("claw_block_reach"), 3.0, AttributeModifier.Operation.ADD_VALUE);
	private static final AttributeModifier ENTITY_REACH =
			new AttributeModifier(CrabbersDelight.id("claw_entity_reach"), 3.0, AttributeModifier.Operation.ADD_VALUE);

	public CrabClawItem(Properties properties) {
		super(properties);
	}

	public static void initEvents() {
		ServerTickEvents.START_LEVEL_TICK.register(level -> {
			for (Player player : level.players()) {
				boolean one = player.getMainHandItem().is(ModItems.CRAB_CLAW) != player.getOffhandItem().is(ModItems.CRAB_CLAW);
				setModifier(player, Attributes.BLOCK_INTERACTION_RANGE, BLOCK_REACH, one);
				setModifier(player, Attributes.ENTITY_INTERACTION_RANGE, ENTITY_REACH, one);
			}
		});
		PlayerBlockBreakEvents.AFTER.register((level, player, pos, state, blockEntity) -> wearFromBlock(player, pos));
		AttackEntityCallback.EVENT.register((player, level, hand, entity, hit) -> {
			if (!level.isClientSide() && !player.isSpectator()) {
				wear(player, Math.sqrt(entity.getBoundingBox().distanceToSqr(player.getEyePosition())),
						Attributes.ENTITY_INTERACTION_RANGE, ENTITY_REACH.id());
			}
			return InteractionResult.PASS;
		});
	}

	/** Adds, replaces or removes a modifier of one of the player's attributes. */
	public static void setModifier(Player player, Holder<Attribute> attribute, AttributeModifier modifier, boolean active) {
		AttributeInstance instance = player.getAttribute(attribute);
		if (instance == null) {
			return;
		}
		if (!active) {
			instance.removeModifier(modifier.id());
		} else if (!modifier.equals(instance.getModifier(modifier.id()))) {
			instance.addOrUpdateTransientModifier(modifier);
		}
	}

	public static void wearFromBlock(Player player, BlockPos pos) {
		wear(player, player.getEyePosition().distanceTo(Vec3.atCenterOf(pos)), Attributes.BLOCK_INTERACTION_RANGE, BLOCK_REACH.id());
	}

	private static void wear(Player player, double distance, Holder<Attribute> attribute, Identifier reach) {
		AttributeInstance instance = player.getAttribute(attribute);
		AttributeModifier modifier = instance == null ? null : instance.getModifier(reach);
		if (modifier == null || distance <= instance.getValue() - modifier.amount()) {
			return;
		}
		for (InteractionHand hand : InteractionHand.values()) {
			ItemStack stack = player.getItemInHand(hand);
			if (stack.is(ModItems.CRAB_CLAW)) {
				stack.hurtAndBreak(1, player, hand);
			}
		}
	}
}
