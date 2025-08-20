package xyz.thejacedev.devframework.command;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;

/**
 * Wrapper command that delegates to the annotation-based command system.
 */
public class FrameworkCommand extends Command {
    private final CommandInfo commandInfo;
    private final AnnotationCommandRegistry registry;
    
    public FrameworkCommand(CommandInfo commandInfo, AnnotationCommandRegistry registry) {
        this(commandInfo.getName(), commandInfo, registry);
    }
    
    public FrameworkCommand(String commandName, CommandInfo commandInfo, AnnotationCommandRegistry registry) {
        super(commandName);
        this.commandInfo = commandInfo;
        this.registry = registry;
        
        setDescription(commandInfo.getDescription());
        setUsage(commandInfo.getUsage());
        if (!commandInfo.getPermission().isEmpty()) {
            setPermission(commandInfo.getPermission());
        }
    }
    
    @Override
    public boolean execute(CommandSender sender, String commandLabel, String[] args) {
        return registry.executeCommand(commandInfo, sender, args);
    }
    
    @Override
    public List<String> tabComplete(CommandSender sender, String alias, String[] args) {
        List<String> completions = new ArrayList<>();
        
        // Tab complete subcommands (include aliases from commands.yml)
        if (args.length == 1) {
            String input = args[0].toLowerCase();
            
            for (CommandInfo.SubCommandInfo subCommand : commandInfo.getAllSubCommands()) {
                // Skip default command in tab completion
                if (subCommand.isDefault()) {
                    continue;
                }
                
                // Check permission
                if (!subCommand.getPermission().isEmpty() && !sender.hasPermission(subCommand.getPermission())) {
                    continue;
                }
                
                if (subCommand.getName().toLowerCase().startsWith(input)) {
                    completions.add(subCommand.getName());
                }
                
                // Add aliases
                for (String subAlias : subCommand.getAliases()) {
                    if (subAlias.toLowerCase().startsWith(input)) {
                        completions.add(subAlias);
                    }
                }
            }

            // Include aliases from commands.yml
            Map<String, String> aliasIndex = registry.getConfigSubcommandAliasIndex(commandInfo.getName());
            for (Map.Entry<String, String> e : aliasIndex.entrySet()) {
                String aliasName = e.getKey();
                String realSub = e.getValue();
                CommandInfo.SubCommandInfo sc = commandInfo.getSubCommand(realSub);
                if (sc == null || sc.isDefault()) continue;
                if (!sc.getPermission().isEmpty() && !sender.hasPermission(sc.getPermission())) continue;
                if (aliasName.startsWith(input)) {
                    completions.add(aliasName);
                }
            }
        }
        // Tab complete subcommand parameters
        else if (args.length > 1) {
            String subCommandName = args[0];
            CommandInfo.SubCommandInfo subCommand = commandInfo.getSubCommand(subCommandName);
            
            if (subCommand != null) {
                // Check permission
                if (subCommand.getPermission().isEmpty() || sender.hasPermission(subCommand.getPermission())) {
                    completions = getParameterCompletions(subCommand, args, commandInfo.getInstance());
                }
            }
        }
        
        return completions;
    }
    
    private List<String> getParameterCompletions(CommandInfo.SubCommandInfo subCommand, String[] args, Object commandInstance) {
        String[] parameterCompletions = subCommand.getParameterCompletions();
        int parameterIndex = args.length - 2; // index within user args (excludes subcommand token)
        int methodParamIndex = parameterIndex + 1; // +1 to skip first method parameter (CommandSender)
        
        // Check if we have completions for this parameter
        if (methodParamIndex >= 1 && methodParamIndex < parameterCompletions.length) {
            String completionType = parameterCompletions[methodParamIndex];
            if (completionType != null) {
                String currentInput = args[args.length - 1];
                return TabCompletionRegistry.getCompletions(completionType, commandInstance, currentInput);
            }
        }
        
        return new ArrayList<>();
    }
}
