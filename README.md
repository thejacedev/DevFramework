# DevFramework

A lightweight developer framework for Paper plugins that delivers:

- Configuration management with human-readable YAML
- First-class `ItemStack` (Paper) serialization/deserialization (no reflection)
- Annotation-based command system with dynamic registration (no plugin.yml changes)
- ACF-style tab completion (built-in + custom)
- Auto-generated, user-editable `commands.yml` (aliases, enable/disable, messages)

Owned by: Jace Sleeman

## Contents

- [Features](#features)
- [Installation](#installation)
- [Quick Start](#quick-start)
- [Command System](#command-system)
- [Configuration System](#configuration-system)
- [ItemStack YAML](#itemstack-yaml)
- [Testing](#testing)
- [Contributing](#contributing)

## Features

- Robust config loader/saver with deep type conversion and caching
- Flexible boolean coercion (true/false, yes/no, on/off, 1/0)
- `ItemStack` YAML adapter using Bukkit/Paper + Adventure directly — no reflection
- Automatic comment blocks in YAML that explain how to edit `ItemStack` fields
- Annotation-driven command system: `@Command`, `@SubCommand`, `@Default`, `@TabComplete`
- Runtime command injection (CommandMap) — no `plugin.yml` editing
- ACF-style tab completion: `@players`, `@amount`, `@materials`, `@boolean`, `@worlds`, static lists, custom methods
- `commands.yml` generated/updated automatically with per-command messages and aliases

## Installation

Choose one of the following:

### Option A: Composite build (local include)

settings.gradle.kts
```kotlin
includeBuild("../DevFramework")
```

Your plugin build.gradle.kts
```kotlin
dependencies {
    implementation("xyz.thejacedev:devframework")
}
```

### Option B: Local Maven (publish + consume)

In DevFramework root:
```bash
./gradlew publishToMavenLocal
```

Your plugin build.gradle.kts
```kotlin
repositories {
    mavenLocal()
    mavenCentral()
}

dependencies {
    // Use the latest published to mavenLocal()
    implementation("xyz.thejacedev:devframework:+")
}
```

Note: Paper API must be present in your plugin. This framework uses Paper’s direct APIs for `ItemStack` and MiniMessage.

## Quick Start

Initialize the framework and register commands.

```java
public final class MyPlugin extends JavaPlugin {
    private ConfigManager configManager;
    private DevFrameworkCommandManager commandManager;

    @Override
    public void onEnable() {
        this.configManager = new ConfigManager(getDataFolder());
        this.commandManager = DevFramework.initialize(this, configManager);

        // Register your command instances
        commandManager.registerCommand(new ExampleCommand());
    }

    @Override
    public void onDisable() {
        DevFramework.cleanup(this);
    }
}
```

## Command System

- Annotate classes/methods and register instances.
- Commands inject into the server’s `CommandMap` at runtime.
- `commands.yml` is auto-generated/updated for aliases and messages.

Example command:

```java
@Command(name = "example", description = "Example command", aliases = {"ex", "demo"})
public class ExampleCommand {

    @Default
    public void help(CommandSender sender) {
        sender.sendMessage("Example help");
    }

    @SubCommand(name = "reload", description = "Reload configs")
    public void reload(CommandSender sender) {
        // ...
    }

    @SubCommand(name = "give", description = "Give item")
    public void give(
        CommandSender sender,
        @TabComplete("@players") Player target,
        @TabComplete("@materials") String item,
        @TabComplete("@amount") int amount
    ) {
        // ...
    }

    @SubCommand(name = "kit", description = "Give kit")
    public void kit(
        CommandSender sender,
        @TabComplete("@players") Player target,
        @TabComplete("getAvailableKits") String kitName
    ) {
        // ...
    }

    public List<String> getAvailableKits() {
        return Arrays.asList("starter", "warrior", "archer", "mage", "builder");
    }
}
```

Built-in tab completions: `@players`, `@amount`, `@materials`, `@boolean`, `@worlds`
- Static list: `"a,b,c"`
- Custom method: method name returning `List<String>`

See full guide: [docs/COMMAND_SYSTEM.md](docs/COMMAND_SYSTEM.md)

## Configuration System

- Annotate plain classes with `@Configurable` to define YAML-backed configs.
- `ConfigManager` loads/creates, caches, saves, and reloads.
- Deep conversion for nested objects and collections.

Example:

```java
@Configurable(fileFormat = ConfigurationType.YAML, fileName = "config.yml")
public class PluginConfig {
    public String serverName = "My Server";
    public boolean enabled = true;
    public int maxPlayers = 20;
    public List<String> worlds = Arrays.asList("world");
    public Map<String, Integer> scores = new LinkedHashMap<>();
}
```

Usage:

```java
configManager.loadOrCreate(PluginConfig.class);
PluginConfig config = configManager.get(PluginConfig.class);
configManager.save(PluginConfig.class);
configManager.reloadAll();
```

- Boolean coercion supported: true/false, yes/no, on/off, 1/0 (and strings)

See full guide: [docs/CONFIG_SYSTEM.md](docs/CONFIG_SYSTEM.md)

## ItemStack YAML

- Human-readable, fully editable `ItemStack` format
- Uses direct Paper/Bukkit + Adventure APIs (no reflection)
- Auto comments explaining each field
- Supports: name/lore (MiniMessage), glint, unbreakable, rarity, flags, enchants, attributes (with slot groups), use remainder, cooldown, equippable, custom model, tooltip style, etc.

Snippet shape:

```yaml
sword:
  type: DIAMOND_SWORD
  amount: 1
  name: "<bold><gold>Sunblade</gold>"
  lore:
    - "<gray>Forged in daylight..."
  glint: true
  unbreakable: true
  rarity: EPIC
  item_model: myplugin:sunblade
  tooltip_style: myplugin:gold_tooltip
  flags: [HIDE_ENCHANTS, HIDE_ATTRIBUTES]
  enchants:
    minecraft:sharpness: 5
  attributes:
    minecraft:attack_damage:
      - key: myplugin:bonus
        amount: 12.0
        operation: ADD_NUMBER
        slot: ANY
```

## Testing

- Built with JUnit 5 and MockBukkit for server environment simulation
- Tests include basic config creation, reloading, and `ItemStack` load/reload flows

Run all tests:
```bash
./gradlew test
```

## Contributing

- Open issues/PRs for features and bug fixes
- Keep code readable and follow existing style
- Avoid reflection for Paper features; prefer direct APIs

---

Questions or feedback? Open an issue. Owned by Jace Sleeman.
