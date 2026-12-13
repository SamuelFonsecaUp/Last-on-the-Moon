package com.samtche.lastonthemoon.block.state;

import net.minecraft.util.StringRepresentable;

/**
 * Visual & operational state for the Oxygen Sealer block.
 */
public enum OxygenSealerState implements StringRepresentable {
    UNSEALED("unsealed"),
    PRESSURIZING("pressurizing"),
    SEALED("sealed");

    private final String name;

    OxygenSealerState(String name) {
        this.name = name;
    }

    @Override
    public String getSerializedName() {
        return this.name;
    }
}
