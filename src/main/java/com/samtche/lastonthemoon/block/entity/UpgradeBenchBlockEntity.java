package com.samtche.lastonthemoon.block.entity;

import com.samtche.lastonthemoon.block.UpgradeBenchBlock;
import com.samtche.lastonthemoon.menu.UpgradeBenchMenu;
import com.samtche.lastonthemoon.recipe.UpgradeBenchRecipe;
import com.samtche.lastonthemoon.registry.ModBlockEntities;
import com.samtche.lastonthemoon.registry.ModRecipes;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.Containers;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.energy.EnergyStorage;
import net.neoforged.neoforge.energy.IEnergyStorage;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.ItemStackHandler;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import software.bernie.geckolib.animatable.GeoBlockEntity;
import software.bernie.geckolib.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.animation.AnimatableManager;
import software.bernie.geckolib.animation.AnimationController;
import software.bernie.geckolib.animation.RawAnimation;
import software.bernie.geckolib.util.GeckoLibUtil;

import java.util.Optional;

/**
 * BlockEntity for the Upgrade Bench ("Bancada de Melhoria").
 * Holds 4 slots (base, circuit, material, output), 60,000 FE internal energy storage
 * compatible with Pipez, and processes data-driven UpgradeBenchRecipe definitions.
 */
public class UpgradeBenchBlockEntity extends BlockEntity implements MenuProvider, GeoBlockEntity {
    private static final RawAnimation IDLE_ANIM = RawAnimation.begin().thenLoop("animation.upgrade_bench.idle");
    private static final RawAnimation UPGRADING_ANIM = RawAnimation.begin().thenLoop("animation.upgrade_bench.upgrading");
    private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);
    public static final int SLOT_BASE = 0;
    public static final int SLOT_CIRCUIT = 1;
    public static final int SLOT_MATERIAL = 2;
    public static final int SLOT_OUTPUT = 3;
    public static final int SLOT_COUNT = 4;

    public static final int ENERGY_CAPACITY = 60_000;
    public static final int ENERGY_MAX_RECEIVE = 600;

    private final ItemStackHandler inventory = new ItemStackHandler(SLOT_COUNT) {
        @Override
        protected void onContentsChanged(int slot) {
            setChanged();
        }

        @Override
        public boolean isItemValid(int slot, @NotNull ItemStack stack) {
            return slot != SLOT_OUTPUT;
        }
    };

    private final IItemHandler automationHandler = new IItemHandler() {
        @Override
        public int getSlots() {
            return SLOT_COUNT;
        }

        @Override
        public @NotNull ItemStack getStackInSlot(int slot) {
            return inventory.getStackInSlot(slot);
        }

        @Override
        public @NotNull ItemStack insertItem(int slot, @NotNull ItemStack stack, boolean simulate) {
            if (slot == SLOT_OUTPUT) {
                return stack;
            }
            return inventory.insertItem(slot, stack, simulate);
        }

        @Override
        public @NotNull ItemStack extractItem(int slot, int amount, boolean simulate) {
            if (slot != SLOT_OUTPUT) {
                return ItemStack.EMPTY;
            }
            return inventory.extractItem(slot, amount, simulate);
        }

        @Override
        public int getSlotLimit(int slot) {
            return inventory.getSlotLimit(slot);
        }

        @Override
        public boolean isItemValid(int slot, @NotNull ItemStack stack) {
            return slot != SLOT_OUTPUT;
        }
    };

    private final EnergyStorage energyStorage = new EnergyStorage(ENERGY_CAPACITY, ENERGY_MAX_RECEIVE, 0) {
        @Override
        public int receiveEnergy(int toReceive, boolean simulate) {
            int received = super.receiveEnergy(toReceive, simulate);
            if (received > 0 && !simulate) {
                setChanged();
            }
            return received;
        }
    };

    private int progress = 0;
    private int maxProgress = 120;

    private final ContainerData data = new ContainerData() {
        @Override
        public int get(int index) {
            return switch (index) {
                case 0 -> progress;
                case 1 -> maxProgress;
                case 2 -> energyStorage.getEnergyStored();
                case 3 -> energyStorage.getMaxEnergyStored();
                default -> 0;
            };
        }

        @Override
        public void set(int index, int value) {
            switch (index) {
                case 0 -> progress = value;
                case 1 -> maxProgress = value;
                default -> {
                }
            }
        }

        @Override
        public int getCount() {
            return 4;
        }
    };

    public UpgradeBenchBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.UPGRADE_BENCH.get(), pos, state);
    }

    public ItemStackHandler getInventory() {
        return inventory;
    }

    public IItemHandler getAutomationHandler() {
        return automationHandler;
    }

    public IEnergyStorage getEnergyStorage() {
        return energyStorage;
    }

    public ContainerData getData() {
        return data;
    }

    public void dropContents(Level level, BlockPos pos) {
        SimpleContainer container = new SimpleContainer(SLOT_COUNT);
        for (int i = 0; i < SLOT_COUNT; i++) {
            container.setItem(i, inventory.getStackInSlot(i));
        }
        Containers.dropContents(level, pos, container);
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state, UpgradeBenchBlockEntity be) {
        if (level.isClientSide()) {
            return;
        }

        Optional<RecipeHolder<UpgradeBenchRecipe>> match = be.findMatchingRecipe();
        boolean active = false;

        if (match.isPresent()) {
            UpgradeBenchRecipe recipe = match.get().value();
            UpgradeBenchRecipe.UpgradeBenchInput input = be.createInput();
            ItemStack assembled = recipe.assemble(input, level.registryAccess());
            if (be.canAcceptOutput(assembled)) {
                be.maxProgress = Math.max(1, recipe.processTime());
                int energyCost = Math.max(0, recipe.energyPerTick());
                if (be.energyStorage.getEnergyStored() >= energyCost) {
                    be.consumeEnergy(energyCost);
                    be.progress++;
                    active = true;
                    if (be.progress >= be.maxProgress) {
                        be.completeCraft(assembled);
                        be.progress = 0;
                    }
                    be.setChanged();
                }
            } else {
                be.resetProgress();
            }
        } else {
            be.resetProgress();
        }

        if (state.hasProperty(UpgradeBenchBlock.LIT) && state.getValue(UpgradeBenchBlock.LIT) != active) {
            level.setBlock(pos, state.setValue(UpgradeBenchBlock.LIT, active), 3);
        }
    }

    private Optional<RecipeHolder<UpgradeBenchRecipe>> findMatchingRecipe() {
        if (level == null) {
            return Optional.empty();
        }
        return level.getRecipeManager().getRecipeFor(
                ModRecipes.UPGRADE_BENCH_TYPE.get(),
                createInput(),
                level
        );
    }

    private UpgradeBenchRecipe.UpgradeBenchInput createInput() {
        return new UpgradeBenchRecipe.UpgradeBenchInput(
                inventory.getStackInSlot(SLOT_BASE),
                inventory.getStackInSlot(SLOT_CIRCUIT),
                inventory.getStackInSlot(SLOT_MATERIAL)
        );
    }

    private boolean canAcceptOutput(ItemStack assembled) {
        if (assembled.isEmpty()) {
            return false;
        }
        ItemStack currentOut = inventory.getStackInSlot(SLOT_OUTPUT);
        if (currentOut.isEmpty()) {
            return true;
        }
        if (!ItemStack.isSameItemSameComponents(currentOut, assembled)) {
            return false;
        }
        return currentOut.getCount() + assembled.getCount() <= currentOut.getMaxStackSize();
    }

    private void completeCraft(ItemStack assembled) {
        inventory.extractItem(SLOT_BASE, 1, false);
        inventory.extractItem(SLOT_CIRCUIT, 1, false);
        inventory.extractItem(SLOT_MATERIAL, 1, false);

        ItemStack currentOut = inventory.getStackInSlot(SLOT_OUTPUT);
        if (currentOut.isEmpty()) {
            inventory.setStackInSlot(SLOT_OUTPUT, assembled);
        } else {
            currentOut.grow(assembled.getCount());
            inventory.setStackInSlot(SLOT_OUTPUT, currentOut);
        }
    }

    private void resetProgress() {
        if (progress != 0) {
            progress = 0;
            setChanged();
        }
    }

    private void consumeEnergy(int amount) {
        if (amount <= 0) {
            return;
        }
        CompoundTag tmp = new CompoundTag();
        // Mutate internal energy directly via deserializeNBT since EnergyStorage maxExtract is 0 for external pipes
        int next = Math.max(0, energyStorage.getEnergyStored() - amount);
        energyStorage.deserializeNBT(level.registryAccess(), net.minecraft.nbt.IntTag.valueOf(next));
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.put("inventory", inventory.serializeNBT(registries));
        tag.putInt("progress", progress);
        tag.putInt("max_progress", maxProgress);
        tag.put("energy", energyStorage.serializeNBT(registries));
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        if (tag.contains("inventory")) {
            inventory.deserializeNBT(registries, tag.getCompound("inventory"));
        }
        progress = tag.getInt("progress");
        maxProgress = Math.max(1, tag.getInt("max_progress"));
        if (tag.contains("energy")) {
            energyStorage.deserializeNBT(registries, tag.get("energy"));
        }
    }

    @Override
    public Component getDisplayName() {
        return Component.translatable("block.lastonthemoon.upgrade_bench");
    }

    @Override
    public @Nullable AbstractContainerMenu createMenu(int containerId, Inventory playerInventory, Player player) {
        return new UpgradeBenchMenu(containerId, playerInventory, this, data);
    }

    @Override
    public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
        CompoundTag tag = super.getUpdateTag(registries);
        saveAdditional(tag, registries);
        return tag;
    }

    @Override
    public @Nullable Packet<ClientGamePacketListener> getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }

    @Override
    public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
        controllers.add(new AnimationController<>(this, "upgrade_bench_controller", 5, state -> {
            boolean lit = getBlockState().hasProperty(UpgradeBenchBlock.LIT)
                    && getBlockState().getValue(UpgradeBenchBlock.LIT);
            return state.setAndContinue(lit ? UPGRADING_ANIM : IDLE_ANIM);
        }));
    }

    @Override
    public AnimatableInstanceCache getAnimatableInstanceCache() {
        return cache;
    }
}
