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
    public static final ModConfigSpec.BooleanValue HIDE_VANILLA_VITALS;
    public static final ModConfigSpec.BooleanValue BLUE_HOTBAR_OVERLAY;
    public static final ModConfigSpec.BooleanValue DISABLE_HUD_BLINK;
    public static final ModConfigSpec.BooleanValue CUSTOM_TITLE_SCREEN;
    public static final ModConfigSpec.BooleanValue CUSTOM_PAUSE_SCREEN;
    public static final ModConfigSpec.BooleanValue VACUUM_ACOUSTICS;
    public static final ModConfigSpec.BooleanValue REQUIRE_SCANNER_FOR_JADE;

    static {
        ModConfigSpec.Builder builder = new ModConfigSpec.Builder();
        builder.push("eva_hud");
        HUD_SCALE = builder
                .comment("Preferred scale for the EVA Helmet Visor HUD panels and text (0.55 to 1.20). Automatically clamped on narrow screens to prevent overlap.")
                .defineInRange("hudScale", 0.85, 0.55, 1.20);
        HUD_LANGUAGE = builder
                .comment("EVA HUD language: AUTO (follows Minecraft language), PT_BR (Portuguese), or EN_US (English).")
                .defineEnum("hudLanguage", HudLanguage.AUTO);
        HIDE_VANILLA_VITALS = builder
                .comment("Hide vanilla health, armor, and hunger bars when the EVA Visor HUD renders its tech vitals dock. Default: true.")
                .define("hideVanillaVitals", true);
        BLUE_HOTBAR_OVERLAY = builder
                .comment("Render the blue sci-fi hotbar frame and selected slot glow when wearing the EVA Helmet. Default: true.")
                .define("blueHotbarOverlay", true);
        DISABLE_HUD_BLINK = builder
                .comment("Disable flashing/blinking alerts on the EVA Visor HUD for accessibility. Default: false.")
                .define("disableHudBlink", false);
        builder.pop();

        builder.push("ui_and_audio");
        CUSTOM_TITLE_SCREEN = builder
                .comment("Replace the vanilla Title Screen with the Last on the Moon custom screen. Default: true.")
                .define("customTitleScreen", true);
        CUSTOM_PAUSE_SCREEN = builder
                .comment("Replace the vanilla Pause Screen with the Last on the Moon custom screen. Default: true.")
                .define("customPauseScreen", true);
        VACUUM_ACOUSTICS = builder
                .comment("Muffle world sounds outside pressurized rooms on the Moon. Default: true.")
                .define("vacuumAcoustics", true);
        REQUIRE_SCANNER_FOR_JADE = builder
                .comment("Hide Jade HUD unless wearing the EVA Helmet with the Tactical Scanner Module installed. Default: true.")
                .define("requireScannerForJade", true);
        builder.pop();

        SPEC = builder.build();
    }

    public static boolean hideVanillaVitals() {
        return !SPEC.isLoaded() || HIDE_VANILLA_VITALS.get();
    }

    public static boolean blueHotbarOverlay() {
        return !SPEC.isLoaded() || BLUE_HOTBAR_OVERLAY.get();
    }

    public static boolean disableHudBlink() {
        return SPEC.isLoaded() && DISABLE_HUD_BLINK.get();
    }

    public static boolean customTitleScreen() {
        return !SPEC.isLoaded() || CUSTOM_TITLE_SCREEN.get();
    }

    public static boolean customPauseScreen() {
        return !SPEC.isLoaded() || CUSTOM_PAUSE_SCREEN.get();
    }

    public static boolean vacuumAcoustics() {
        return !SPEC.isLoaded() || VACUUM_ACOUSTICS.get();
    }

    public static boolean requireScannerForJade() {
        return !SPEC.isLoaded() || REQUIRE_SCANNER_FOR_JADE.get();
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
