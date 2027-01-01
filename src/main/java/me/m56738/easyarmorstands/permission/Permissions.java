package me.m56738.easyarmorstands.permission;

import me.m56738.easyarmorstands.addon.api.Description;
import me.m56738.easyarmorstands.api.ArmorStandPart;
import me.m56738.easyarmorstands.api.SkinPart;
import me.m56738.easyarmorstands.api.property.type.PropertyTypeDefinition;
import me.m56738.easyarmorstands.platform.Platform;
import me.m56738.easyarmorstands.platform.api.inventory.EquipmentSlot;
import me.m56738.easyarmorstands.platform.entity.PlatformEntityType;
import me.m56738.easyarmorstands.platform.entity.PlatformPlayer;
import org.intellij.lang.annotations.MagicConstant;

import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.HashSet;
import java.util.Locale;
import java.util.Set;

public class Permissions {
    @Description("Allow aligning entities to the block grid")
    public static final String ALIGN = "easyarmorstands.align";

    @Description("Allow copying properties")
    public static final String CLIPBOARD = "easyarmorstands.clipboard";

    @Description("Allow cloning entities")
    public static final String CLONE = "easyarmorstands.clone";

    @Description("Allow using the color picker")
    public static final String COLOR = "easyarmorstands.color";

    @Description("Allow converting armor stands to item displays")
    public static final String CONVERT = "easyarmorstands.convert";

    @Description("Allow copying entities as items (armor stands or spawn eggs)")
    public static final String COPY_ENTITY = "easyarmorstands.copy.entity";

    @Description("Allow viewing troubleshooting information")
    public static final String DEBUG = "easyarmorstands.debug";

    @Description("Allow destroying entities")
    public static final String DESTROY = "easyarmorstands.destroy";

    @Description("Allow selecting and editing multiple entities at once")
    public static final String EDIT_MULTIPLE = "easyarmorstands.edit.multiple";

    @Description("Allow spawning the tool item")
    public static final String GIVE = "easyarmorstands.give";

    @Description("Allow spawning the tool item into the inventory of another player")
    public static final String GIVE_OTHER = "easyarmorstands.give.other";

    @Description("Allow using the help command")
    public static final String HELP = "easyarmorstands.help";

    @Description("Allow showing the history")
    public static final String HISTORY = "easyarmorstands.history";

    @Description("Allow viewing details of the selected entity")
    public static final String INFO = "easyarmorstands.info";

    @Description("Allow opening the menu")
    public static final String OPEN = "easyarmorstands.open";

    @Description("Allow teleporting entities")
    public static final String POSITION = "easyarmorstands.position";

    @Description("Allow redoing changes")
    public static final String REDO = "easyarmorstands.redo";

    @Description("Allow registering entities into EasyArmorStands")
    public static final String REGISTER = "easyarmorstands.register";

    @Description("Allow reloading the configuration")
    public static final String RELOAD = "easyarmorstands.reload";

    @Description("Allow configuring the snapping increment")
    public static final String SNAP = "easyarmorstands.snap";

    @Description("Allow selecting matching entities using a selector")
    public static final String SELECT = "easyarmorstands.select";

    @Description("Allow selecting entities with a certain tag")
    public static final String SELECT_TAG = "easyarmorstands.select.tag";

    @Description("Allow spawning entities")
    public static final String SPAWN = "easyarmorstands.spawn";

    @Description("Allow undoing changes")
    public static final String UNDO = "easyarmorstands.undo";

    @Description("Be notified when a new version of EasyArmorStands is available")
    public static final String UPDATE_NOTIFY = "easyarmorstands.update.notify";

    @Description("Allow viewing the plugin version")
    public static final String VERSION = "easyarmorstands.version";

    @Description("Allow using the editor")
    @Child(EDIT_MULTIPLE)
    @Child(HELP)
    @Child(HISTORY)
    @Child(INFO)
    @Child(OPEN)
    @Child(VERSION)
    public static final String EDIT = "easyarmorstands.edit";

    private Permissions() {
    }

    public static void registerAll(Platform platform, PermissionRegistrar registrar) {
        registerStatic(registrar);
        PermissionPacks.register(registrar);

        for (PlatformEntityType entityType : platform.getEntityTypes()) {
            register(entityType, SPAWN, "spawning", registrar);
            register(entityType, DESTROY, "destroying", registrar);
            register(entityType, EDIT, "editing", registrar);
        }
    }

    /**
     * Registers all permissions which don't depend on the entity types of the platform, except for the packs.
     */
    public static void registerStatic(PermissionRegistrar registrar) {
        registerFields(Permissions.class, registrar);
        registerFields(PropertyPermissions.class, registrar);

        for (EquipmentSlot slot : EquipmentSlot.values()) {
            registrar.registerPermission(PropertyPermissions.equipment(slot), "Allow editing the " + describe(slot) + " equipment of entities", Set.of());
        }
        for (ArmorStandPart part : ArmorStandPart.values()) {
            registrar.registerPermission(PropertyPermissions.armorStandPose(part), "Allow editing the " + describe(part) + " pose of armor stands", Set.of());
        }
        for (SkinPart part : SkinPart.values()) {
            registrar.registerPermission(PropertyPermissions.mannequinPartVisible(part), "Allow editing the " + describe(part) + " visibility of mannequins", Set.of());
        }
    }

    private static String describe(Enum<?> value) {
        return value.name().toLowerCase(Locale.ROOT).replace('_', ' ');
    }

    public static String entityType(
            @MagicConstant(valuesFromClass = Permissions.class) String prefix,
            PlatformEntityType type) {
        return prefix + "." + type.key().value().toLowerCase(Locale.ROOT).replace("_", "");
    }

    private static void register(
            PlatformEntityType type,
            @MagicConstant(valuesFromClass = Permissions.class) String owner,
            String verb,
            PermissionRegistrar registrar) {
        String name = entityType(owner, type);
        registrar.registerPermission(
                name,
                "Allow " + verb + " entities of type " + type,
                Set.of(owner));
    }

    public static void registerFields(Class<?> type, PermissionRegistrar registrar) {
        try {
            for (Field field : type.getDeclaredFields()) {
                int modifiers = field.getModifiers();
                if (Modifier.isPublic(modifiers) && Modifier.isStatic(modifiers) && Modifier.isFinal(modifiers)) {
                    register(field, registrar);
                }
            }
        } catch (ReflectiveOperationException e) {
            throw new RuntimeException(e);
        }
    }

    private static void register(Field field, PermissionRegistrar registrar) throws ReflectiveOperationException {
        String name = (String) field.get(null);

        Description descriptionAnnotation = field.getDeclaredAnnotation(Description.class);
        String description = descriptionAnnotation != null ? descriptionAnnotation.value() : null;

        Set<String> children = new HashSet<>();
        for (Child child : field.getDeclaredAnnotationsByType(Child.class)) {
            children.add(child.value());
        }

        registrar.registerPermission(name, description, children);
    }

    public static boolean canCopy(PlatformPlayer player, PropertyTypeDefinition<?> definition) {
        return definition.isCopyable() && (!definition.isCopyCreativeOnly() || player.isCreativeMode());
    }
}
