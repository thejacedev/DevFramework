package xyz.thejacedev.devframework.config.yaml;

import com.google.common.collect.ArrayListMultimap;
import com.google.common.collect.Multimap;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.minimessage.MiniMessage;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.Registry;
import org.bukkit.attribute.Attribute;
import org.bukkit.attribute.AttributeModifier;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.EquipmentSlotGroup;
import org.bukkit.inventory.ItemFlag;
import org.bukkit.inventory.ItemRarity;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.inventory.meta.components.EquippableComponent;
import org.bukkit.inventory.meta.components.UseCooldownComponent;

import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * Direct serializer/deserializer for Bukkit ItemStack to a human-friendly YAML map.
 *
 * Format (example):
 *   type: DIAMOND_SWORD
 *   amount: 1
 *   name: <green>Excalibur
 *   lore:
 *     - <gray>A legendary blade</gray>
 *   glint: true
 *   unbreakable: true
 *   rarity: EPIC
 *   flags: [HIDE_ENCHANTS, HIDE_ATTRIBUTES]
 *   enchants:
 *     SHARPNESS: 5
 *   max_stack_size: 64
 *   item_model: minecraft:my_model
 *   tooltip_style: minecraft:my_style
 *   equippable:
 *     slot: HEAD
 *     dispensable: true
 *     swappable: true
 *     damage_on_hurt: false
 *     equip_on_interact: false
 *   cooldown:
 *     seconds: 1.5
 *     group: minecraft:my_group
 */
public final class ItemStackYamlAdapter {
    private static final MiniMessage MINI_MESSAGE = MiniMessage.miniMessage();
    
    private ItemStackYamlAdapter() {}

    public static Map<String, Object> toYamlMap(ItemStack itemStack) {
        Map<String, Object> out = new LinkedHashMap<>();
        
        out.put("type", itemStack.getType().name());
        out.put("amount", itemStack.getAmount());

        if (itemStack.hasItemMeta()) {
            ItemMeta meta = itemStack.getItemMeta();
            
            // custom name
            if (meta.hasCustomName()) {
                Component component = meta.customName();
                if (component != null) {
                    String mini = MINI_MESSAGE.serialize(component);
                    out.put("name", mini);
                }
            }

            // lore
            if (meta.hasLore()) {
                List<Component> components = meta.lore();
                if (components != null) {
                    List<String> miniLore = new ArrayList<>();
                    for (Component comp : components) {
                        miniLore.add(MINI_MESSAGE.serialize(comp));
                    }
                    if (!miniLore.isEmpty()) out.put("lore", miniLore);
                }
            }

            // glint override
            if (meta.hasEnchantmentGlintOverride()) {
                Boolean glint = meta.getEnchantmentGlintOverride();
                if (glint != null) out.put("glint", glint);
            }

            // hide tooltip
            if (meta.isHideTooltip()) {
                out.put("hide_tooltip", true);
            }

            // unbreakable
            if (meta.isUnbreakable()) {
                out.put("unbreakable", true);
            }

            // rarity
            if (meta.hasRarity()) {
                ItemRarity rarity = meta.getRarity();
                out.put("rarity", rarity.name());
            }

            // max stack size
            if (meta.hasMaxStackSize()) {
                out.put("max_stack_size", meta.getMaxStackSize());
            }

            // item model
            if (meta.hasItemModel()) {
                NamespacedKey key = meta.getItemModel();
                if (key != null) out.put("item_model", key.toString());
            }

            // tooltip style
            if (meta.hasTooltipStyle()) {
                NamespacedKey key = meta.getTooltipStyle();
                if (key != null) out.put("tooltip_style", key.toString());
            }

            // flags
            if (!meta.getItemFlags().isEmpty()) {
                List<String> flags = new ArrayList<>();
                for (ItemFlag flag : meta.getItemFlags()) {
                    flags.add(flag.name());
                }
                out.put("flags", flags);
            }

            // enchants
            if (meta.hasEnchants()) {
                Map<Enchantment, Integer> enchMap = meta.getEnchants();
                if (!enchMap.isEmpty()) {
                    Map<String, Integer> outEnch = new LinkedHashMap<>();
                    for (Map.Entry<Enchantment, Integer> e : enchMap.entrySet()) {
                        outEnch.put(e.getKey().getKey().toString(), e.getValue());
                    }
                    out.put("enchants", outEnch);
                }
            }

            // attribute modifiers
            if (meta.hasAttributeModifiers()) {
                Multimap<Attribute, AttributeModifier> multimap = meta.getAttributeModifiers();
                if (multimap != null && !multimap.isEmpty()) {
                    Map<String, List<Map<String, Object>>> outAttrs = new LinkedHashMap<>();
                    for (Map.Entry<Attribute, Collection<AttributeModifier>> e : multimap.asMap().entrySet()) {
                        String attrKey = e.getKey().getKey().toString();
                        List<Map<String, Object>> modsOut = new ArrayList<>();
                        for (AttributeModifier mod : e.getValue()) {
                            Map<String, Object> mOut = new LinkedHashMap<>();
                            mOut.put("key", mod.getKey().toString());
                            mOut.put("amount", mod.getAmount());
                            mOut.put("operation", mod.getOperation().name());
                            mOut.put("slot", mod.getSlotGroup().toString());
                            modsOut.add(mOut);
                        }
                        if (!modsOut.isEmpty()) outAttrs.put(attrKey, modsOut);
                    }
                    if (!outAttrs.isEmpty()) out.put("attributes", outAttrs);
                }
            }

            // use remainder
            if (meta.hasUseRemainder()) {
                ItemStack remainder = meta.getUseRemainder();
                if (remainder != null) {
                    out.put("use_remainder", toYamlMap(remainder));
                }
            }

            // cooldown component
            if (meta.hasUseCooldown()) {
                UseCooldownComponent cd = meta.getUseCooldown();
                Map<String, Object> cdOut = new LinkedHashMap<>();
                cdOut.put("seconds", cd.getCooldownSeconds());
                NamespacedKey group = cd.getCooldownGroup();
                if (group != null) cdOut.put("group", group.toString());
                out.put("cooldown", cdOut);
            }

            // equippable component
            if (meta.hasEquippable()) {
                EquippableComponent eq = meta.getEquippable();
                Map<String, Object> eqOut = new LinkedHashMap<>();
                eqOut.put("slot", eq.getSlot().name());
                if (eq.isDispensable()) eqOut.put("dispensable", true);
                if (eq.isSwappable()) eqOut.put("swappable", true);
                if (eq.isDamageOnHurt()) eqOut.put("damage_on_hurt", true);
                if (eq.isEquipOnInteract()) eqOut.put("equip_on_interact", true);
                NamespacedKey model = eq.getModel();
                if (model != null) eqOut.put("model", model.toString());
                NamespacedKey camera = eq.getCameraOverlay();
                if (camera != null) eqOut.put("camera_overlay", camera.toString());
                out.put("equippable", eqOut);
            }
        }
        
        return out;
    }

