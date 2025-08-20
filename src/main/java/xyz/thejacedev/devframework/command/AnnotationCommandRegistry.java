package xyz.thejacedev.devframework.command;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.HashMap;
import java.util.Map;
import java.util.logging.Level;

import org.bukkit.Bukkit;
import org.bukkit.command.CommandMap;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;

import xyz.thejacedev.devframework.command.annotation.Command;
import xyz.thejacedev.devframework.command.annotation.Default;
import xyz.thejacedev.devframework.command.annotation.SubCommand;
import xyz.thejacedev.devframework.config.ConfigManager;

/**
 * Registry for annotation-based commands.
 * Scans for @Command and @SubCommand annotations and registers them dynamically.
 */
public class AnnotationCommandRegistry {
    private final JavaPlugin plugin;
    private final ConfigManager configManager;
    private final Map<String, CommandInfo> commands = new HashMap<>();
    private CommandConfig commandConfig;
    
    public AnnotationCommandRegistry(JavaPlugin plugin, ConfigManager configManager) {
        this.plugin = plugin;
        this.configManager = configManager;
        this.commandConfig = configManager.loadOrCreate(CommandConfig.class);
        // Remove separate CommandMessages - everything is now in commands.yml
    }
    
    /**
     * Registers a command class containing @Command and @SubCommand annotations.
     * 
     * @param commandInstance Instance of the command class
     */
    public void registerCommand(Object commandInstance) {
        if (commandInstance == null) {
            throw new IllegalArgumentException("Command instance cannot be null");
        }
        
        Class<?> clazz = commandInstance.getClass();
        Command commandAnnotation = clazz.getAnnotation(Command.class);
        
        if (commandAnnotation == null) {
            throw new IllegalArgumentException("Class " + clazz.getName() + " is not annotated with @Command. " +
                "Make sure your command class has the @Command annotation at the class level. " +
                "Example: @Command(name=\"mycommand\") public class MyCommand { ... }");
        }
        
        CommandInfo commandInfo = new CommandInfo(
            commandAnnotation.name(),
            commandAnnotation.description(),
            commandAnnotation.permission(),
            commandAnnotation.aliases(),
            commandAnnotation.usage(),
            commandAnnotation.playerOnly(),
            commandInstance,
            clazz
        );
        
        // Scan for subcommands and default command
        for (Method method : clazz.getDeclaredMethods()) {
            method.setAccessible(true);
            
            // Check for @SubCommand annotation
            SubCommand subCommandAnnotation = method.getAnnotation(SubCommand.class);
            if (subCommandAnnotation != null) {
                CommandInfo.SubCommandInfo subCommandInfo = new CommandInfo.SubCommandInfo(
                    subCommandAnnotation.name(),
                    subCommandAnnotation.description(),
                    subCommandAnnotation.permission(),
                    subCommandAnnotation.aliases(),
                    subCommandAnnotation.usage(),
                    subCommandAnnotation.playerOnly(),
                    false, // @SubCommand is never default
                    method
                );
                
                commandInfo.addSubCommand(subCommandInfo);
            }
            
            // Check for @Default annotation
            Default defaultAnnotation = method.getAnnotation(Default.class);
            if (defaultAnnotation != null) {
                CommandInfo.SubCommandInfo defaultSubCommand = new CommandInfo.SubCommandInfo(
                    "default", // Internal name for default command
                    defaultAnnotation.description(),
                    defaultAnnotation.permission(),
                    new String[0], // No aliases for default command
                    "", // No specific usage
                    defaultAnnotation.playerOnly(),
                    true, // This is the default command
                    method
                );
                
                commandInfo.addSubCommand(defaultSubCommand);
            }
        }
        
        commands.put(commandAnnotation.name().toLowerCase(), commandInfo);
        
        // Register aliases in our internal map
        for (String alias : commandAnnotation.aliases()) {
            commands.put(alias.toLowerCase(), commandInfo);
        }
        
        // Also register aliases with the server
        for (String alias : commandAnnotation.aliases()) {
            registerAliasWithServer(alias, commandInfo);
        }
        
        // Add to command config for user customization
        addToCommandConfig(commandInfo);
        
        // Register with server
        registerWithServer(commandInfo);
        
        plugin.getLogger().info("Registered command: /" + commandAnnotation.name() + 
                               " with " + commandInfo.getAllSubCommands().size() + " subcommands");
        plugin.getLogger().info("Command config now has " + commandConfig.commands.size() + " commands");
    }
    
