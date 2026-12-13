package com.samtche.lastonthemoon.baseline;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.samtche.lastonthemoon.testsupport.ProjectFiles;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.SortedMap;
import java.util.SortedSet;
import java.util.TreeMap;
import java.util.TreeSet;

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.fail;

/**
 * Registry IDs are a contract with saved worlds: an ID that disappears deletes blocks and items
 * from existing saves. This test compares the IDs registered now with {@code docs/baseline/registry-ids.json}
 * and fails if any baseline ID is gone without an alias. New IDs are allowed; record them on purpose with
 * {@code ./gradlew test -Pupdate_baseline=true} and commit the updated file. Never delete an entry from the
 * baseline file to make this test pass: add an alias instead.
 */
class RegistryBaselineTest {
    private static final String BASELINE = "docs/baseline/registry-ids.json";

    /**
     * IDs removed upstream that do not have an alias yet (see docs/conhecimento/DIAGNOSTICO.md). When one gets
     * its alias the test asks for the entry to be removed here, so the list never goes stale.
     */
    private static final Set<String> KNOWN_REMOVED = Set.of();
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().disableHtmlEscaping().create();

    @Test
    void noRegisteredIdDisappears() throws IOException {
        SortedMap<String, SortedSet<String>> builtIn = RegistryIdSnapshot.builtInRegistries();
        SortedMap<String, SortedSet<String>> datapack = RegistryIdSnapshot.datapackRegistries(List.of(
                ProjectFiles.resolve("src/main/resources"),
                ProjectFiles.resolve("src/generated/resources")));

        // Guard against a broken test environment producing an empty snapshot.
        assertTrue(builtIn.getOrDefault("minecraft:block", new TreeSet<>()).contains("lunar_regolith"),
                "Mod registries were not loaded in the test environment: " + builtIn.keySet());
        assertTrue(datapack.getOrDefault("worldgen/world_preset", new TreeSet<>()).contains("lunar_world"),
                "Generated worldgen files were not found: " + datapack.keySet());

        Path file = ProjectFiles.resolve(BASELINE);
        if (Boolean.getBoolean("lastonthemoon.updateBaseline")) {
            if (Files.exists(file)) {
                keepAliasedIds(JsonParser.parseString(Files.readString(file, StandardCharsets.UTF_8))
                        .getAsJsonObject().getAsJsonObject("builtin"), builtIn);
            }
            write(file, builtIn, datapack);
            return;
        }
        if (!Files.exists(file)) {
            fail(BASELINE + " does not exist. Create it with ./gradlew test -Pupdate_baseline=true");
        }

        JsonObject baseline = JsonParser.parseString(Files.readString(file, StandardCharsets.UTF_8)).getAsJsonObject();
        List<String> missing = new ArrayList<>();
        List<String> added = new ArrayList<>();
        compare("builtin", baseline.getAsJsonObject("builtin"), builtIn, missing, added);
        compare("datapack", baseline.getAsJsonObject("datapack"), datapack, missing, added);

        if (!added.isEmpty()) {
            System.out.println("[registry baseline] New IDs not yet in " + BASELINE
                    + " (run ./gradlew test -Pupdate_baseline=true to record them):\n  " + String.join("\n  ", added));
        }
        List<String> fixed = KNOWN_REMOVED.stream().filter(id -> !missing.contains(id)).sorted().toList();
        missing.removeAll(KNOWN_REMOVED);
        if (!missing.isEmpty()) {
            fail("Registry IDs removed or renamed (breaks saved worlds). Restore them or add an alias with "
                    + "DeferredRegister#addAlias and document the migration:\n  " + String.join("\n  ", missing));
        }
        if (!fixed.isEmpty()) {
            fail("These IDs load again (alias or restored); remove them from KNOWN_REMOVED:\n  "
                    + String.join("\n  ", fixed));
        }
    }

    private static void compare(String section, JsonObject baseline, Map<String, SortedSet<String>> current,
                                List<String> missing, List<String> added) {
        Map<String, SortedSet<String>> expected = read(baseline);
        for (Map.Entry<String, SortedSet<String>> entry : expected.entrySet()) {
            SortedSet<String> now = current.getOrDefault(entry.getKey(), new TreeSet<>());
            for (String id : entry.getValue()) {
                boolean aliased = section.equals("builtin") && RegistryIdSnapshot.resolvesThroughAlias(entry.getKey(), id);
                if (!now.contains(id) && !aliased) {
                    missing.add(section + " " + entry.getKey() + " -> lastonthemoon:" + id);
                }
            }
        }
        for (Map.Entry<String, SortedSet<String>> entry : current.entrySet()) {
            SortedSet<String> before = expected.getOrDefault(entry.getKey(), new TreeSet<>());
            for (String id : entry.getValue()) {
                if (!before.contains(id)) {
                    added.add(section + " " + entry.getKey() + " -> lastonthemoon:" + id);
                }
            }
        }
    }

    /** An ID that only loads through an alias is still part of the contract: never drop it from the file. */
    private static void keepAliasedIds(JsonObject baseline, SortedMap<String, SortedSet<String>> builtIn) {
        for (Map.Entry<String, SortedSet<String>> entry : read(baseline).entrySet()) {
            for (String id : entry.getValue()) {
                if (RegistryIdSnapshot.resolvesThroughAlias(entry.getKey(), id)) {
                    builtIn.computeIfAbsent(entry.getKey(), k -> new TreeSet<>()).add(id);
                }
            }
        }
    }

    private static SortedMap<String, SortedSet<String>> read(JsonObject object) {
        SortedMap<String, SortedSet<String>> out = new TreeMap<>();
        if (object == null) {
            return out;
        }
        for (Map.Entry<String, JsonElement> entry : object.entrySet()) {
            SortedSet<String> ids = new TreeSet<>();
            for (JsonElement element : entry.getValue().getAsJsonArray()) {
                ids.add(element.getAsString());
            }
            out.put(entry.getKey(), ids);
        }
        return out;
    }

    private static void write(Path file, SortedMap<String, SortedSet<String>> builtIn,
                              SortedMap<String, SortedSet<String>> datapack) throws IOException {
        JsonObject root = new JsonObject();
        root.addProperty("_comment", "IDs registered by Last on the Moon. Saved worlds depend on them: never remove "
                + "an entry without an alias and a migration. Checked by RegistryBaselineTest; regenerate with "
                + "./gradlew test -Pupdate_baseline=true");
        root.add("builtin", toJson(builtIn));
        root.add("datapack", toJson(datapack));
        Files.createDirectories(file.getParent());
        Files.writeString(file, GSON.toJson(root) + "\n", StandardCharsets.UTF_8);
        System.out.println("[registry baseline] Wrote " + file);
    }

    private static JsonObject toJson(SortedMap<String, SortedSet<String>> map) {
        JsonObject object = new JsonObject();
        for (Map.Entry<String, SortedSet<String>> entry : map.entrySet()) {
            JsonArray array = new JsonArray();
            entry.getValue().forEach(array::add);
            object.add(entry.getKey(), array);
        }
        return object;
    }
}
