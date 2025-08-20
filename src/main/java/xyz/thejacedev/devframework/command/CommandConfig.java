package xyz.thejacedev.devframework.command;

import xyz.thejacedev.devframework.config.annotation.Configurable;
import xyz.thejacedev.devframework.config.type.ConfigurationType;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Configuration file for user-customizable command settings.
 * Generated automatically based on registered annotation commands.
 * Users can edit this file to add aliases and customize messages.
 */
@Configurable(fileFormat = ConfigurationType.YAML, fileName = "commands.yml")
public class CommandConfig {
    
    // Map of command name -> command configuration
    public Map<String, CommandEntry> commands = new HashMap<>();
    
    public static class CommandEntry {
        public String description = "";
        public List<String> aliases = new ArrayList<>();
        public String permission = "";
        public boolean enabled = true;
        public Map<String, SubCommandEntry> subcommands = new HashMap<>();
        
        // Custom messages for this command
        public CommandMessages messages = new CommandMessages();
        
        public static class SubCommandEntry {
            public String description = "";
            public List<String> aliases = new ArrayList<>();
            public String permission = "";
            public boolean enabled = true;
            public String usage = "";
        }
        
        public static class CommandMessages {
            public String noPermission = "&cYou don't have permission to use this command.";
            public String invalidArguments = "&cInvalid arguments. Usage: {usage}";
            public String playerOnly = "&cThis command can only be used by players.";
            public String helpHeader = "&e===== &6{command} Help &e=====";
            public String helpFooter = "&7Use &e/{command} <subcommand> &7to execute a command.";
            public String helpFormat = "&e/{command} {subcommand} &8- &7{description}";
            public String helpNoPermissionFormat = "&8/{command} {subcommand} &8- &8{description} &8(No Permission)";
        }
    }
}
