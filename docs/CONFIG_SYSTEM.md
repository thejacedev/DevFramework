# DevFramework Configuration System

This documentation covers how to create and manage configurations with DevFramework, including YAML serialization, ItemStack support, caching, and advanced features.

## Quick Start

Create a configuration class and use the `ConfigManager`:

```java
public final class MyPlugin extends JavaPlugin {
    private ConfigManager configManager;

    @Override
    public void onEnable() {
        this.configManager = new ConfigManager(getDataFolder());
        
        // Load or create your config
        this.configManager.loadOrCreate(MyConfig.class);
        
        // Get the config instance
        MyConfig config = this.configManager.get(MyConfig.class);
    }
}
```

## Configuration Classes

### Basic Configuration

Use the `@Configurable` annotation to mark your configuration class:

```java
@Configurable(fileFormat = ConfigurationType.YAML, fileName = "config.yml")
public class MyConfig {
    public String serverName = "My Server";
    public int maxPlayers = 20;
    public boolean enabled = true;
    public List<String> worlds = Arrays.asList("world", "world_nether");
    public Map<String, Integer> scores = new LinkedHashMap<>();
}
```

### Supported Data Types

The framework supports all primitive types and common collections:

- **Primitives**: `int`, `long`, `double`, `float`, `boolean`, `String`
- **Collections**: `List<T>`, `Set<T>`, `Map<K,V>`
- **Arrays**: `String[]`, `int[]`, etc.
- **Custom Objects**: Any class with a no-args constructor
- **ItemStack**: Special handling for Bukkit `ItemStack` objects

### Nested Objects

You can use custom objects as fields:

```java
@Configurable(fileFormat = ConfigurationType.YAML, fileName = "config.yml")
public class MyConfig {
    public DatabaseConfig database = new DatabaseConfig();
    public List<Group> groups = new ArrayList<>();
}

public class DatabaseConfig {
    public String host = "localhost";
    public int port = 3306;
    public String username = "root";
    public String password = "";
}

public class Group {
    public String name = "default";
    public List<String> permissions = new ArrayList<>();
    public int priority = 0;
}
```

## ItemStack Configuration

DevFramework provides special support for `ItemStack` objects with human-readable YAML format.

### Basic ItemStack

```java
@Configurable(fileFormat = ConfigurationType.YAML, fileName = "items.yml")
public class ItemConfig {
    public ItemStack sword = new ItemStack(Material.DIAMOND_SWORD);
    public List<ItemStack> rewards = new ArrayList<>();
    public Map<String, ItemStack> kits = new LinkedHashMap<>();
}
```

### ItemStack YAML Format

When you save an `ItemStack`, it's converted to a readable format:

```yaml
sword:
  type: DIAMOND_SWORD
  amount: 1
  name: "<bold><gold>Sunblade</gold>"
  lore:
    - "<gray>Forged in daylight; quenched in starlight."
    - "<yellow>+12</yellow> <gray>Attack Damage"
  glint: true
  unbreakable: true
  rarity: EPIC
  item_model: myplugin:sunblade
  tooltip_style: myplugin:gold_tooltip
  flags:
    - HIDE_ENCHANTS
    - HIDE_ATTRIBUTES
    - HIDE_UNBREAKABLE
  enchants:
    minecraft:sharpness: 5
    minecraft:unbreaking: 3
  attributes:
    minecraft:attack_damage:
      - key: myplugin:sunblade_damage
        amount: 12.0
        operation: ADD_NUMBER
        slot: ANY
    minecraft:attack_speed:
      - key: myplugin:sunblade_speed
        amount: 0.2
        operation: ADD_SCALAR
        slot: ANY
  use_remainder:
    type: STICK
    amount: 1
  cooldown:
    seconds: 1.5
    group: myplugin:sunblade
  equippable:
    slot: HEAD
    dispensable: true
    swappable: true
    damage_on_hurt: true
    equip_on_interact: true
    model: myplugin:sunhelm_model
    camera_overlay: myplugin:golden_vignette
```

### Automatic Comments

When `ItemStack` objects are detected in your config, the framework automatically adds a comment block explaining how to configure each part:

```yaml
# ItemStack Configuration Guide:
# - type: Material name (e.g., DIAMOND_SWORD, GOLDEN_APPLE)
# - amount: Stack size (1-64)
# - name: Display name using MiniMessage format (e.g., "<bold><gold>Item Name</gold>")
# - lore: List of lore lines using MiniMessage format
# - glint: true/false for enchantment glow effect
# - unbreakable: true/false for unbreakable items
# - rarity: COMMON, UNCOMMON, RARE, EPIC
# - item_model: Custom model data namespace:key
# - tooltip_style: Custom tooltip style namespace:key
# - flags: List of ItemFlags to hide (HIDE_ENCHANTS, HIDE_ATTRIBUTES, etc.)
# - enchants: Map of enchantment:level pairs
# - attributes: Map of attribute:modifiers with key, amount, operation, slot
# - use_remainder: ItemStack returned after use
# - cooldown: Cooldown settings with seconds and group
# - equippable: Equipment slot settings and properties

sword:
  type: DIAMOND_SWORD
  # ... rest of item config
```

## ConfigManager API

### Loading and Creating

