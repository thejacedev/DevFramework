package xyz.thejacedev.devframework.example;

import org.bukkit.plugin.java.JavaPlugin;

import xyz.thejacedev.devframework.DevFramework;
import xyz.thejacedev.devframework.command.DevFrameworkCommandManager;
import xyz.thejacedev.devframework.config.ConfigManager;

/**
 * Example plugin showing how to integrate DevFramework with automatic command registration.
 */
public class ExamplePlugin extends JavaPlugin {
    private ConfigManager configManager;
    private DevFrameworkCommandManager commandManager;
    
    @Override
    public void onEnable() {
        // Create your ConfigManager as usual
        this.configManager = new ConfigManager(this.getDataFolder());
        
        // Initialize DevFramework - this automatically registers the reload command
        this.commandManager = DevFramework.initialize(this, configManager);
        
        // Load your configs
        ExampleConfig config = configManager.loadOrCreate(ExampleConfig.class);
        
        // Register annotation-based commands
        commandManager.registerCommand(new ExampleCommand());
        
        // Save commands.yml configuration file for user customization
        commandManager.saveCommandConfig();
        
        getLogger().info("Plugin enabled! Commands registered:");
        getLogger().info("- /" + getName().toLowerCase() + " reload - Reload configs");
        getLogger().info("- /example - Example command with subcommands");
    }
    
    @Override
    public void onDisable() {
        // Clean up DevFramework resources
        DevFramework.cleanup(this);
        
        getLogger().info("Plugin disabled!");
    }
}
