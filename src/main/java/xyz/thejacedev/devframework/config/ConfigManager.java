package xyz.thejacedev.devframework.config;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileWriter;
import java.io.InputStream;
import java.lang.reflect.Field;
import java.lang.reflect.ParameterizedType;
import java.lang.reflect.Type;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import org.yaml.snakeyaml.DumperOptions;
import org.yaml.snakeyaml.LoaderOptions;
import org.yaml.snakeyaml.Yaml;
import org.yaml.snakeyaml.constructor.SafeConstructor;
import org.yaml.snakeyaml.representer.Representer;

import xyz.thejacedev.devframework.DevFramework;
import xyz.thejacedev.devframework.config.annotation.Configurable;
import xyz.thejacedev.devframework.config.type.ConfigurationType;
import xyz.thejacedev.devframework.config.yaml.ItemStackYamlAdapter;

public final class ConfigManager {
    private final File baseFolder;
    private final Map<Class<?>, Object> cache = new ConcurrentHashMap<>();

    public ConfigManager(File baseFolder) {
        this.baseFolder = baseFolder;
    }

    /**
     * Reloads all cached configurations from their files.
     */
    public void reloadAll() {
        for (Map.Entry<Class<?>, Object> entry : cache.entrySet()) {
            Class<?> configClass = entry.getKey();
            try {
                Object reloadedConfig = loadOrCreate(configClass);
                cache.put(configClass, reloadedConfig);
            } catch (Exception e) {
                throw new RuntimeException("Failed to reload config: " + configClass.getSimpleName(), e);
            }
        }
    }

    public <T> T loadOrCreate(Class<T> configClass) {
        Configurable meta = configClass.getAnnotation(Configurable.class);
        if (meta == null) {
            throw new IllegalArgumentException("Missing @Configurable on " + configClass.getName());
        }

        if (meta.fileFormat() != ConfigurationType.YAML) {
            throw new UnsupportedOperationException("Only YAML is supported right now");
        }

        if (!this.baseFolder.exists()) {
            this.baseFolder.mkdirs();
        }
        File file = new File(this.baseFolder, meta.fileName());

        T instance = instantiate(configClass);

        if (!file.exists()) {
            // Save defaults from instance
            saveYaml(file, instance);
        } else {
            // Load and merge into instance
            Map<String, Object> yaml = readYaml(file);
            applyMapToObject(yaml, instance);
        }

        if (instance instanceof CachableConfig cachableConfig) {
            cachableConfig.cache();
        }
        this.cache.put(configClass, instance);
        return instance;
    }

    @SuppressWarnings("unchecked")
    public <T> T get(Class<T> configClass) {
        return (T) this.cache.get(configClass);
    }

    public <T> T reload(Class<T> configClass) {
        // simply re-run load logic; ensures cache and defaults merge
        return loadOrCreate(configClass);
    }

    private <T> T instantiate(Class<T> configClass) {
        try {
            return configClass.getDeclaredConstructor().newInstance();
        } catch (Exception e) {
            throw new IllegalStateException("Unable to instantiate config class " + configClass.getName(), e);
        }
    }

    private void saveYaml(File file, Object instance) {
        try {
            file.getParentFile().mkdirs();
            DumperOptions options = new DumperOptions();
            options.setDefaultFlowStyle(DumperOptions.FlowStyle.BLOCK);
            options.setPrettyFlow(true);
            Representer representer = new Representer(options);
            LoaderOptions loaderOptions = new LoaderOptions();
            Yaml yaml = new Yaml(new SafeConstructor(loaderOptions), representer, options);
            Map<String, Object> map = objectToMap(instance);
            try (FileWriter writer = new FileWriter(file, StandardCharsets.UTF_8)) {
                if (containsItemStackYaml(map)) {
                    writer.write(generateItemStackHelpComment());
                    writer.write(System.lineSeparator());
                }
                yaml.dump(map, writer);
            }
        } catch (Exception e) {
            throw new IllegalStateException("Failed to save YAML to " + file.getAbsolutePath(), e);
        }
    }

