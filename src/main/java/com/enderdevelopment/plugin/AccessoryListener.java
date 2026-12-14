package com.enderdevelopment.plugin;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;

public class AccessoryListener implements Listener {

    private final Main plugin;
    private final AccessoryManager manager;

    public AccessoryListener(Main plugin, AccessoryManager manager) {
        this.plugin = plugin;
        this.manager = manager;
    }

    @EventHandler
    public void onJoin(PlayerJoinEvent event) {
        manager.clearEffects(event.getPlayer());
        manager.applyEffects(event.getPlayer());
    }

    @EventHandler
    public void onQuit(PlayerQuitEvent event) {
        manager.clearEffects(event.getPlayer());
    }

    // Equip by right-clicking an accessory item
    @EventHandler
    public void onInteract(PlayerInteractEvent event) {
        if (event.getAction() != Action.RIGHT_CLICK_AIR && event.getAction() != Action.RIGHT_CLICK_BLOCK) return;
        ItemStack item = event.getItem();
        AccessoryType type = AccessoryType.fromItem(item, Main.ACCESSORY_KEY);
        if (type == null) return;
        event.setCancelled(true);
        Player player = event.getPlayer();
        if (manager.getEquipped(player) != null) {
            player.sendMessage(Component.text("You already have an accessory equipped. Unequip it first (/accessory unequip).", NamedTextColor.RED));
            return;
        }
        item.setAmount(item.getAmount() - 1);
        player.getInventory().setItemInMainHand(item.getAmount() > 0 ? item : null);
        manager.equip(player, type);
    }

    // Phoenix Feather: block one lethal hit
    @EventHandler
    public void onLethalDamage(EntityDamageEvent event) {
        if (!(event.getEntity() instanceof Player player)) return;
        if (event.isCancelled()) return;
        if (manager.getEquipped(player) != AccessoryType.PHOENIX) return;
        double finalDamage = event.getFinalDamage();
        if (finalDamage < player.getHealth()) return;
        event.setCancelled(true);
        player.setFireTicks(0);
        player.setHealth(Math.max(1.0, player.getAttribute(org.bukkit.attribute.Attribute.MAX_HEALTH).getValue() * 0.05));
        player.addPotionEffect(new PotionEffect(PotionEffectType.REGENERATION, 20 * 60, 1, true, false, true));
        player.addPotionEffect(new PotionEffect(PotionEffectType.FIRE_RESISTANCE, 20 * 300, 0, true, false, true));
        manager.unequip(player, false);
        player.sendMessage(Component.text("The Phoenix Feather burns away, saving you from death!", NamedTextColor.GOLD));
    }

    // Berserker Totem: +3 attack damage below 50% health
    @EventHandler
    public void onAttack(EntityDamageByEntityEvent event) {
        if (!(event.getDamager() instanceof Player player)) return;
        if (manager.getEquipped(player) != AccessoryType.BERSERKER) return;
        double max = player.getAttribute(org.bukkit.attribute.Attribute.MAX_HEALTH).getValue();
        if (player.getHealth() / max <= 0.5) {
            event.setDamage(event.getDamage() + 3.0);
        }
    }

    // GUI clicks: unequip by clicking the slot
    @EventHandler
    public void onGuiClick(InventoryClickEvent event) {
        Inventory top = event.getView().getTopInventory();
        if (!manager.isOurGui(top)) return;
        event.setCancelled(true);
        if (!(event.getWhoClicked() instanceof Player player)) return;
        if (event.getClickedInventory() != top) return;
        AccessoryType equipped = manager.getEquipped(player);
        if (equipped != null && event.getSlot() == 13) {
            player.closeInventory();
            manager.unequip(player, true);
        }
    }
}
