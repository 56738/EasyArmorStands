package me.m56738.easyarmorstands.modded;

import me.m56738.easyarmorstands.EasyArmorStandsCommon;
import me.m56738.easyarmorstands.api.property.Property;
import me.m56738.easyarmorstands.color.ColorPicker;
import me.m56738.easyarmorstands.menu.Menu;
import me.m56738.easyarmorstands.message.TranslationManager;
import me.m56738.easyarmorstands.modded.api.EasyArmorStandsModded;
import me.m56738.easyarmorstands.modded.color.ModdedColorPickerContext;
import me.m56738.easyarmorstands.modded.particle.ModdedParticleProviderFactory;
import me.m56738.easyarmorstands.modded.session.ModdedSessionToolProvider;
import me.m56738.easyarmorstands.particle.ParticleProviderFactory;
import me.m56738.easyarmorstands.platform.api.inventory.ItemStack;
import me.m56738.easyarmorstands.platform.entity.PlatformEntity;
import me.m56738.easyarmorstands.platform.entity.PlatformPlayer;
import me.m56738.easyarmorstands.platform.inventory.PlatformItemStack;
import me.m56738.easyarmorstands.platform.modded.ModdedNativeAdapterImpl;
import me.m56738.easyarmorstands.platform.modded.ModdedPlatform;
import me.m56738.easyarmorstands.platform.modded.api.ModdedNativeAdapter;
import me.m56738.easyarmorstands.platform.modded.entity.ModdedEntity;
import me.m56738.easyarmorstands.platform.modded.entity.ModdedEntitySnapshot;
import me.m56738.easyarmorstands.platform.modded.inventory.ModdedItemStack;
import me.m56738.easyarmorstands.platform.reference.Holder;
import me.m56738.easyarmorstands.platform.reference.Reference;
import me.m56738.easyarmorstands.session.SessionToolProvider;
import me.m56738.gizmo.modded.api.ModdedServerGizmos;
import net.kyori.adventure.text.logger.slf4j.ComponentLogger;
import net.minecraft.core.component.DataComponentGetter;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.util.ProblemReporter;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.component.TypedEntityData;
import net.minecraft.world.level.storage.TagValueOutput;

public abstract class EasyArmorStandsModdedImpl extends EasyArmorStandsCommon implements EasyArmorStandsModded {
    public static final ComponentLogger LOGGER = ComponentLogger.logger("EasyArmorStands");

    private final ModdedPlatform platform;
    private final ModdedNativeAdapter adapter;
    private final ClassLoader classLoader;
    private final ModdedServerGizmos gizmos;
    private final Holder<ParticleProviderFactory> particleProviderFactory;
    private final ModdedSessionToolProvider sessionToolProvider;

    public EasyArmorStandsModdedImpl(TranslationManager translationManager, ModdedPlatform platform, ModdedServerGizmos gizmos, ClassLoader classLoader) {
        super(translationManager, platform);
        this.platform = platform;
        this.adapter = new ModdedNativeAdapterImpl(platform);
        this.classLoader = classLoader;
        this.gizmos = gizmos;
        this.particleProviderFactory = Holder.of(new ModdedParticleProviderFactory(gizmos));
        this.sessionToolProvider = new ModdedSessionToolProvider(this);
    }

    @Override
    public void update() {
        platform.update();
        super.update();
    }

    public ModdedPlatform platform() {
        return platform;
    }

    @Override
    public ModdedNativeAdapter adapter() {
        return adapter;
    }

    @Override
    public Reference<ParticleProviderFactory> particleProviderFactory() {
        return particleProviderFactory;
    }

    @Override
    public SessionToolProvider sessionToolProvider() {
        return sessionToolProvider;
    }

    @Override
    public ComponentLogger getLogger() {
        return LOGGER;
    }

    @Override
    public ClassLoader getClassLoader() {
        return classLoader;
    }

    @Override
    public Menu createColorPicker(PlatformPlayer player, Property<ItemStack> property) {
        return ColorPicker.create(this, player, new ModdedColorPickerContext(platform, property, description -> historyManager().commit(player, description)));
    }

    @Override
    public boolean isColorPickerSupported(ItemStack item) {
        return ModdedColorPickerContext.isSupported(item);
    }

    @Override
    public PlatformItemStack createEntitySpawnEgg(PlatformEntity entity) {
        net.minecraft.world.entity.Entity nativeEntity = ModdedEntity.toNative(entity);
        net.minecraft.world.item.ItemStack item = nativeEntity.getPickResult();
        if (item == null) {
            return ModdedItemStack.empty(platform);
        }
        item = item.copy();
        CompoundTag tag;
        try (ProblemReporter.ScopedCollector reporter = new ProblemReporter.ScopedCollector(nativeEntity.problemPath(), LOGGER)) {
            TagValueOutput output = TagValueOutput.createWithContext(reporter, nativeEntity.registryAccess());
            nativeEntity.saveAsPassenger(output);
            tag = output.buildResult();
        }
        ModdedEntitySnapshot.filterTag(tag);
        TypedEntityData<EntityType<?>> data = TypedEntityData.of(nativeEntity.getType(), tag);
        item.set(DataComponents.ENTITY_DATA, data);
        return ModdedItemStack.fromNative(platform, item);
    }

    @Override
    public void onDisable() {
        super.onDisable();
        gizmos.close();
    }

    public boolean isTool(DataComponentGetter item) {
        return sessionToolProvider.isTool(item);
    }
}
