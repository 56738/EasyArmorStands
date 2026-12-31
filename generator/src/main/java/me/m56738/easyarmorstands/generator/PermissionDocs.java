package me.m56738.easyarmorstands.generator;

import me.m56738.easyarmorstands.permission.PermissionPacks;
import me.m56738.easyarmorstands.permission.Permissions;
import org.jspecify.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.TreeSet;

final class PermissionDocs {
    private static final String PROPERTY_PREFIX = "easyarmorstands.property.";
    // Not listed individually because the entity types depend on the Minecraft version
    private static final Map<String, String> TYPE_PERMISSIONS = Map.of(
            Permissions.EDIT, "editing",
            Permissions.SPAWN, "spawning",
            Permissions.DESTROY, "destroying");

    private final Map<String, String> permissions = new TreeMap<>();
    private final Map<String, Set<String>> parents = new TreeMap<>();
    private final List<Pack> packs = new ArrayList<>();

    PermissionDocs() {
        PermissionPacks.register((name, description, children) ->
                packs.add(new Pack(name, requireDescription(name, description), children)));

        Permissions.registerStatic(this::add);
        TYPE_PERMISSIONS.forEach((permission, verb) ->
                add(permission + ".<type>", "Allow " + verb + " entities of this type, see below", Set.of(permission)));

        for (Pack pack : packs) {
            for (String child : pack.children()) {
                if (!isKnown(child)) {
                    throw new GeneratorException(pack.name() + " contains an unknown permission: " + child);
                }
                addParent(child, pack.name());
            }
        }
    }

    private void add(String name, @Nullable String description, Set<String> children) {
        permissions.put(name, requireDescription(name, description));
        for (String child : children) {
            addParent(child, name);
        }
    }

    private static String requireDescription(String name, @Nullable String description) {
        if (description == null) {
            throw new GeneratorException("Missing description: " + name);
        }
        return description;
    }

    private void addParent(String child, String parent) {
        parents.computeIfAbsent(child, _ -> new TreeSet<>()).add(parent);
    }

    private boolean isKnown(String name) {
        return permissions.containsKey(name)
                || getEntityType(name) != null
                || packs.stream().anyMatch(pack -> pack.name().equals(name));
    }

    MarkdownTable generateGeneral() {
        return generate(false);
    }

    MarkdownTable generateProperties() {
        return generate(true);
    }

    private MarkdownTable generate(boolean properties) {
        MarkdownTable table = new MarkdownTable("Permission", "Description", "Included in");
        permissions.forEach((name, description) -> {
            if (name.startsWith(PROPERTY_PREFIX) == properties) {
                table.row(MarkdownTable.code(name), description, getParents(name));
            }
        });
        return table;
    }

    MarkdownTable generatePacks() {
        MarkdownTable table = new MarkdownTable("Permission", "Description");
        for (Pack pack : packs) {
            table.row(MarkdownTable.code(pack.name()), pack.description());
        }
        return table;
    }

    MarkdownTable generatePackEntityTypes() {
        Set<String> types = new TreeSet<>();
        for (Pack pack : packs) {
            for (String child : pack.children()) {
                String type = getEntityType(child);
                if (type != null) {
                    types.add(type);
                }
            }
        }

        MarkdownTable table = new MarkdownTable("Entity type", "Edit", "Spawn", "Destroy");
        for (String type : types) {
            table.row(MarkdownTable.code(type),
                    getParents(Permissions.EDIT + "." + type),
                    getParents(Permissions.SPAWN + "." + type),
                    getParents(Permissions.DESTROY + "." + type));
        }
        return table;
    }

    private @Nullable String getEntityType(String name) {
        if (permissions.containsKey(name)) {
            return null;
        }
        for (String permission : TYPE_PERMISSIONS.keySet()) {
            if (name.startsWith(permission + ".")) {
                return name.substring(permission.length() + 1);
            }
        }
        return null;
    }

    private String getParents(String name) {
        return String.join(", ", parents.getOrDefault(name, Set.of()).stream().map(MarkdownTable::code).toList());
    }

    private record Pack(String name, String description, Set<String> children) {
    }
}
