package xyz.thejacedev.devframework.command;

import java.lang.reflect.Method;
import java.lang.reflect.Parameter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import xyz.thejacedev.devframework.command.annotation.TabComplete;

/**
 * Stores information about a registered command and its subcommands.
 */
public class CommandInfo {
    private final String name;
    private final String description;
    private final String permission;
    private final String[] aliases;
    private final String usage;
    private final boolean playerOnly;
    private final Object instance;
    private final Class<?> commandClass;
    
    private final Map<String, SubCommandInfo> subCommands = new HashMap<>();
    private SubCommandInfo defaultSubCommand = null;
    
    public CommandInfo(String name, String description, String permission, String[] aliases, 
                      String usage, boolean playerOnly, Object instance, Class<?> commandClass) {
        this.name = name;
        this.description = description;
        this.permission = permission;
        this.aliases = aliases;
        this.usage = usage;
        this.playerOnly = playerOnly;
        this.instance = instance;
        this.commandClass = commandClass;
    }
    
    public void addSubCommand(SubCommandInfo subCommand) {
        subCommands.put(subCommand.getName().toLowerCase(), subCommand);
        
        // Add aliases
        for (String alias : subCommand.getAliases()) {
            subCommands.put(alias.toLowerCase(), subCommand);
        }
        
        // Set as default if specified
        if (subCommand.isDefault()) {
            defaultSubCommand = subCommand;
        }
    }
    
    public SubCommandInfo getSubCommand(String name) {
        return subCommands.get(name.toLowerCase());
    }
    
    public SubCommandInfo getDefaultSubCommand() {
        return defaultSubCommand;
    }
    
    public List<SubCommandInfo> getAllSubCommands() {
        return new ArrayList<>(subCommands.values());
    }
    
    // Getters
    public String getName() { return name; }
    public String getDescription() { return description; }
    public String getPermission() { return permission; }
    public String[] getAliases() { return aliases; }
    public String getUsage() { return usage; }
    public boolean isPlayerOnly() { return playerOnly; }
    public Object getInstance() { return instance; }
    public Class<?> getCommandClass() { return commandClass; }
    
    /**
     * Information about a subcommand.
     */
    public static class SubCommandInfo {
        private final String name;
        private final String description;
        private final String permission;
        private final String[] aliases;
        private final String usage;
        private final boolean playerOnly;
        private final boolean isDefault;
        private final Method method;
        private final Class<?>[] parameterTypes;
        private final String[] parameterCompletions;
        
        public SubCommandInfo(String name, String description, String permission, String[] aliases,
                             String usage, boolean playerOnly, boolean isDefault, Method method) {
            this.name = name;
            this.description = description;
            this.permission = permission;
            this.aliases = aliases;
            this.usage = usage;
            this.playerOnly = playerOnly;
            this.isDefault = isDefault;
            this.method = method;
            this.parameterTypes = method.getParameterTypes();
            this.parameterCompletions = extractParameterCompletions(method);
        }
        
        private String[] extractParameterCompletions(Method method) {
            Parameter[] parameters = method.getParameters();
            String[] completions = new String[parameters.length];
            
            for (int i = 0; i < parameters.length; i++) {
                TabComplete tabComplete = parameters[i].getAnnotation(TabComplete.class);
                if (tabComplete != null) {
                    completions[i] = tabComplete.value();
                } else {
                    // Auto-detect some common types
                    Class<?> type = parameters[i].getType();
                    if (type == org.bukkit.entity.Player.class) {
                        completions[i] = "@players";
                    } else if (type == int.class || type == Integer.class) {
                        completions[i] = "@amount";
                    } else if (type == boolean.class || type == Boolean.class) {
                        completions[i] = "@boolean";
                    } else {
                        completions[i] = null; // No completion
                    }
                }
            }
            
            return completions;
        }
        
        // Getters
        public String getName() { return name; }
        public String getDescription() { return description; }
        public String getPermission() { return permission; }
        public String[] getAliases() { return aliases; }
        public String getUsage() { return usage; }
        public boolean isPlayerOnly() { return playerOnly; }
        public boolean isDefault() { return isDefault; }
        public Method getMethod() { return method; }
        public Class<?>[] getParameterTypes() { return parameterTypes; }
        public String[] getParameterCompletions() { return parameterCompletions; }
    }
}
