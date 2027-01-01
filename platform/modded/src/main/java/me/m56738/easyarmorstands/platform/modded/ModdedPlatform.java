package me.m56738.easyarmorstands.platform.modded;

import me.m56738.easyarmorstands.platform.Platform;
import me.m56738.easyarmorstands.platform.api.entity.Pose;
import me.m56738.easyarmorstands.platform.dialog.DialogResponseView;
import me.m56738.easyarmorstands.platform.entity.PlatformEntity;
import me.m56738.easyarmorstands.platform.entity.PlatformEntityType;
import me.m56738.easyarmorstands.platform.event.EventBus;
import me.m56738.easyarmorstands.platform.event.EventBusImpl;
import me.m56738.easyarmorstands.platform.inventory.PlatformItemType;
import me.m56738.easyarmorstands.platform.modded.dialog.ModdedDialogFactory;
import me.m56738.easyarmorstands.platform.modded.dialog.ModdedDialogResponseView;
import me.m56738.easyarmorstands.platform.modded.entity.ModdedEntity;
import me.m56738.easyarmorstands.platform.modded.entity.ModdedEntityType;
import me.m56738.easyarmorstands.platform.modded.entity.ModdedPose;
import me.m56738.easyarmorstands.platform.modded.inventory.ModdedInventoryFactory;
import me.m56738.easyarmorstands.platform.modded.inventory.ModdedItemType;
import me.m56738.easyarmorstands.platform.modded.scheduler.ModdedScheduler;
import me.m56738.easyarmorstands.platform.modded.world.ModdedWorld;
import me.m56738.easyarmorstands.platform.scheduler.Scheduler;
import me.m56738.easyarmorstands.platform.util.MappedCollection;
import me.m56738.easyarmorstands.platform.util.MappedIterable;
import me.m56738.easyarmorstands.platform.world.PlatformWorld;
import net.kyori.adventure.key.Key;
import net.kyori.adventure.platform.modcommon.MinecraftAudiences;
import net.kyori.adventure.platform.modcommon.MinecraftServerAudiences;
import net.kyori.adventure.text.event.ClickCallback;
import net.kyori.adventure.text.logger.slf4j.ComponentLogger;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.attributes.RangedAttribute;
import net.minecraft.world.entity.decoration.Mannequin;
import org.jspecify.annotations.Nullable;

import java.util.Collection;
import java.util.NoSuchElementException;
import java.util.Objects;
import java.util.UUID;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import java.util.function.Consumer;
import java.util.function.Predicate;

public abstract class ModdedPlatform implements Platform {
    private @Nullable MinecraftServer server;
    private @Nullable MinecraftServerAudiences adventure;
    private final ComponentLogger logger;
    private final ModdedScheduler scheduler;
    private final EventBus eventBus = new EventBusImpl();
    private final ModdedClickActionRegistry clickActionRegistry = new ModdedClickActionRegistry();
    private final ModdedDialogFactory dialogFactory = new ModdedDialogFactory(this);
    private final ModdedInventoryFactory inventoryFactory = new ModdedInventoryFactory(this);

    private static final ScheduledExecutorService SCHEDULER = Executors.newSingleThreadScheduledExecutor(
            r -> {
                Thread thread = new Thread(r);
                thread.setName("easyarmorstands-platform-modded-scheduler");
                thread.setDaemon(true);
                return thread;
            }
    );

    protected ModdedPlatform(ComponentLogger logger) {
        this.logger = logger;
        this.scheduler = new ModdedScheduler();

        SCHEDULER.scheduleAtFixedRate(clickActionRegistry::clean, 0, 10, TimeUnit.SECONDS);
    }

    public void initialize(MinecraftServer server) {
        this.server = server;
        this.adventure = MinecraftServerAudiences.of(server);
    }

    public void update() {
        scheduler.execute();
    }

    private void throwNotInitialized() {
        throw new IllegalStateException("Not initialized");
    }

    public MinecraftServer getServer() {
        if (server == null) {
            throwNotInitialized();
        }
        return server;
    }

    public RegistryAccess getRegistryAccess() {
        return getServer().registryAccess();
    }