    private Map<String, Object> readYaml(File file) {
        try (InputStream in = new FileInputStream(file)) {
            LoaderOptions loaderOptions = new LoaderOptions();
            Yaml yaml = new Yaml(new SafeConstructor(loaderOptions));
            Object loaded = yaml.load(in);
            if (loaded instanceof Map) {
                return (Map<String, Object>) loaded;
            }
            return new LinkedHashMap<>();
        } catch (Exception e) {
            throw new IllegalStateException("Failed to read YAML from " + file.getAbsolutePath(), e);
        }
    }

    private Map<String, Object> objectToMap(Object instance) {
        Map<String, Object> result = new LinkedHashMap<>();
        for (Field field : instance.getClass().getDeclaredFields()) {
            if (java.lang.reflect.Modifier.isTransient(field.getModifiers())) {
                continue;
            }
            field.setAccessible(true);
            try {
                Object value = field.get(instance);
                result.put(field.getName(), toPlainObject(value));
            } catch (Exception ignored) {
            }
        }
        return result;
    }

    private Object toPlainObject(Object value) {
        if (value == null) return null;
        if (value instanceof String || value instanceof Number || value instanceof Boolean) return value;
        if (value.getClass().isEnum()) return String.valueOf(value);
        // Special-case Bukkit ItemStack to human-readable YAML
        try {
            Class<?> itemStackClass = Class.forName("org.bukkit.inventory.ItemStack");
            if (itemStackClass.isInstance(value)) {
                return ItemStackYamlAdapter.toYamlMap((org.bukkit.inventory.ItemStack) value);
            }
        } catch (ClassNotFoundException ignored) {
        }
        if (value.getClass().isArray()) {
            int len = java.lang.reflect.Array.getLength(value);
            java.util.List<Object> list = new java.util.ArrayList<>(len);
            for (int i = 0; i < len; i++) {
                list.add(toPlainObject(java.lang.reflect.Array.get(value, i)));
            }
            return list;
        }
        if (value instanceof Iterable<?>) {
            java.util.List<Object> list = new java.util.ArrayList<>();
            for (Object el : (Iterable<?>) value) {
                list.add(toPlainObject(el));
            }
            return list;
        }
        if (value instanceof Map<?, ?> map) {
            Map<String, Object> out = new LinkedHashMap<>();
            for (Map.Entry<?, ?> e : map.entrySet()) {
                out.put(String.valueOf(e.getKey()), toPlainObject(e.getValue()));
            }
            return out;
        }
        Map<String, Object> out = new LinkedHashMap<>();
        for (Field f : value.getClass().getDeclaredFields()) {
            if (java.lang.reflect.Modifier.isTransient(f.getModifiers()) || java.lang.reflect.Modifier.isStatic(f.getModifiers())) {
                continue;
            }
            f.setAccessible(true);
            try {
                out.put(f.getName(), toPlainObject(f.get(value)));
            } catch (Exception ignored) {}
        }
        return out;
    }

    private void applyMapToObject(Map<String, Object> yaml, Object instance) {
        Class<?> clazz = instance.getClass();
        for (Map.Entry<String, Object> entry : yaml.entrySet()) {
            try {
                Field field = clazz.getDeclaredField(entry.getKey());
                if (java.lang.reflect.Modifier.isTransient(field.getModifiers())) {
                    continue;
                }
                field.setAccessible(true);
                Object value = convertValue(entry.getValue(), field.getType(), field.getGenericType());
                field.set(instance, value);
            } catch (NoSuchFieldException ignored) {
                // ignore unknown fields
            } catch (Exception e) {
                throw new IllegalStateException("Failed applying YAML value to field " + entry.getKey(), e);
            }
        }
    }

