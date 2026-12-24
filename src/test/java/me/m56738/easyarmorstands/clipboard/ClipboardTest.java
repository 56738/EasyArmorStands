package me.m56738.easyarmorstands.clipboard;

import me.m56738.easyarmorstands.api.property.PropertyMap;
import me.m56738.easyarmorstands.permission.PropertyPermissions;
import me.m56738.easyarmorstands.testing.TestEnvironment;
import org.junit.jupiter.api.Test;

import static me.m56738.easyarmorstands.api.property.type.EntityPropertyTypes.GLOWING;
import static me.m56738.easyarmorstands.api.property.type.EntityPropertyTypes.SCALE;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.when;

class ClipboardTest {
    private final TestEnvironment env = new TestEnvironment();

    @Test
    void propertiesWithoutPermissionAreNotAppliedToNewElements() {
        Clipboard clipboard = new Clipboard(env.eas, env.player);
        clipboard.getProperties().put(SCALE, 2.0);
        clipboard.getProperties().put(GLOWING, true);
        when(env.player.hasPermission(PropertyPermissions.SCALE)).thenReturn(false);

        PropertyMap properties = new PropertyMap();
        properties.put(SCALE, 1.0);
        properties.put(GLOWING, false);
        clipboard.applyTo(properties);

        assertEquals(1.0, properties.get(SCALE));
        assertEquals(true, properties.get(GLOWING));
        assertEquals(2.0, clipboard.getProperties().get(SCALE));
    }
}
