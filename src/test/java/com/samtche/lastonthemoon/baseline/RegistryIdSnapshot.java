package com.samtche.lastonthemoon.baseline;

import com.samtche.lastonthemoon.LunaDesolate;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.SortedMap;
import java.util.SortedSet;
import java.util.TreeMap;
import java.util.TreeSet;
import java.util.stream.Stream;

/**
 * Collects every ID the mod owns that saved worlds or other packs can depend on:
 * entries of the built-in registries (blocks, items, entities, menus, attachments...) and
 * datapack registry entries shipped as JSON (worldgen, dimension types, biome modifiers...).
 */
final class RegistryIdSnapshot {
    /** Datapack registry folders under {@code data/lastonthemoon/} whose file names are IDs. */
    private static final List<String> DATAPACK_REGISTRY_DIRS = List.of(
            "damage_type",
            "dimension_type",
            "neoforge/biome_modifier",
            "worldgen/biome",
            "worldgen/configured_carver",
            "worldgen/configured_feature",
            "worldgen/density_function",
            "worldgen/noise",
            "worldgen/noise_settings",
            "worldgen/placed_feature",
            "worldgen/structure",
            "worldgen/structure_set",
            "worldgen/template_pool",
            "worldgen/world_preset"
    );

    private RegistryIdSnapshot() {
    }

    /** Registry name (e.g. {@code minecraft:block}) to the paths of the mod's entries. */
    static SortedMap<String, SortedSet<String>> builtInRegistries() {
        SortedMap<String, SortedSet<String>> out = new TreeMap<>();
        for (Registry<?> registry : BuiltInRegistries.REGISTRY) {
            SortedSet<String> ids = new TreeSet<>();
            for (ResourceLocation id : registry.keySet()) {
                if (LunaDesolate.MODID.equals(id.getNamespace())) {
                    ids.add(id.getPath());
                }
            }
            if (!ids.isEmpty()) {
                out.put(registry.key().location().toString(), ids);
            }
        }
        return out;
    }

    /**
     * Whether {@code lastonthemoon:<path>} still loads in the given built-in registry through an alias
     * ({@code DeferredRegister#addAlias}), so saved worlds that use the old ID keep working.
     */
    static boolean resolvesThroughAlias(String registryName, String path) {
        Registry<?> registry = BuiltInRegistries.REGISTRY.get(ResourceLocation.parse(registryName));
        if (registry == null) {
            return false;
        }
        ResourceLocation resolved = registry.resolve(ResourceLocation.fromNamespaceAndPath(LunaDesolate.MODID, path));
        return !resolved.getPath().equals(path) && registry.containsKey(resolved);
    }

    /** Folder (e.g. {@code worldgen/biome}) to the IDs of the JSON files found in the given resource roots. */
    static SortedMap<String, SortedSet<String>> datapackRegistries(List<Path> resourceRoots) {
        SortedMap<String, SortedSet<String>> out = new TreeMap<>();
        for (String dir : DATAPACK_REGISTRY_DIRS) {
            SortedSet<String> ids = new TreeSet<>();
            for (Path root : resourceRoots) {
                Path base = root.resolve("data").resolve(LunaDesolate.MODID).resolve(dir);
                if (!Files.isDirectory(base)) {
                    continue;
                }
                try (Stream<Path> files = Files.walk(base)) {
                    files.filter(p -> p.getFileName().toString().endsWith(".json"))
                            .map(p -> base.relativize(p).toString().replace('\\', '/'))
                            .map(p -> p.substring(0, p.length() - ".json".length()))
                            .forEach(ids::add);
                } catch (IOException e) {
                    throw new UncheckedIOException("Could not list " + base, e);
                }
            }
            if (!ids.isEmpty()) {
                out.put(dir, ids);
            }
        }
        return out;
    }
}
