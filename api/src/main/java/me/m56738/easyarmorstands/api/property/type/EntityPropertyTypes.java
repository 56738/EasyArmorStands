package me.m56738.easyarmorstands.api.property.type;

import me.m56738.easyarmorstands.platform.api.inventory.EquipmentSlot;
import me.m56738.easyarmorstands.platform.api.inventory.ItemStack;
import me.m56738.easyarmorstands.platform.api.util.Location;
import me.m56738.easyarmorstands.platform.api.world.World;
import net.kyori.adventure.text.Component;
import org.joml.Vector3dc;

import java.util.Locale;
import java.util.Optional;
import java.util.Set;

import static me.m56738.easyarmorstands.api.EasyArmorStands.key;

@SuppressWarnings("PatternValidation")
public final class EntityPropertyTypes {
    public static final PropertyType<Boolean> AI = PropertyType.of(key("entity/ai"));
    public static final PropertyType<Optional<Component>> CUSTOM_NAME = PropertyType.of(key("entity/custom_name"));
    public static final PropertyType<Boolean> CUSTOM_NAME_VISIBLE = PropertyType.of(key("entity/custom_name/visible"));
    public static final PropertyTypeMap<EquipmentSlot, ItemStack> EQUIPMENT = new EnumPropertyTypeMap<>(EquipmentSlot.class,
            slot -> PropertyType.of(key("entity/equipment/" + slot.name().toLowerCase(Locale.ROOT))));
    public static final PropertyType<Boolean> GLOWING = PropertyType.of(key("entity/glowing"));
    /**
     * Contains {@link #WORLD}, {@link #POSITION}, {@link #YAW} and {@link #PITCH}.
     */
    public static final PropertyType<Location> LOCATION = PropertyType.of(key("entity/location"));
    public static final PropertyType<Float> PITCH = PropertyType.of(key("entity/location/pitch"));
    /**
     * Contains {@link #POSITION_X}, {@link #POSITION_Y} and {@link #POSITION_Z}.
     */
    public static final PropertyType<Vector3dc> POSITION = PropertyType.of(key("entity/location/position"));
    public static final PropertyType<Double> POSITION_X = PropertyType.of(key("entity/location/position/x"));
    public static final PropertyType<Double> POSITION_Y = PropertyType.of(key("entity/location/position/y"));
    public static final PropertyType<Double> POSITION_Z = PropertyType.of(key("entity/location/position/z"));
    public static final PropertyType<Double> SCALE = PropertyType.of(key("entity/scale"));
    public static final PropertyType<Boolean> SILENT = PropertyType.of(key("entity/silent"));
    public static final PropertyType<Set<String>> TAGS = PropertyType.of(key("entity/tags"));
    public static final PropertyType<Boolean> VISIBLE = PropertyType.of(key("entity/visible"));
    public static final PropertyType<World> WORLD = PropertyType.of(key("entity/location/world"));
    public static final PropertyType<Float> YAW = PropertyType.of(key("entity/location/yaw"));

    private EntityPropertyTypes() {
    }
}
