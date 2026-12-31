# Improvements

* Added support for Fabric and NeoForge.
* Display editor status, cursor, and input hints directly on the client HUD instead of using the action bar and subtitle when EasyArmorStands is installed on the client.
* Updated to 26.4.1.
* Rewrote the commands.
    * `/eas help` was removed.
    * Added `/eas execute`, which runs the vanilla `execute` command as and at the selected entities.
      For example, `/eas execute run data get entity @s`.
* Renamed the `easyarmorstands.group` permission to `easyarmorstands.edit.multiple`.
* Editing, cloning, converting or destroying multiple entities at once either affects all of them or none, if one of them
  can't be changed. The same applies to undoing and redoing changes, pasting the clipboard and saving a dialog.
* `/eas convert` requires permission to destroy the armor stand.
* Undoing a spawn also undoes the properties which were automatically applied from the clipboard.
* `/eas undo` and `/eas redo` show why a change couldn't be undone or redone.
* Reworked configuration to use platform-native formats (Paper YAML with preserved comments, NeoForge `ModConfigSpec` TOML with built-in config screen, Fabric JSON with optional Cloth Config screen).
    * Moved settings from the `editor` section to the root.
    * Removed `custom-model-data` in favor of `item-model`.
    * Removed `editor.allow-entities`, `editor.button`, `editor.scale`, `limits.entity` (living entity scale limits now use the `scale` attribute range), and input hint format/key customization (`input-hints` is now a boolean).
    * Moved `editor.discovery.limit` to `selection.discovery-limit`.
    * Removed `editor.tool.name` and the `easyarmorstands.tool-name` translation key.

# API changes

* Introduced an abstraction layer to support other platforms.
* Moved the API to a new Maven repository: `https://repo.56738.me/repository/maven-public/`
* The API is split into multiple modules:
    * `easyarmorstands-paper-api`: Paper API. Plugins should depend on this instead of `easyarmorstands-api`.
    * `easyarmorstands-fabric-api` and `easyarmorstands-neoforge-api`: Fabric and NeoForge API.
    * `easyarmorstands-api`: platform-independent API. The platform-specific API modules include this automatically.
* The `EasyArmorStands` object can be obtained using `EasyArmorStandsPaper.getInstance()`,
  `EasyArmorStandsFabric.getInstance()` or `EasyArmorStandsNeoForge.getInstance()`.
    * Those also provide `getAdapter()` which can be used to translate between native and EasyArmorStands types.
* Reworked the property API:
    * `PropertyType` only identifies a property. Its name, formatter and permission are registered separately as a
      `PropertyTypeDefinition` in the `PropertyTypeRegistry`.
    * Elements provide their properties by registering a `ValueAccessor` for each property type.
    * Properties are changed using a `Transaction`, which can be started using
      `EasyArmorStands.getTransactionFactory()`. Committing it checks permissions, performs all changes together and
      adds them to the history as a single entry. If one of the changes fails, none of them are performed.
    * Nested transactions perform their changes immediately when they are committed. They are reverted if the outer
      transaction isn't committed.
    * `TransactionFactory.perform` performs a change as a single transaction. `performWithFeedback` also tells the player
      what was changed, or why it failed.
    * Committing a transaction throws a `ChangeException` which explains why it failed.
    * Elements are spawned and destroyed using a `Transaction` as well, together with property changes if necessary.
      This replaces `ElementSpawnRequest`. `ElementTypeRegistry.createDefaultProperties` provides the default location and
      properties. The spawned element is available from the `TransactionResult`. `ElementType.spawn` and
      `Element.destroy` receive a context and are only called by transactions.
    * Properties can have child properties, declared using `PropertyTypeRegistry.registerChild`.
      `EntityPropertyTypes.LOCATION` contains `WORLD`, `POSITION`, `YAW` and `PITCH`, and `POSITION` contains
      `POSITION_X`, `POSITION_Y` and `POSITION_Z`. The history only contains the ones which were changed.
    * The built-in value formatters are available from `EasyArmorStands.getValueFormatters()`.
* Reworked the editor API:
    * Layers are updated every tick with a `LayerContext` and add their shapes, buttons, inputs and text to it.
      Anything that isn't added again is removed automatically.
    * `Layer.update` replaces `onUpdate`, `onLateUpdate` and `onInactiveUpdate`. `onOpen` and `onClose` replace
      `onAdd`, `onRemove`, `onEnter` and `onExit`. `AbstractLayer` and `NodeLayer` were removed.
    * Particles were renamed to shapes (`me.m56738.easyarmorstands.api.shape`). Shapes are drawn using the context
      instead of being created and shown manually.
    * `Node` was removed. Layers add buttons directly, and the handles of tools are created using
      `Session.getToolHandleFactory()`.
    * Tool sessions receive a `ChangeWriter` for each change and no longer commit or revert changes themselves.
      The changes are performed afterwards, so reading a property still returns the old value.
    * Selectable elements implement `createSelector`, which decides how the element is shown in the selection layer.
      `Session.createElementSelector` creates the default selector consisting of a single button.
* Cancellable events accept a reason which is shown to the player, e.g. `setCancelled(Component)` on Paper,
  `setCanceled(Component)` on NeoForge or `EventResult.deny(Component)` on Fabric.
* `RegionPrivilegeChecker.check` returns a `RegionCheckResult` which may contain the message shown to the player.
  Checkers must not send messages themselves.
