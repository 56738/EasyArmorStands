package me.m56738.easyarmorstands.permission;

import me.m56738.easyarmorstands.api.property.type.PropertyType;
import me.m56738.easyarmorstands.api.property.type.PropertyTypeDefinition;
import me.m56738.easyarmorstands.platform.Platform;
import me.m56738.easyarmorstands.platform.entity.PlatformEntityType;
import me.m56738.easyarmorstands.platform.entity.PlatformPlayer;
import me.m56738.easyarmorstands.property.type.PropertyTypeRegistryImpl;
import net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer;
import org.intellij.lang.annotations.MagicConstant;

import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

public class Permissions {
    @Description("Allow aligning entities to the block grid")
    public static final String ALIGN = "easyarmorstands.align";

    @Description("Allow bypassing BentoBox restrictions")
    public static final String BENTOBOX_BYPASS = "easyarmorstands.bentobox.bypass";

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

    @Description("Allow destroying FancyHolograms holograms")
    public static final String FANCYHOLOGRAMS_DESTROY = "easyarmorstands.fancyholograms.destroy";

    @Description("Allow editing FancyHolograms holograms")
    public static final String FANCYHOLOGRAMS_EDIT = "easyarmorstands.fancyholograms.edit";

    @Description("Allow spawning FancyHolograms holograms")
    public static final String FANCYHOLOGRAMS_SPAWN = "easyarmorstands.fancyholograms.spawn";

    @Description("Allow spawning the tool item")
    public static final String GIVE = "easyarmorstands.give";

    @Description("Allow spawning the tool item into the inventory of another player")
    public static final String GIVE_OTHER = "easyarmorstands.give.other";

    @Description("Allow bypassing GriefDefender restrictions")
    public static final String GRIEFDEFENDER_BYPASS = "easyarmorstands.griefdefender.bypass";

    @Description("Allow bypassing GriefPrevention restrictions")
    public static final String GRIEFPREVENTION_BYPASS = "easyarmorstands.griefprevention.bypass";

    @Description("Allow editing groups of entities")
    public static final String GROUP = "easyarmorstands.group";

    @Description("Allow using the help command")
    public static final String HELP = "easyarmorstands.help";

    @Description("Allow showing the history")
    public static final String HISTORY = "easyarmorstands.history";

    @Description("Allow bypassing HuskClaims restrictions")
    public static final String HUSKCLAIMS_BYPASS = "easyarmorstands.huskclaims.bypass";

    @Description("Allow viewing details of the selected entity")
    public static final String INFO = "easyarmorstands.info";

    @Description("Allow bypassing Lands restrictions")
    public static final String LANDS_BYPASS = "easyarmorstands.lands.bypass";

    @Description("Allow opening the menu")
    public static final String OPEN = "easyarmorstands.open";

    @Description("Allow teleporting entities")
    public static final String POSITION = "easyarmorstands.position";

    @Description("Allow bypassing PlotSquared restrictions")
    public static final String PLOTSQUARED_BYPASS = "easyarmorstands.plotsquared.bypass";

    @Description("Allow redoing changes")
    public static final String REDO = "easyarmorstands.redo";

    @Description("Allow registering entities into EasyArmorStands")
    public static final String REGISTER = "easyarmorstands.register";

    @Description("Allow reloading the configuration")
    public static final String RELOAD = "easyarmorstands.reload";

    @Description("Allow bypassing Residence restrictions")
    public static final String RESIDENCE_BYPASS = "easyarmorstands.residence.bypass";

    @Description("Allow configuring the snapping increment")
    public static final String SNAP = "easyarmorstands.snap";

    @Description("Allow selecting matching entities using a selector")
    public static final String SELECT = "easyarmorstands.select";

    @Description("Allow selecting entities with a certain tag")
    public static final String SELECT_TAG = "easyarmorstands.select.tag";

    @Description("Allow spawning entities")
    public static final String SPAWN = "easyarmorstands.spawn";

