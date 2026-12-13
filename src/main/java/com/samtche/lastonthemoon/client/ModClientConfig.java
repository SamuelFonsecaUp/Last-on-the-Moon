package com.samtche.lastonthemoon.client;

import net.minecraft.client.Minecraft;
import net.neoforged.neoforge.common.ModConfigSpec;

/**
 * Client-side configuration for Last on the Moon (EVA HUD scale & language).
 */
public final class ModClientConfig {
    public enum HudLanguage {
        AUTO,
        PT_BR,
        EN_US
    }

    public static final ModConfigSpec SPEC;
    public static final ModConfigSpec.DoubleValue HUD_SCALE;
    public static final ModConfigSpec.EnumValue<HudLanguage> HUD_LANGUAGE;

    static {
        ModConfigSpec.Builder builder = new ModConfigSpec.Builder();
        builder.push("eva_hud");
        HUD_SCALE = builder
                .comment("Preferred scale for the EVA Helmet Visor HUD panels and text (0.55 to 1.20). Automatically clamped on narrow screens to prevent overlap.")
                .defineInRange("hudScale", 0.85, 0.55, 1.20);
        HUD_LANGUAGE = builder
                .comment("EVA HUD language: AUTO (follows Minecraft language), PT_BR (Portuguese), or EN_US (English).")
                .defineEnum("hudLanguage", HudLanguage.AUTO);
        builder.pop();
        SPEC = builder.build();
    }

    public static boolean isPortuguese(Minecraft mc) {
        HudLanguage lang = HUD_LANGUAGE.get();
        if (lang == HudLanguage.PT_BR) {
            return true;
        }
        if (lang == HudLanguage.EN_US) {
            return false;
        }
        return mc.options.languageCode != null && mc.options.languageCode.toLowerCase().startsWith("pt");
    }

    private ModClientConfig() {
    }
}
