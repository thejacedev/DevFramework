package xyz.thejacedev.devframework.builder;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.List;
import java.util.Objects;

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

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.minimessage.MiniMessage;

/**
 * A comprehensive builder for creating ItemStacks with all modern Paper features.
 * Supports MiniMessage formatting, attributes, equipment slots, cooldowns, and more.
 */
public class ItemBuilder {
    private static final MiniMessage MINI_MESSAGE = MiniMessage.miniMessage();
    
    private ItemStack itemStack;
    private ItemMeta meta;

    private ItemBuilder(ItemStack itemStack) {
        this.itemStack = itemStack.clone();
        this.meta = this.itemStack.getItemMeta();
        if (this.meta == null) {
            throw new IllegalArgumentException("ItemStack must have ItemMeta");
        }
    }

    /**
     * Create a new ItemBuilder from a Material.
     */
    public static ItemBuilder of(Material material) {
        return new ItemBuilder(ItemStack.of(material));
    }

    /**
     * Create a new ItemBuilder from a Material with amount.
     */
    public static ItemBuilder of(Material material, int amount) {
        return new ItemBuilder(ItemStack.of(material, amount));
    }

    /**
     * Create a new ItemBuilder from an existing ItemStack.
     */
    public static ItemBuilder of(ItemStack itemStack) {
        return new ItemBuilder(itemStack);
    }

    /**
     * Create a new ItemBuilder with STONE (for testing).
     */
    public static ItemBuilder create() {
        return of(Material.STONE);
    }

    // === Basic Properties ===

    public ItemBuilder material(Material material) {
        this.itemStack = ItemStack.of(material, this.itemStack.getAmount());
        this.meta = this.itemStack.getItemMeta();
        return this;
    }

    public ItemBuilder amount(int amount) {
        this.itemStack.setAmount(amount);
        return this;
    }

    // === Display Name ===

    public ItemBuilder name(String miniMessage) {
        if (miniMessage == null) {
            meta.customName(null);
        } else {
            Component component = MINI_MESSAGE.deserialize(miniMessage);
            meta.customName(component);
        }
        return this;
    }

    public ItemBuilder name(Component component) {
        meta.customName(component);
        return this;
    }

    // === Lore ===

    public ItemBuilder lore(String... loreLines) {
        return lore(Arrays.asList(loreLines));
    }

    public ItemBuilder lore(List<String> loreLines) {
        if (loreLines == null || loreLines.isEmpty()) {
            meta.lore(null);
        } else {
            List<Component> components = new ArrayList<>();
            for (String line : loreLines) {
                components.add(MINI_MESSAGE.deserialize(line));
            }
            meta.lore(components);
        }
        return this;
    }

    public ItemBuilder lore(Component... loreComponents) {
        return lore(Arrays.asList(loreComponents));
    }

    public ItemBuilder lore(Collection<Component> loreComponents) {
        meta.lore(new ArrayList<>(loreComponents));
        return this;
    }

    public ItemBuilder addLore(String... additionalLines) {
        List<Component> currentLore = meta.lore();
        if (currentLore == null) {
            currentLore = new ArrayList<>();
        } else {
            currentLore = new ArrayList<>(currentLore);
        }
        
        for (String line : additionalLines) {
            currentLore.add(MINI_MESSAGE.deserialize(line));
        }
        meta.lore(currentLore);
        return this;
    }

    public ItemBuilder clearLore() {
        meta.lore(null);
        return this;
    }

    // === Visual Properties ===

    public ItemBuilder glint(boolean glint) {
        meta.setEnchantmentGlintOverride(glint);
        return this;
    }

    public ItemBuilder hideTooltip(boolean hide) {
        meta.setHideTooltip(hide);
        return this;
    }

    public ItemBuilder unbreakable(boolean unbreakable) {
        meta.setUnbreakable(unbreakable);
        return this;
    }

    public ItemBuilder rarity(ItemRarity rarity) {
        meta.setRarity(rarity);
        return this;
    }

