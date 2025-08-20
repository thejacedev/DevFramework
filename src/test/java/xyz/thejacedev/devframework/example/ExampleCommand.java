package xyz.thejacedev.devframework.example;

import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import xyz.thejacedev.devframework.command.annotation.Command;
import xyz.thejacedev.devframework.command.annotation.Default;
import xyz.thejacedev.devframework.command.annotation.SubCommand;
import xyz.thejacedev.devframework.command.annotation.TabComplete;

import java.util.Arrays;
import java.util.List;

/**
 * Example command showing how to use the annotation-based command system.
 * 
 * Usage:
 * /example help - Show help
 * /example test - Test command
 * /example give <player> <item> <amount> - Give item to player
 * /example info - Player-only command
 */
@Command(
    name = "example", 
    description = "Example command for DevFramework", 
    permission = "example.use",
    aliases = {"ex", "demo"},
    usage = "/example <subcommand>"
)
public class ExampleCommand {
    
    @Default(description = "Show help for example command")
    public void help(CommandSender sender) {
        sender.sendMessage("§eExample Command Help:");
        sender.sendMessage("§7/example help - Show this help");
        sender.sendMessage("§7/example test - Test command");
        sender.sendMessage("§7/example give <player> <item> <amount> - Give item to player");
        sender.sendMessage("§7/example info - Player-only command");
    }
    
    @SubCommand(
        name = "test",
        description = "Test the command system",
        permission = "example.test"
    )
    public void test(CommandSender sender) {
        sender.sendMessage("§aTest command executed successfully!");
        sender.sendMessage("§7Sender: " + sender.getName());
        sender.sendMessage("§7Type: " + (sender instanceof Player ? "Player" : "Console"));
    }
    
    @SubCommand(
        name = "give",
        description = "Give an item to a player",
        permission = "example.give",
        usage = "/example give <player> <item> <amount>"
    )
    public void give(CommandSender sender, 
                     @TabComplete("@players") Player target, 
                     @TabComplete("@materials") String item, 
                     @TabComplete("@amount") int amount) {
        sender.sendMessage("§aGiving §e" + amount + "x " + item + " §ato §e" + target.getName());
        target.sendMessage("§aYou received §e" + amount + "x " + item + " §afrom §e" + sender.getName());
    }
    
    @SubCommand(
        name = "info",
        description = "Show player information",
        permission = "example.info",
        playerOnly = true
    )
    public void info(CommandSender sender) {
        Player player = (Player) sender;
        sender.sendMessage("§ePlayer Information:");
        sender.sendMessage("§7Name: " + player.getName());
        sender.sendMessage("§7UUID: " + player.getUniqueId());
        sender.sendMessage("§7World: " + player.getWorld().getName());
        sender.sendMessage("§7Health: " + player.getHealth() + "/" + player.getMaxHealth());
    }
    
    @SubCommand(
        name = "reload",
        description = "Reload example configurations",
        permission = "example.reload",
        aliases = {"rl"}
    )
    public void reload(CommandSender sender) {
        // This would reload configs in a real plugin
        sender.sendMessage("§aExample configurations reloaded!");
    }
    
    @SubCommand(
        name = "kit",
        description = "Give a predefined kit to a player",
        permission = "example.kit"
    )
    public void kit(CommandSender sender, 
                    @TabComplete("@players") Player target,
                    @TabComplete("getAvailableKits") String kitName) {
        sender.sendMessage("§aGiving kit §e" + kitName + " §ato §e" + target.getName());
    }
    
    @SubCommand(
        name = "mode",
        description = "Set game mode",
        permission = "example.mode"
    )
    public void mode(CommandSender sender, 
                     @TabComplete("@players") Player target,
                     @TabComplete("creative,survival,adventure,spectator") String mode) {
        sender.sendMessage("§aSet §e" + target.getName() + " §ato §e" + mode + " §amode");
    }
    
    /**
     * Custom tab completion method for kits.
     * This method is called dynamically when players tab-complete the kit parameter.
     */
    public List<String> getAvailableKits() {
        return Arrays.asList("starter", "warrior", "archer", "mage", "builder");
    }
}
