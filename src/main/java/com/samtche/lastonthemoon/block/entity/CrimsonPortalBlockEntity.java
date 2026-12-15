package com.samtche.lastonthemoon.block.entity;

import com.samtche.lastonthemoon.registry.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Stores station/encounter binding metadata for each Crimson Resonance Portal block.
 */
public class CrimsonPortalBlockEntity extends BlockEntity {
    private boolean returnPortal = false;
    private int encounterId = -1;
    private BlockPos stationOrigin = BlockPos.ZERO;
    private Rotation stationRotation = Rotation.NONE;
    private ResourceLocation stationDimension = ResourceLocation.withDefaultNamespace("overworld");

    public CrimsonPortalBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.CRIMSON_PORTAL.get(), pos, state);
    }

    public void configureAsStationPortal(BlockPos origin, Rotation rotation, ResourceLocation dimensionId) {
        this.returnPortal = false;
        this.stationOrigin = origin;
        this.stationRotation = rotation;
        this.stationDimension = dimensionId;
        setChanged();
    }

    public void configureAsReturnPortal(int encounterId) {
        this.returnPortal = true;
        this.encounterId = encounterId;
        setChanged();
    }

    public boolean isReturnPortal() {
        return returnPortal;
    }

    public int getEncounterId() {
        return encounterId;
    }

    public BlockPos getStationOrigin() {
        return stationOrigin;
    }

    public Rotation getStationRotation() {
        return stationRotation;
    }

    public ResourceLocation getStationDimension() {
        return stationDimension;
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.putBoolean("ReturnPortal", returnPortal);
        tag.putInt("EncounterId", encounterId);
        tag.putLong("StationOrigin", stationOrigin.asLong());
        tag.putString("StationRotation", stationRotation.name());
        tag.putString("StationDimension", stationDimension.toString());
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        this.returnPortal = tag.getBoolean("ReturnPortal");
        this.encounterId = tag.contains("EncounterId") ? tag.getInt("EncounterId") : -1;
        this.stationOrigin = tag.contains("StationOrigin") ? BlockPos.of(tag.getLong("StationOrigin")) : BlockPos.ZERO;
        if (tag.contains("StationRotation")) {
            try {
                this.stationRotation = Rotation.valueOf(tag.getString("StationRotation"));
            } catch (IllegalArgumentException ignored) {
                this.stationRotation = Rotation.NONE;
            }
        }
        if (tag.contains("StationDimension")) {
            ResourceLocation parsed = ResourceLocation.tryParse(tag.getString("StationDimension"));
            if (parsed != null) {
                this.stationDimension = parsed;
            }
        }
    }
}
