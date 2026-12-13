package com.samtche.lastonthemoon.lang;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.samtche.lastonthemoon.LunaDesolate;
import com.samtche.lastonthemoon.testsupport.ProjectFiles;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;
import java.util.function.Function;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.fail;

/**
 * Every visible name must exist in both supported languages. Known gaps are listed with their bug ID;
 * when one is fixed the test asks for the entry to be removed, so the list never goes stale.
 */
class LanguageCompletenessTest {
    private static final String LANG_DIR = "src/generated/resources/assets/lastonthemoon/lang/";
    private static final List<String> LOCALES = List.of("en_us", "pt_br");

    /** Translation keys known to be missing (see docs/conhecimento/DIAGNOSTICO.md). */
    private static final Set<String> KNOWN_MISSING = Set.of(
            "entity.lastonthemoon.spore_projectile" // B-42
    );

    @Test
    void localesHaveTheSameKeys() throws IOException {
        Set<String> english = load("en_us").keySet();
        for (String locale : LOCALES) {
            Set<String> keys = load(locale).keySet();
            Set<String> onlyEnglish = new TreeSet<>(english);
            onlyEnglish.removeAll(keys);
            Set<String> onlyHere = new TreeSet<>(keys);
            onlyHere.removeAll(english);
            assertEquals(Set.of(), onlyEnglish, "Keys missing from " + locale);
            assertEquals(Set.of(), onlyHere, "Keys in " + locale + " but not in en_us");
        }
    }

    @Test
    void noTranslationIsBlank() throws IOException {
        for (String locale : LOCALES) {
            List<String> blank = new ArrayList<>();
            for (Map.Entry<String, JsonElement> entry : load(locale).entrySet()) {
                if (entry.getValue().getAsString().isBlank()) {
                    blank.add(entry.getKey());
                }
            }
            assertEquals(List.of(), blank, "Blank translations in " + locale);
        }
    }

    @Test
    void everyBlockItemAndEntityHasAName() throws IOException {
        Set<String> required = new TreeSet<>();
        collect(BuiltInRegistries.BLOCK, b -> b.getDescriptionId(), required);
        collect(BuiltInRegistries.ITEM, i -> i.getDescriptionId(), required);
        collect(BuiltInRegistries.ENTITY_TYPE, e -> e.getDescriptionId(), required);
        assertTrue(required.size() > 100, "Mod registries were not loaded in the test environment");

        for (String locale : LOCALES) {
            JsonObject lang = load(locale);
            List<String> missing = new ArrayList<>();
            for (String key : required) {
                if (!lang.has(key) && !KNOWN_MISSING.contains(key)) {
                    missing.add(key);
                }
            }
            assertEquals(List.of(), missing, "Names missing from " + locale);
            for (String known : KNOWN_MISSING) {
                if (lang.has(known)) {
                    fail(known + " now exists in " + locale + ": remove it from KNOWN_MISSING");
                }
            }
        }
    }

    private static <T> void collect(Registry<T> registry, Function<T, String> key, Set<String> out) {
        for (Map.Entry<net.minecraft.resources.ResourceKey<T>, T> entry : registry.entrySet()) {
            ResourceLocation id = entry.getKey().location();
            if (LunaDesolate.MODID.equals(id.getNamespace())) {
                out.add(key.apply(entry.getValue()));
            }
        }
    }

    private static JsonObject load(String locale) throws IOException {
        Path file = ProjectFiles.resolve(LANG_DIR + locale + ".json");
        return JsonParser.parseString(Files.readString(file, StandardCharsets.UTF_8)).getAsJsonObject();
    }
}
