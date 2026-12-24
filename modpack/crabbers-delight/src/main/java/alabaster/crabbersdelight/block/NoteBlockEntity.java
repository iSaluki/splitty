package alabaster.crabbersdelight.block;

import alabaster.crabbersdelight.ModBlockEntities;
import alabaster.crabbersdelight.ModComponents;
import alabaster.crabbersdelight.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.component.DataComponentGetter;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.Containers;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;

public class NoteBlockEntity extends BlockEntity {
	private ModComponents.SignedNote note = new ModComponents.SignedNote("", "", "", 0);
	private boolean signed;

	public NoteBlockEntity(BlockPos pos, BlockState state) {
		super(ModBlockEntities.NOTE, pos, state);
	}

	public ModComponents.SignedNote getNote() {
		return note;
	}

	public boolean isSigned() {
		return signed;
	}

	public void write(String text) {
		if (!signed) {
			note = new ModComponents.SignedNote("", text, "", 0);
			sync();
		}
	}

	public void sign(ModComponents.SignedNote content) {
		note = content;
		signed = true;
		if (level != null) {
			level.setBlock(worldPosition, getBlockState().setValue(NoteBlock.SIGNED, true), 3);
		}
		sync();
	}

	private void sync() {
		setChanged();
		if (level != null) {
			level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), 3);
		}
	}

	ItemStack toItem() {
		ItemStack stack = new ItemStack(signed ? ModItems.SIGNED_NOTE : ModItems.NOTE);
		if (signed) {
			stack.set(ModComponents.SIGNED_NOTE, note);
		} else if (!note.text().isEmpty()) {
			stack.set(ModComponents.NOTE, new ModComponents.Note(note.text()));
		}
		return stack;
	}

	@Override
	protected void applyImplicitComponents(DataComponentGetter components) {
		super.applyImplicitComponents(components);
		ModComponents.SignedNote signedNote = components.get(ModComponents.SIGNED_NOTE);
		if (signedNote != null) {
			note = signedNote;
			signed = true;
		} else {
			note = new ModComponents.SignedNote("", components.getOrDefault(ModComponents.NOTE, ModComponents.Note.EMPTY).text(), "", 0);
		}
	}

	@Override
	public void preRemoveSideEffects(BlockPos pos, BlockState state) {
		super.preRemoveSideEffects(pos, state);
		if (level != null) {
			Containers.dropItemStack(level, pos.getX(), pos.getY(), pos.getZ(), toItem());
		}
	}

	@Override
	protected void saveAdditional(ValueOutput output) {
		super.saveAdditional(output);
		output.putString("Text", note.text());
		output.putString("Author", note.author());
		output.putString("Title", note.title());
		output.putInt("Generation", note.generation());
		output.putBoolean("Signed", signed);
	}

	@Override
	protected void loadAdditional(ValueInput input) {
		super.loadAdditional(input);
		note = new ModComponents.SignedNote(input.getStringOr("Title", ""), input.getStringOr("Text", ""),
				input.getStringOr("Author", ""), input.getIntOr("Generation", 0));
		signed = input.getBooleanOr("Signed", false);
	}

	@Override
	public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
		return saveCustomOnly(registries);
	}

	@Override
	public Packet<ClientGamePacketListener> getUpdatePacket() {
		return ClientboundBlockEntityDataPacket.create(this);
	}
}
