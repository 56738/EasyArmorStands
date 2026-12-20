package me.m56738.easyarmorstands.api.property.type;

import me.m56738.easyarmorstands.platform.api.inventory.EquipmentSlot;
import me.m56738.easyarmorstands.platform.api.inventory.ItemStack;
import me.m56738.easyarmorstands.platform.api.util.Location;
import net.kyori.adventure.text.Component;
import org.jspecify.annotations.NullMarked;

import java.util.Locale;
import java.util.Optional;
import java.util.Set;

import static me.m56738.easyarmorstands.api.EasyArmorStands.key;

@SuppressWarnings("PatternValidation")
@NullMarked
public final class EntityPropertyTypes {
    public static final PropertyType<Boolean> AI = PropertyType.of(key("entity/ai"));
    public static final PropertyType<Optional<Component>> CUSTOM_NAME = PropertyType.of(key("entity/custom_name"));
    public static final PropertyType<Boolean> CUSTOM_NAME_VISIBLE = PropertyType.of(key("entity/custom_name/visible"));
    public static final KeyedPropertyType<EquipmentSlot, ItemStack> EQUIPMENT = new EnumKeyedPropertyType<>(EquipmentSlot.class,
            slot -> PropertyType.of(key("entity/equipment/" + slot.name().toLowerCase(Locale.ROOT))));
    public static final PropertyType<Boolean> GLOWING = PropertyType.of(key("entity/glowing"));
    public static final PropertyType<Location> LOCATION = PropertyType.of(key("entity/location"));
    public static final PropertyType<Double> SCALE = PropertyType.of(key("entity/scale"));
    public static final PropertyType<Boolean> SILENT = PropertyType.of(key("entity/silent"));
    public static final PropertyType<Set<String>> TAGS = PropertyType.of(key("entity/tags"));
    public static final PropertyType<Boolean> VISIBLE = PropertyType.of(key("entity/visible"));

    private EntityPropertyTypes() {
    }
}
