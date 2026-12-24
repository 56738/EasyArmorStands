package me.m56738.easyarmorstands.session;

import me.m56738.easyarmorstands.EasyArmorStandsCommon;
import me.m56738.easyarmorstands.api.editor.context.ClickContext;
import me.m56738.easyarmorstands.api.element.Element;
import me.m56738.easyarmorstands.api.transaction.ChangeException;
import me.m56738.easyarmorstands.history.TransactionImpl;
import me.m56738.easyarmorstands.platform.api.block.Block;
import me.m56738.easyarmorstands.platform.entity.PlatformArmorStand;
import me.m56738.easyarmorstands.platform.entity.PlatformEntity;
import me.m56738.easyarmorstands.platform.entity.PlatformPlayer;
import me.m56738.easyarmorstands.platform.event.callback.MenuCloseCallback;
import me.m56738.easyarmorstands.platform.event.callback.PlayerAddCallback;
import me.m56738.easyarmorstands.platform.event.callback.PlayerDestroyEntityCallback;
import me.m56738.easyarmorstands.platform.event.callback.PlayerDropItemCallback;
import me.m56738.easyarmorstands.platform.event.callback.PlayerLeftClickBlockCallback;
import me.m56738.easyarmorstands.platform.event.callback.PlayerLeftClickCallback;
import me.m56738.easyarmorstands.platform.event.callback.PlayerLeftClickEntityCallback;
import me.m56738.easyarmorstands.platform.event.callback.PlayerPickUpItemCallback;
import me.m56738.easyarmorstands.platform.event.callback.PlayerPlacedEntityCallback;
import me.m56738.easyarmorstands.platform.event.callback.PlayerRemoveCallback;
import me.m56738.easyarmorstands.platform.event.callback.PlayerReplaceCallback;
import me.m56738.easyarmorstands.platform.event.callback.PlayerRightClickBlockCallback;
import me.m56738.easyarmorstands.platform.event.callback.PlayerRightClickCallback;
import me.m56738.easyarmorstands.platform.event.callback.PlayerRightClickEntityCallback;
import me.m56738.easyarmorstands.platform.event.callback.PlayerSwapHandsCallback;
import me.m56738.easyarmorstands.platform.event.callback.PlayerSwitchSelectedSlotCallback;
import org.jspecify.annotations.Nullable;

public class SessionListener implements
        MenuCloseCallback,
        PlayerAddCallback,
        PlayerDestroyEntityCallback,
        PlayerDropItemCallback,
        PlayerLeftClickBlockCallback,
        PlayerLeftClickCallback,
        PlayerLeftClickEntityCallback,
        PlayerPickUpItemCallback,
        PlayerPlacedEntityCallback,
        PlayerRemoveCallback,
        PlayerReplaceCallback,
        PlayerRightClickBlockCallback,
        PlayerRightClickCallback,
        PlayerRightClickEntityCallback,
        PlayerSwapHandsCallback,
        PlayerSwitchSelectedSlotCallback {
    private final EasyArmorStandsCommon eas;

    public SessionListener(EasyArmorStandsCommon eas) {
        this.eas = eas;
    }

    private boolean handleClick(PlatformPlayer player, ClickContext.Type type, @Nullable PlatformEntity entity, @Nullable Block block) {
        return eas.handleClick(player, type, entity, block);
    }

    public boolean handleLeftClick(PlatformPlayer player, @Nullable PlatformEntity entity, @Nullable Block block) {
        return handleClick(player, ClickContext.Type.LEFT_CLICK, entity, block);
    }

    private boolean handleRightClick(PlatformPlayer player, @Nullable PlatformEntity entity, @Nullable Block block) {
        return handleClick(player, ClickContext.Type.RIGHT_CLICK, entity, block);
    }

    public boolean handleSwap(PlatformPlayer player) {
        return handleClick(player, ClickContext.Type.SWAP_HANDS, null, null);
    }

    public boolean handleDrop(PlatformPlayer player) {
        scheduleUpdateHeldItem(player);
        return handleClick(player, ClickContext.Type.DROP, null, null);
    }

    private void scheduleUpdateHeldItem(PlatformPlayer player) {
        eas.platform().getScheduler().runTask(() -> eas.getSessionManager().updateHeldItem(player));
    }

    @Override
    public void onAddPlayer(PlatformPlayer player) {
        scheduleUpdateHeldItem(player);
    }

    @Override
    public void onRemovePlayer(PlatformPlayer player) {
        eas.getSessionManager().stopSession(player);
        eas.clipboardManager().remove(player);
        eas.historyManager().remove(player);
    }

    @Override
    public void onReplacePlayer(PlatformPlayer newPlayer) {
        eas.getSessionManager().replacePlayer(newPlayer);
        eas.clipboardManager().replacePlayer(newPlayer);
    }

    @Override
    public boolean onPlayerSwapHands(PlatformPlayer player) {
        return handleSwap(player);
    }

    @Override
    public boolean onPlayerLeftClick(PlatformPlayer player) {
        return handleLeftClick(player, null, null);
    }

    @Override
    public boolean onPlayerLeftClickBlock(PlatformPlayer player, Block block) {
        return handleLeftClick(player, null, block);
    }

    @Override
    public boolean onPlayerLeftClickEntity(PlatformPlayer player, PlatformEntity entity) {
        return handleLeftClick(player, entity, null);
    }

    @Override
    public boolean onPlayerRightClick(PlatformPlayer player) {
        return handleRightClick(player, null, null);
    }

    @Override
    public boolean onPlayerRightClickBlock(PlatformPlayer player, Block block) {
        return handleRightClick(player, null, block);
    }

    @Override
    public boolean onPlayerRightClickEntity(PlatformPlayer player, PlatformEntity entity) {
        return handleRightClick(player, entity, null);
    }

    @Override
    public boolean onPlayerDropItem(PlatformPlayer player) {
        return handleDrop(player);
    }

    @Override
    public void onPlayerSwitchSelectedSlot(PlatformPlayer player) {
        scheduleUpdateHeldItem(player);
    }

    @Override
    public void onPlayerPickUpItem(PlatformPlayer player) {
        scheduleUpdateHeldItem(player);
    }

    @Override
    public void onMenuClose(PlatformPlayer player) {
        scheduleUpdateHeldItem(player);
    }

    @Override
    public void onPlayerPlacedEntity(PlatformPlayer player, PlatformEntity entity) {
        if (!(entity instanceof PlatformArmorStand)) {
            return;
        }
        Element element = eas.getEntityElementResolver().resolve(entity);
        if (element != null) {
            try (TransactionImpl transaction = eas.getTransactionFactory().begin(player)) {
                transaction.recordSpawned(element);
                eas.getClipboard(player).handleAutoApply(transaction, element);
                transaction.commit();
            } catch (ChangeException ignored) {
            }
        }
    }

    @Override
    public void onPlayerDestroyEntity(PlatformPlayer player, PlatformEntity entity) {
        if (!(entity instanceof PlatformArmorStand)) {
            return;
        }
        Element element = eas.getEntityElementResolver().resolve(entity);
        if (element == null) {
            return;
        }
        try (TransactionImpl transaction = eas.getTransactionFactory().begin(player)) {
            transaction.recordDestroyed(element);
            transaction.commit();
        } catch (ChangeException ignored) {
        }
    }
}
