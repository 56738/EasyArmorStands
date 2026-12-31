package me.m56738.easyarmorstands.command.global;

import com.mojang.brigadier.Command;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import me.m56738.easyarmorstands.command.CommandDefinition;
import me.m56738.easyarmorstands.message.Message;
import me.m56738.easyarmorstands.permission.Permissions;
import me.m56738.easyarmorstands.platform.api.inventory.ItemStack;
import me.m56738.easyarmorstands.platform.command.CommandAdapter;
import me.m56738.easyarmorstands.platform.command.CommandSource;
import me.m56738.easyarmorstands.platform.entity.PlatformPlayer;
import me.m56738.easyarmorstands.platform.inventory.PlatformItemStack;
import me.m56738.easyarmorstands.platform.inventory.PlatformPlayerInventory;
import me.m56738.easyarmorstands.platform.reference.Reference;
import me.m56738.easyarmorstands.session.SessionManagerImpl;
import me.m56738.easyarmorstands.session.SessionToolProvider;
import net.kyori.adventure.audience.Audience;
import net.kyori.adventure.text.Component;

import java.util.HashMap;

import static me.m56738.easyarmorstands.command.DescribedCommand.described;

public class GiveCommand<S> implements CommandDefinition<S> {
    private final CommandAdapter<S> adapter;
    private final Reference<SessionManagerImpl> sessionManager;
    private final Reference<SessionToolProvider> toolProvider;

    public GiveCommand(CommandAdapter<S> adapter, Reference<SessionManagerImpl> sessionManager, Reference<SessionToolProvider> toolProvider) {
        this.adapter = adapter;
        this.sessionManager = sessionManager;
        this.toolProvider = toolProvider;
    }

    @Override
    public LiteralArgumentBuilder<S> create() {
        return adapter.literal("give")
                .requires(adapter.permission(Permissions.GIVE))
                .executes(this::legacyGiveSelf)
                .then(adapter.playersArgument("player")
                        .requires(adapter.permission(Permissions.GIVE_OTHER))
                        .executes(described("easyarmorstands.command.description.give.other", this::giveOther)));
    }

    @Override
    public Component description() {
        return Component.translatable("easyarmorstands.command.description.give");
    }

    public int giveSelf(CommandContext<S> context) throws CommandSyntaxException {
        CommandSource source = adapter.getSource(context);
        if (!source.hasPermission(Permissions.GIVE)) {
            // also called by "/eas", which doesn't check the permission itself
            throw CommandSyntaxException.BUILT_IN_EXCEPTIONS.dispatcherUnknownCommand().create();
        }
        PlatformPlayer player = adapter.requireExecutorPlayer(source);
        give(adapter.require(sessionManager), adapter.require(toolProvider), source, player);
        return Command.SINGLE_SUCCESS;
    }

    private int legacyGiveSelf(CommandContext<S> context) throws CommandSyntaxException {
        int result = giveSelf(context);
        adapter.getSource(context)
                .sendMessage(Message.hint("easyarmorstands.hint.give-tool", Message.command("/eas")));
        return result;
    }

    private int giveOther(CommandContext<S> context) throws CommandSyntaxException {
        SessionToolProvider toolProvider = adapter.require(this.toolProvider);
        CommandSource source = adapter.getSource(context);
        int count = 0;
        for (PlatformPlayer player : adapter.getPlayers(context, "player")) {
            HashMap<Integer, ItemStack> failed = player.getInventory().addItem(toolProvider.createTool(player.locale()));
            for (ItemStack item : failed.values()) {
                player.dropItem(item);
            }
            sendAddedOther(source, player);
            count++;
        }
        return count;
    }

    private void give(SessionManagerImpl sessionManager, SessionToolProvider toolProvider, CommandSource source, PlatformPlayer player) {
        PlatformPlayerInventory inventory = player.getInventory();

        // if tool is already selected: do nothing
        if (sessionManager.isHoldingTool(player)) {
            sendSelected(source);
            sessionManager.updateHeldItem(player);
            return;
        }

        // attempt to select a tool which is already in the inventory
        if (selectExistingTool(toolProvider, inventory)) {
            sendSelected(source);
            sessionManager.updateHeldItem(player);
            return;
        }

        if (inventory.getItemInMainHand().isEmpty()) {
            // put the tool into the selected slot
            inventory.setItemInMainHand(toolProvider.createTool(player.locale()));
        } else {
            // put the tool into any slot
            HashMap<Integer, ItemStack> failed = inventory.addItem(toolProvider.createTool(player.locale()));
            if (!failed.isEmpty()) {
                sendFull(source);
                return;
            }
            selectExistingTool(toolProvider, inventory);
        }

        sendAdded(source);
        sessionManager.updateHeldItem(player);
    }

    private boolean selectExistingTool(SessionToolProvider toolProvider, PlatformPlayerInventory inventory) {
        for (int i = 0; i < inventory.getSize(); i++) {
            ItemStack item = inventory.getItem(i);
            if (!toolProvider.isTool(item)) {
                continue;
            }

            if (i < 9) {
                // tool is already in the hotbar, select it
                inventory.setHeldItemSlot(i);
                return true;
            }

            if (inventory.getItemInMainHand().isEmpty()) {
                // selected slot is empty, move the tool into it
                inventory.clear(i);
                inventory.setItemInMainHand(item);
                return true;
            }

            for (int j = 0; j < 9; j++) {
                PlatformItemStack existingItem = inventory.getItem(j);
                if (!existingItem.isEmpty()) {
                    continue;
                }
                // found an empty hotbar slot, move the tool into it
                inventory.clear(i);
                inventory.setItem(j, item);
                inventory.setHeldItemSlot(j);
                return true;
            }

            // hotbar is full: swap tool with selected slot
            PlatformItemStack existingItem = inventory.getItemInMainHand();
            inventory.setItemInMainHand(item);
            inventory.setItem(i, existingItem);
            return true;
        }
        return false;
    }

    private void sendAdded(Audience sender) {
        sender.sendMessage(Message.success("easyarmorstands.success.added-tool-to-inventory"));
    }

    private void sendAddedOther(Audience sender, PlatformPlayer player) {
        sender.sendMessage(Message.success("easyarmorstands.success.added-tool-to-inventory.other", player.displayName()));
    }

    private void sendSelected(Audience sender) {
        sender.sendMessage(Message.success("easyarmorstands.success.selected-tool"));
    }

    private void sendFull(Audience sender) {
        sender.sendMessage(Message.error("easyarmorstands.error.inventory-full"));
    }
}
