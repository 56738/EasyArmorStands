# Improvements

* Added support for Fabric and NeoForge.
* Updated to 26.4.1.
* The editor status and input hints are displayed on the HUD if EasyArmorStands is also installed on the client.
* Rewrote the commands.
    * Added `/eas execute`, which runs the vanilla `execute` command as and at the selected entities.
      For example, `/eas execute run data get entity @s`.
    * `/eas undo` and `/eas redo` show why a change couldn't be undone or redone.
    * `/eas convert` requires permission to destroy the armor stand.
* Changing multiple entities at once either affects all of them or none, if one of them can't be changed.
* Renamed the `easyarmorstands.group` permission to `easyarmorstands.edit.multiple`.
* Reworked the configuration. Renamed settings are migrated automatically.
    * Moved settings from the `editor` section to the root.
    * Removed `custom-model-data` in favor of `item-model`.
    * Removed `editor.allow-entities`, `editor.button`, `editor.scale`, `editor.tool.name` and `limits.entity`.
    * Input hints can only be enabled or disabled, their format is no longer configurable.

# API changes

The API was reworked to support multiple platforms. Plugins using it have to be updated.

* Moved the API to a new Maven repository: `https://repo.56738.me/repository/maven-public/`
* Plugins should depend on `easyarmorstands-paper-api` instead of `easyarmorstands-api`.
  Mods can use `easyarmorstands-fabric-api` or `easyarmorstands-neoforge-api`.
* Use `EasyArmorStandsPaper.getInstance()` to access the API and `EasyArmorStandsPaper.getAdapter()` to convert between
  Bukkit and EasyArmorStands types. Fabric and NeoForge have equivalent classes.
* Properties are changed using a `Transaction`, which performs all changes together or none of them.
  This also replaces `ElementSpawnRequest`. See `EasyArmorStands.getTransactionFactory()`.
* Property names, formatters and permissions are registered separately using a `PropertyTypeDefinition`.
* Editor layers add their shapes (previously particles), buttons and inputs every tick using `Layer.update`.
  `Node`, `AbstractLayer` and `NodeLayer` were removed.
* Tool sessions receive a `ChangeWriter` and no longer commit or revert changes themselves.
* Cancellable events accept a reason which is shown to the player.
* `RegionPrivilegeChecker.check` returns a `RegionCheckResult` instead of sending messages.