    private Object convertValue(Object rawValue, Class<?> targetType, Type genericType) throws Exception {
        if (rawValue == null) {
            return null;
        }

        // Special-case Bukkit ItemStack from YAML map
        try {
            Class<?> itemStackClass = Class.forName("org.bukkit.inventory.ItemStack");
            if (targetType.equals(itemStackClass) && rawValue instanceof Map<?, ?> map) {
                return ItemStackYamlAdapter.fromYamlMap((Map<String, Object>) map);
            }
        } catch (ClassNotFoundException ignored) {
        }

        // Robust boolean handling (primitive and boxed)
        if (targetType == boolean.class || targetType == Boolean.class) {
            if (rawValue instanceof Boolean b) {
                return b;
            }
            if (rawValue instanceof Number n) {
                return n.intValue() != 0;
            }
            String s = String.valueOf(rawValue).trim().toLowerCase(java.util.Locale.ROOT);
            return (
                s.equals("true") || s.equals("t") || s.equals("yes") || s.equals("y") || s.equals("on") || s.equals("1")
            );
        }

        if (targetType.isEnum()) {
            return Enum.valueOf((Class<Enum>) targetType.asSubclass(Enum.class), String.valueOf(rawValue));
        }

        if (Number.class.isAssignableFrom(targetType) || targetType.isPrimitive()) {
            return coerceNumber(rawValue, targetType);
        }

        if (targetType == String.class) {
            return String.valueOf(rawValue);
        }

        if (Map.class.isAssignableFrom(targetType) && rawValue instanceof Map<?, ?> rawMap) {
            LinkedHashMap<Object, Object> result = new LinkedHashMap<>();
            Class<?> keyType = Object.class;
            Class<?> valueType = Object.class;
            if (genericType instanceof ParameterizedType p) {
                Type kt = p.getActualTypeArguments()[0];
                Type vt = p.getActualTypeArguments()[1];
                if (kt instanceof Class<?> kc) keyType = kc;
                if (vt instanceof Class<?> vc) valueType = vc;
            }
            for (Map.Entry<?, ?> e : rawMap.entrySet()) {
                Object k = e.getKey();
                Object v = e.getValue();
                Object ck = convertSimple(k, keyType);
                Object cv = convertValue(v, valueType, valueType);
                result.put(ck, cv);
            }
            return result;
        }

        if (Iterable.class.isAssignableFrom(targetType) && rawValue instanceof Iterable<?> rawList) {
            Class<?> elementType = Object.class;
            if (genericType instanceof ParameterizedType p) {
                Type et = p.getActualTypeArguments()[0];
                if (et instanceof Class<?> ec) elementType = ec;
            }
            ArrayList<Object> list = new ArrayList<>();
            for (Object el : rawList) {
                list.add(convertValue(el, elementType, elementType));
            }
            return list;
        }

        if (rawValue instanceof Map<?, ?> mapValue) {
            // Treat as POJO population
            Object obj = targetType.getDeclaredConstructor().newInstance();
            for (Map.Entry<?, ?> e : mapValue.entrySet()) {
                String fieldName = String.valueOf(e.getKey());
                try {
                    Field f = targetType.getDeclaredField(fieldName);
                    if (java.lang.reflect.Modifier.isTransient(f.getModifiers())) {
                        continue;
                    }
                    f.setAccessible(true);
                    Object converted = convertValue(e.getValue(), f.getType(), f.getGenericType());
                    f.set(obj, converted);
                } catch (NoSuchFieldException ignore) {
                    // ignore unknown
                }
            }
            return obj;
        }

        if (targetType.isInstance(rawValue)) {
            return rawValue;
        }

        // Fallback to string
        return String.valueOf(rawValue);
    }

    private boolean containsItemStackYaml(Object node) {
        if (node == null) return false;
        if (node instanceof Map<?, ?> m) {
            if (looksLikeItemStackMap(m)) return true;
            for (Object v : m.values()) {
                if (containsItemStackYaml(v)) return true;
            }
        } else if (node instanceof Iterable<?> it) {
            for (Object v : it) {
                if (containsItemStackYaml(v)) return true;
            }
        }
        return false;
    }

