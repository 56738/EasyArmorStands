# Improvements

* Added support for Fabric and NeoForge.
* Updated to 26.4.1.
* Rewrote the commands.
    * `/eas help` was removed.
* Renamed the `easyarmorstands.group` permission to `easyarmorstands.edit.multiple`.
* Editing multiple entities at once either changes all of them or none, if one of them can't be changed.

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
      `EasyArmorStands.getTransactionFactory()`. It checks permissions, and is added to the history as a single entry
      when it is committed. Closing it reverts all changes which weren't committed.
    * `TransactionFactory.perform` performs a change as a single transaction. `performWithFeedback` also tells the player
      what was changed, or why it failed.
    * Changing a property throws a `ValueChangeException` which explains why the change failed.
    * Properties can have child properties, declared using `PropertyTypeRegistry.registerChild`.
      `EntityPropertyTypes.LOCATION` contains `WORLD`, `POSITION`, `YAW` and `PITCH`, and `POSITION` contains
      `POSITION_X`, `POSITION_Y` and `POSITION_Z`. The history only contains the ones which were changed.
    * Multiple properties can be changed at once using `PropertyWriter.batch`.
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
    * Tool sessions receive a `PropertyWriter` for each change and no longer commit or revert changes themselves.
      If a change fails, everything it already changed is reverted.
    * Selectable elements implement `createSelector`, which decides how the element is shown in the selection layer.
      `Session.createElementSelector` creates the default selector consisting of a single button.
* Cancellable events accept a reason which is shown to the player, e.g. `setCancelled(Component)` on Paper,
  `setCanceled(Component)` on NeoForge or `EventResult.deny(Component)` on Fabric.
* `RegionPrivilegeChecker.check` returns a `RegionCheckResult` which may contain the message shown to the player.
  Checkers must not send messages themselves.
