package com.example.copier.block;

import com.example.copier.ModRegistry;
import com.example.copier.screen.CopierScreenHandler;
import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.inventory.Inventories;
import net.minecraft.inventory.Inventory;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.network.RegistryWrapper;
import net.minecraft.screen.ArrayPropertyDelegate;
import net.minecraft.screen.NamedScreenHandlerFactory;
import net.minecraft.screen.ScreenHandler;
import net.minecraft.text.Text;
import net.minecraft.util.collection.DefaultedList;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

public class CopierBlockEntity extends BlockEntity implements Inventory, NamedScreenHandlerFactory {
    public static final int INPUT_SLOT = 0;
    public static final int OUTPUT_SLOT = 1;
    public static final int COPY_TIME_TICKS = 200;

    private final DefaultedList<ItemStack> items = DefaultedList.ofSize(2, ItemStack.EMPTY);
    private final ArrayPropertyDelegate propertyDelegate = new ArrayPropertyDelegate(2);
    private int progress = 0;

    public CopierBlockEntity(BlockPos pos, BlockState state) {
        super(ModRegistry.COPIER_BLOCK_ENTITY, pos, state);
    }

    public static void tick(World world, BlockPos pos, BlockState state, CopierBlockEntity be) {
        if (world.isClient) {
            return;
        }

        ItemStack input = be.items.get(INPUT_SLOT);
        ItemStack output = be.items.get(OUTPUT_SLOT);
        boolean powered = world.isReceivingRedstonePower(pos);

        boolean canWork = !input.isEmpty()
                && powered
                && (output.isEmpty()
                    || (ItemStack.areItemsAndComponentsEqual(input, output)
                        && output.getCount() < output.getMaxCount()));

        if (canWork) {
            be.progress++;
            if (be.progress >= COPY_TIME_TICKS) {
                be.progress = 0;
                if (output.isEmpty()) {
                    be.items.set(OUTPUT_SLOT, input.copyWithCount(1));
                } else {
                    output.increment(1);
                }
                be.markDirty();
            }
        } else {
            be.progress = 0;
        }

        be.propertyDelegate.set(0, be.progress);
        be.propertyDelegate.set(1, COPY_TIME_TICKS);
    }

    // ----- Inventory -----

    @Override
    public int size() {
        return items.size();
    }

    @Override
    public boolean isEmpty() {
        return items.stream().allMatch(ItemStack::isEmpty);
    }

    @Override
    public ItemStack getStack(int slot) {
        return items.get(slot);
    }

    @Override
    public ItemStack removeStack(int slot, int amount) {
        ItemStack result = Inventories.splitStack(items, slot, amount);
        if (!result.isEmpty()) {
            markDirty();
        }
        return result;
    }

    @Override
    public ItemStack removeStack(int slot) {
        return Inventories.removeStack(items, slot);
    }

    @Override
    public void setStack(int slot, ItemStack stack) {
        items.set(slot, stack);
        if (stack.getCount() > getMaxCountPerStack()) {
            stack.setCount(getMaxCountPerStack());
        }
        markDirty();
    }

    @Override
    public boolean canPlayerUse(PlayerEntity player) {
        return !isRemoved() && player.squaredDistanceTo(Vec3d.ofCenter(getPos())) <= 64.0;
    }

    @Override
    public void clear() {
        items.replaceAll(stack -> ItemStack.EMPTY);
        markDirty();
    }

    // ----- NamedScreenHandlerFactory -----

    @Override
    public Text getDisplayName() {
        return Text.translatable("container.copier.copier");
    }

    @Override
    public ScreenHandler createMenu(int syncId, PlayerInventory playerInventory, PlayerEntity player) {
        return new CopierScreenHandler(syncId, playerInventory, this, propertyDelegate);
    }

    // ----- NBT -----

    @Override
    protected void writeNbt(NbtCompound nbt, RegistryWrapper.WrapperLookup registries) {
        super.writeNbt(nbt, registries);
        Inventories.writeNbt(nbt, items, registries);
        nbt.putInt("Progress", progress);
    }

    @Override
    protected void readNbt(NbtCompound nbt, RegistryWrapper.WrapperLookup registries) {
        super.readNbt(nbt, registries);
        Inventories.readNbt(nbt, items, registries);
        progress = nbt.getInt("Progress");
    }
}