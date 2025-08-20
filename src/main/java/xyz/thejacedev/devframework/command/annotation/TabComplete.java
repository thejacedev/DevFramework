package xyz.thejacedev.devframework.command.annotation;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Marks a parameter for custom tab completion.
 * 
 * Example:
 * <pre>
 * {@code
 * @SubCommand(name = "give")
 * public void give(CommandSender sender, 
 *                  @TabComplete("@players") Player target,
 *                  @TabComplete("@materials") String item, 
 *                  @TabComplete("@amount") int amount) {
 *     // Command logic
 * }
 * }
 * </pre>
 */
@Target(ElementType.PARAMETER)
@Retention(RetentionPolicy.RUNTIME)
public @interface TabComplete {
    /**
     * The completion type or custom values.
     * 
     * Built-in types:
     * - "@players" - Online player names
     * - "@amount" - Numbers 1-64
     * - "@materials" - All material names
     * - "@boolean" - true/false
     * - "@worlds" - World names
     * 
     * Custom values:
     * - "value1,value2,value3" - Static list separated by commas
     * - "mymethod" - Call a method in the command class that returns List<String>
     */
    String value();
}
