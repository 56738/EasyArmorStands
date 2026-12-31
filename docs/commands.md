# Commands

<!-- Sections between "generated" markers are written by "./gradlew updateDocs". Everything else can be edited. -->

All commands start with `/eas`. Type `/eas ` in the chat to see the commands you are allowed to use.

* `<value>` is a required argument. Replace it with a value.
* Everything in `[...]` is optional.
* `(x|y|z)` means that one of the listed values must be used.

If multiple permissions are listed, all of them are required.

Most commands affect the entities which are selected in the editor.
Changing an entity also requires the permission to edit its type and the changed property,
see [Permissions](permissions.md).

`/eas` without arguments gives you the editor tool. It requires the `easyarmorstands.give` permission.

<!-- generated:commands -->

| Command                                                | Description                                                    | Permission                                                                                  |
|--------------------------------------------------------|----------------------------------------------------------------|---------------------------------------------------------------------------------------------|
| `/eas align [(x\|y\|z\|xz\|all) [<value> [<offset>]]]` | Move the selected entity to the middle of the block            | `easyarmorstands.align`                                                                     |
| `/eas block [<value>]`                                 | Change the value of Block                                      | `easyarmorstands.property.display.block`                                                    |
| `/eas box`                                             | Edit the bounding box of the selected display                  | `easyarmorstands.property.display.translation`                                              |
| `/eas box width <width>`                               | Set the width of the bounding box of the selected display      | `easyarmorstands.property.display.translation`, `easyarmorstands.property.display.size`     |
| `/eas box height <height>`                             | Set the height of the bounding box of the selected display     | `easyarmorstands.property.display.translation`, `easyarmorstands.property.display.size`     |
| `/eas box remove`                                      | Remove the bounding box of the selected display                | `easyarmorstands.property.display.translation`, `easyarmorstands.property.display.size`     |
| `/eas brightness block <value>`                        | Set the block light level of the selected display              | `easyarmorstands.property.display.brightness`                                               |
| `/eas brightness sky <value>`                          | Set the sky light level of the selected display                | `easyarmorstands.property.display.brightness`                                               |
| `/eas brightness here`                                 | Apply the light level at your location to the selected display | `easyarmorstands.property.display.brightness`                                               |
| `/eas brightness reset`                                | Reset the brightness of the selected display                   | `easyarmorstands.property.display.brightness`                                               |
| `/eas cantick <value>`                                 | Toggle whether the selected armor stand should be ticked       | `easyarmorstands.property.armorstand.cantick`                                               |
| `/eas clipboard`                                       | Show your clipboard                                            | `easyarmorstands.clipboard`                                                                 |
| `/eas clipboard clear`                                 | Clear your clipboard                                           | `easyarmorstands.clipboard`                                                                 |
| `/eas clone`                                           | Spawn a copy of the selected entity                            | `easyarmorstands.clone`                                                                     |
| `/eas copy`                                            | Copy all properties of the selected entity                     | `easyarmorstands.clipboard`                                                                 |
| `/eas debug`                                           | Displays debug information                                     | `easyarmorstands.debug`                                                                     |
| `/eas description`                                     | Show the description of the selected entity                    | `easyarmorstands.property.mannequin.description`                                            |
| `/eas description set <value>`                         | Set the description of the selected entity                     | `easyarmorstands.property.mannequin.description`                                            |
| `/eas description clear`                               | Remove the description of the selected entity                  | `easyarmorstands.property.mannequin.description`                                            |
| `/eas destroy`                                         | Destroy the selected entity                                    | `easyarmorstands.destroy`                                                                   |
| `/eas execute ...`                                     | Run a command as the selected entity                           | Same as `/execute`                                                                          |
| `/eas give`                                            | Gives you the editor tool                                      | `easyarmorstands.give`                                                                      |
| `/eas give <player>`                                   | Give the editor tool to other players                          | `easyarmorstands.give`, `easyarmorstands.give.other`                                        |
| `/eas glow color (<name>\|<hex>)`                      | Set the glow color of the selected display                     | `easyarmorstands.property.display.glow.color`                                               |
| `/eas glow reset`                                      | Reset the glow color of the selected display                   | `easyarmorstands.property.display.glow.color`                                               |
| `/eas history`                                         | View your history                                              | `easyarmorstands.history`                                                                   |
| `/eas info`                                            | View details of the selected entity                            | `easyarmorstands.info`                                                                      |
| `/eas name`                                            | Show the custom name of the selected entity                    | `easyarmorstands.property.name`                                                             |
| `/eas name set <value>`                                | Set the custom name of the selected entity                     | `easyarmorstands.property.name`                                                             |
| `/eas name clear`                                      | Remove the custom name of the selected entity                  | `easyarmorstands.property.name`                                                             |
| `/eas name visible <value>`                            | Set whether the custom name of the selected entity is visible  | `easyarmorstands.property.name`, `easyarmorstands.property.name.visible`                    |
| `/eas open [<entity>]`                                 | Open the menu                                                  | `easyarmorstands.open`                                                                      |
| `/eas paste`                                           | Apply your clipboard to the selected entity                    | `easyarmorstands.clipboard`                                                                 |
| `/eas pitch [<value>]`                                 | Set the pitch of the selected entity                           | `easyarmorstands.property.location`                                                         |
| `/eas position [<value>]`                              | Teleport the selected entity                                   | `easyarmorstands.position`                                                                  |
| `/eas redo [<count>]`                                  | Redo a change                                                  | `easyarmorstands.redo`                                                                      |
| `/eas register <entity>`                               | Register the entity into EasyArmorStands                       | `easyarmorstands.register`                                                                  |
| `/eas reload`                                          | Reload the configuration                                       | `easyarmorstands.reload`                                                                    |
| `/eas reset`                                           | Reset the value of the selected tool                           | `easyarmorstands.edit`                                                                      |
| `/eas scale <value>`                                   | Rescale the selected entity                                    | `easyarmorstands.property.scale`                                                            |
| `/eas scale (x\|y\|z) [<value>]`                       | Show or set the scale of the selected display along an axis    | `easyarmorstands.property.display.scale`                                                    |
| `/eas select <entities>`                               | Select matching entities using a selector                      | `easyarmorstands.select`                                                                    |
| `/eas set <value>`                                     | Set the value of the selected tool                             | `easyarmorstands.edit`                                                                      |
| `/eas shear`                                           | Modify the shearing of the selected display                    | `easyarmorstands.property.display.shearing`                                                 |
| `/eas snap angle [<value>]`                            | Change the angle snapping increment                            | `easyarmorstands.snap`                                                                      |
| `/eas snap move [<value>]`                             | Change the position snapping increment                         | `easyarmorstands.snap`                                                                      |
| `/eas spawn`                                           | Open the spawn menu                                            | `easyarmorstands.spawn`                                                                     |
| `/eas tag add <value>`                                 | Add a tag to the selected entity                               | `easyarmorstands.property.tags`                                                             |
| `/eas tag remove <value>`                              | Remove a tag from the selected entity                          | `easyarmorstands.property.tags`                                                             |
| `/eas tag list`                                        | Show all tags of the selected entity                           | `easyarmorstands.property.tags`                                                             |
| `/eas tag select <value>`                              | Select entities with a certain tag                             | `easyarmorstands.select.tag`                                                                |
| `/eas text`                                            | Show the text of the selected text display                     | `easyarmorstands.property.display.text`                                                     |
| `/eas text set <value>`                                | Set the text of the selected text display                      | `easyarmorstands.property.display.text`                                                     |
| `/eas text width <value>`                              | Set the line width of the selected text display                | `easyarmorstands.property.display.text`, `easyarmorstands.property.display.text.linewidth`  |
| `/eas text background reset`                           | Reset the background of the selected text display              | `easyarmorstands.property.display.text`, `easyarmorstands.property.display.text.background` |
| `/eas text background none`                            | Hide the background of the selected text display               | `easyarmorstands.property.display.text`, `easyarmorstands.property.display.text.background` |
| `/eas text background color (<name>\|<hex>)`           | Set the background color of the selected text display          | `easyarmorstands.property.display.text`, `easyarmorstands.property.display.text.background` |
| `/eas text background alpha <value>`                   | Set the background opacity of the selected text display        | `easyarmorstands.property.display.text`, `easyarmorstands.property.display.text.background` |
| `/eas undo [<count>]`                                  | Undo a change                                                  | `easyarmorstands.undo`                                                                      |
| `/eas unregister <entity>`                             | Unregister the entity from EasyArmorStands                     | `easyarmorstands.register`                                                                  |
| `/eas version`                                         | Displays the plugin version                                    | `easyarmorstands.version`                                                                   |
| `/eas viewrange <value>`                               | Set the view range of the selected display                     | `easyarmorstands.property.display.viewrange`                                                |
| `/eas yaw [<value>]`                                   | Set the yaw of the selected entity                             | `easyarmorstands.property.location`                                                         |

<!-- /generated:commands -->

## Paper

These commands are only available on Paper.

<!-- generated:paper -->

| Command        | Description                                         | Permission                |
|----------------|-----------------------------------------------------|---------------------------|
| `/eas convert` | Convert the selected armor stand to an item display | `easyarmorstands.convert` |

<!-- /generated:paper -->

## Formatting text

`/eas name set`, `/eas text set` and `/eas description set` support
[MiniMessage](https://docs.papermc.io/adventure/minimessage/format/).
For example, `/eas text set <red>Hello <bold>world` creates red text with a bold word.

## Running other commands on entities

`/eas execute` works like the vanilla `/execute` command, but runs as and at each selected entity.
For example, `/eas execute run data get entity @s` shows the data of the selected entity.
