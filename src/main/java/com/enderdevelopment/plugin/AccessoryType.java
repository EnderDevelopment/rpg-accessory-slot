package com.enderdevelopment.plugin;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextDecoration;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;

import java.util.List;

public enum AccessoryType {
    VITALITY("Ring of Vitality", Material.GOLD_NUGGET,
            Component.text("+4 Max Health", NamedTextColor.RED),
            "A warm band that steadies your heartbeat."),
    SWIFTNESS("Amulet of Swiftness", Material.AMETHYST_SHARD,
            Component.text("+20% Movement Speed", NamedTextColor.AQUA),
            "The wind itself rests upon this chain."),
    MINER("Charm of the Miner", Material.RAW_IRON,
            Component.text("Permanent Haste II", NamedTextColor.GOLD),
            "Hands of iron, will of stone."),
    PHOENIX("Phoenix Feather", Material.BLAZE_POWDER,
            Component.text("One-time lethal damage protection", NamedTextColor.RED),
            Component.text("On saving you: Regeneration II + Fire Resistance", NamedTextColor.GRAY),
            "From the ashes it rose, and so shall you."),
    BERSERKER("Berserker Totem", Material.BONE,
            Component.text("+3 Attack Damage below 50% Health", NamedTextColor.DARK_RED),
            "Pain is merely fuel for fury."),
    FORTUNE("Ring of Fortune", Material.EMERALD,
            Component.text("Luck II", NamedTextColor.GREEN),
            "Fate bends politely for its bearer.");

    private final String displayName;
    private final Material material;
    private final List<Component> extraLore;
    private final String flavor;

    AccessoryType(String displayName, Material material, Component effectLore, Component secondLore, String flavor) {
        this(displayName, material, List.of(effectLore, secondLore), flavor);
    }

    AccessoryType(String displayName, Material material, Component effectLore, String flavor) {
        this(displayName, material, List.of(effectLore), flavor);
    }

    AccessoryType(String displayName, Material material, List<Component> extraLore, String flavor) {
        this.displayName = displayName;
        this.material = material;
        this.extraLore = extraLore;
        this.flavor = flavor;
    }

    public String getDisplayName() {
        return displayName;
    }

    public Material getMaterial() {
        return material;
    }

    public ItemStack createItem() {
        ItemStack item = new ItemStack(material);
        ItemMeta meta = item.getItemMeta();
        if (meta == null) return item;
        meta.displayName(Component.text(displayName, NamedTextColor.LIGHT_PURPLE, TextDecoration.BOLD).decoration(TextDecoration.ITALIC, false));
        var lore = new java.util.ArrayList<Component>();
        lore.add(Component.text("Accessory", NamedTextColor.DARK_GRAY).decoration(TextDecoration.ITALIC, false));
        for (Component c : extraLore) {
            lore.add(c.decoration(TextDecoration.ITALIC, false));
        }
        lore.add(Component.text(flavor, NamedTextColor.DARK_PURPLE).decoration(TextDecoration.ITALIC, false));
        lore.add(Component.text("Right-click to equip. Quest reward only.", NamedTextColor.GRAY).decoration(TextDecoration.ITALIC, false));
        meta.lore(lore);
        meta.getPersistentDataContainer().set(Main.ACCESSORY_KEY, PersistentDataType.STRING, name());
        meta.addItemFlags(org.bukkit.inventory.ItemFlag.HIDE_ATTRIBUTES);
        item.setItemMeta(meta);
        return item;
    }

    public static AccessoryType fromItem(ItemStack item, NamespacedKey key) {
        if (item == null || !item.hasItemMeta()) return null;
        String tag = item.getItemMeta().getPersistentDataContainer().get(key, PersistentDataType.STRING);
        if (tag == null) return null;
        try {
            return valueOf(tag);
        } catch (IllegalArgumentException e) {
            return null;
        }
    }
}
