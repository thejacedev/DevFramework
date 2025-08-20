package xyz.thejacedev.devframework.command;

import xyz.thejacedev.devframework.config.annotation.Configurable;
import xyz.thejacedev.devframework.config.type.ConfigurationType;

/**
 * Configuration class for command system messages.
 * Users can customize these messages in their config.yml file.
 */
@Configurable(fileFormat = ConfigurationType.YAML, fileName = "command-messages.yml")
public class CommandMessages {
    
    // === General Messages ===
    public String noPermission = "&cYou don't have permission to use this command.";
    public String invalidArguments = "&cInvalid arguments. Usage: {usage}";
    public String playerOnly = "&cThis command can only be used by players.";
    public String commandNotFound = "&cCommand not found. Use &e/{command} help &cfor available commands.";
    public String subCommandNotFound = "&cSubcommand not found. Use &e/{command} help &cfor available subcommands.";
    
    // === Help Messages ===
    public String helpHeader = "&e===== &6{plugin} Commands &e=====";
    public String helpFooter = "&7Use &e/{command} <subcommand> &7to execute a command.";
    public String helpFormat = "&e/{command} {subcommand} &8- &7{description}";
    public String helpNoPermissionFormat = "&8/{command} {subcommand} &8- &8{description} &8(No Permission)";
    
    // === Error Messages ===
    public String internalError = "&cAn internal error occurred while executing this command.";
    public String playerNotFound = "&cPlayer &e{player} &cnot found.";
    public String invalidNumber = "&c'{value}' is not a valid number.";
    public String invalidBoolean = "&c'{value}' is not a valid boolean (true/false).";
    
    // === Success Messages ===
    public String commandExecuted = "&aCommand executed successfully.";
    public String configReloaded = "&aConfiguration files have been reloaded successfully!";
    
    /**
     * Formats a message with color codes and placeholders.
     * 
     * @param message The message template
     * @param placeholders Key-value pairs for placeholder replacement
     * @return Formatted message
     */
    public String format(String message, Object... placeholders) {
        String formatted = message.replace('&', '\u00A7');
        
        // Replace placeholders in pairs
        for (int i = 0; i < placeholders.length - 1; i += 2) {
            String placeholder = "{" + placeholders[i] + "}";
            String value = String.valueOf(placeholders[i + 1]);
            formatted = formatted.replace(placeholder, value);
        }
        
        return formatted;
    }
}