    @Description("Allow bypassing Towny restrictions")
    public static final String TOWNY_BYPASS = "easyarmorstands.towny.bypass";

    @Description("Allow using the TrainCarts resource pack model browser")
    public static final String TRAINCARTS_MODEL = "easyarmorstands.traincarts.model";

    @Description("Allow undoing changes")
    public static final String UNDO = "easyarmorstands.undo";

    @Description("Be notified when a new version of EasyArmorStands is available")
    public static final String UPDATE_NOTIFY = "easyarmorstands.update.notify";

    @Description("Allow viewing the plugin version")
    public static final String VERSION = "easyarmorstands.version";

    @Description("Allow bypassing WorldGuard restrictions")
    public static final String WORLDGUARD_BYPASS = "easyarmorstands.worldguard.bypass";

    @Description("Allow using the editor")
    @Child(GROUP)
    @Child(HELP)
    @Child(HISTORY)
    @Child(INFO)
    @Child(OPEN)
    @Child(VERSION)
    public static final String EDIT = "easyarmorstands.edit";

    private Permissions() {
    }

    public static void registerAll(Platform platform, PropertyTypeRegistryImpl propertyTypeRegistry, PermissionRegistrar registrar) {
        try {
            for (Field field : Permissions.class.getDeclaredFields()) {
                int modifiers = field.getModifiers();
                if (Modifier.isPublic(modifiers) && Modifier.isStatic(modifiers) && Modifier.isFinal(modifiers)) {
                    register(field, registrar);
                }
            }
        } catch (ReflectiveOperationException e) {
            throw new RuntimeException(e);
        }

        for (PlatformEntityType entityType : platform.getEntityTypes()) {
            register(entityType, SPAWN, "spawning", registrar);
            register(entityType, DESTROY, "destroying", registrar);
            register(entityType, EDIT, "editing", registrar);
        }

        for (PropertyType<?> type : propertyTypeRegistry.getTypes()) {
            PropertyTypeDefinition<?> definition = propertyTypeRegistry.getDefinition(type);
            String permission = definition.getPermission();
            if (permission != null) {
                registrar.registerPermission(permission, "Allow editing " + PlainTextComponentSerializer.plainText().serialize(definition.getName()), Map.of());
            }
        }
    }

    public static String entityType(
            @MagicConstant(valuesFromClass = Permissions.class) String prefix,
            PlatformEntityType type) {
        return prefix + "." + type.key().value().toLowerCase(Locale.ROOT).replace("_", "");
    }

    private static void register(PlatformEntityType type, String owner, String verb, PermissionRegistrar registrar) {
        String name = entityType(owner, type);
        Map<String, Boolean> children = new HashMap<>(1);
        children.put(owner, true);
        registrar.registerPermission(
                name,
                "Allow " + verb + " entities of type " + type,
                children);
    }

    private static void register(Field field, PermissionRegistrar registrar) throws ReflectiveOperationException {
        String name = (String) field.get(null);

        Description descriptionAnnotation = field.getDeclaredAnnotation(Description.class);
        String description = descriptionAnnotation != null ? descriptionAnnotation.value() : null;

        Children childrenAnnotation = field.getDeclaredAnnotation(Children.class);
        Map<String, Boolean> children = new HashMap<>();
        if (childrenAnnotation != null) {
            for (Child child : childrenAnnotation.value()) {
                children.put(child.value(), true);
            }
        }

        registrar.registerPermission(name, description, children);
    }

    public static boolean canChange(PlatformPlayer player, PropertyTypeDefinition<?> definition) {
        String permission = definition.getPermission();
        return permission == null || player.hasPermission(permission);
    }

    public static boolean canCopy(PlatformPlayer player, PropertyTypeDefinition<?> definition) {
        return definition.isCopyable() && (!definition.isCopyCreativeOnly() || player.isCreativeMode());
    }
}
