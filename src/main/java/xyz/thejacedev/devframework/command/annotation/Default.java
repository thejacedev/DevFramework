package xyz.thejacedev.devframework.command.annotation;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Marks a method as the default subcommand handler.
 * This subcommand will be executed when no specific subcommand is provided.
 * 
 * Example:
 * <pre>
 * {@code
 * @Command(name = "test")
 * public class TestCommand {
 *     
 *     @Default
 *     public void help(CommandSender sender) {
 *         // This runs when someone types just "/test"
 *         sender.sendMessage("Test command help");
 *     }
 *     
 *     @SubCommand(name = "reload")
 *     public void reload(CommandSender sender) {
 *         // This runs when someone types "/test reload"
 *     }
 * }
 * }
 * </pre>
 */
@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
public @interface Default {
    /**
     * Description of the default action
     */
    String description() default "Default command action";
    
    /**
     * Permission required for the default action
     */
    String permission() default "";
    
    /**
     * Whether the default action requires a player (console can't use it)
     */
    boolean playerOnly() default false;
}