    /**
     * Adds command info to the user-editable command config.
     */
    private void addToCommandConfig(CommandInfo commandInfo) {
        String commandName = commandInfo.getName();
        
        // Always update the command config to include new commands
        // This preserves user customizations for existing commands while adding new ones
        CommandConfig.CommandEntry entry;
        if (commandConfig.commands.containsKey(commandName)) {
            entry = commandConfig.commands.get(commandName);
            // Preserve user customizations but update description if needed
            if (entry.description.isEmpty()) {
                entry.description = commandInfo.getDescription();
            }
        } else {
            entry = new CommandConfig.CommandEntry();
            entry.description = commandInfo.getDescription();
            entry.permission = commandInfo.getPermission();
            
            // Add default aliases from annotation
            for (String alias : commandInfo.getAliases()) {
                entry.aliases.add(alias);
            }
            
            commandConfig.commands.put(commandName, entry);
        }
        
        // Always update/add subcommands (preserving existing user customizations)
        for (CommandInfo.SubCommandInfo subCommand : commandInfo.getAllSubCommands()) {
            if (!entry.subcommands.containsKey(subCommand.getName())) {
                CommandConfig.CommandEntry.SubCommandEntry subEntry = new CommandConfig.CommandEntry.SubCommandEntry();
                subEntry.description = subCommand.getDescription();
                subEntry.permission = subCommand.getPermission();
                subEntry.usage = subCommand.getUsage();
                
                // Add default aliases from annotation
                for (String alias : subCommand.getAliases()) {
                    subEntry.aliases.add(alias);
                }
                
                entry.subcommands.put(subCommand.getName(), subEntry);
            }
        }
    }
    
    /**
     * Registers the command with the server's CommandMap.
     */
    private void registerWithServer(CommandInfo commandInfo) {
        try {
            Field commandMapField = Bukkit.getServer().getClass().getDeclaredField("commandMap");
            commandMapField.setAccessible(true);
            CommandMap commandMap = (CommandMap) commandMapField.get(Bukkit.getServer());
            
            FrameworkCommand frameworkCommand = new FrameworkCommand(commandInfo, this);
            boolean registered = commandMap.register(plugin.getName().toLowerCase(), frameworkCommand);
            
            if (registered) {
                plugin.getLogger().info("Successfully registered /" + commandInfo.getName() + " with server");
            } else {
                plugin.getLogger().warning("Failed to register /" + commandInfo.getName() + " - command might already exist");
            }
            
        } catch (Exception e) {
            plugin.getLogger().log(Level.WARNING, "Failed to register command: " + commandInfo.getName(), e);
        }
    }
    
    /**
     * Registers an alias with the server's CommandMap.
     */
    private void registerAliasWithServer(String alias, CommandInfo commandInfo) {
        try {
            Field commandMapField = Bukkit.getServer().getClass().getDeclaredField("commandMap");
            commandMapField.setAccessible(true);
            CommandMap commandMap = (CommandMap) commandMapField.get(Bukkit.getServer());
            
            FrameworkCommand frameworkCommand = new FrameworkCommand(alias, commandInfo, this);
            boolean registered = commandMap.register(alias, plugin.getName().toLowerCase(), frameworkCommand);
            
            if (registered) {
                plugin.getLogger().info("Successfully registered alias /" + alias + " for " + commandInfo.getName());
            } else {
                plugin.getLogger().warning("Failed to register alias /" + alias + " - command might already exist");
            }
            
        } catch (Exception e) {
            plugin.getLogger().log(Level.WARNING, "Failed to register alias: " + alias, e);
        }
    }
    
