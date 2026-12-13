package com.samtche.lastonthemoon.menu;

import net.minecraft.network.chat.Component;

import java.util.Locale;

/**
 * Defines UI layout metadata for each Last on the Moon machine/generator.
 */
public enum MachineKind {
    OXYGEN_SEALER(1, true, false, false, "Selador de Ambiente", "O2"),
    ALLOY_SMELTER(4, false, true, false, "Forno de Arco / Ligas", "FE"),
    ELECTROLYZER(3, true, true, false, "Eletrolisador Lunar", "O2"),
    ELECTROSTATIC_SEPARATOR(3, false, true, false, "Separador Eletrostático", "FE"),
    HYDROPONIC_PLANTER(2, false, true, false, "Estufa Hidropônica UV", "UV"),
    COSMIC_COLLECTOR(0, false, false, false, "Coletor Cósmico", "FE"),
    HYDROGEN_GENERATOR(1, false, false, true, "Gerador a Hidrogênio", "H2"),
    CRIMSON_RTG_GENERATOR(1, false, false, true, "Reator RTG Carmesim", "RTG");

    public final int slotCount;
    public final boolean hasOxygenBar;
    public final boolean hasProgressBar;
    public final boolean isGenerator;
    public final String defaultTitle;
    public final String badge;

    MachineKind(int slotCount, boolean hasOxygenBar, boolean hasProgressBar,
                boolean isGenerator, String defaultTitle, String badge) {
        this.slotCount = slotCount;
        this.hasOxygenBar = hasOxygenBar;
        this.hasProgressBar = hasProgressBar;
        this.isGenerator = isGenerator;
        this.defaultTitle = defaultTitle;
        this.badge = badge;
    }

    public Component getDisplayName() {
        return Component.translatable("container.lastonthemoon." + name().toLowerCase(Locale.ROOT));
    }

    public static MachineKind byName(String name) {
        if (name != null) {
            for (MachineKind kind : values()) {
                if (kind.name().equals(name)) {
                    return kind;
                }
            }
        }
        return ELECTROLYZER;
    }

    public static MachineKind byOrdinal(int ordinal) {
        MachineKind[] values = values();
        return ordinal >= 0 && ordinal < values.length ? values[ordinal] : ELECTROLYZER;
    }
}
