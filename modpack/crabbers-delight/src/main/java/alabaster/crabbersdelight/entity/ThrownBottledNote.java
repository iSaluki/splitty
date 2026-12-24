package alabaster.crabbersdelight.entity;

import alabaster.crabbersdelight.ModComponents;
import alabaster.crabbersdelight.ModEntities;
import alabaster.crabbersdelight.ModItems;
import alabaster.crabbersdelight.world.BottledNotes;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.throwableitemprojectile.ThrowableItemProjectile;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.HitResult;

/** Joins the notes that can wash up as a message bottle when it reaches water, and breaks on land. */
public class ThrownBottledNote extends ThrowableItemProjectile {
	private ModComponents.SignedNote note = new ModComponents.SignedNote("", "", "", 0);
	private ItemStack reward = ItemStack.EMPTY;

	public ThrownBottledNote(EntityType<? extends ThrownBottledNote> type, Level level) {
		super(type, level);
	}

	public ThrownBottledNote(Level level, LivingEntity thrower, ItemStack bottle) {
		super(ModEntities.THROWN_BOTTLED_NOTE, thrower, level, bottle);
		note = bottle.getOrDefault(ModComponents.SIGNED_NOTE, note);
		ModComponents.Reward attached = bottle.get(ModComponents.BOTTLED_NOTE_REWARD);
		if (attached != null) {
			reward = attached.item().copy();
		}
	}

	@Override
	protected Item getDefaultItem() {
		return ModItems.BOTTLED_NOTE;
	}

	@Override
	public void tick() {
		super.tick();
		if (level() instanceof ServerLevel level && !isRemoved() && isInWater()) {
			landInWater(level);
		}
	}

	@Override
	protected void onHit(HitResult result) {
		super.onHit(result);
		if (!(level() instanceof ServerLevel level) || isRemoved()) {
			return;
		}
		if (isInWater()) {
			landInWater(level);
			return;
		}
		ItemStack signed = new ItemStack(ModItems.SIGNED_NOTE);
		signed.set(ModComponents.SIGNED_NOTE, note);
		spawnAtLocation(level, signed);
		spawnAtLocation(level, reward.copy());
		discard();
	}

	private void landInWater(ServerLevel level) {
		BottledNotes.get(level).add(new BottledNotes.Entry(note, reward.copy()));
		level.sendParticles(ParticleTypes.SPLASH, getX(), getY(), getZ(), 8, 0.2, 0.1, 0.2, 0.05);
		discard();
	}

	@Override
	protected void addAdditionalSaveData(ValueOutput output) {
		super.addAdditionalSaveData(output);
		output.putString("NoteTitle", note.title());
		output.putString("NoteText", note.text());
		output.putString("NoteAuthor", note.author());
		output.putInt("NoteGeneration", note.generation());
		if (!reward.isEmpty()) {
			output.store("NoteReward", ItemStack.CODEC, reward);
		}
	}

	@Override
	protected void readAdditionalSaveData(ValueInput input) {
		super.readAdditionalSaveData(input);
		note = new ModComponents.SignedNote(input.getStringOr("NoteTitle", ""), input.getStringOr("NoteText", ""),
				input.getStringOr("NoteAuthor", ""), input.getIntOr("NoteGeneration", 0));
		reward = input.read("NoteReward", ItemStack.CODEC).orElse(ItemStack.EMPTY);
	}
}