    /**
     * Executes a command with the given arguments.
     */
    public boolean executeCommand(CommandInfo commandInfo, CommandSender sender, String[] args) {
        String commandName = commandInfo.getName();
        CommandConfig.CommandEntry configEntry = commandConfig.commands.get(commandName);
        
        // Check if command is enabled in config
        if (configEntry != null && !configEntry.enabled) {
            return true; // Command is disabled, silently ignore
        }
        
        // Get custom messages for this command or fall back to defaults
        CommandConfig.CommandEntry.CommandMessages customMessages = 
            (configEntry != null) ? configEntry.messages : new CommandConfig.CommandEntry.CommandMessages();
        
        // Check base command permissions
        if (!commandInfo.getPermission().isEmpty() && !sender.hasPermission(commandInfo.getPermission())) {
            sender.sendMessage(formatMessage(customMessages.noPermission));
            return true;
        }
        
        // Check if player-only and sender is not a player
        if (commandInfo.isPlayerOnly() && !(sender instanceof Player)) {
            sender.sendMessage(formatMessage(customMessages.playerOnly));
            return true;
        }
        
        // Resolve subcommand
        CommandInfo.SubCommandInfo subCommand = null;
        String[] subArgs = args;

        if (args.length == 0) {
            // No args → run default if present; otherwise show help
            subCommand = commandInfo.getDefaultSubCommand();
            if (subCommand == null) {
                showHelp(sender, commandInfo, customMessages);
                return true;
            }
        } else {
            // Try annotation-registered subcommand (by name or annotation aliases)
            subCommand = commandInfo.getSubCommand(args[0]);

            // If not found, try resolving via commands.yml aliases
            if (subCommand == null && configEntry != null) {
                String provided = args[0].toLowerCase();
                for (Map.Entry<String, CommandConfig.CommandEntry.SubCommandEntry> entry : configEntry.subcommands.entrySet()) {
                    CommandConfig.CommandEntry.SubCommandEntry sc = entry.getValue();
                    if (sc.aliases != null) {
                        for (String alias : sc.aliases) {
                            if (alias != null && alias.equalsIgnoreCase(provided)) {
                                // Map to the real subcommand by its name key in config (entry.getKey())
                                subCommand = commandInfo.getSubCommand(entry.getKey());
                                break;
                            }
                        }
                    }
                    if (subCommand != null) break;
                }
            }

            if (subCommand != null) {
                subArgs = new String[args.length - 1];
                System.arraycopy(args, 1, subArgs, 0, subArgs.length);
            } else {
                // Unknown subcommand/alias → send usage message (do NOT run default or help)
                String usage = commandInfo.getUsage() == null || commandInfo.getUsage().isEmpty()
                        ? "/" + commandInfo.getName() + " <subcommand>"
                        : commandInfo.getUsage();
                sender.sendMessage(formatMessage(customMessages.invalidArguments, "usage", usage));
                return true;
            }
        }
        
        // Check if subcommand is enabled in config
        CommandConfig.CommandEntry.SubCommandEntry subConfigEntry = null;
        if (configEntry != null) {
            subConfigEntry = configEntry.subcommands.get(subCommand.getName());
            if (subConfigEntry != null && !subConfigEntry.enabled) {
                return true; // Subcommand is disabled, silently ignore
            }
        }
        
        // Check subcommand permissions
        if (!subCommand.getPermission().isEmpty() && !sender.hasPermission(subCommand.getPermission())) {
            sender.sendMessage(formatMessage(customMessages.noPermission));
            return true;
        }
        
        // Check if subcommand is player-only
        if (subCommand.isPlayerOnly() && !(sender instanceof Player)) {
            sender.sendMessage(formatMessage(customMessages.playerOnly));
            return true;
        }
        
        // Execute subcommand
        try {
            executeSubCommand(subCommand, commandInfo.getInstance(), sender, subArgs, customMessages);
        } catch (Exception e) {
            sender.sendMessage(formatMessage(customMessages.invalidArguments));
            plugin.getLogger().log(Level.SEVERE, "Error executing command " + commandInfo.getName() + " " + subCommand.getName(), e);
        }
        
        return true;
    }
    
    /**
     * Executes a subcommand with parameter conversion.
     */
    private void executeSubCommand(CommandInfo.SubCommandInfo subCommand, Object instance, CommandSender sender, String[] args, CommandConfig.CommandEntry.CommandMessages customMessages) throws Exception {
        Method method = subCommand.getMethod();
        Class<?>[] paramTypes = subCommand.getParameterTypes();
        Object[] params = new Object[paramTypes.length];
        
        // First parameter should always be CommandSender
        if (paramTypes.length == 0 || !CommandSender.class.isAssignableFrom(paramTypes[0])) {
            throw new IllegalArgumentException("First parameter of subcommand method must be CommandSender");
        }
        
        params[0] = sender;
        
        // Convert remaining arguments
                 for (int i = 1; i < paramTypes.length; i++) {
             if (i - 1 >= args.length) {
                 // Not enough arguments provided
                 String usage = subCommand.getUsage().isEmpty() ? "/" + subCommand.getName() : subCommand.getUsage();
                 sender.sendMessage(formatMessage(customMessages.invalidArguments, "usage", usage));
                 return;
             }
             
             String arg = args[i - 1];
             params[i] = convertArgument(arg, paramTypes[i], sender, customMessages);
             
             if (params[i] == null) {
                 // Conversion failed, error message already sent
                 return;
             }
         }
        
        method.invoke(instance, params);
    }
    