    public static ItemStack fromYamlMap(Map<String, Object> map) {
        String typeName = String.valueOf(map.get("type"));
        Material material = Material.valueOf(typeName);
        int amount = map.containsKey("amount") ? ((Number) map.get("amount")).intValue() : 1;
        ItemStack stack = ItemStack.of(material, amount);

        ItemMeta meta = stack.getItemMeta();
        if (meta != null) {
            // name
            if (map.containsKey("name")) {
                Component component = MINI_MESSAGE.deserialize(String.valueOf(map.get("name")));
                meta.customName(component);
            }

            // lore
            if (map.containsKey("lore")) {
                @SuppressWarnings("unchecked")
                List<String> loreStrings = (List<String>) map.get("lore");
                List<Component> components = new ArrayList<>();
                for (String s : loreStrings) {
                    components.add(MINI_MESSAGE.deserialize(s));
                }
                meta.lore(components);
            }

            // glint
            if (map.containsKey("glint")) {
                meta.setEnchantmentGlintOverride((Boolean) map.get("glint"));
            }

            // hide tooltip
            if (map.containsKey("hide_tooltip")) {
                meta.setHideTooltip(Boolean.TRUE.equals(map.get("hide_tooltip")));
            }

            // unbreakable
            if (map.containsKey("unbreakable")) {
                meta.setUnbreakable(Boolean.TRUE.equals(map.get("unbreakable")));
            }

            // rarity
            if (map.containsKey("rarity")) {
                ItemRarity rarity = ItemRarity.valueOf(String.valueOf(map.get("rarity")).toUpperCase(Locale.ROOT));
                meta.setRarity(rarity);
            }

            // max stack size
            if (map.containsKey("max_stack_size")) {
                meta.setMaxStackSize(((Number) map.get("max_stack_size")).intValue());
            }

            // item model
            if (map.containsKey("item_model")) {
                NamespacedKey key = NamespacedKey.fromString(String.valueOf(map.get("item_model")));
                meta.setItemModel(key);
            }

            // tooltip style
            if (map.containsKey("tooltip_style")) {
                NamespacedKey key = NamespacedKey.fromString(String.valueOf(map.get("tooltip_style")));
                meta.setTooltipStyle(key);
            }

            // flags
            if (map.containsKey("flags")) {
                @SuppressWarnings("unchecked")
                List<String> flags = (List<String>) map.get("flags");
                ItemFlag[] flagArray = new ItemFlag[flags.size()];
                for (int i = 0; i < flags.size(); i++) {
                    flagArray[i] = ItemFlag.valueOf(flags.get(i));
                }
                meta.addItemFlags(flagArray);
            }

            // enchants
            if (map.containsKey("enchants")) {
                @SuppressWarnings("unchecked")
                Map<String, Object> ench = (Map<String, Object>) map.get("enchants");
                for (Map.Entry<String, Object> e : ench.entrySet()) {
                    NamespacedKey key = NamespacedKey.fromString(e.getKey());
                    Enchantment enchObj = Enchantment.getByKey(key);
                    if (enchObj != null) {
                        int level = ((Number) e.getValue()).intValue();
                        meta.addEnchant(enchObj, level, true);
                    }
                }
            }

            // attributes
            if (map.containsKey("attributes")) {
                @SuppressWarnings("unchecked")
                Map<String, List<Map<String, Object>>> attrs = (Map<String, List<Map<String, Object>>>) map.get("attributes");
                Multimap<Attribute, AttributeModifier> multimap = ArrayListMultimap.create();

                for (Map.Entry<String, List<Map<String, Object>>> e : attrs.entrySet()) {
                    NamespacedKey key = NamespacedKey.fromString(e.getKey());
                    Attribute attribute = Registry.ATTRIBUTE.get(key);
                    if (attribute == null) continue;
                    for (Map<String, Object> modMap : e.getValue()) {
                        String modKeyStr = String.valueOf(modMap.get("key"));
                        NamespacedKey modKey = NamespacedKey.fromString(modKeyStr);
                        double amount1 = ((Number) modMap.getOrDefault("amount", 0)).doubleValue();
                        String opStr = String.valueOf(modMap.getOrDefault("operation", "ADD_NUMBER"));
                        AttributeModifier.Operation op = AttributeModifier.Operation.valueOf(opStr);
                        String slotStr = String.valueOf(modMap.getOrDefault("slot", "ANY"));
                        EquipmentSlotGroup slotGrp;
                        try {
                            slotGrp = EquipmentSlotGroup.getByName(slotStr);
                        } catch (Exception e1) {
                            slotGrp = EquipmentSlotGroup.ANY; // fallback
                        }
                        AttributeModifier modifier = new AttributeModifier(modKey, amount1, op, slotGrp);
                        multimap.put(attribute, modifier);
                    }
                }
                meta.setAttributeModifiers(multimap);
            }

            // use remainder
            if (map.containsKey("use_remainder")) {
                @SuppressWarnings("unchecked")
                Map<String, Object> remainderMap = (Map<String, Object>) map.get("use_remainder");
                ItemStack remainder = fromYamlMap(remainderMap);
                meta.setUseRemainder(remainder);
            }

            // cooldown
            if (map.containsKey("cooldown")) {
                @SuppressWarnings("unchecked")
                Map<String, Object> cdMap = (Map<String, Object>) map.get("cooldown");
                UseCooldownComponent cd = meta.getUseCooldown();
                if (cdMap.containsKey("seconds")) {
                    cd.setCooldownSeconds(((Number) cdMap.get("seconds")).floatValue());
                }
                if (cdMap.containsKey("group")) {
                    NamespacedKey groupKey = NamespacedKey.fromString(String.valueOf(cdMap.get("group")));
                    cd.setCooldownGroup(groupKey);
                }
                meta.setUseCooldown(cd);
            }

            // equippable
            if (map.containsKey("equippable")) {
                @SuppressWarnings("unchecked")
                Map<String, Object> eqMap = (Map<String, Object>) map.get("equippable");
                EquippableComponent eq = meta.getEquippable();
                if (eqMap.containsKey("slot")) {
                    EquipmentSlot slot = EquipmentSlot.valueOf(String.valueOf(eqMap.get("slot")));
                    eq.setSlot(slot);
                }
                if (eqMap.containsKey("dispensable")) {
                    eq.setDispensable(Boolean.TRUE.equals(eqMap.get("dispensable")));
                }
                if (eqMap.containsKey("swappable")) {
                    eq.setSwappable(Boolean.TRUE.equals(eqMap.get("swappable")));
                }
                if (eqMap.containsKey("damage_on_hurt")) {
                    eq.setDamageOnHurt(Boolean.TRUE.equals(eqMap.get("damage_on_hurt")));
                }
                if (eqMap.containsKey("equip_on_interact")) {
                    eq.setEquipOnInteract(Boolean.TRUE.equals(eqMap.get("equip_on_interact")));
                }
                if (eqMap.containsKey("model")) {
                    NamespacedKey modelKey = NamespacedKey.fromString(String.valueOf(eqMap.get("model")));
                    eq.setModel(modelKey);
                }
                if (eqMap.containsKey("camera_overlay")) {
                    NamespacedKey cameraKey = NamespacedKey.fromString(String.valueOf(eqMap.get("camera_overlay")));
                    eq.setCameraOverlay(cameraKey);
                }
                meta.setEquippable(eq);
            }

            stack.setItemMeta(meta);
        }

        return stack;
    }

}


