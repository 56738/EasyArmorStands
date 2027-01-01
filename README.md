# EasyArmorStands

Armor stand and display entity editor.

![Screenshot](https://cdn.56738.me/easyarmorstands/banner2.png)

# Installation

EasyArmorStands is available for Paper, Fabric and NeoForge. Download the `.jar` file for your platform.

* **Paper**: Place it in the `plugins` folder.
* **Fabric**: Place it in the `mods` folder. [Fabric API](https://modrinth.com/mod/fabric-api) is required.
* **NeoForge**: Place it in the `mods` folder.

The mod/plugin only has to be installed on the server.
Installing the mod on the client as well adds some improvements, but is not required.
For single-player worlds, it must be installed on the client.

# Usage

Use `/eas give` and follow the instructions.

If you get stuck, refer to the detailed instructions below.

## Editing entities

Hold the tool and right-click an entity to select it.

<img alt="Tools" src="https://cdn.56738.me/easyarmorstands/screenshots/tools2.png" width="50%" />

Right-click a line to use the **Move** tool.
Move your cursor by walking or looking around, then right-click to confirm your changes.
You can abort your changes and restore the previous position by left-clicking instead.

Right-click a circle to use the **Rotate** tool.
This works just like the Move tool.

Some entities let you switch between local and global mode.
Local mode is affected by the rotation, for example, you can use it to move an armor stand along its arms.
Global mode uses global coordinates.

Use `/eas undo` and `/eas redo` to undo/redo your changes.
You can undo any operation performed using EasyArmorStands, as well as manually placing or destroying armor stands.

## Armor stands

Armor stands have 7 bones:

* Head
* Body
* Left arm
* Right arm
* Left leg
* Right leg
* Position

After selecting an armor stand, you will also have to select which bone you want to edit.
The Position bone is the yellow point in the middle (below the head), the other bones are the white lines.

<img alt="Bones" src="https://cdn.56738.me/easyarmorstands/screenshots/bones.png" width="50%" />

You can pick up and carry the armor stand by selecting the position bone and then selecting the **Pick up** tool in the
middle (where the lines meet).

Use `/eas name` to edit the custom name of an armor stand.
This is often used for holograms.
Format the name using [MiniMessage](https://docs.papermc.io/adventure/minimessage/format/).

**Hint:** Text displays are better suited for holograms, see below.

## Display entities

Display entities can be moved, rotated and scaled.

Use the menu to place an item into an item display.

Use `/eas text` to edit the text of a text display.
Format the text using [MiniMessage](https://docs.papermc.io/adventure/minimessage/format/).
This command also has some subcommands such as `/eas text background`, which can be used to change the background color.

**Hint:** Set the billboard mode to `center` in the menu and reset the rotation (`/eas reset`) to create a hologram
which always looks at the player.

Place a block in a block display by holding Shift and left-clicking it, or use `/eas block`.
This command also supports block states like `minecraft:birch_stairs[facing=east]`.

Use `/eas box` to resize or move the bounding box.
Setting up a bounding box is important for client-side rendering performance.
The client will not render display entities if the bounding box is not visible on the screen.
By default, display entities do not have a bounding box, so they are always rendered.

Use `/eas brightness` to set a custom brightness (light level) of a display entity.

## FancyHolograms integration

FancyHolograms holograms can be moved and scaled using EasyArmorStands.

## Multi-select

Hold Shift while right-clicking an entity to add it to your selection.
After selecting the entities you want to edit, right-click anywhere without holding Shift to begin editing them.

<img alt="Multi-select" src="https://cdn.56738.me/easyarmorstands/group.png" width="50%" />

## Menu

<img alt="Menu" src="https://cdn.56738.me/easyarmorstands/menu2.png" width="50%" align="right" />

The menu can be accessed by pressing F.
Multi-selections do not support the menu.

On the bottom left, you can edit the entity equipment slots (armor, held items).

The bottom right contains shortcut buttons to quickly select a certain bone.

Armor stand settings such as visibility can be changed using the buttons in the top right.

### Head Database integration

If [Head Database](https://www.spigotmc.org/resources/head-database.14280/) is installed and you have permission to use
it, you can click the button in the top left to open its menu.
After selecting a head, you are returned to the EasyArmorStands menu and can quickly place it into an equipment slot.

Permission: `headdb.open`

### TrainCarts integration

If [TrainCarts](https://www.spigotmc.org/resources/traincarts.39592/) is installed, a button to open the TrainCarts
model browser is added to the top left.

Permission: `easyarmorstands.traincarts.model`

## Commands

This list contains some important commands for features which cannot be accessed using the menu.

* `/eas`: Give yourself the editor tool
* `/eas help`: Show all commands you are allowed to use
* `/eas align`: Move the selected entity to the middle of its block
* `/eas clone`: Duplicate the selected entity
* `/eas snap angle`: Toggle angle snapping (or specify an increment)
* `/eas snap move`: Toggle position snapping (or specify an increment)
* `/eas reset`: Reset the selected property

See the [full list of commands](https://github.com/56738/EasyArmorStands/blob/main/docs/commands.md).

# Permissions

Grant one of these permission packs depending on whether your server is in survival or creative mode.

| Permission                 | Description                                                  |
|----------------------------|--------------------------------------------------------------|
| `easyarmorstands.survival` | Allow editing armor stands and their basic properties        |
| `easyarmorstands.creative` | Allow spawning and editing armor stands and display entities |

For example, to allow players to use EasyArmorStands on a creative server, simply give them
the `easyarmorstands.creative` permission.

Operators have all permissions by default. On Fabric and NeoForge, this requires permission level 2, and a permissions mod
is needed to grant permissions to other players.

See the [full list of permissions](https://github.com/56738/EasyArmorStands/blob/main/docs/permissions.md).

## PlotSquared integration

If [PlotSquared v6/v7](https://www.spigotmc.org/resources/plotsquared-v6.77506/) is installed, players can only edit
entities on plots where they are allowed to build.

Players with the `easyarmorstands.plotsquared.bypass` permission bypass this restriction.

## WorldGuard integration

If [WorldGuard](https://enginehub.org/worldguard) is installed, players can only edit entities if they are allowed to
build.

Players with the `easyarmorstands.worldguard.bypass` permission bypass this restriction.

## GriefDefender integration

If GriefDefender is installed, only trusted builders can edit entities in a claim.

Players with the `easyarmorstands.griefdefender.bypass` permission bypass this restriction.

## GriefPrevention integration

If GriefPrevention is installed, players can only edit entities if they are allowed to build.

Players with the `easyarmorstands.griefprevention.bypass` permission bypass this restriction.

## HuskClaims integration

If HuskClaims is installed, players can only edit entities if they are allowed to perform the `easyarmorstands:edit`
operation.

The `easyarmorstands:edit` operation (flag) should be configured in the
[HuskClaims config](https://william278.net/docs/huskclaims/config).

* Add it to `wilderness_rules` in `config.yml` to allow using EasyArmorStands in the wilderness.
* Add it to `allowed_owner_operations` in `trust_levels.yml` to allow players ot use EasyArmorStands in their own plots.
* Add it to `flags` of certain `trust_levels` in `trust_levels.yml` to configure which trust levels can use
  EasyArmorStands in claims.

Players with the `easyarmorstands.huskclaims.bypass` permission bypass this restriction.

## Towny integration

If Towny is installed, only trusted residents can edit entities in a claim.

Players with the `easyarmorstands.towny.bypass` permission bypass this restriction.

## Residence integration

If Residence is installed, only players with the `build` flag can edit entities in a claim.

Players with the `easyarmorstands.residence.bypass` permission bypass this restriction.

## Lands integration

If Lands is installed, the role flag `easyarmorstands_edit` (in the menu: *Edit entities*)
can be used to restrict editing entities.

Add the flag to `land.display` in `plugins/Lands/roles.yml` to show it in the menu.

Players with the `easyarmorstands.lands.bypass` permission bypass this restriction.

## BentoBox integration

If BentoBox is installed, the flag `ARMOR_STAND` is required to edit entities.

Players with the `easyarmorstands.bentobox.bypass` permission bypass this restriction.

# Configuration

The configuration file is generated automatically:

* **Paper**: `plugins/EasyArmorStands/config.yml`
* **Fabric**: `config/easyarmorstands.json`
* **NeoForge**: `config/easyarmorstands.toml`

On NeoForge, the configuration can also be edited in-game using the mod list.

On Fabric, this requires [Mod Menu](https://modrinth.com/mod/modmenu) and
[Cloth Config](https://modrinth.com/mod/cloth-config).

See the [list of all options](https://github.com/56738/EasyArmorStands/blob/main/docs/configuration.md).

Use `/eas reload` to reload the configuration file.

## Localization

[![Translation status](https://hosted.weblate.org/widget/easyarmorstands/svg-badge.svg)](https://hosted.weblate.org/engage/easyarmorstands/)

Please submit translations on [Weblate](https://hosted.weblate.org/engage/easyarmorstands/).
If you would like to start translating to a new language, please ask on Discord.

### Use your own translations

* Copy the
  [default messages](https://raw.githubusercontent.com/56738/EasyArmorStands/main/src/main/resources/assets/easyarmorstands/lang/en_us.json)
  into `plugins/EasyArmorStands/lang/XX_YY.json` (Paper) or `config/easyarmorstands/lang/XX_YY.json` (Fabric and
  NeoForge).
* Replace `XX_YY` with the in-game locale code listed in https://minecraft.wiki/w/Language#Languages.
  This makes the file only apply to players with that language.

Use `/eas reload` to reload all messages.
