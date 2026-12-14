package com.samtche.lastonthemoon.block.entity;

import com.samtche.lastonthemoon.block.SimpleMachineBlock;
import com.samtche.lastonthemoon.menu.MachineKind;
import com.samtche.lastonthemoon.menu.MachineMenu;
import com.samtche.lastonthemoon.registry.ModBlockEntities;
import com.samtche.lastonthemoon.registry.ModBlocks;
import com.samtche.lastonthemoon.registry.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;
import software.bernie.geckolib.animatable.GeoBlockEntity;
import software.bernie.geckolib.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.animation.AnimatableManager;
import software.bernie.geckolib.animation.AnimationController;
import software.bernie.geckolib.animation.RawAnimation;
import software.bernie.geckolib.util.GeckoLibUtil;

import java.util.List;

/**
 * Stage 2 O2 Production — Electrostatic Separator: 90 FE/t for 120 ticks per item, following {@link #separations()}.
 */
public class ElectrostaticSeparatorBlockEntity extends AbstractMachineBlockEntity implements GeoBlockEntity {
    private static final RawAnimation IDLE_ANIM = RawAnimation.begin().thenLoop("animation.electrostatic_separator.idle");
    private static final RawAnimation ACTIVE_ANIM = RawAnimation.begin().thenLoop("animation.electrostatic_separator.active");
    private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);
    public static final int SLOT_INPUT = 0;
    public static final int SLOT_OUT_MAIN = 1;
    public static final int SLOT_OUT_RARE = 2;
    private static final int FE_PER_TICK = 90;
    private static final int PROCESS_TIME = 120;

    /**
     * One kind of separation. The main output goes to {@link #SLOT_OUT_MAIN} (the machine waits while that slot is
     * full or holds something else); the rare output goes to {@link #SLOT_OUT_RARE} with {@code rareChance} and is
     * lost when that slot cannot take it; {@code oxygenMb} goes to the room the machine sits in.
     */
    public record Separation(ItemLike input, ItemLike main, int oxygenMb, @Nullable ItemLike rare, float rareChance) {
    }

    private static final List<Separation> SEPARATIONS = List.of(
            new Separation(ModItems.RAW_ILMENITE, ModItems.TITANIUM_IRON_ALLOY_INGOT, 500, null, 0.0F),
            new Separation(ModBlocks.LUNAR_REGOLITH, ModItems.RAW_LUNAR_QUARTZ, 500, ModItems.HELIUM_3_CELL, 0.15F),
            // B-02 (decision D8): sources for raw silicon and the dusts. Lunar dust is a quarter of a regolith,
            // so it frees a quarter of the oxygen.
            new Separation(ModItems.LUNAR_DUST, ModItems.RAW_SILICON, 125, ModItems.LUNAR_QUARTZ_DUST, 0.25F),
            new Separation(ModItems.HELIUM3_CRYSTAL, ModItems.HELIUM3_DUST, 0, null, 0.0F));

    /** Every input the separator accepts and what it makes of it. */
    public static List<Separation> separations() {
        return SEPARATIONS;
    }

    @Nullable
    public static Separation separationFor(ItemStack input) {
        for (Separation separation : SEPARATIONS) {
            if (!input.isEmpty() && input.is(separation.input().asItem())) {
                return separation;
            }
        }
        return null;
    }

    private int progress = 0;

    public ElectrostaticSeparatorBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.ELECTROSTATIC_SEPARATOR.get(), pos, state, 40_000, 800, 0, 3);
    }

    public int getProgress() {
        return progress;
    }

    @Override
    public MachineKind getMachineKind() {
        return MachineKind.ELECTROSTATIC_SEPARATOR;
    }

    @Override
    protected int getMachineSyncData(int index) {
        return switch (index) {
            case MachineMenu.DATA_PROGRESS -> progress;
            case MachineMenu.DATA_MAX_PROGRESS -> PROCESS_TIME;
            default -> 0;
        };
    }

    public static void tick(Level level, BlockPos pos, BlockState state, ElectrostaticSeparatorBlockEntity be) {
        if (level.isClientSide()) {
            return;
        }
        ItemStack input = be.itemHandler.getStackInSlot(SLOT_INPUT);
        Separation separation = separationFor(input);
        if (separation == null) {
            be.progress = 0;
            return;
        }

        ItemStack mainResult = new ItemStack(separation.main());

        ItemStack existingMain = be.itemHandler.getStackInSlot(SLOT_OUT_MAIN);
        if (!existingMain.isEmpty() && (!ItemStack.isSameItemSameComponents(existingMain, mainResult)
                || existingMain.getCount() >= existingMain.getMaxStackSize())) {
            return;
        }
        if (!com.samtche.lastonthemoon.config.ModServerConfig.ventExcessByproducts() && separation.rare() != null) {
            ItemStack rare = be.itemHandler.getStackInSlot(SLOT_OUT_RARE);
            if (!rare.isEmpty() && (!rare.is(separation.rare().asItem()) || rare.getCount() >= rare.getMaxStackSize())) {
                return;
            }
        }

        if (be.energyStorage.getEnergyStored() >= FE_PER_TICK) {
            be.energyStorage.extractInternal(FE_PER_TICK);
            be.progress++;
            if (be.progress >= PROCESS_TIME) {
                be.progress = 0;
                be.itemHandler.extractItem(SLOT_INPUT, 1, false);
                if (existingMain.isEmpty()) {
                    be.itemHandler.setStackInSlot(SLOT_OUT_MAIN, mainResult);
                } else {
                    existingMain.grow(1);
                }
                // Extract O2 directly from lunar rock into sealed room
                if (separation.oxygenMb() > 0) {
                    OxygenSealerBlockEntity.feedOxygenToRoom(level, pos, separation.oxygenMb());
                }

                // Rare by-product (e.g. Helium-3 from regolith); lost if the rare slot cannot take it
                if (separation.rare() != null && level.random.nextFloat() < separation.rareChance()) {
                    Item rareItem = separation.rare().asItem();
                    ItemStack rare = be.itemHandler.getStackInSlot(SLOT_OUT_RARE);
                    if (rare.isEmpty()) {
                        be.itemHandler.setStackInSlot(SLOT_OUT_RARE, new ItemStack(rareItem));
                    } else if (rare.is(rareItem) && rare.getCount() < rare.getMaxStackSize()) {
                        rare.grow(1);
                    }
                }
            }
            be.setChanged();
        }
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.putInt("Progress", progress);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        progress = tag.getInt("Progress");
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
        controllers.add(new AnimationController<>(this, "electrostatic_separator_controller", 5, state -> {
            boolean powered = getBlockState().hasProperty(SimpleMachineBlock.POWERED)
                    && getBlockState().getValue(SimpleMachineBlock.POWERED);
            return state.setAndContinue(powered ? ACTIVE_ANIM : IDLE_ANIM);
        }));
    }

    @Override
    public AnimatableInstanceCache getAnimatableInstanceCache() {
        return cache;
    }
}
