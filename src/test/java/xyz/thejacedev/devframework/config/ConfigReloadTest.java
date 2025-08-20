package xyz.thejacedev.devframework.config;

import org.mockbukkit.mockbukkit.MockBukkit;
import org.mockbukkit.mockbukkit.ServerMock;
import org.mockbukkit.mockbukkit.plugin.PluginMock;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import xyz.thejacedev.devframework.config.annotation.Configurable;
import xyz.thejacedev.devframework.config.type.ConfigurationType;

import java.io.File;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class ConfigReloadTest {
    private ServerMock server;
    private PluginMock plugin;

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        plugin = MockBukkit.createMockPlugin();
    }

    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
    }

    @Test
    void testReloadConfig() {
        File baseFolder = plugin.getDataFolder();
        ConfigManager manager = new ConfigManager(baseFolder);

        // Load initial config
        TestConfig loaded = manager.loadOrCreate(TestConfig.class);
        assertNotNull(loaded);
        assertEquals("hello", loaded.name);
        assertEquals(5, loaded.count);

        // Reload config
        TestConfig reloaded = manager.reload(TestConfig.class);
        assertNotNull(reloaded);
        assertSame(reloaded, manager.get(TestConfig.class));
    }

    @Test
    void testReloadRefreshesCache() {
        File baseFolder = plugin.getDataFolder();
        ConfigManager manager = new ConfigManager(baseFolder);

        // Load initial config
        TestConfig loaded = manager.loadOrCreate(TestConfig.class);
        
        // Verify cache was populated
        assertNotNull(loaded.cache);
        assertEquals("a", loaded.cache.get("ONE"));
        assertEquals("a", loaded.cache.get("TWO"));

        // Reload should refresh cache
        TestConfig reloaded = manager.reload(TestConfig.class);
        assertNotNull(reloaded.cache);
        assertEquals("a", reloaded.cache.get("ONE"));
        assertEquals("a", reloaded.cache.get("TWO"));
    }

    @Configurable(fileFormat = ConfigurationType.YAML, fileName = "reload-test.yml")
    public static class TestConfig implements CachableConfig {
        public String name = "hello";
        public int count = 5;
        public Map<String, Group> groups = new HashMap<>() {{
            put("a", new Group("A", List.of("ONE", "TWO")));
        }};

        public transient Map<String, String> cache = new HashMap<>();

        @Override
        public void cache() {
            cache.clear();
            for (Map.Entry<String, Group> e : groups.entrySet()) {
                for (String item : e.getValue().items) {
                    cache.put(item, e.getKey());
                }
            }
        }
    }

    public static class Group {
        public String name;
        public List<String> items;

        public Group() {}

        public Group(String name, List<String> items) {
            this.name = name;
            this.items = items;
        }
    }
}
