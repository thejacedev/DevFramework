package xyz.thejacedev.devframework.config;

import org.mockbukkit.mockbukkit.MockBukkit;
import org.mockbukkit.mockbukkit.ServerMock;
import org.mockbukkit.mockbukkit.plugin.PluginMock;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.minimessage.MiniMessage;
import org.bukkit.Material;
import org.bukkit.inventory.ItemFlag;
import org.bukkit.inventory.ItemRarity;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import xyz.thejacedev.devframework.config.annotation.Configurable;
import xyz.thejacedev.devframework.config.type.ConfigurationType;

import java.io.File;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class ItemStackConfigTest {
    private ServerMock server;
    private PluginMock plugin;
    private MiniMessage miniMessage;

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        plugin = MockBukkit.createMockPlugin();
        miniMessage = MiniMessage.miniMessage();
    }

    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
    }

    @Test
    void testItemStackSerialization() {
        File baseFolder = plugin.getDataFolder();
        ConfigManager manager = new ConfigManager(baseFolder);

        // Create config with ItemStack
        ItemStackConfig config = manager.loadOrCreate(ItemStackConfig.class);
        assertNotNull(config);
        assertNotNull(config.sword);
        assertEquals(Material.DIAMOND_SWORD, config.sword.getType());
        assertEquals(1, config.sword.getAmount());

        // Verify file exists and contains ItemStack comment
        File configFile = new File(baseFolder, "itemstack-test.yml");
        assertTrue(configFile.exists());
    }

    @Test
    void testItemStackReload() {
        File baseFolder = plugin.getDataFolder();
        ConfigManager manager = new ConfigManager(baseFolder);

        // Load initial config
        ItemStackConfig loaded = manager.loadOrCreate(ItemStackConfig.class);
        ItemStack originalSword = loaded.sword;
        assertNotNull(originalSword);

        // Reload config
        ItemStackConfig reloaded = manager.reload(ItemStackConfig.class);
        assertNotNull(reloaded);
        assertNotNull(reloaded.sword);
        assertEquals(Material.DIAMOND_SWORD, reloaded.sword.getType());
        assertEquals(1, reloaded.sword.getAmount());
    }

    @Test
    void testItemStackWithMeta() {
        File baseFolder = plugin.getDataFolder();
        ConfigManager manager = new ConfigManager(baseFolder);

        // Create config with complex ItemStack
        ComplexItemConfig config = manager.loadOrCreate(ComplexItemConfig.class);
        assertNotNull(config);
        assertNotNull(config.item);
        
        ItemMeta meta = config.item.getItemMeta();
        assertNotNull(meta);
        assertTrue(meta.hasCustomName());
        assertTrue(meta.hasLore());
        assertTrue(meta.hasRarity());
        assertEquals(ItemRarity.EPIC, meta.getRarity());
        assertTrue(meta.hasItemFlag(ItemFlag.HIDE_ENCHANTS));
        assertTrue(meta.isUnbreakable());
    }

    @Configurable(fileFormat = ConfigurationType.YAML, fileName = "itemstack-test.yml")
    public static class ItemStackConfig {
        public ItemStack sword = createDefaultSword();

        private static ItemStack createDefaultSword() {
            return ItemStack.of(Material.DIAMOND_SWORD, 1);
        }
    }

    @Configurable(fileFormat = ConfigurationType.YAML, fileName = "complex-item-test.yml")
    public static class ComplexItemConfig {
        public ItemStack item = createComplexItem();

        private static ItemStack createComplexItem() {
            ItemStack stack = ItemStack.of(Material.NETHERITE_SWORD, 1);
            ItemMeta meta = stack.getItemMeta();
            
            // Set name and lore using MiniMessage
            MiniMessage mm = MiniMessage.miniMessage();
            meta.customName(mm.deserialize("<gradient:red:gold>Epic Sword</gradient>"));
            meta.lore(List.of(
                mm.deserialize("<gray>A legendary weapon</gray>"),
                mm.deserialize("<yellow>Forged in the fires of the Nether</yellow>")
            ));
            
            // Set other properties
            meta.setRarity(ItemRarity.EPIC);
            meta.setUnbreakable(true);
            meta.addItemFlags(ItemFlag.HIDE_ENCHANTS, ItemFlag.HIDE_ATTRIBUTES);
            
            stack.setItemMeta(meta);
            return stack;
        }
    }
}
