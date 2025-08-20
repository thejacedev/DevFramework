package xyz.thejacedev.devframework.command;

import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.entity.Player;

import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Registry for tab completion providers.
 * Handles built-in completions and allows custom completion methods.
 */
public class TabCompletionRegistry {
    
    /**
     * Gets tab completions for a given completion type.
     * 
     * @param completionType The completion type (e.g., "@players", "value1,value2", "methodName")
     * @param commandInstance The command instance (for calling custom methods)
     * @param input The current input to filter completions
     * @return List of matching completions
     */
    public static List<String> getCompletions(String completionType, Object commandInstance, String input) {
        List<String> completions = new ArrayList<>();
        
        // Handle built-in completion types
        if (completionType.startsWith("@")) {
            completions = getBuiltInCompletions(completionType);
        } 
        // Handle comma-separated static values
        else if (completionType.contains(",")) {
            completions = Arrays.asList(completionType.split(","));
        }
        // Handle custom method calls
        else {
            completions = getCustomCompletions(completionType, commandInstance);
        }
        
        // Filter completions based on input
        if (input != null && !input.isEmpty()) {
            return completions.stream()
                    .filter(completion -> completion.toLowerCase().startsWith(input.toLowerCase()))
                    .collect(Collectors.toList());
        }
        
        return completions;
    }
    
    /**
     * Gets built-in completion types.
     */
    private static List<String> getBuiltInCompletions(String type) {
        switch (type.toLowerCase()) {
            case "@players":
                return Bukkit.getOnlinePlayers().stream()
                        .map(Player::getName)
                        .collect(Collectors.toList());
                        
            case "@amount":
                List<String> amounts = new ArrayList<>();
                for (int i = 1; i <= 64; i++) {
                    amounts.add(String.valueOf(i));
                }
                return amounts;
                
            case "@materials":
                return Arrays.stream(Material.values())
                        .map(material -> material.name().toLowerCase())
                        .collect(Collectors.toList());
                        
            case "@boolean":
                return Arrays.asList("true", "false");
                
            case "@worlds":
                return Bukkit.getWorlds().stream()
                        .map(World::getName)
                        .collect(Collectors.toList());
                        
            default:
                return new ArrayList<>();
        }
    }
    
    /**
     * Gets completions from a custom method in the command class.
     */
    private static List<String> getCustomCompletions(String methodName, Object commandInstance) {
        if (commandInstance == null) {
            return new ArrayList<>();
        }
        
        try {
            Method method = commandInstance.getClass().getDeclaredMethod(methodName);
            method.setAccessible(true);
            
            Object result = method.invoke(commandInstance);
            if (result instanceof List) {
                @SuppressWarnings("unchecked")
                List<String> completions = (List<String>) result;
                return completions;
            }
        } catch (Exception e) {
            // Method not found or failed to invoke, return empty list
        }
        
        return new ArrayList<>();
    }
}
