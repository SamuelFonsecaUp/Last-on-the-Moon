package com.samtche.lastonthemoon.block.entity;

import com.samtche.lastonthemoon.block.AlloySmelterBlock;
import com.samtche.lastonthemoon.menu.MachineKind;
import com.samtche.lastonthemoon.menu.MachineMenu;
import com.samtche.lastonthemoon.recipe.AlloySmeltingRecipe;
import com.samtche.lastonthemoon.registry.ModBlockEntities;
import com.samtche.lastonthemoon.registry.ModRecipes;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;
import software.bernie.geckolib.animatable.GeoBlockEntity;
import software.bernie.geckolib.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.animation.AnimatableManager;
import software.bernie.geckolib.animation.AnimationController;
import software.bernie.geckolib.animation.RawAnimation;
import software.bernie.geckolib.util.GeckoLibUtil;

import java.util.Optional;

/**
 * Alloy Smelter BlockEntity (Forno de Arco):
 * Consumes 40 FE/t for 160 ticks to smelt two ingredients into Silicon Ingot + Slag.
 */
public class AlloySmelterBlockEntity extends AbstractMachineBlockEntity implements GeoBlockEntity {
    private static final RawAnimation IDLE_ANIM = RawAnimation.begin().thenLoop("animation.alloy_smelter.idle");
    private static final RawAnimation SMELTING_ANIM = RawAnimation.begin().thenLoop("animation.alloy_smelter.smelting");
    private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);
    public static final int SLOT_INPUT_A = 0;
    public static final int SLOT_INPUT_B = 1;
    public static final int SLOT_OUTPUT = 2;
    public static final int SLOT_BYPRODUCT = 3;

    private int progress = 0;
    private int maxProgress = 160;
    private int litHoldTicks = 0;
    private ItemStack cachedInputA = ItemStack.EMPTY;
    private ItemStack cachedInputB = ItemStack.EMPTY;
    private AlloySmeltingRecipe cachedRecipe = null;

    public AlloySmelterBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.ALLOY_SMELTER.get(), pos, state, 20_000, 400, 0, 4);
    }

    public int getProgress() {
        return progress;
    }

    public int getMaxProgress() {
        return maxProgress;
    }

    @Override
    public MachineKind getMachineKind() {
        return MachineKind.ALLOY_SMELTER;
    }

    @Override
    protected int getMachineSyncData(int index) {
        return switch (index) {
            case MachineMenu.DATA_PROGRESS -> progress;
            case MachineMenu.DATA_MAX_PROGRESS -> maxProgress;
            default -> 0;
        };
    }

    public static void tick(Level level, BlockPos pos, BlockState state, AlloySmelterBlockEntity be) {
        if (level.isClientSide()) {
            return;
        }
        boolean active = tickSmelting(level, be);
        if (active) {
            be.litHoldTicks = 4;
        } else if (be.litHoldTicks > 0) {
            be.litHoldTicks--;
        }
        boolean isLit = active || be.litHoldTicks > 0;
        if (state.hasProperty(com.samtche.lastonthemoon.block.AlloySmelterBlock.LIT)
                && state.getValue(com.samtche.lastonthemoon.block.AlloySmelterBlock.LIT) != isLit) {
            level.setBlock(pos, state.setValue(com.samtche.lastonthemoon.block.AlloySmelterBlock.LIT, isLit), 3);
        }
    }

    private static AlloySmeltingRecipe resolveRecipe(Level level, AlloySmelterBlockEntity be, ItemStack a, ItemStack b) {
        if (ItemStack.isSameItemSameComponents(a, be.cachedInputA)
                && ItemStack.isSameItemSameComponents(b, be.cachedInputB)) {
            return be.cachedRecipe;
        }
        AlloySmeltingRecipe.AlloyInput input = new AlloySmeltingRecipe.AlloyInput(a, b);
        Optional<RecipeHolder<AlloySmeltingRecipe>> match = level.getRecipeManager()
                .getRecipeFor(ModRecipes.ALLOY_SMELTING_TYPE.get(), input, level);
        be.cachedInputA = a.copyWithCount(1);
        be.cachedInputB = b.copyWithCount(1);
        be.cachedRecipe = match.map(RecipeHolder::value).orElse(null);
        return be.cachedRecipe;
    }

    private static boolean tickSmelting(Level level, AlloySmelterBlockEntity be) {
        ItemStack a = be.itemHandler.getStackInSlot(SLOT_INPUT_A);
        ItemStack b = be.itemHandler.getStackInSlot(SLOT_INPUT_B);
        if (a.isEmpty() || b.isEmpty()) {
            be.progress = 0;
            be.cachedInputA = ItemStack.EMPTY;
            be.cachedInputB = ItemStack.EMPTY;
            be.cachedRecipe = null;
            return false;
        }

        AlloySmeltingRecipe recipe = resolveRecipe(level, be, a, b);
        if (recipe == null) {
            be.progress = 0;
            return false;
        }
        be.maxProgress = recipe.processTime();

        if (!canInsert(be, SLOT_OUTPUT, recipe.result()) || !canInsert(be, SLOT_BYPRODUCT, recipe.byproduct())) {
            return false;
        }

        if (be.energyStorage.getEnergyStored() >= recipe.energyPerTick()) {
            be.energyStorage.extractInternal(recipe.energyPerTick());
            be.progress++;
            if (be.progress >= be.maxProgress) {
                be.progress = 0;
                be.itemHandler.extractItem(SLOT_INPUT_A, 1, false);
                be.itemHandler.extractItem(SLOT_INPUT_B, 1, false);
                insertResult(be, SLOT_OUTPUT, recipe.result().copy());
                if (!recipe.byproduct().isEmpty()) {
                    insertResult(be, SLOT_BYPRODUCT, recipe.byproduct().copy());
                }
            }
            be.setChanged();
            return true;
        }
        return false;
    }

    private static boolean canInsert(AlloySmelterBlockEntity be, int slot, ItemStack stack) {
        if (stack.isEmpty()) {
            return true;
        }
        ItemStack existing = be.itemHandler.getStackInSlot(slot);
        if (existing.isEmpty()) {
            return true;
        }
        return ItemStack.isSameItemSameComponents(existing, stack)
                && existing.getCount() + stack.getCount() <= existing.getMaxStackSize();
    }

    private static void insertResult(AlloySmelterBlockEntity be, int slot, ItemStack stack) {
        ItemStack existing = be.itemHandler.getStackInSlot(slot);
        if (existing.isEmpty()) {
            be.itemHandler.setStackInSlot(slot, stack);
        } else {
            existing.grow(stack.getCount());
            be.itemHandler.setStackInSlot(slot, existing);
        }
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.putInt("Progress", progress);
        tag.putInt("MaxProgress", maxProgress);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        progress = tag.getInt("Progress");
        if (tag.contains("MaxProgress")) {
            maxProgress = Math.max(1, tag.getInt("MaxProgress"));
        }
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
        controllers.add(new AnimationController<>(this, "alloy_smelter_controller", 5, state -> {
            boolean lit = getBlockState().hasProperty(AlloySmelterBlock.LIT)
                    && getBlockState().getValue(AlloySmelterBlock.LIT);
            return state.setAndContinue(lit ? SMELTING_ANIM : IDLE_ANIM);
        }));
    }

    @Override
    public AnimatableInstanceCache getAnimatableInstanceCache() {
        return cache;
    }
}
