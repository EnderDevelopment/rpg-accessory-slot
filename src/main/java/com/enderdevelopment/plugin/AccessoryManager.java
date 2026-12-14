package com.enderdevelopment.plugin;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.Bukkit;
import org.bukkit.NamespacedKey;
import org.bukkit.attribute.Attribute;
import org.bukkit.attribute.AttributeInstance;
import org.bukkit.attribute.AttributeModifier;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryHolder;
import org.bukkit.inventory.ItemStack;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;

public class AccessoryManager {

    public static class GuiHolder implements InventoryHolder {
        @Override
        public Inventory getInventory() {
            return null;
        }
    }

    public static final String GUI_TITLE = "Accessory Slot";

    private final Main plugin;
    private final NamespacedKey equippedKey;

    public AccessoryManager(Main plugin) {
        this.plugin = plugin;
        this.equippedKey = new NamespacedKey(plugin, "equipped_accessory");
    }

    /** Returns the currently equipped accessory type, or null. */
    public AccessoryType getEquipped(Player player) {
        String tag = player.getPersistentDataContainer().get(equippedKey, PersistentDataType.STRING);
        if (tag == null) return null;
        try {
            return AccessoryType.valueOf(tag);
        } catch (IllegalArgumentException e) {
            return null;
        }
    }

    private void setEquipped(Player player, AccessoryType type) {
        if (type == null) {
            player.getPersistentDataContainer().remove(equippedKey);
        } else {
            player.getPersistentDataContainer().set(equippedKey, PersistentDataType.STRING, type.name());
        }
    }

    /** Equips an accessory (removing any previous one back to the inventory). */
    public void equip(Player player, AccessoryType type) {
        AccessoryType old = getEquipped(player);
        if (old != null) {
            unequip(player, true);
        }
        setEquipped(player, type);
        clearEffects(player);
        applyEffects(player);
        player.sendMessage(Component.text("Equipped ", NamedTextColor.GREEN)
                .append(Component.text(type.getDisplayName(), NamedTextColor.LIGHT_PURPLE))
                .append(Component.text(".", NamedTextColor.GREEN)));
    }

    /** Removes the equipped accessory; optionally gives the item back. */
    public void unequip(Player player, boolean returnItem) {
        AccessoryType type = getEquipped(player);
        if (type == null) return;
        setEquipped(player, null);
        clearEffects(player);
        if (returnItem) {
            player.getInventory().addItem(type.createItem()).values()
                    .forEach(left -> player.getWorld().dropItemNaturally(player.getLocation(), left));
            player.sendMessage(Component.text("Unequipped ", NamedTextColor.YELLOW)
                    .append(Component.text(type.getDisplayName(), NamedTextColor.LIGHT_PURPLE))
                    .append(Component.text(".", NamedTextColor.YELLOW)));
        }
    }

    /** Removes all attribute modifiers and potion effects granted by accessories. */
    public void clearEffects(Player player) {
        clearModifier(player, Attribute.MAX_HEALTH, "acc_vitality");
        clearModifier(player, Attribute.MOVEMENT_SPEED, "acc_swiftness");
        clearModifier(player, Attribute.ATTACK_DAMAGE, "acc_berserker");
        clearModifier(player, Attribute.LUCK, "acc_fortune");
        player.removePotionEffect(PotionEffectType.HASTE);
        player.removePotionEffect(PotionEffectType.REGENERATION);
        player.removePotionEffect(PotionEffectType.FIRE_RESISTANCE);
    }

    private void clearModifier(Player player, Attribute attribute, String keyName) {
        AttributeInstance inst = player.getAttribute(attribute);
        if (inst == null) return;
        NamespacedKey key = new NamespacedKey(plugin, keyName);
        for (AttributeModifier mod : inst.getModifiers()) {
            if (key.equals(mod.getKey())) {
                inst.removeModifier(mod);
            }
        }
    }

    /** Applies the passive effects of the equipped accessory. */
    public void applyEffects(Player player) {
        AccessoryType type = getEquipped(player);
        if (type == null) return;
        switch (type) {
            case VITALITY -> addModifier(player, Attribute.MAX_HEALTH, "acc_vitality", 4.0,
                    AttributeModifier.Operation.ADD_NUMBER);
            case SWIFTNESS -> addModifier(player, Attribute.MOVEMENT_SPEED, "acc_swiftness", 0.20,
                    AttributeModifier.Operation.ADD_SCALAR);
            case MINER -> player.addPotionEffect(new PotionEffect(PotionEffectType.HASTE,
                    PotionEffect.INFINITE_DURATION, 1, true, false, true));
            case FORTUNE -> addModifier(player, Attribute.LUCK, "acc_fortune", 2.0,
                    AttributeModifier.Operation.ADD_NUMBER);
            case PHOENIX, BERSERKER -> { /* handled by events */ }
        }
    }

    private void addModifier(Player player, Attribute attribute, String keyName, double amount,
                             AttributeModifier.Operation op) {
        AttributeInstance inst = player.getAttribute(attribute);
        if (inst == null) return;
        NamespacedKey key = new NamespacedKey(plugin, keyName);
        for (AttributeModifier mod : inst.getModifiers()) {
            if (key.equals(mod.getKey())) return; // already present
        }
        inst.addModifier(new AttributeModifier(key, amount, op));
    }

    /** Re-applies Haste II for the Miner charm (called periodically). */
    public void tickMinerCharm(Player player) {
        if (getEquipped(player) == AccessoryType.MINER
                && !player.hasPotionEffect(PotionEffectType.HASTE)) {
            player.addPotionEffect(new PotionEffect(PotionEffectType.HASTE,
                    PotionEffect.INFINITE_DURATION, 1, true, false, true));
        }
    }

    /** Opens the accessory slot GUI. */
    public void openGui(Player player) {
        Inventory inv = Bukkit.createInventory(new GuiHolder(), 27, Component.text(GUI_TITLE, NamedTextColor.DARK_PURPLE));
        AccessoryType equipped = getEquipped(player);
        if (equipped == null) {
            ItemStack empty = new ItemStack(org.bukkit.Material.GRAY_STAINED_GLASS_PANE);
            org.bukkit.inventory.meta.ItemMeta meta = empty.getItemMeta();
            if (meta != null) {
                meta.displayName(Component.text("Empty Accessory Slot", NamedTextColor.GRAY));
                meta.lore(java.util.List.of(Component.text("Hold an accessory item in your hand", NamedTextColor.DARK_GRAY),
                        Component.text("and use /accessory equip, or right-click it.", NamedTextColor.DARK_GRAY)));
                empty.setItemMeta(meta);
            }
            inv.setItem(13, empty);
        } else {
            ItemStack shown = equipped.createItem();
            org.bukkit.inventory.meta.ItemMeta meta = shown.getItemMeta();
            if (meta != null) {
                meta.lore(java.util.List.of(Component.text("Click to unequip.", NamedTextColor.YELLOW)));
                shown.setItemMeta(meta);
            }
            inv.setItem(13, shown);
        }
        player.openInventory(inv);
    }

    public boolean isOurGui(Inventory inv) {
        return inv != null && inv.getHolder() instanceof GuiHolder;
    }
}