    private boolean looksLikeItemStackMap(Map<?, ?> m) {
        if (!m.containsKey("type")) return false;
        int hints = 0;
        String[] keys = new String[] {
            "amount","name","lore","glint","unbreakable","rarity","flags","enchants",
            "cooldown","equippable","use_remainder","item_model","tooltip_style"
        };
        for (String k : keys) if (m.containsKey(k)) hints++;
        return hints >= 1; // type + at least one known item meta key
    }

    private String generateItemStackHelpComment() {
        String nl = System.lineSeparator();
        StringBuilder sb = new StringBuilder();
        sb.append("# ItemStack YAML guide:" + nl);
        sb.append("# - type: Material enum name (e.g. DIAMOND_SWORD)" + nl);
        sb.append("# - amount: integer stack size" + nl);
        sb.append("# - name: MiniMessage string for the display name" + nl);
        sb.append("# - lore: list of MiniMessage strings" + nl);
        sb.append("# - glint: true/false to force enchantment glint" + nl);
        sb.append("# - unbreakable: true/false" + nl);
        sb.append("# - rarity: COMMON | UNCOMMON | RARE | EPIC" + nl);
        sb.append("# - flags: list of ItemFlag values (e.g. HIDE_ENCHANTS, HIDE_ATTRIBUTES, ...)" + nl);
        sb.append("# - enchants: map of enchantment keys to levels (e.g. minecraft:sharpness: 5)" + nl);
        sb.append("# - item_model: namespaced key of a custom item model" + nl);
        sb.append("# - tooltip_style: namespaced key of a tooltip style" + nl);
        sb.append("# - max_stack_size: integer 1..99 (overrides default)" + nl);
        sb.append("# - cooldown: { seconds: float, group: namespaced_key }" + nl);
        sb.append("# - equippable: { slot: HEAD|CHEST|LEGS|FEET|HAND|..., dispensable: bool, swappable: bool, damage_on_hurt: bool, equip_on_interact: bool, model: key, camera_overlay: key }" + nl);
        sb.append("# - use_remainder: nested ItemStack map to return after use" + nl);
        sb.append("# - attributes: map of attribute keys to a list of modifiers, example:" + nl);
        sb.append("#     attributes:" + nl);
        sb.append("#       minecraft:attack_damage:" + nl);
        sb.append("#         - key: myplugin:base_damage" + nl);
        sb.append("#           amount: 6.0" + nl);
        sb.append("#           operation: ADD_NUMBER | ADD_SCALAR | MULTIPLY_SCALAR_1" + nl);
        sb.append("#           slot: ANY | HAND | HEAD | CHEST | LEGS | FEET ... (EquipmentSlotGroup)" + nl);
        return sb.toString();
    }

    private Object convertSimple(Object value, Class<?> targetType) {
        if (value == null) return null;
        if (targetType.isInstance(value)) return value;
        if (targetType == String.class) return String.valueOf(value);
        if (targetType.isEnum()) {
            return Enum.valueOf((Class<Enum>) targetType.asSubclass(Enum.class), String.valueOf(value));
        }
        if (Number.class.isAssignableFrom(targetType) || targetType.isPrimitive()) {
            return coerceNumber(value, targetType);
        }
        return value;
    }

    private Object coerceNumber(Object value, Class<?> targetType) {
        if (!(value instanceof Number)) {
            try {
                value = Double.parseDouble(String.valueOf(value));
            } catch (Exception ex) {
                return 0;
            }
        }
        Number n = (Number) value;
        if (targetType == int.class || targetType == Integer.class) return n.intValue();
        if (targetType == long.class || targetType == Long.class) return n.longValue();
        if (targetType == double.class || targetType == Double.class) return n.doubleValue();
        if (targetType == float.class || targetType == Float.class) return n.floatValue();
        if (targetType == short.class || targetType == Short.class) return n.shortValue();
        if (targetType == byte.class || targetType == Byte.class) return n.byteValue();
        if (targetType == boolean.class || targetType == Boolean.class) return n.intValue() != 0;
        return n;
    }
}


