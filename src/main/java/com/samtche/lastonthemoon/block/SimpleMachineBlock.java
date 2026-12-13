package com.samtche.lastonthemoon.block;

import com.mojang.serialization.MapCodec;
import com.samtche.lastonthemoon.block.entity.AbstractMachineBlockEntity;
import com.samtche.lastonthemoon.block.entity.AlloySmelterBlockEntity;
import com.samtche.lastonthemoon.block.entity.CosmicCollectorBlockEntity;
import com.samtche.lastonthemoon.block.entity.CrimsonRtgGeneratorBlockEntity;
import com.samtche.lastonthemoon.block.entity.ElectrolyzerBlockEntity;
import com.samtche.lastonthemoon.block.entity.ElectrostaticSeparatorBlockEntity;
import com.samtche.lastonthemoon.block.entity.HydrogenGeneratorBlockEntity;
import com.samtche.lastonthemoon.block.entity.HydroponicPlanterBlockEntity;
import com.samtche.lastonthemoon.block.entity.OxygenSealerBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.neoforged.neoforge.items.ItemStackHandler;
import org.jetbrains.annotations.Nullable;

import java.util.function.BiFunction;

/**
 * Shared BaseEntityBlock for Last on the Moon machines and generators.
 * Supports right-click item insertion/extraction, live status readout, and Capability automation.
 */
public class SimpleMachineBlock extends BaseEntityBlock {
    public static final MapCodec<SimpleMachineBlock> CODEC = simpleCodec(SimpleMachineBlock::new);
    public static final DirectionProperty FACING = HorizontalDirectionalBlock.FACING;
    public static final BooleanProperty POWERED = BlockStateProperties.POWERED;
    private final BiFunction<BlockPos, BlockState, BlockEntity> factory;

    public SimpleMachineBlock(Properties properties) {
        this(properties, OxygenSealerBlockEntity::new);
    }

