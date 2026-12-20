package me.m56738.easyarmorstands.paper.command.element.display;

import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import io.papermc.paper.command.brigadier.CommandSourceStack;
import me.m56738.easyarmorstands.api.ArmorStandPart;
import me.m56738.easyarmorstands.api.ArmorStandSize;
import me.m56738.easyarmorstands.api.editor.Session;
import me.m56738.easyarmorstands.api.editor.layer.ElementSelectionLayer;
import me.m56738.easyarmorstands.api.element.EditableElement;
import me.m56738.easyarmorstands.api.element.Element;
import me.m56738.easyarmorstands.api.element.ElementType;
import me.m56738.easyarmorstands.api.element.ElementTypeRegistry;
import me.m56738.easyarmorstands.api.element.SelectableElement;
import me.m56738.easyarmorstands.api.property.PropertyMap;
import me.m56738.easyarmorstands.api.property.type.DisplayPropertyTypes;
import me.m56738.easyarmorstands.api.property.type.EntityPropertyTypes;
import me.m56738.easyarmorstands.api.property.type.ItemDisplayPropertyTypes;
import me.m56738.easyarmorstands.command.CommandDefinition;
import me.m56738.easyarmorstands.command.selection.ElementSelection;
import me.m56738.easyarmorstands.command.selection.SelectionResolver;
import me.m56738.easyarmorstands.element.ArmorStandElement;
import me.m56738.easyarmorstands.element.ElementAccessChecker;
import me.m56738.easyarmorstands.group.Group;
import me.m56738.easyarmorstands.group.layer.GroupRootLayer;
import me.m56738.easyarmorstands.history.HistoryManager;
import me.m56738.easyarmorstands.history.action.Action;
import me.m56738.easyarmorstands.history.action.ActionFactory;
import me.m56738.easyarmorstands.message.Message;
import me.m56738.easyarmorstands.permission.Permissions;
import me.m56738.easyarmorstands.platform.api.util.Rotations;
import me.m56738.easyarmorstands.platform.command.CommandAdapter;
import me.m56738.easyarmorstands.platform.command.CommandSource;
import me.m56738.easyarmorstands.platform.entity.PlatformPlayer;
import me.m56738.easyarmorstands.platform.paper.PaperAdapter;
import me.m56738.easyarmorstands.platform.paper.entity.PaperArmorStand;
import me.m56738.easyarmorstands.platform.paper.inventory.PaperItemStack;
import me.m56738.easyarmorstands.platform.reference.Reference;
import me.m56738.easyarmorstands.property.PropertyMapImpl;
import me.m56738.easyarmorstands.property.armorstand.ArmorStandPoseAccessor;
import me.m56738.easyarmorstands.registry.EntityTypeKeys;
import me.m56738.easyarmorstands.util.ArmorStandPartInfo;
import me.m56738.easyarmorstands.util.Util;
import net.kyori.adventure.text.Component;
import org.bukkit.Location;
import org.bukkit.entity.ArmorStand;
import org.bukkit.entity.ItemDisplay;
import org.bukkit.inventory.EntityEquipment;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.SkullMeta;
import org.joml.Math;
import org.joml.Matrix4d;
import org.joml.Matrix4dc;
import org.joml.Quaternionf;
import org.joml.Vector3d;
import org.joml.Vector3f;
import org.jspecify.annotations.NullMarked;
import org.jspecify.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

@NullMarked
public class ConvertCommand implements CommandDefinition<CommandSourceStack> {
    private final CommandAdapter<CommandSourceStack> adapter;
    private final SelectionResolver<CommandSourceStack> selectionResolver;
    private final Reference<ElementAccessChecker> accessChecker;
    private final Reference<HistoryManager> historyManager;
    private final Reference<ActionFactory> actionFactory;
    private final Reference<ElementTypeRegistry> elementTypeRegistry;

