package xyz.thejacedev.devframework.command.annotation;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Marks a class as a command handler.
 * 
 * Example:
 * <pre>
 * {@code
 * @Command(name = "test", description = "Test command", permission = "myplugin.test")
 * public class TestCommand {
 *     
 *     @SubCommand(name = "reload", description = "Reload configs", permission = "myplugin.test.reload")
 *     public void reload(CommandSender sender) {
 *         // Command logic here
 *     }
 * }
 * }
 * </pre>
 */
@Target(ElementType.TYPE)
@Retention(RetentionPolicy.RUNTIME)
public @interface Command {
    /**
     * The name of the command (e.g., "test" for /test)
     */
    String name();
    
    /**
     * Description of the command
     */
    String description() default "";
    
    /**
     * Base permission required for the command
     */
    String permission() default "";
    
    /**
     * Aliases for the command
     */
    String[] aliases() default {};
    
    /**
     * Usage string for the command
     */
    String usage() default "";
    
    /**
     * Whether the command requires a player (console can't use it)
     */
    boolean playerOnly() default false;
}
