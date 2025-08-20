package xyz.thejacedev.devframework.command.annotation;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Marks a method as a subcommand handler.
 * 
 * Example:
 * <pre>
 * {@code
 * @SubCommand(name = "reload", description = "Reload configurations", permission = "myplugin.reload")
 * public void reloadCommand(CommandSender sender) {
 *     // Subcommand logic here
 * }
 * 
 * @SubCommand(name = "give", description = "Give item to player", permission = "myplugin.give")
 * public void giveCommand(CommandSender sender, Player target, String item, int amount) {
 *     // Subcommand with parameters
 * }
 * }
 * </pre>
 */
@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
public @interface SubCommand {
    /**
     * The name of the subcommand (e.g., "reload" for /test reload)
     */
    String name();
    
    /**
     * Description of the subcommand
     */
    String description() default "";
    
    /**
     * Permission required for the subcommand
     */
    String permission() default "";
    
    /**
     * Aliases for the subcommand
     */
    String[] aliases() default {};
    
    /**
     * Usage string for the subcommand
     */
    String usage() default "";
    
    /**
     * Whether the subcommand requires a player (console can't use it)
     */
    boolean playerOnly() default false;
}
