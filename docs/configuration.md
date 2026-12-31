# Configuration

<!-- Sections between "generated" markers are written by "./gradlew updateDocs". Everything else can be edited. -->

The configuration file is created automatically:

| Platform | File                                 |
|----------|--------------------------------------|
| Paper    | `plugins/EasyArmorStands/config.yml` |
| Fabric   | `config/easyarmorstands.json`        |
| NeoForge | `config/easyarmorstands.toml`        |

Use `/eas reload` to apply your changes.

On NeoForge, the configuration can also be edited in-game using the mod list.
On Fabric, this requires [Mod Menu](https://modrinth.com/mod/modmenu) and
[Cloth Config](https://modrinth.com/mod/cloth-config).

Dots in the option names represent sections. For example, this is how `selection.range` is set:

Paper:

```yaml
selection:
  range: 10.0
```

Fabric:

```json
{
  "selection": {
    "range": 10.0
  }
}
```

NeoForge:

```toml
[selection]
range = 10.0
```

## Options

<!-- generated:options -->

| Option                          | Description                                                                                                             | Value                | Default     |
|---------------------------------|-------------------------------------------------------------------------------------------------------------------------|----------------------|-------------|
| `allow-players`                 | Allow selecting and editing players.                                                                                    | `true` or `false`    | `false`     |
| `flatten-armor-stands`          | Show armor stand part and position buttons directly during entity selection instead of selecting the armor stand first. | `true` or `false`    | `true`      |
| `centered-pivot`                | Center the pivot point of block displays.                                                                               | `true` or `false`    | `true`      |
| `input-hints`                   | Show action bar input hints while editing.                                                                              | `true` or `false`    | `true`      |
| `selection.range`               | Maximum distance to selectable entities, in blocks.                                                                     | Number, at least 0.0 | `10.0`      |
| `selection.discovery-limit`     | Maximum number of discovered entity buttons shown at once.                                                              | Integer, at least 1  | `128`       |
| `selection.multiple.limit`      | Maximum number of entities which can be selected at once.                                                               | Integer, at least 1  | `64`        |
| `selection.multiple.range`      | Maximum size of the selection box, in blocks.                                                                           | Number, at least 0.0 | `128.0`     |
| `tool.type`                     | Item which is used as the editor tool.                                                                                  | Item ID              | `blaze_rod` |
| `tool.item-model`               | Optional item model key (leave empty for none).                                                                         | ID or empty          | *empty*     |
| `limits.display-entity.enabled` | Restrict the value to the configured minimum and maximum.                                                               | `true` or `false`    | `false`     |
| `limits.display-entity.min`     | Smallest allowed value.                                                                                                 | Number               | `-16.0`     |
| `limits.display-entity.max`     | Largest allowed value.                                                                                                  | Number               | `16.0`      |

<!-- /generated:options -->

`limits.display-entity` restricts the scale of display entities when using the scale tool.

## Messages

These options change the style of messages. `<message>` is replaced with the message.
They support [MiniMessage](https://docs.papermc.io/adventure/minimessage/format/).

<!-- generated:messages -->

| Option                              | Default              |
|-------------------------------------|----------------------|
| `message.format.button-description` | `<gray><message>`    |
| `message.format.button-name`        | `<blue><message>`    |
| `message.format.chat-button`        | `<gray>[<message>]`  |
| `message.format.error`              | `<red><message>`     |
| `message.format.hint`               | `<gray><message>`    |
| `message.format.hover`              | `<gray><message>`    |
| `message.format.link`               | `<aqua><u><message>` |
| `message.format.success`            | `<green><message>`   |
| `message.format.title`              | `<gold><message>:`   |
| `message.format.warning`            | `<yellow><message>`  |

<!-- /generated:messages -->

See [Localization](../README.md#localization) to change the text of messages.

## Paper

These options are only available on Paper.

<!-- generated:paper -->

| Option                                   | Description                                                                                                                                     | Default                                        |
|------------------------------------------|-------------------------------------------------------------------------------------------------------------------------------------------------|------------------------------------------------|
| `allow-non-persistent`                   | Allow selecting entities which aren't saved to disk.                                                                                            | `false`                                        |
| `integration.<name>.enabled`             | Enable the integration if the plugin is installed.                                                                                              | `true`                                         |
| `integration.Lands.flag.description`     | Description of the role flag in the menu.                                                                                                       | `Allow editing entities using EasyArmorStands` |
| `integration.Lands.flag.display`         | Show the role flag in the menu.                                                                                                                 | `true`                                         |
| `integration.Lands.flag.display-name`    | Name of the role flag in the menu.                                                                                                              | `Edit entities`                                |
| `integration.Lands.flag.icon.type`       | Item type of the role flag in the menu.                                                                                                         | `armor_stand`                                  |
| `integration.Lands.flag.icon.item-model` | Item model of the role flag in the menu (empty for none).                                                                                       | *empty*                                        |
| `update-check.enabled`                   | Periodically check for updates and notify players with the `easyarmorstands.update.notify` permission. Updates are not installed automatically. | `true`                                         |

<!-- /generated:paper -->

Replace `<name>` with one of these integrations:

<!-- generated:paper-integrations -->

* `BentoBox`
* `FancyHolograms`
* `GriefDefender`
* `GriefPrevention`
* `HeadDatabase`
* `HuskClaims`
* `Lands`
* `PlotSquared`
* `Residence`
* `Towny`
* `TrainCarts`
* `WorldGuard`

<!-- /generated:paper-integrations -->

Restart the server after enabling or disabling an integration. This is not applied by `/eas reload`.