```java
ConfigManager configManager = new ConfigManager(plugin.getDataFolder());

// Load or create a config (creates default if doesn't exist)
configManager.loadOrCreate(MyConfig.class);

// Get the config instance
MyConfig config = configManager.get(MyConfig.class);

// Check if config exists
if (configManager.hasConfig(MyConfig.class)) {
    // Config exists
}
```

### Saving

```java
// Save a specific config
configManager.save(MyConfig.class);

// Save all cached configs
configManager.saveAll();

// Save YAML to a specific file
configManager.saveYaml(MyConfig.class, "custom-name.yml");
```

### Reloading

```java
// Reload a specific config
configManager.reload(MyConfig.class);

// Reload all cached configs
configManager.reloadAll();
```

### Advanced Operations

```java
// Get the raw YAML string
String yaml = configManager.getYamlString(MyConfig.class);

// Load from a specific file
configManager.loadFromFile(MyConfig.class, "custom-config.yml");

// Clear cache
configManager.clearCache();
```

## Data Type Coercion

The framework automatically handles type conversions during deserialization:

### Boolean Coercion

Supports various boolean inputs:
- `true`/`false`
- `"true"`/`"false"`
- `"yes"`/`"no"`
- `"on"`/`"off"`
- `1`/`0`
- `"1"`/`"0"`

```yaml
# All of these work for boolean fields:
enabled: true
debug: "yes"
verbose: 1
quiet: "off"
```

### Collection Conversion

Automatically converts between collection types and handles nested objects:

```yaml
# This will be properly converted to your custom Group objects
groups:
  - name: "admin"
    permissions: ["admin.*", "server.restart"]
    priority: 100
  - name: "moderator"
    permissions: ["mod.*", "chat.mute"]
    priority: 50
```

## Error Handling

The framework provides clear error messages for common issues:

```java
try {
    configManager.loadOrCreate(MyConfig.class);
} catch (Exception e) {
    plugin.getLogger().severe("Failed to load config: " + e.getMessage());
    // Handle error appropriately
}
```

Common error scenarios:
- **File not found**: Creates default config
- **Invalid YAML**: Shows parsing error with line number
- **Type conversion failure**: Shows field name and expected type
- **Missing constructor**: Shows class name that needs no-args constructor

## Best Practices

### 1. Use Default Values

Always provide sensible defaults in your config classes:

```java
@Configurable(fileFormat = ConfigurationType.YAML, fileName = "config.yml")
public class MyConfig {
    public String databaseHost = "localhost";
    public int databasePort = 3306;
    public boolean debugMode = false;
    public List<String> allowedWorlds = Arrays.asList("world");
}
```

### 2. Use LinkedHashMap for Maps

Use `LinkedHashMap` to preserve insertion order in YAML:

```java
public Map<String, ItemStack> kits = new LinkedHashMap<>();
public Map<String, Integer> scores = new LinkedHashMap<>();
```

### 3. Handle ItemStack Carefully

When working with `ItemStack` objects, remember they're mutable:

```java
// Good: Create new instances
public ItemStack sword = new ItemStack(Material.DIAMOND_SWORD);

// Bad: Modifying shared instances
public static final ItemStack SHARED_SWORD = new ItemStack(Material.DIAMOND_SWORD);
```

### 4. Use Proper File Names

Choose descriptive file names for your configs:

```java
@Configurable(fileFormat = ConfigurationType.YAML, fileName = "database.yml")
public class DatabaseConfig { ... }

@Configurable(fileFormat = ConfigurationType.YAML, fileName = "items.yml")
public class ItemConfig { ... }
```

## Complete Example

```java
@Configurable(fileFormat = ConfigurationType.YAML, fileName = "config.yml")
public class PluginConfig {
    // Basic settings
    public String serverName = "My Awesome Server";
    public boolean enabled = true;
    public int maxPlayers = 20;
    
    // Collections
    public List<String> worlds = Arrays.asList("world", "world_nether", "world_the_end");
    public Map<String, Integer> scores = new LinkedHashMap<>();
    
    // Nested objects
    public DatabaseConfig database = new DatabaseConfig();
    public List<Group> groups = new ArrayList<>();
    
    // ItemStack objects
    public ItemStack defaultSword = new ItemStack(Material.IRON_SWORD);
    public Map<String, ItemStack> specialItems = new LinkedHashMap<>();
}

public class DatabaseConfig {
    public String host = "localhost";
    public int port = 3306;
    public String username = "root";
    public String password = "";
    public String database = "minecraft";
}

public class Group {
    public String name = "default";
    public List<String> permissions = new ArrayList<>();
    public int priority = 0;
    public ItemStack icon = new ItemStack(Material.BOOK);
}
```

Usage in your plugin:

```java
public final class MyPlugin extends JavaPlugin {
    private ConfigManager configManager;
    private PluginConfig config;

    @Override
    public void onEnable() {
        this.configManager = new ConfigManager(getDataFolder());
        this.configManager.loadOrCreate(PluginConfig.class);
        this.config = this.configManager.get(PluginConfig.class);
        
        // Use your config
        getLogger().info("Server: " + config.serverName);
        getLogger().info("Max players: " + config.maxPlayers);
    }
    
    @Override
    public void onDisable() {
        // Save configs
        this.configManager.saveAll();
    }
}
```

This creates a `config.yml` file with all your settings, including properly formatted `ItemStack` objects with helpful comments.