    public MinecraftServerAudiences getAdventure() {
        if (adventure == null) {
            throwNotInitialized();
        }
        return adventure;
    }

    public net.minecraft.network.chat.Component toNative(net.kyori.adventure.text.Component component) {
        return getAdventure().asNative(component);
    }

    public ComponentLogger getLogger() {
        return logger;
    }

    @Override
    public String getGameVersion() {
        return getServer().getServerVersion();
    }

    @Override
    public EventBus getEventBus() {
        return eventBus;
    }

    @Override
    public Scheduler getScheduler() {
        return scheduler;
    }

    @Override
    public PlatformEntityType getEntityType(Key key) {
        return getRegistryAccess().get(ResourceKey.create(Registries.ENTITY_TYPE, MinecraftAudiences.asNative(key)))
                .map(r -> ModdedEntityType.fromNative(this, r.value()))
                .orElseThrow(NoSuchElementException::new);
    }

    @Override
    public Iterable<PlatformEntityType> getEntityTypes() {
        return new MappedIterable<>(getRegistryAccess().lookupOrThrow(Registries.ENTITY_TYPE), t -> ModdedEntityType.fromNative(this, t));
    }

    @Override
    public PlatformItemType getItemType(Key key) {
        return getRegistryAccess().get(ResourceKey.create(Registries.ITEM, MinecraftAudiences.asNative(key)))
                .map(r -> ModdedItemType.fromNative(this, r.value()))
                .orElseThrow(NoSuchElementException::new);
    }

    @Override
    public @Nullable PlatformWorld getWorld(Key key) {
        ServerLevel level = getServer().getLevel(ResourceKey.create(Registries.DIMENSION, MinecraftAudiences.asNative(key)));
        if (level == null) {
            return null;
        }
        return ModdedWorld.fromNative(this, level);
    }

    @Override
    public @Nullable PlatformEntity getEntity(UUID uniqueId) {
        for (ServerLevel level : getServer().getAllLevels()) {
            net.minecraft.world.entity.Entity entity = level.getEntity(uniqueId);
            if (entity != null) {
                return ModdedEntity.fromNative(this, entity);
            }
        }
        return null;
    }

    @Override
    public Collection<Pose> getValidMannequinPoses() {
        return new MappedCollection<>(Mannequin.VALID_POSES, p -> ModdedPose.fromNative(this, p));
    }

    @Override
    public double getMinEntityScale() {
        if (Attributes.SCALE.value() instanceof RangedAttribute ranged) {
            return ranged.getMinValue();
        }
        return Platform.super.getMinEntityScale();
    }

    @Override
    public double getMaxEntityScale() {
        if (Attributes.SCALE.value() instanceof RangedAttribute ranged) {
            return ranged.getMaxValue();
        }
        return Platform.super.getMaxEntityScale();
    }

    @Override
    public ModdedDialogFactory getDialogFactory() {
        return dialogFactory;
    }

    @Override
    public ModdedInventoryFactory getInventoryFactory() {
        return inventoryFactory;
    }

    public Identifier registerCustomClickAction(Consumer<DialogResponseView> action, ClickCallback.Options options) {
        return clickActionRegistry.registerClickAction(action, options);
    }

    public boolean dispatchCustomClick(Identifier id, @Nullable Tag payload) {
        Consumer<DialogResponseView> consumer = clickActionRegistry.resolve(id);
        if (consumer == null) {
            return false;
        }
        Tag tag = Objects.requireNonNullElseGet(payload, CompoundTag::new);
        ModdedDialogResponseView view = ModdedDialogResponseView.fromNative(this, tag);
        consumer.accept(view);
        return true;
    }

    public abstract boolean hasPermission(ServerPlayer player, String permission);

    public abstract boolean hasPermission(CommandSourceStack stack, String permission);

    /**
     * Creates a requirement for at least one of the permissions.
     *
     * @param restricted Whether the client asks for confirmation if a click event runs the command.
     */
    public abstract Predicate<CommandSourceStack> createPermissionRequirement(Collection<String> permissions, boolean restricted);
}
