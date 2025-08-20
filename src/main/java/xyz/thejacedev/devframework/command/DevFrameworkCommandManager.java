package xyz.thejacedev.devframework.command;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Level;

import org.bukkit.Bukkit;
import org.bukkit.command.Command;
import org.bukkit.command.CommandMap;
import org.bukkit.command.CommandSender;
import org.bukkit.plugin.java.JavaPlugin;

import xyz.thejacedev.devframework.config.ConfigManager;

/**
 * Manages dynamic command registration for DevFramework plugins.
 * Automatically registers reload commands and annotation-based commands without requiring plugin.yml modifications.
 */
public class DevFrameworkCommandManager {
    private final JavaPlugin plugin;
    private final ConfigManager configManager;
    private final String pluginName;
    private final AnnotationCommandRegistry annotationRegistry;
    
    public DevFrameworkCommandManager(JavaPlugin plugin, ConfigManager configManager) {
        this.plugin = plugin;
        this.configManager = configManager;
        this.pluginName = plugin.getName().toLowerCase();
        this.annotationRegistry = new AnnotationCommandRegistry(plugin, configManager);
        
        registerReloadCommand();
    }
    
    /**
     * Registers the reload command dynamically using reflection to access the server's CommandMap.
     */
    private void registerReloadCommand() {
        try {
            // Get the server's CommandMap using reflection
            Field commandMapField = Bukkit.getServer().getClass().getDeclaredField("commandMap");
            commandMapField.setAccessible(true);
            CommandMap commandMap = (CommandMap) commandMapField.get(Bukkit.getServer());
            
            // Create and register the reload command
            ReloadCommand reloadCommand = new ReloadCommand();
            commandMap.register(pluginName, reloadCommand);
            
            plugin.getLogger().info("Registered reload command: /" + pluginName + " reload");
            
        } catch (Exception e) {
            plugin.getLogger().log(Level.WARNING, "Failed to register reload command", e);
        }
    }
    
    /**
     * The actual reload command implementation.
     */
    private class ReloadCommand extends Command {
        
        public ReloadCommand() {
            super(pluginName);
            setDescription("Reload " + plugin.getName() + " configuration files");
            setUsage("/" + pluginName + " reload");
            setPermission(pluginName + ".reload");
        }
        
        @Override
        public boolean execute(CommandSender sender, String commandLabel, String[] args) {
            // Check permission
            if (!sender.hasPermission(getPermission())) {
                sender.sendMessage("§cYou don't have permission to use this command.");
                return true;
            }
            
            // Handle reload subcommand
            if (args.length == 0) {
                sendHelpMessage(sender);
                return true;
            }
            
            if (args[0].equalsIgnoreCase("reload")) {
                try {
                    // Reload all configs
                    configManager.reloadAll();
                    sender.sendMessage("§a" + plugin.getName() + " configuration files have been reloaded successfully!");
                    plugin.getLogger().info("Configuration reloaded by " + sender.getName());
                } catch (Exception e) {
                    sender.sendMessage("§cFailed to reload configuration: " + e.getMessage());
                    plugin.getLogger().log(Level.WARNING, "Failed to reload configuration", e);
                }
                return true;
            }
            
            sendHelpMessage(sender);
            return true;
        }
        
        private void sendHelpMessage(CommandSender sender) {
            sender.sendMessage("§e" + plugin.getName() + " Commands:");
            sender.sendMessage("§7/" + pluginName + " reload §8- §fReload configuration files");
        }
        
        @Override
        public List<String> tabComplete(CommandSender sender, String alias, String[] args) {
            if (!sender.hasPermission(getPermission())) {
                return new ArrayList<>();
            }
            
            if (args.length == 1) {
                List<String> completions = new ArrayList<>();
                String input = args[0].toLowerCase();
                
                if ("reload".startsWith(input)) {
                    completions.add("reload");
                }
                
                return completions;
            }
            
            return new ArrayList<>();
        }
    }
    
    /**
     * Registers an annotation-based command class.
     * 
     * @param commandInstance Instance of a class annotated with @Command
     */
    public void registerCommand(Object commandInstance) {
        try {
            annotationRegistry.registerCommand(commandInstance);
            // Auto-save after each command registration
            annotationRegistry.saveCommandConfig();
        } catch (IllegalArgumentException e) {
            plugin.getLogger().severe("Failed to register command: " + e.getMessage());
            plugin.getLogger().severe("Command registration help:");
            plugin.getLogger().severe("1. Make sure your class has @Command annotation: @Command(name=\"mycommand\")");
            plugin.getLogger().severe("2. Make sure you're passing an INSTANCE: new MyCommand(), not MyCommand.class");
            plugin.getLogger().severe("3. Make sure your subcommands have @SubCommand annotations");
            throw e; // Re-throw so the plugin fails to load with clear error
        }
    }
    
    /**
     * Helper method to register multiple commands at once.
     * 
     * @param commandInstances Array of command instances
     */
    public void registerCommands(Object... commandInstances) {
        for (Object command : commandInstances) {
            registerCommand(command);
        }
    }
    
    /**
     * Saves the commands.yml configuration file for user customization.
     */
    public void saveCommandConfig() {
        annotationRegistry.saveCommandConfig();
    }
    
    /**
     * Reloads command messages from configuration.
     */
    public void reloadMessages() {
        annotationRegistry.reloadMessages();
    }
    
    /**
     * Gets the annotation command registry.
     */
    public AnnotationCommandRegistry getAnnotationRegistry() {
        return annotationRegistry;
    }
    
    /**
     * Unregisters the command when the plugin is disabled.
     */
    public void unregister() {
        try {
            Field commandMapField = Bukkit.getServer().getClass().getDeclaredField("commandMap");
            commandMapField.setAccessible(true);
            CommandMap commandMap = (CommandMap) commandMapField.get(Bukkit.getServer());
            
            // Get the known commands map and remove our command
            Field knownCommandsField = commandMap.getClass().getDeclaredField("knownCommands");
            knownCommandsField.setAccessible(true);
            @SuppressWarnings("unchecked")
            java.util.Map<String, Command> knownCommands = (java.util.Map<String, Command>) knownCommandsField.get(commandMap);
            
            // Build a set of keys to remove: plugin root, reload, all registered commands and their aliases
            java.util.Set<String> keysToRemove = new java.util.HashSet<>();
            
            // Root plugin command (reload wrapper)
            keysToRemove.add(pluginName);
            keysToRemove.add(pluginName + ":reload");
            
            // Annotation-based commands: main names and aliases (both plain and namespaced)
            java.util.Set<CommandInfo> uniqueInfos = new java.util.HashSet<>(annotationRegistry.getCommands().values());
            for (CommandInfo info : uniqueInfos) {
                String base = info.getName().toLowerCase();
                keysToRemove.add(base);
                keysToRemove.add(pluginName + ":" + base);
                
                String[] aliases = info.getAliases();
                if (aliases != null) {
                    for (String alias : aliases) {
                        if (alias == null || alias.isEmpty()) continue;
                        String a = alias.toLowerCase();
                        keysToRemove.add(a);
                        keysToRemove.add(pluginName + ":" + a);
                    }
                }
            }
            
            // Remove collected keys if present
            int removed = 0;
            for (String key : keysToRemove) {
                if (knownCommands.remove(key) != null) {
                    removed++;
                }
            }
            
            plugin.getLogger().info("Unregistered " + removed + " command mappings for " + plugin.getName());
            
        } catch (Exception e) {
            plugin.getLogger().log(Level.WARNING, "Failed to unregister reload command", e);
        }
    }
}