    public ItemBuilder maxStackSize(int maxStackSize) {
        meta.setMaxStackSize(maxStackSize);
        return this;
    }

    public ItemBuilder itemModel(String namespacedKey) {
        NamespacedKey key = NamespacedKey.fromString(namespacedKey);
        meta.setItemModel(key);
        return this;
    }

    public ItemBuilder itemModel(NamespacedKey key) {
        meta.setItemModel(key);
        return this;
    }

    public ItemBuilder tooltipStyle(String namespacedKey) {
        NamespacedKey key = NamespacedKey.fromString(namespacedKey);
        meta.setTooltipStyle(key);
        return this;
    }

    public ItemBuilder tooltipStyle(NamespacedKey key) {
        meta.setTooltipStyle(key);
        return this;
    }

    // === Item Flags ===

    public ItemBuilder flags(ItemFlag... flags) {
        meta.addItemFlags(flags);
        return this;
    }

    public ItemBuilder removeFlags(ItemFlag... flags) {
        meta.removeItemFlags(flags);
        return this;
    }

    public ItemBuilder clearFlags() {
        for (ItemFlag flag : ItemFlag.values()) {
            meta.removeItemFlags(flag);
        }
        return this;
    }

    // === Enchantments ===

    public ItemBuilder enchant(Enchantment enchantment, int level) {
        meta.addEnchant(enchantment, level, true);
        return this;
    }

    public ItemBuilder enchant(String enchantmentKey, int level) {
        NamespacedKey key = NamespacedKey.fromString(enchantmentKey);
        Enchantment enchantment = Enchantment.getByKey(key);
        if (enchantment != null) {
            enchant(enchantment, level);
        }
        return this;
    }

    public ItemBuilder removeEnchantment(Enchantment enchantment) {
        meta.removeEnchant(enchantment);
        return this;
    }

    public ItemBuilder clearEnchantments() {
        meta.removeEnchantments();
        return this;
    }

    // === Attributes ===

    public ItemBuilder attribute(Attribute attribute, String modifierKey, double amount, AttributeModifier.Operation operation) {
        return attribute(attribute, modifierKey, amount, operation, EquipmentSlotGroup.ANY);
    }

    public ItemBuilder attribute(Attribute attribute, String modifierKey, double amount, AttributeModifier.Operation operation, EquipmentSlotGroup slotGroup) {
        NamespacedKey key = NamespacedKey.fromString(modifierKey);
        AttributeModifier modifier = new AttributeModifier(key, amount, operation, slotGroup);
        meta.addAttributeModifier(attribute, modifier);
        return this;
    }

    public ItemBuilder attribute(String attributeKey, String modifierKey, double amount, String operation, String slotGroup) {
        NamespacedKey attrKey = NamespacedKey.fromString(attributeKey);
        Attribute attribute = Registry.ATTRIBUTE.get(attrKey);
        if (attribute != null) {
            AttributeModifier.Operation op = AttributeModifier.Operation.valueOf(operation.toUpperCase());
            EquipmentSlotGroup slot = EquipmentSlotGroup.getByName(slotGroup.toUpperCase());
            return attribute(attribute, modifierKey, amount, op, slot);
        }
        return this;
    }

    public ItemBuilder removeAttribute(Attribute attribute) {
        meta.removeAttributeModifier(attribute);
        return this;
    }

    public ItemBuilder clearAttributes() {
        meta.setAttributeModifiers(null);
        return this;
    }

    // === Use Remainder ===

    public ItemBuilder useRemainder(ItemStack remainder) {
        meta.setUseRemainder(remainder);
        return this;
    }

    public ItemBuilder useRemainder(Material remainderMaterial) {
        return useRemainder(ItemStack.of(remainderMaterial));
    }

    // === Cooldown ===

    public ItemBuilder cooldown(float seconds) {
        UseCooldownComponent cooldown = meta.getUseCooldown();
        cooldown.setCooldownSeconds(seconds);
        meta.setUseCooldown(cooldown);
        return this;
    }