    public SimpleMachineBlock(Properties properties, BiFunction<BlockPos, BlockState, BlockEntity> factory) {
        super(properties);
        this.factory = factory;
        this.registerDefaultState(this.stateDefinition.any()
                .setValue(FACING, Direction.NORTH)
                .setValue(POWERED, false));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING, POWERED);
    }

    @Nullable
    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return this.defaultBlockState().setValue(FACING, context.getHorizontalDirection().getOpposite());
    }

    @Override
    protected BlockState rotate(BlockState state, Rotation rotation) {
        return state.setValue(FACING, rotation.rotate(state.getValue(FACING)));
    }

    @Override
    protected BlockState mirror(BlockState state, Mirror mirror) {
        return state.rotate(mirror.getRotation(state.getValue(FACING)));
    }

    @Override
    protected MapCodec<? extends BaseEntityBlock> codec() {
        return CODEC;
    }

    @Override
    public RenderShape getRenderShape(BlockState state) {
        return RenderShape.MODEL;
    }

    @Nullable
    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return factory.apply(pos, state);
    }

    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos,
                                            Player player, InteractionHand hand, BlockHitResult hitResult) {
        if (level.isClientSide()) {
            return ItemInteractionResult.SUCCESS;
        }
        if (!(level.getBlockEntity(pos) instanceof AbstractMachineBlockEntity be)) {
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        }

        if (player.isShiftKeyDown()) {
            ItemStackHandler inv = be.getItemHandler();
            if (!stack.isEmpty() && inv.getSlots() > 0) {
                ItemStack remainder = stack.copy();
                for (int i = 0; i < inv.getSlots(); i++) {
                    remainder = inv.insertItem(i, remainder, false);
                    if (remainder.isEmpty()) {
                        break;
                    }
                }
                if (remainder.getCount() != stack.getCount()) {
                    player.setItemInHand(hand, remainder);
                    sendStatus(player, be);
                    return ItemInteractionResult.CONSUME;
                }
            } else if (stack.isEmpty() && inv.getSlots() > 0) {
                for (int i = inv.getSlots() - 1; i >= 0; i--) {
                    ItemStack extracted = inv.extractItem(i, 64, false);
                    if (!extracted.isEmpty()) {
                        player.getInventory().placeItemBackInInventory(extracted);
                        sendStatus(player, be);
                        return ItemInteractionResult.CONSUME;
                    }
                }
            }
        }

        player.openMenu(be, buf -> {
            buf.writeBlockPos(pos);
            buf.writeVarInt(be.getMachineKind().ordinal());
        });
        return ItemInteractionResult.CONSUME;
    }

    private static void sendStatus(Player player, AbstractMachineBlockEntity be) {
        int fe = be.getEnergyStorage().getEnergyStored();
        int maxFe = be.getEnergyStorage().getMaxEnergyStored();
        String msg = switch (be) {
            case OxygenSealerBlockEntity sealer -> (sealer.isSealed()
                    ? "AMBIENTE SELADO (" + sealer.getSealedVolume() + " blocos)"
                    : "VAZAMENTO DETECTADO")
                    + " | O2: " + sealer.getOxygenMb() + " mB | FE: " + fe + "/" + maxFe;
            case ElectrolyzerBlockEntity elec -> "Eletrolisador | O2: " + elec.getOxygenMb()
                    + " mB | Progresso: " + elec.getProgress() + "% | FE: " + fe + "/" + maxFe;
            case AlloySmelterBlockEntity alloy -> "Forno de Arco | Progresso: "
                    + alloy.getProgress() + "/" + alloy.getMaxProgress() + " | FE: " + fe + "/" + maxFe;
            case ElectrostaticSeparatorBlockEntity sep -> "Separador Eletrostático | Progresso: "
                    + sep.getProgress() + "/120 | FE: " + fe + "/" + maxFe;
            case HydroponicPlanterBlockEntity hydro -> "Estufa UV | "
                    + (hydro.isActive() ? "ATIVA (+5 mB/t O2)" : "INATIVA (Requer sala PRESSURIZADA + FE)")
                    + " | FE: " + fe + "/" + maxFe;
            case CosmicCollectorBlockEntity ignored -> "Coletor Cósmico | FE: " + fe + "/" + maxFe;
            case HydrogenGeneratorBlockEntity hgen -> "Gerador H2 | Queima: "
                    + hgen.getBurnTicks() + "t | FE: " + fe + "/" + maxFe;
            case CrimsonRtgGeneratorBlockEntity rtg -> "Reator RTG Carmesim | Queima: "
                    + rtg.getBurnTicks() + "t | FE: " + fe + "/" + maxFe;
            default -> "FE: " + fe + "/" + maxFe;
        };
        player.displayClientMessage(Component.literal(msg), true);
    }

    @Override
    protected void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean movedByPiston) {
        if (!state.is(newState.getBlock())) {
            if (level.getBlockEntity(pos) instanceof AbstractMachineBlockEntity be) {
                be.drops();
                if (be instanceof OxygenSealerBlockEntity) {
                    OxygenSealerBlockEntity.unregister(level, pos);
                }
            }
        }
        super.onRemove(state, level, pos, newState, movedByPiston);
    }

    @Nullable
    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        if (level.isClientSide()) {
            return null;
        }
        return (lvl, p, st, be) -> {
            switch (be) {
                case OxygenSealerBlockEntity sealer -> OxygenSealerBlockEntity.tick(lvl, p, st, sealer);
                case AlloySmelterBlockEntity alloy -> AlloySmelterBlockEntity.tick(lvl, p, st, alloy);
                case ElectrolyzerBlockEntity elec -> ElectrolyzerBlockEntity.tick(lvl, p, st, elec);
                case ElectrostaticSeparatorBlockEntity sep -> ElectrostaticSeparatorBlockEntity.tick(lvl, p, st, sep);
                case HydroponicPlanterBlockEntity hydro -> HydroponicPlanterBlockEntity.tick(lvl, p, st, hydro);
                case CosmicCollectorBlockEntity col -> CosmicCollectorBlockEntity.tick(lvl, p, st, col);
                case HydrogenGeneratorBlockEntity hgen -> HydrogenGeneratorBlockEntity.tick(lvl, p, st, hgen);
                case CrimsonRtgGeneratorBlockEntity rtg -> CrimsonRtgGeneratorBlockEntity.tick(lvl, p, st, rtg);
                default -> {}
            }
            if (be instanceof AbstractMachineBlockEntity machine) {
                BlockState current = lvl.getBlockState(p);
                if (current.hasProperty(POWERED)) {
                    boolean hasPower = machine.getEnergyStorage().getEnergyStored() > 0;
                    if (current.getValue(POWERED) != hasPower) {
                        lvl.setBlock(p, current.setValue(POWERED, hasPower), 3);
                    }
                }
            }
        };
    }
}
