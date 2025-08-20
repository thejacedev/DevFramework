package xyz.thejacedev.devframework.builder;

import org.bukkit.Material;
import org.bukkit.attribute.Attribute;
import org.bukkit.attribute.AttributeModifier;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.EquipmentSlotGroup;
import org.bukkit.inventory.ItemFlag;
import org.bukkit.inventory.ItemRarity;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.junit.jupiter.api.AfterEach;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockbukkit.mockbukkit.MockBukkit;
import org.mockbukkit.mockbukkit.ServerMock;

class ItemBuilderTest {
    private ServerMock server;

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
    }

    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
    }

    @Test
    void testBasicItemCreation() {
        ItemStack item = ItemBuilder.of(Material.DIAMOND_SWORD)
                .amount(1)
                .name("<gradient:red:gold>Epic Sword</gradient>")
                .lore("<gray>A legendary weapon", "<yellow>Forged in fire")
                .build();

        assertEquals(Material.DIAMOND_SWORD, item.getType());
        assertEquals(1, item.getAmount());
        
        ItemMeta meta = item.getItemMeta();
        assertTrue(meta.hasCustomName());
        assertTrue(meta.hasLore());
        assertEquals(2, meta.lore().size());
    }

    @Test
    void testEnchantments() {
        ItemStack item = ItemBuilder.of(Material.DIAMOND_SWORD)
                .enchant(Enchantment.SHARPNESS, 5)
                .enchant("minecraft:fire_aspect", 2)
                .build();

        ItemMeta meta = item.getItemMeta();
        assertTrue(meta.hasEnchants());
        assertEquals(5, meta.getEnchantLevel(Enchantment.SHARPNESS));
        assertEquals(2, meta.getEnchantLevel(Enchantment.FIRE_ASPECT));
    }

    @Test
    void testItemFlags() {
        ItemStack item = ItemBuilder.of(Material.DIAMOND_SWORD)
                .flags(ItemFlag.HIDE_ENCHANTS, ItemFlag.HIDE_ATTRIBUTES)
                .glint(true)
                .unbreakable(true)
                .build();

        ItemMeta meta = item.getItemMeta();
        assertTrue(meta.hasItemFlag(ItemFlag.HIDE_ENCHANTS));
        assertTrue(meta.hasItemFlag(ItemFlag.HIDE_ATTRIBUTES));
        assertTrue(meta.hasEnchantmentGlintOverride());
        assertTrue(meta.getEnchantmentGlintOverride());
        assertTrue(meta.isUnbreakable());
    }

    @Test
    void testRarityAndMaxStack() {
        ItemStack item = ItemBuilder.of(Material.GOLDEN_APPLE)
                .rarity(ItemRarity.EPIC)
                .maxStackSize(16)
                .build();

        ItemMeta meta = item.getItemMeta();
        assertTrue(meta.hasRarity());
        assertEquals(ItemRarity.EPIC, meta.getRarity());
        assertTrue(meta.hasMaxStackSize());
        assertEquals(16, meta.getMaxStackSize());
    }

    @Test
    void testAttributes() {
        ItemStack item = ItemBuilder.of(Material.DIAMOND_SWORD)
                .attribute(Attribute.ARMOR, "myplugin:base_damage", 10.0, AttributeModifier.Operation.ADD_NUMBER, EquipmentSlotGroup.HAND)
                .attribute("minecraft:attack_speed", "myplugin:base_speed", 2.0, "ADD_NUMBER", "HAND")
                .build();

        ItemMeta meta = item.getItemMeta();
        assertTrue(meta.hasAttributeModifiers());
        assertNotNull(meta.getAttributeModifiers());
        assertFalse(meta.getAttributeModifiers().isEmpty());
    }

    @Test
    void testCooldown() {
        ItemStack item = ItemBuilder.of(Material.ENDER_PEARL)
                .cooldown(1.5f, "minecraft:ender_pearls")
                .build();

        ItemMeta meta = item.getItemMeta();
        assertTrue(meta.hasUseCooldown());
        assertEquals(1.5f, meta.getUseCooldown().getCooldownSeconds(), 0.01f);
        assertNotNull(meta.getUseCooldown().getCooldownGroup());
    }

    @Test
    void testEquippable() {
        ItemStack item = ItemBuilder.of(Material.LEATHER_HELMET)
                .equippable(EquipmentSlot.HEAD, true, true)
                .damageOnHurt(false)
                .equipOnInteract(true)
                .build();

        ItemMeta meta = item.getItemMeta();
        assertTrue(meta.hasEquippable());
        assertEquals(EquipmentSlot.HEAD, meta.getEquippable().getSlot());
        assertTrue(meta.getEquippable().isDispensable());
        assertTrue(meta.getEquippable().isSwappable());
        assertFalse(meta.getEquippable().isDamageOnHurt());
        assertTrue(meta.getEquippable().isEquipOnInteract());
    }

    @Test
    void testUseRemainder() {
        ItemStack item = ItemBuilder.of(Material.MUSHROOM_STEW)
                .useRemainder(Material.BOWL)
                .build();

        ItemMeta meta = item.getItemMeta();
        assertTrue(meta.hasUseRemainder());
        ItemStack remainder = meta.getUseRemainder();
        assertEquals(Material.BOWL, remainder.getType());
    }

    @Test
    void testBuilderChaining() {
        ItemStack item = ItemBuilder.of(Material.NETHERITE_SWORD)
                .name("<rainbow>Ultimate Sword</rainbow>")
                .lore("<gray>The most powerful weapon")
                .addLore("<red>+10 Attack Damage", "<blue>+5 Attack Speed")
                .enchant(Enchantment.SHARPNESS, 10)
                .flags(ItemFlag.HIDE_ENCHANTS)
                .unbreakable(true)
                .rarity(ItemRarity.EPIC)
                .glint(false) // Override natural enchantment glint
                .build();

        ItemMeta meta = item.getItemMeta();
        assertTrue(meta.hasCustomName());
        assertTrue(meta.hasLore());
        assertEquals(3, meta.lore().size()); // 1 original + 2 added
        assertTrue(meta.hasEnchants());
        assertTrue(meta.hasItemFlag(ItemFlag.HIDE_ENCHANTS));
        assertTrue(meta.isUnbreakable());
        assertEquals(ItemRarity.EPIC, meta.getRarity());
        assertFalse(meta.getEnchantmentGlintOverride()); // Explicitly set to false
    }

    @Test
    void testBuilderCloning() {
        ItemBuilder original = ItemBuilder.of(Material.DIAMOND_SWORD)
                .name("<gold>Original Sword</gold>")
                .enchant(Enchantment.SHARPNESS, 5);

        ItemBuilder cloned = original.clone()
                .name("<red>Cloned Sword</red>")
                .enchant(Enchantment.FIRE_ASPECT, 2);

        ItemStack originalItem = original.build();
        ItemStack clonedItem = cloned.build();

        // Verify they're different items
        assertNotEquals(originalItem.getItemMeta().customName(), clonedItem.getItemMeta().customName());
        
        // Original should only have Sharpness
        assertTrue(originalItem.getItemMeta().hasEnchant(Enchantment.SHARPNESS));
        assertFalse(originalItem.getItemMeta().hasEnchant(Enchantment.FIRE_ASPECT));
        
        // Cloned should have both
        assertTrue(clonedItem.getItemMeta().hasEnchant(Enchantment.SHARPNESS));
        assertTrue(clonedItem.getItemMeta().hasEnchant(Enchantment.FIRE_ASPECT));
    }

    @Test
    void testPreviewAndApply() {
        ItemBuilder builder = ItemBuilder.of(Material.STICK)
                .name("<green>Magic Wand</green>");

        // Preview shouldn't modify the original
        ItemStack preview1 = builder.preview();
        builder.lore("<gray>Added lore");
        ItemStack preview2 = builder.preview();

        assertNotEquals(preview1.getItemMeta().hasLore(), preview2.getItemMeta().hasLore());
        assertTrue(preview2.getItemMeta().hasLore());
        assertFalse(preview1.getItemMeta().hasLore());

        // Final build
        ItemStack final1 = builder.build();
        assertTrue(final1.getItemMeta().hasLore());
    }
}
