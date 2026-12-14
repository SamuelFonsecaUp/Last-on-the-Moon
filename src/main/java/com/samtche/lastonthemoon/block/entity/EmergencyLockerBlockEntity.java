package com.samtche.lastonthemoon.block.entity;

import com.samtche.lastonthemoon.block.EmergencyLockerBlock;
import com.samtche.lastonthemoon.menu.EmergencyLockerMenu;
import com.samtche.lastonthemoon.registry.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.Containers;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.items.ItemStackHandler;
import org.jetbrains.annotations.Nullable;
import software.bernie.geckolib.animatable.GeoBlockEntity;
import software.bernie.geckolib.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.animation.AnimatableManager;
import software.bernie.geckolib.animation.AnimationController;
import software.bernie.geckolib.animation.RawAnimation;
import software.bernie.geckolib.util.GeckoLibUtil;

/**
 * BlockEntity for {@code emergency_locker}: stores 108 item slots (12x9, equivalent to 2 double chests),
 * tracks open viewers for hinged door animation, and persists all contents in NBT.
 */
public class EmergencyLockerBlockEntity extends BlockEntity implements MenuProvider, GeoBlockEntity {
    public static final int CONTAINER_SIZE = 108;

    private static final RawAnimation OPEN_ANIM = RawAnimation.begin().thenPlayAndHold("animation.emergency_cabinet.open");
    private static final RawAnimation CLOSE_ANIM = RawAnimation.begin().thenPlayAndHold("animation.emergency_cabinet.close");

    private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);
    private final ItemStackHandler itemHandler = new ItemStackHandler(CONTAINER_SIZE) {
        @Override
        protected void onContentsChanged(int slot) {
            setChanged();
        }
    };
    private int openCount = 0;

    public EmergencyLockerBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.EMERGENCY_LOCKER.get(), pos, state);
    }

    public ItemStackHandler getItemHandler() {
        return itemHandler;
    }

    public void onOpen() {
        openCount++;
        if (openCount == 1 && level != null && !level.isClientSide) {
            setDoorOpen(level, worldPosition, getBlockState(), true);
            level.playSound(null, worldPosition, SoundEvents.IRON_DOOR_OPEN, SoundSource.BLOCKS, 0.8F, 1.05F);
        }
    }

    public void onClose() {
        openCount = Math.max(0, openCount - 1);
        if (openCount == 0 && level != null && !level.isClientSide) {
            setDoorOpen(level, worldPosition, getBlockState(), false);
            level.playSound(null, worldPosition, SoundEvents.IRON_DOOR_CLOSE, SoundSource.BLOCKS, 0.8F, 0.95F);
        }
    }

    private static void setDoorOpen(Level level, BlockPos lowerPos, BlockState lowerState, boolean open) {
        if (lowerState.hasProperty(EmergencyLockerBlock.OPEN) && lowerState.getValue(EmergencyLockerBlock.OPEN) != open) {
            level.setBlock(lowerPos, lowerState.setValue(EmergencyLockerBlock.OPEN, open), 3);
            BlockPos upperPos = lowerPos.above();
            BlockState upperState = level.getBlockState(upperPos);
            if (upperState.is(lowerState.getBlock())) {
                level.setBlock(upperPos, upperState.setValue(EmergencyLockerBlock.OPEN, open), 3);
            }
        }
    }

    public void drops() {
        if (level == null) {
            return;
        }
        SimpleContainer inv = new SimpleContainer(itemHandler.getSlots());
        for (int i = 0; i < itemHandler.getSlots(); i++) {
            inv.setItem(i, itemHandler.getStackInSlot(i));
        }
        Containers.dropContents(level, worldPosition, inv);
    }

    @Override
    public Component getDisplayName() {
        return Component.translatable("block.lastonthemoon.emergency_locker");
    }

    @Override
    public @Nullable AbstractContainerMenu createMenu(int containerId, Inventory playerInventory, Player player) {
        return new EmergencyLockerMenu(containerId, playerInventory, this);
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.put("Inventory", itemHandler.serializeNBT(registries));
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        if (tag.contains("Inventory")) {
            itemHandler.deserializeNBT(registries, tag.getCompound("Inventory"));
        }
    }

    @Override
    public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
        controllers.add(new AnimationController<>(this, "locker_door", 2, state -> {
            BlockState blockState = getBlockState();
            boolean isOpen = blockState.hasProperty(EmergencyLockerBlock.OPEN)
                    && blockState.getValue(EmergencyLockerBlock.OPEN);
            return state.setAndContinue(isOpen ? OPEN_ANIM : CLOSE_ANIM);
        }));
    }

    @Override
    public AnimatableInstanceCache getAnimatableInstanceCache() {
        return cache;
    }
}