    public ConvertCommand(CommandAdapter<CommandSourceStack> adapter, SelectionResolver<CommandSourceStack> selectionResolver, Reference<ElementAccessChecker> accessChecker, Reference<HistoryManager> historyManager, Reference<ActionFactory> actionFactory, Reference<ElementTypeRegistry> elementTypeRegistry) {
        this.adapter = adapter;
        this.selectionResolver = selectionResolver;
        this.accessChecker = accessChecker;
        this.historyManager = historyManager;
        this.actionFactory = actionFactory;
        this.elementTypeRegistry = elementTypeRegistry;
    }

    @Override
    public LiteralArgumentBuilder<CommandSourceStack> create() {
        return adapter.literal("convert")
                .requires(adapter.permission(Permissions.CONVERT))
                .executes(this::run);
    }

    @Override
    public Component description() {
        return Component.translatable("easyarmorstands.command.description.convert");
    }

    private int run(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
        CommandSource source = adapter.getSource(context);
        PlatformPlayer player = adapter.requireExecutorPlayer(source);
        Session session = selectionResolver.session(source);
        ElementSelection selection = selectionResolver.selection(source);
        ElementAccessChecker accessChecker = adapter.require(this.accessChecker);
        ActionFactory actionFactory = adapter.require(this.actionFactory);
        ElementType itemDisplayType = adapter.require(elementTypeRegistry).get(EntityTypeKeys.ITEM_DISPLAY);

        List<Element> createdElements = new ArrayList<>();
        List<Action> allActions = new ArrayList<>();
        boolean foundArmorStand = false;
        int count = 0;
        for (Element element : selection.elements()) {
            if (!(element instanceof ArmorStandElement armorStandElement)) {
                continue;
            }
            foundArmorStand = true;
            ArmorStand entity = PaperArmorStand.toNative(armorStandElement.getEntity());
            EntityEquipment equipment = entity.getEquipment();

            Matrix4d headMatrix = new Matrix4d();
            Matrix4d rightMatrix = new Matrix4d();
            Matrix4d leftMatrix = new Matrix4d();

            if (entity.isSmall()) {
                headMatrix.scale(0.7);
                rightMatrix.scale(0.5);
                leftMatrix.scale(0.5);
            }

            if (isSkull(equipment.getHelmet())) {
                headMatrix.scale(1.1875);
                headMatrix.translate(0, 0.5, 0);
                headMatrix.rotateY(org.joml.Math.PI);
            } else {
                headMatrix.translate(0, 0.25, 0);
                headMatrix.scale(0.625);
            }

            rightMatrix.translate(-0.0625, -0.625, 0.125);
            rightMatrix.rotateX(org.joml.Math.PI / 2);

            leftMatrix.translate(0.0625, -0.625, 0.125);
            leftMatrix.rotateX(org.joml.Math.PI / 2);

            List<Action> actions = new ArrayList<>();
            convert(actionFactory, accessChecker, player, entity, equipment.getHelmet(), ArmorStandPart.HEAD, ItemDisplay.ItemDisplayTransform.HEAD, headMatrix, actions, createdElements, itemDisplayType);
            convert(actionFactory, accessChecker, player, entity, equipment.getItemInMainHand(), ArmorStandPart.RIGHT_ARM, ItemDisplay.ItemDisplayTransform.THIRDPERSON_RIGHTHAND, rightMatrix, actions, createdElements, itemDisplayType);
            convert(actionFactory, accessChecker, player, entity, equipment.getItemInOffHand(), ArmorStandPart.LEFT_ARM, ItemDisplay.ItemDisplayTransform.THIRDPERSON_LEFTHAND, leftMatrix, actions, createdElements, itemDisplayType);
            if (!actions.isEmpty()) {
                actions.add(actionFactory.destroy(element));
                entity.remove();
                count++;
            }
            allActions.addAll(actions);
        }

        adapter.require(historyManager).getHistory(player).push(allActions, Message.component("easyarmorstands.history.converted-armor-stand"));

        if (!foundArmorStand) {
            // None of the elements are armor stands
            source.sendMessage(Message.error("easyarmorstands.error.convert-unsupported"));
        } else if (count == 0) {
            // Nothing happened
            source.sendMessage(Message.error("easyarmorstands.error.cannot-convert"));
        } else if (count == 1) {
            source.sendMessage(Message.success("easyarmorstands.success.armor-stand-converted"));
        } else {
            source.sendMessage(Message.success("easyarmorstands.success.armor-stand-converted.multiple", Component.text(count)));
        }

        GroupRootLayer groupRootLayer = session.findLayer(GroupRootLayer.class);
        if (groupRootLayer != null) {
            // Add created entities to the selected group
            Group group = groupRootLayer.getGroup();
            session.returnToLayer(groupRootLayer);
            for (Element element : createdElements) {
                if (element instanceof EditableElement editableElement) {
                    if (accessChecker.canEdit(player, editableElement)) {
                        group.addMember(editableElement);
                    }
                }
            }
        } else {
            // Select the created elements
            ElementSelectionLayer selectionLayer = session.findLayer(ElementSelectionLayer.class);
            if (selectionLayer != null) {
                selectionLayer.selectElements(createdElements.stream()
                        .filter(element -> element instanceof SelectableElement)
                        .map(element -> (SelectableElement) element)
                        .toList());
            }
        }
        return count;
    }

