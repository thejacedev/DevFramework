package xyz.thejacedev.devframework.config;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockbukkit.mockbukkit.MockBukkit;
import org.mockbukkit.mockbukkit.ServerMock;
import org.mockbukkit.mockbukkit.plugin.PluginMock;
import xyz.thejacedev.devframework.config.annotation.Configurable;
import xyz.thejacedev.devframework.config.type.ConfigurationType;

import java.io.File;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class BasicConfigTest {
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
    void testCreateConfig() {
        File baseFolder = plugin.getDataFolder();
        ConfigManager manager = new ConfigManager(baseFolder);

        TestConfig loaded = manager.loadOrCreate(TestConfig.class);
        assertNotNull(loaded);
        assertEquals("hello", loaded.name);
        assertEquals(5, loaded.count);
        assertTrue(new File(baseFolder, "test.yml").exists());
    }

    @Test
    void testCacheConfig() {
        File baseFolder = plugin.getDataFolder();
        ConfigManager manager = new ConfigManager(baseFolder);

        TestConfig loaded = manager.loadOrCreate(TestConfig.class);
        TestConfig cached = manager.get(TestConfig.class);
        assertSame(loaded, cached);
    }

    @Configurable(fileFormat = ConfigurationType.YAML, fileName = "test.yml")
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
