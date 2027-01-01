# Permissions

<!-- Sections between "generated" markers are written by "./gradlew updateDocs". Everything else can be edited. -->

The same permissions are used on all platforms. Operators have all of them by default (on Fabric and NeoForge, this
requires permission level 2). Use a permission plugin or mod to grant them to other players.

Some permissions include others, as shown in the *Included in* column. Usually, it is enough to assign one of the
[permission packs](#permission-packs).

> [!WARNING]
> Some permissions allow **duplicating items**, so be careful when granting them on survival mode servers.
> For example, `/eas undo` can revert removing an item from an armor stand, which creates a copy of the item.
>
> `easyarmorstands.clipboard` is safe on survival mode servers because it ignores items if the player isn't in creative
> mode.

## Permission packs

Assign one of these permissions depending on the type of your server.
You only need the other permissions on this page if you want to customize this.

<!-- generated:packs -->

| Permission                 | Description                                                              |
|----------------------------|--------------------------------------------------------------------------|
| `easyarmorstands.survival` | Allow editing armor stands and their basic properties                    |
| `easyarmorstands.creative` | Allow spawning and editing armor stands, display entities and mannequins |

<!-- /generated:packs -->

`easyarmorstands.creative` also includes everything in `easyarmorstands.survival`.

They include the permissions for these entity types:

<!-- generated:entity-types -->

| Entity type    | Edit                       | Spawn                      | Destroy                    |
|----------------|----------------------------|----------------------------|----------------------------|
| `armorstand`   | `easyarmorstands.survival` | `easyarmorstands.creative` | `easyarmorstands.creative` |
| `blockdisplay` | `easyarmorstands.creative` | `easyarmorstands.creative` | `easyarmorstands.creative` |
| `interaction`  | `easyarmorstands.creative` | `easyarmorstands.creative` | `easyarmorstands.creative` |
| `itemdisplay`  | `easyarmorstands.creative` | `easyarmorstands.creative` | `easyarmorstands.creative` |
| `mannequin`    | `easyarmorstands.creative` | `easyarmorstands.creative` | `easyarmorstands.creative` |
| `textdisplay`  | `easyarmorstands.creative` | `easyarmorstands.creative` | `easyarmorstands.creative` |

<!-- /generated:entity-types -->

## General

<!-- generated:general -->

| Permission                       | Description                                                       | Included in                      |
|----------------------------------|-------------------------------------------------------------------|----------------------------------|
| `easyarmorstands.align`          | Allow aligning entities to the block grid                         | `easyarmorstands.survival`       |
| `easyarmorstands.clipboard`      | Allow copying properties                                          | `easyarmorstands.survival`       |
| `easyarmorstands.clone`          | Allow cloning entities                                            | `easyarmorstands.creative`       |
| `easyarmorstands.color`          | Allow using the color picker                                      | `easyarmorstands.creative`       |
| `easyarmorstands.convert`        | Allow converting armor stands to item displays                    | `easyarmorstands.creative`       |
| `easyarmorstands.copy.entity`    | Allow copying entities as items (armor stands or spawn eggs)      | `easyarmorstands.creative`       |
| `easyarmorstands.debug`          | Allow viewing troubleshooting information                         |                                  |
| `easyarmorstands.destroy`        | Allow destroying entities                                         | `easyarmorstands.destroy.<type>` |
| `easyarmorstands.destroy.<type>` | Allow destroying entities of this type, see below                 |                                  |
| `easyarmorstands.edit`           | Allow using the editor                                            | `easyarmorstands.edit.<type>`    |
| `easyarmorstands.edit.<type>`    | Allow editing entities of this type, see below                    |                                  |
| `easyarmorstands.edit.multiple`  | Allow selecting and editing multiple entities at once             | `easyarmorstands.edit`           |
| `easyarmorstands.give`           | Allow spawning the tool item                                      | `easyarmorstands.survival`       |
| `easyarmorstands.give.other`     | Allow spawning the tool item into the inventory of another player |                                  |
| `easyarmorstands.help`           | Allow using the help command                                      | `easyarmorstands.edit`           |
| `easyarmorstands.history`        | Allow showing the history                                         | `easyarmorstands.edit`           |
| `easyarmorstands.info`           | Allow viewing details of the selected entity                      | `easyarmorstands.edit`           |
| `easyarmorstands.open`           | Allow opening the menu                                            | `easyarmorstands.edit`           |
| `easyarmorstands.position`       | Allow teleporting entities                                        | `easyarmorstands.creative`       |
| `easyarmorstands.redo`           | Allow redoing changes                                             | `easyarmorstands.creative`       |
| `easyarmorstands.register`       | Allow registering entities into EasyArmorStands                   |                                  |
| `easyarmorstands.reload`         | Allow reloading the configuration                                 |                                  |
| `easyarmorstands.select`         | Allow selecting matching entities using a selector                | `easyarmorstands.survival`       |
| `easyarmorstands.select.tag`     | Allow selecting entities with a certain tag                       |                                  |
| `easyarmorstands.snap`           | Allow configuring the snapping increment                          | `easyarmorstands.survival`       |
| `easyarmorstands.spawn`          | Allow spawning entities                                           | `easyarmorstands.spawn.<type>`   |
| `easyarmorstands.spawn.<type>`   | Allow spawning entities of this type, see below                   |                                  |
| `easyarmorstands.undo`           | Allow undoing changes                                             | `easyarmorstands.creative`       |
| `easyarmorstands.update.notify`  | Be notified when a new version of EasyArmorStands is available    |                                  |
| `easyarmorstands.version`        | Allow viewing the plugin version                                  | `easyarmorstands.edit`           |

<!-- /generated:general -->

Replace `<type>` with the ID of the entity type, without underscores.
For example, `easyarmorstands.edit.armorstand` allows editing armor stands (`minecraft:armor_stand`).

`easyarmorstands.convert` and `easyarmorstands.update.notify` are only used on Paper.

## Properties

These permissions are required to change a property of an entity, in addition to the permission to edit its type.

<!-- generated:properties -->

| Permission                                                     | Description                                                    | Included in                |
|----------------------------------------------------------------|----------------------------------------------------------------|----------------------------|
| `easyarmorstands.property.ai`                                  | Allow editing the AI of entities                               | `easyarmorstands.creative` |
| `easyarmorstands.property.armorstand.arms`                     | Allow editing the arm visibility of armor stands               | `easyarmorstands.survival` |
| `easyarmorstands.property.armorstand.baseplate`                | Allow editing the base plate visibility of armor stands        | `easyarmorstands.survival` |
| `easyarmorstands.property.armorstand.cantick`                  | Allow editing whether armor stands are ticked                  | `easyarmorstands.survival` |
| `easyarmorstands.property.armorstand.lock`                     | Allow editing the equipment lock of armor stands               | `easyarmorstands.survival` |
| `easyarmorstands.property.armorstand.marker`                   | Allow editing whether armor stands are markers                 | `easyarmorstands.creative` |
| `easyarmorstands.property.armorstand.pose.body`                | Allow editing the body pose of armor stands                    | `easyarmorstands.survival` |
| `easyarmorstands.property.armorstand.pose.head`                | Allow editing the head pose of armor stands                    | `easyarmorstands.survival` |
| `easyarmorstands.property.armorstand.pose.leftarm`             | Allow editing the left arm pose of armor stands                | `easyarmorstands.survival` |
| `easyarmorstands.property.armorstand.pose.leftleg`             | Allow editing the left leg pose of armor stands                | `easyarmorstands.survival` |
| `easyarmorstands.property.armorstand.pose.rightarm`            | Allow editing the right arm pose of armor stands               | `easyarmorstands.survival` |
| `easyarmorstands.property.armorstand.pose.rightleg`            | Allow editing the right leg pose of armor stands               | `easyarmorstands.survival` |
| `easyarmorstands.property.armorstand.size`                     | Allow editing the size of armor stands                         | `easyarmorstands.survival` |
| `easyarmorstands.property.display.billboard`                   | Allow editing the billboard mode of displays                   | `easyarmorstands.creative` |
| `easyarmorstands.property.display.block`                       | Allow editing the block of block displays                      | `easyarmorstands.creative` |
| `easyarmorstands.property.display.brightness`                  | Allow editing the brightness of displays                       | `easyarmorstands.creative` |
| `easyarmorstands.property.display.glow.color`                  | Allow editing the glow color of displays                       | `easyarmorstands.creative` |
| `easyarmorstands.property.display.interpolation.duration`      | Allow editing the interpolation duration of displays           | `easyarmorstands.creative` |
| `easyarmorstands.property.display.item`                        | Allow editing the item of item displays                        | `easyarmorstands.creative` |
| `easyarmorstands.property.display.item.transform`              | Allow editing the item transform of item displays              | `easyarmorstands.creative` |
| `easyarmorstands.property.display.rotation`                    | Allow editing the rotation of displays                         | `easyarmorstands.creative` |
| `easyarmorstands.property.display.scale`                       | Allow editing the scale of displays                            | `easyarmorstands.creative` |
| `easyarmorstands.property.display.shearing`                    | Allow editing the shearing of displays                         | `easyarmorstands.creative` |
| `easyarmorstands.property.display.size`                        | Allow editing the bounding box size of displays                | `easyarmorstands.creative` |
| `easyarmorstands.property.display.teleport.duration`           | Allow editing the teleport duration of displays                | `easyarmorstands.creative` |
| `easyarmorstands.property.display.text`                        | Allow editing the text of text displays                        | `easyarmorstands.creative` |
| `easyarmorstands.property.display.text.alignment`              | Allow editing the text alignment of text displays              | `easyarmorstands.creative` |
| `easyarmorstands.property.display.text.background`             | Allow editing the background color of text displays            | `easyarmorstands.creative` |
| `easyarmorstands.property.display.text.linewidth`              | Allow editing the line width of text displays                  | `easyarmorstands.creative` |
| `easyarmorstands.property.display.text.seethrough`             | Allow editing whether text displays are visible through blocks | `easyarmorstands.creative` |
| `easyarmorstands.property.display.text.shadow`                 | Allow editing the text shadow of text displays                 | `easyarmorstands.creative` |
| `easyarmorstands.property.display.translation`                 | Allow editing the translation of displays                      | `easyarmorstands.creative` |
| `easyarmorstands.property.display.viewrange`                   | Allow editing the view range of displays                       |                            |
| `easyarmorstands.property.equipment.body`                      | Allow editing the body equipment of entities                   | `easyarmorstands.survival` |
| `easyarmorstands.property.equipment.chest`                     | Allow editing the chest equipment of entities                  | `easyarmorstands.survival` |
| `easyarmorstands.property.equipment.feet`                      | Allow editing the feet equipment of entities                   | `easyarmorstands.survival` |
| `easyarmorstands.property.equipment.hand`                      | Allow editing the hand equipment of entities                   | `easyarmorstands.survival` |
| `easyarmorstands.property.equipment.head`                      | Allow editing the head equipment of entities                   | `easyarmorstands.survival` |
| `easyarmorstands.property.equipment.legs`                      | Allow editing the legs equipment of entities                   | `easyarmorstands.survival` |
| `easyarmorstands.property.equipment.offhand`                   | Allow editing the off hand equipment of entities               | `easyarmorstands.survival` |
| `easyarmorstands.property.equipment.saddle`                    | Allow editing the saddle equipment of entities                 |                            |
| `easyarmorstands.property.glow`                                | Allow editing whether entities are glowing                     | `easyarmorstands.creative` |
| `easyarmorstands.property.gravity`                             | Allow editing the gravity of armor stands                      | `easyarmorstands.survival` |
| `easyarmorstands.property.interaction.responsive`              | Allow editing whether interaction entities are responsive      | `easyarmorstands.creative` |
| `easyarmorstands.property.invulnerable`                        | Allow editing the invulnerability of armor stands              | `easyarmorstands.creative` |
| `easyarmorstands.property.itemframe.fixed`                     | Allow editing whether item frames are fixed                    |                            |
| `easyarmorstands.property.itemframe.item`                      | Allow editing the item of item frames                          |                            |
| `easyarmorstands.property.location`                            | Allow editing the location of entities                         | `easyarmorstands.survival` |
| `easyarmorstands.property.mannequin.description`               | Allow editing the description of mannequins                    | `easyarmorstands.creative` |
| `easyarmorstands.property.mannequin.immovable`                 | Allow editing whether mannequins are immovable                 | `easyarmorstands.creative` |
| `easyarmorstands.property.mannequin.mainhand`                  | Allow editing the main hand of mannequins                      | `easyarmorstands.creative` |
| `easyarmorstands.property.mannequin.part.visible.cape`         | Allow editing the cape visibility of mannequins                | `easyarmorstands.creative` |
| `easyarmorstands.property.mannequin.part.visible.hat`          | Allow editing the hat visibility of mannequins                 | `easyarmorstands.creative` |
| `easyarmorstands.property.mannequin.part.visible.jacket`       | Allow editing the jacket visibility of mannequins              | `easyarmorstands.creative` |
| `easyarmorstands.property.mannequin.part.visible.pants.left`   | Allow editing the left pants visibility of mannequins          | `easyarmorstands.creative` |
| `easyarmorstands.property.mannequin.part.visible.pants.right`  | Allow editing the right pants visibility of mannequins         | `easyarmorstands.creative` |
| `easyarmorstands.property.mannequin.part.visible.sleeve.left`  | Allow editing the left sleeve visibility of mannequins         | `easyarmorstands.creative` |
| `easyarmorstands.property.mannequin.part.visible.sleeve.right` | Allow editing the right sleeve visibility of mannequins        | `easyarmorstands.creative` |
| `easyarmorstands.property.mannequin.pose`                      | Allow editing the pose of mannequins                           |                            |
| `easyarmorstands.property.mannequin.profile`                   | Allow editing the profile of mannequins                        | `easyarmorstands.creative` |
| `easyarmorstands.property.name`                                | Allow editing the name of entities                             | `easyarmorstands.creative` |
| `easyarmorstands.property.name.visible`                        | Allow editing the name visibility of entities                  | `easyarmorstands.creative` |
| `easyarmorstands.property.scale`                               | Allow editing the scale of entities                            |                            |
| `easyarmorstands.property.silent`                              | Allow editing whether entities are silent                      | `easyarmorstands.creative` |
| `easyarmorstands.property.tags`                                | Allow editing the tags of entities                             |                            |
| `easyarmorstands.property.visible`                             | Allow editing the visibility of entities                       | `easyarmorstands.survival` |

<!-- /generated:properties -->

## Paper

### Integrations

These permissions exist while the plugin is installed. They are only granted to operators by default.

<!-- generated:paper-integrations -->

| Integration     | Permission                                     | Description                                            |
|-----------------|------------------------------------------------|--------------------------------------------------------|
| BentoBox        | `easyarmorstands.bentobox.bypass`              | Allow bypassing BentoBox restrictions                  |
| FancyHolograms  | `easyarmorstands.fancyholograms.destroy`       | Allow destroying FancyHolograms holograms              |
| FancyHolograms  | `easyarmorstands.fancyholograms.edit`          | Allow editing FancyHolograms holograms                 |
| FancyHolograms  | `easyarmorstands.fancyholograms.spawn`         | Allow spawning FancyHolograms holograms                |
| FancyHolograms  | `easyarmorstands.property.fancyholograms.text` | Allow editing the text of FancyHolograms holograms     |
| GriefDefender   | `easyarmorstands.griefdefender.bypass`         | Allow bypassing GriefDefender restrictions             |
| GriefPrevention | `easyarmorstands.griefprevention.bypass`       | Allow bypassing GriefPrevention restrictions           |
| HuskClaims      | `easyarmorstands.huskclaims.bypass`            | Allow bypassing HuskClaims restrictions                |
| Lands           | `easyarmorstands.lands.bypass`                 | Allow bypassing Lands restrictions                     |
| PlotSquared     | `easyarmorstands.plotsquared.bypass`           | Allow bypassing PlotSquared restrictions               |
| Residence       | `easyarmorstands.residence.bypass`             | Allow bypassing Residence restrictions                 |
| Towny           | `easyarmorstands.towny.bypass`                 | Allow bypassing Towny restrictions                     |
| TrainCarts      | `easyarmorstands.traincarts.model`             | Allow using the TrainCarts resource pack model browser |
| WorldGuard      | `easyarmorstands.worldguard.bypass`            | Allow bypassing WorldGuard restrictions                |

<!-- /generated:paper-integrations -->