    public ItemBuilder cooldown(float seconds, String groupKey) {
        UseCooldownComponent cooldown = meta.getUseCooldown();
        cooldown.setCooldownSeconds(seconds);
        if (groupKey != null) {
            NamespacedKey key = NamespacedKey.fromString(groupKey);
            cooldown.setCooldownGroup(key);
        }
        meta.setUseCooldown(cooldown);
        return this;
    }

    public ItemBuilder cooldown(float seconds, NamespacedKey group) {
        UseCooldownComponent cooldown = meta.getUseCooldown();
        cooldown.setCooldownSeconds(seconds);
        cooldown.setCooldownGroup(group);
        meta.setUseCooldown(cooldown);
        return this;
    }

    // === Equippable ===

    public ItemBuilder equippable(EquipmentSlot slot) {
        EquippableComponent equippable = meta.getEquippable();
        equippable.setSlot(slot);
        meta.setEquippable(equippable);
        return this;
    }

    public ItemBuilder equippable(EquipmentSlot slot, boolean dispensable, boolean swappable) {
        EquippableComponent equippable = meta.getEquippable();
        equippable.setSlot(slot);
        equippable.setDispensable(dispensable);
        equippable.setSwappable(swappable);
        meta.setEquippable(equippable);
        return this;
    }

    public ItemBuilder equippableModel(String modelKey) {
        EquippableComponent equippable = meta.getEquippable();
        NamespacedKey key = NamespacedKey.fromString(modelKey);
        equippable.setModel(key);
        meta.setEquippable(equippable);
        return this;
    }

    public ItemBuilder equippableCameraOverlay(String overlayKey) {
        EquippableComponent equippable = meta.getEquippable();
        NamespacedKey key = NamespacedKey.fromString(overlayKey);
        equippable.setCameraOverlay(key);
        meta.setEquippable(equippable);
        return this;
    }

    public ItemBuilder damageOnHurt(boolean damage) {
        EquippableComponent equippable = meta.getEquippable();
        equippable.setDamageOnHurt(damage);
        meta.setEquippable(equippable);
        return this;
    }

    public ItemBuilder equipOnInteract(boolean equip) {
        EquippableComponent equippable = meta.getEquippable();
        equippable.setEquipOnInteract(equip);
        meta.setEquippable(equippable);
        return this;
    }

    // === Builder Pattern Finalization ===

    /**
     * Build the final ItemStack.
     */
    public ItemStack build() {
        itemStack.setItemMeta(meta);
        return itemStack.clone();
    }

    /**
     * Apply the current meta to the ItemStack and return this builder for chaining.
     */
    public ItemBuilder apply() {
        itemStack.setItemMeta(meta);
        return this;
    }

    /**
     * Get a preview of the current ItemStack without finalizing.
     */
    public ItemStack preview() {
        ItemStack preview = itemStack.clone();
        preview.setItemMeta(meta);
        return preview;
    }

    // === Utility Methods ===

    /**
     * Clone this builder.
     */
    public ItemBuilder clone() {
        return new ItemBuilder(this.preview());
    }

    /**
     * Reset to a basic ItemStack of the current material.
     */
    public ItemBuilder reset() {
        Material currentMaterial = itemStack.getType();
        int currentAmount = itemStack.getAmount();
        this.itemStack = ItemStack.of(currentMaterial, currentAmount);
        this.meta = this.itemStack.getItemMeta();
        return this;
    }

    @Override
    public String toString() {
        return "ItemBuilder{" +
                "material=" + itemStack.getType() +
                ", amount=" + itemStack.getAmount() +
                ", hasCustomName=" + meta.hasCustomName() +
                ", hasLore=" + meta.hasLore() +
                ", enchantments=" + meta.getEnchants().size() +
                '}';
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        ItemBuilder that = (ItemBuilder) o;
        return Objects.equals(preview(), that.preview());
    }

    @Override
    public int hashCode() {
        return Objects.hash(preview());
    }
}