    /**
     * Converts a string argument to the specified type.
     */
    private Object convertArgument(String arg, Class<?> type, CommandSender sender, CommandConfig.CommandEntry.CommandMessages customMessages) {
        try {
            if (type == String.class) {
                return arg;
            } else if (type == int.class || type == Integer.class) {
                return Integer.parseInt(arg);
            } else if (type == double.class || type == Double.class) {
                return Double.parseDouble(arg);
            } else if (type == float.class || type == Float.class) {
                return Float.parseFloat(arg);
            } else if (type == boolean.class || type == Boolean.class) {
                return Boolean.parseBoolean(arg);
                         } else if (type == Player.class) {
                 Player player = Bukkit.getPlayer(arg);
                 if (player == null) {
                     sender.sendMessage(formatMessage("&cPlayer &e{player} &cnot found.", "player", arg));
                 }
                 return player;
             }
         } catch (NumberFormatException e) {
             sender.sendMessage(formatMessage("&c'{value}' is not a valid number.", "value", arg));
             return null;
         }
        
        // Unsupported type, return string
        return arg;
    }
    
    /**
     * Shows help for a command.
     */
    private void showHelp(CommandSender sender, CommandInfo commandInfo, CommandConfig.CommandEntry.CommandMessages customMessages) {
        sender.sendMessage(formatMessage(customMessages.helpHeader, "plugin", plugin.getName(), "command", commandInfo.getName()));
        
        for (CommandInfo.SubCommandInfo subCommand : commandInfo.getAllSubCommands()) {
            boolean hasPermission = subCommand.getPermission().isEmpty() || sender.hasPermission(subCommand.getPermission());
            
            if (hasPermission) {
                sender.sendMessage(formatMessage(customMessages.helpFormat, 
                    "command", commandInfo.getName(),
                    "subcommand", subCommand.getName(),
                    "description", subCommand.getDescription()
                ));
            } else {
                sender.sendMessage(formatMessage(customMessages.helpNoPermissionFormat,
                    "command", commandInfo.getName(),
                    "subcommand", subCommand.getName(),
                    "description", subCommand.getDescription()
                ));
            }
        }
        
        sender.sendMessage(formatMessage(customMessages.helpFooter, "command", commandInfo.getName()));
    }
    
    /**
     * Formats a message with color codes and placeholders.
     */
    private String formatMessage(String message, Object... placeholders) {
        String formatted = message.replace('&', '\u00A7');
        
        // Replace placeholders in pairs
        for (int i = 0; i < placeholders.length - 1; i += 2) {
            String placeholder = "{" + placeholders[i] + "}";
            String value = String.valueOf(placeholders[i + 1]);
            formatted = formatted.replace(placeholder, value);
        }
        
        return formatted;
    }
    
    /**
     * Saves the command configuration file for user customization.
     */
    public void saveCommandConfig() {
        try {
            plugin.getLogger().info("Saving command config with " + commandConfig.commands.size() + " commands");
            
            // Force save the current command config to write all registered commands
            java.lang.reflect.Method saveMethod = configManager.getClass().getDeclaredMethod("saveYaml", java.io.File.class, Object.class);
            saveMethod.setAccessible(true);
            
            // Get the config file path
            xyz.thejacedev.devframework.config.annotation.Configurable configurable = CommandConfig.class.getAnnotation(xyz.thejacedev.devframework.config.annotation.Configurable.class);
            java.io.File configFile = new java.io.File(plugin.getDataFolder(), configurable.fileName());
            
            plugin.getLogger().info("Saving to file: " + configFile.getAbsolutePath());
            
            saveMethod.invoke(configManager, configFile, commandConfig);
            plugin.getLogger().info("Successfully saved commands.yml with " + commandConfig.commands.size() + " registered commands");
        } catch (Exception e) {
            plugin.getLogger().log(Level.WARNING, "Failed to save commands.yml configuration", e);
            e.printStackTrace();
        }
    }
    
    /**
     * Reloads command configuration from config.
     */
    public void reloadMessages() {
        this.commandConfig = configManager.loadOrCreate(CommandConfig.class);
    }
    
    /**
     * Gets all registered commands.
     */
    public Map<String, CommandInfo> getCommands() {
        return new HashMap<>(commands);
    }

    /**
     * Builds an index of subcommand alias -> real subcommand name from commands.yml for a command.
     * Used for tab completion and resolution helpers.
     */
    public Map<String, String> getConfigSubcommandAliasIndex(String commandName) {
        Map<String, String> aliasToSub = new HashMap<>();
        CommandConfig.CommandEntry entry = commandConfig.commands.get(commandName);
        if (entry == null || entry.subcommands == null) {
            return aliasToSub;
        }
        for (Map.Entry<String, CommandConfig.CommandEntry.SubCommandEntry> e : entry.subcommands.entrySet()) {
            String subName = e.getKey();
            CommandConfig.CommandEntry.SubCommandEntry sc = e.getValue();
            if (sc.aliases != null) {
                for (String alias : sc.aliases) {
                    if (alias != null && !alias.isEmpty()) {
                        aliasToSub.put(alias.toLowerCase(), subName);
                    }
                }
            }
        }
        return aliasToSub;
    }
}