    private boolean isSkull(@Nullable ItemStack item) {
        return item != null && item.getItemMeta() instanceof SkullMeta;
    }

    private void convert(ActionFactory actionFactory, ElementAccessChecker accessChecker, PlatformPlayer player, ArmorStand entity, @Nullable ItemStack item, ArmorStandPart part, ItemDisplay.ItemDisplayTransform itemTransform, Matrix4dc matrix, List<Action> actions, List<Element> elements, ElementType itemDisplayType) {
        if (item == null || item.getType().isAir()) {
            return;
        }

        ArmorStandPartInfo info = ArmorStandPartInfo.of(part);
        Location location = entity.getLocation();
        Vector3d offset = info.getOffset(ArmorStandSize.get(entity.isSmall()), 1).rotateY(Util.getRoundedYawAngle(location.getYaw()), new Vector3d());
        location.add(offset.x, offset.y, offset.z);

        Rotations rotations = ArmorStandPoseAccessor.getPose(PaperArmorStand.fromNative(entity), part);
        Matrix4d transform = new Matrix4d()
                .rotateY(Util.getRoundedYawAngle(location.getYaw()))
                .rotateZYX(-Math.toRadians(rotations.z()), -Math.toRadians(rotations.y()), Math.toRadians(rotations.x()))
                .mul(matrix);

        location.setYaw(0);
        location.setPitch(0);

        PropertyMap properties = new PropertyMapImpl();
        properties.put(EntityPropertyTypes.LOCATION, PaperAdapter.fromNative(location));
        properties.put(ItemDisplayPropertyTypes.ITEM, PaperItemStack.fromNative(item));
        properties.put(ItemDisplayPropertyTypes.TRANSFORM, PaperAdapter.fromNative(itemTransform));
        properties.put(DisplayPropertyTypes.TRANSLATION, transform.getTranslation(new Vector3d()).get(new Vector3f()));
        properties.put(DisplayPropertyTypes.LEFT_ROTATION, transform.getUnnormalizedRotation(new Quaternionf()));
        properties.put(DisplayPropertyTypes.SCALE, transform.getScale(new Vector3d()).get(new Vector3f()));

        if (!accessChecker.canCreate(player, itemDisplayType, properties)) {
            return;
        }

        Element element = itemDisplayType.createElement(properties);
        if (element == null) {
            return;
        }

        actions.add(actionFactory.create(element));
        elements.add(element);
    }
}
