package xyz.thejacedev.devframework;

import java.util.HashMap;
import java.util.Map;

import org.bukkit.plugin.java.JavaPlugin;

import xyz.thejacedev.devframework.command.DevFrameworkCommandManager;
import xyz.thejacedev.devframework.config.ConfigManager;

/**
 * Central class for DevFramework integration.
 * Handles automatic command registration and plugin lifecycle management.
 */
public final class DevFramework {
    private static final Map<JavaPlugin, DevFrameworkCommandManager> commandManagers = new HashMap<>();
    
    private DevFramework() {}
    
    /**
     * Initializes DevFramework for a plugin with automatic command registration.
     * Call this in your plugin's onEnable() method after creating your ConfigManager.
     * 
     * @param plugin The plugin instance
     * @param configManager The plugin's ConfigManager instance
     * @return The DevFrameworkCommandManager for manual control if needed
     */
    public static DevFrameworkCommandManager initialize(JavaPlugin plugin, ConfigManager configManager) {
        DevFrameworkCommandManager commandManager = new DevFrameworkCommandManager(plugin, configManager);
        commandManagers.put(plugin, commandManager);
        return commandManager;
    }
    
    /**
     * Cleans up DevFramework resources for a plugin.
     * Call this in your plugin's onDisable() method.
     * 
     * @param plugin The plugin instance
     */
    public static void cleanup(JavaPlugin plugin) {
        DevFrameworkCommandManager commandManager = commandManagers.remove(plugin);
        if (commandManager != null) {
            commandManager.unregister();
        }
    }
    
    /**
     * Gets the command manager for a plugin, if one exists.
     * 
     * @param plugin The plugin instance
     * @return The command manager or null if not found
     */
    public static DevFrameworkCommandManager getCommandManager(JavaPlugin plugin) {
        return commandManagers.get(plugin);
    }
}
