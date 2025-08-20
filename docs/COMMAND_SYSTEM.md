# DevFramework Command System

This documentation covers how to create and use commands with DevFramework, including custom tab completion and `commands.yml` customization.

## Quick Start

Create your `ConfigManager` and initialize DevFramework:

```java
public final class MyPlugin extends JavaPlugin {
    private ConfigManager configManager;
    private DevFrameworkCommandManager commandManager;

    @Override
    public void onEnable() {
        this.configManager = new ConfigManager(getDataFolder());
        this.commandManager = DevFramework.initialize(this, configManager);

        commandManager.registerCommand(new ExampleCommand()); // register your command(s)
    }

    @Override
    public void onDisable() {
        DevFramework.cleanup(this);
    }
}
```

## Annotations

- `@Command` on a class defines a root command (and aliases)
- `@Default` on a method handles the command when no subcommand is provided
- `@SubCommand` on a method defines a subcommand
- `@TabComplete` on a parameter defines the tab completion source for that parameter

### @Command

```java
@Command(
    name = "example",                     // required, -> /example
    description = "Example command",
    permission = "myplugin.example",      // optional; checked before any subcommand
    aliases = {"ex", "demo"},             // optional; /ex and /demo
    usage = "/example <subcommand>"       // optional; shown for bad args/unknown subcommand
)
public class ExampleCommand { ... }
```

### @Default

```java
@Default(description = "Show help", permission = "") // optional fields
public void help(CommandSender sender) {
    sender.sendMessage("Example help.");
}
```

- If user types `/example` with no args, this runs
- If no `@Default` exists, framework shows help

### @SubCommand

```java
@SubCommand(
    name = "reload",
    description = "Reload configs",
    permission = "myplugin.example.reload",
    aliases = {"rl"},                     // optional; /example rl
    usage = "/example reload"             // optional; shown on bad args for this subcommand
)
public void reload(CommandSender sender) { ... }
```

### @TabComplete

Built-in sources:
- `@players` - online player names (dynamic)
- `@amount` - 1..64
- `@materials` - all `Material` keys
- `@boolean` - true/false
- `@worlds` - world names

You can also:
- Provide a static list: `"value1,value2,value3"`
- Call a method on the command class that returns `List<String>`: `"getAvailableKits"`

```java
@SubCommand(name = "give", description = "Give item")
public void give(
    CommandSender sender,
    @TabComplete("@players") Player target,
    @TabComplete("@materials") String item,
    @TabComplete("@amount") int amount
) { ... }

// Static list + custom method example
@SubCommand(name = "mode")
public void mode(
    CommandSender sender,
    @TabComplete("@players") Player target,
    @TabComplete("creative,survival,adventure,spectator") String mode
) { ... }

@SubCommand(name = "kit")
public void kit(
    CommandSender sender,
    @TabComplete("@players") Player target,
    @TabComplete("getAvailableKits") String kitName
) { ... }

public List<String> getAvailableKits() {
    return Arrays.asList("starter", "warrior", "archer", "mage", "builder");
}
```

## commands.yml (Auto-generated, User-editable)

A single `commands.yml` is created in your plugin data folder and auto-updated as commands are registered. Users can:
- Add/remove aliases for root commands and subcommands
- Enable/disable commands/subcommands
- Override descriptions, usage, and messages per command

Example structure:

```yaml
commands:
  example:
    description: Example command
    aliases: ["ex", "demo"]
    permission: "myplugin.example"
    enabled: true

    # command-scoped messages
    messages:
      noPermission: "&cYou don't have permission to use this command."
      invalidArguments: "&cInvalid arguments. Usage: {usage}"
      playerOnly: "&cThis command can only be used by players."
      helpHeader: "&e===== &6{command} Help &e====="
      helpFooter: "&7Use &e/{command} <subcommand> &7to execute a command."
      helpFormat: "&e/{command} {subcommand} &8- &7{description}"
      helpNoPermissionFormat: "&8/{command} {subcommand} &8- &8{description} &8(No Permission)"

    subcommands:
      default:
        description: Default command action
        aliases: []            # optional aliases for default (uncommon)
        permission: ""
        enabled: true
        usage: ""

      reload:
        description: Reload configs
        aliases: ["rl"]        # you can add more here and they will work
        permission: "myplugin.example.reload"
        enabled: true
        usage: "/example reload"

      kit:
        description: Give a kit
        aliases: ["gk"]        # new alias; tab-completes and executes
        permission: "myplugin.example.kit"
        enabled: true
        usage: "/example kit <player> <kit>"
```

**Notes:**
- Subcommand aliases added here are recognized both for execution and tab completion
- If a subcommand is unknown or an alias doesn't match, the framework sends the invalid-arguments message with the command usage (not the default action or help)

## Execution and Error Behavior

- **No args:**
  - Run `@Default` if present
  - Otherwise show help
- **Unknown subcommand or alias:**
  - Sends `invalidArguments` with usage (from `@Command.usage` or fallback `/<cmd> <subcommand>`)
- **Permissions:**
  - Base command permission checked first
  - Subcommand permission checked before execution
- **Player-only:**
  - If `playerOnly = true` on either the command or subcommand, console is blocked with `playerOnly` message

## Tab Completion Behavior

- First arg completion suggests all visible subcommands + subcommand aliases from `commands.yml`, filtered by permissions
- When completing later args, `@TabComplete` determines the list dynamically:
  - Built-ins are refreshed each time (e.g., `@players`)
  - Static lists are matched by prefix
  - Custom method is invoked per tab event
- If no completion is defined for a parameter, it returns empty completions for that arg

## Registering Multiple Commands

```java
commandManager.registerCommands(
    new AdminCommand(),
    new GameCommand(),
    new ExampleCommand()
);
```

## Troubleshooting

- **"Class … is not annotated with @Command"**: Add `@Command` to the class
- **Registering classes instead of instances**: Use `new MyCommand()`, not `MyCommand.class`
- **Tab completion method errors**:
  - Must be public or accessible and return `List<String>`
  - Method name must match `@TabComplete("methodName")`
- **Changing commands.yml**:
  - To reload config/aliases/messages at runtime call:
    - `commandManager.reloadMessages()` (re-reads `commands.yml`)
  - Aliases added under `subcommands.*.aliases` will immediately be recognized on next reload

## Minimal End-to-End Example

```java
@Command(name = "nun2", description = "Does nothing", aliases = {"noop2", "nothing2"})
public final class TestTwo {

    @Default
    public void defaultcommand(CommandSender sender) {
        sender.sendMessage("default");
    }

    @SubCommand(name = "noop2", description = "No-op")
    public void noop(CommandSender sender) {
        sender.sendMessage("noop2");
    }

    @SubCommand(name = "noop3", description = "No-op")
    public void noop3(CommandSender sender) {
        sender.sendMessage("noop3");
    }
}
```

With `commands.yml`:

```yaml
commands:
  nun2:
    enabled: true
    subcommands:
      noop2:
        aliases: ["fucking"]   # user-added alias, works for execution + tab
```

Now:
- `/nun2` → "default"
- `/nun2 noop2` or `/nun2 fucking` → "noop2"
- `/nun2 noop3` → "noop3"
- `/nun2 not-a-real-sub` → "Invalid arguments. Usage: /nun2 <subcommand>"

That's it — clean annotations, single config file, dynamic completions, and clear error handling.
