package com.enderdevelopment.plugin;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.Bukkit;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

import java.util.Locale;

public class AccessoryCommand implements org.bukkit.command.CommandExecutor, org.bukkit.command.TabCompleter {

    private final AccessoryManager manager;

    public AccessoryCommand(AccessoryManager manager) {
        this.manager = manager;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (args.length == 0) {
            if (!(sender instanceof Player player)) {
                sender.sendMessage(Component.text("Players only.", NamedTextColor.RED));
                return true;
            }
            manager.openGui(player);
            return true;
        }
        String sub = args[0].toLowerCase(Locale.ROOT);
        switch (sub) {
            case "equip" -> {
                Player player = requirePlayer(sender);
                if (player == null) return true;
                ItemStack hand = player.getInventory().getItemInMainHand();
                AccessoryType type = AccessoryType.fromItem(hand, Main.ACCESSORY_KEY);
                if (type == null) {
                    player.sendMessage(Component.text("Hold an accessory item to equip it.", NamedTextColor.RED));
                    return true;
                }
                if (manager.getEquipped(player) != null) {
                    manager.unequip(player, true);
                }
                hand.setAmount(hand.getAmount() - 1);
                player.getInventory().setItemInMainHand(hand.getAmount() > 0 ? hand : null);
                manager.equip(player, type);
            }
            case "unequip" -> {
                Player player = requirePlayer(sender);
                if (player == null) return true;
                if (manager.getEquipped(player) == null) {
                    player.sendMessage(Component.text("You have no accessory equipped.", NamedTextColor.RED));
                    return true;
                }
                manager.unequip(player, true);
            }
            case "give" -> {
                if (!sender.hasPermission("rpgaccessory.give")) {
                    sender.sendMessage(Component.text("No permission.", NamedTextColor.RED));
                    return true;
                }
                if (args.length < 3) {
                    sender.sendMessage(Component.text("Usage: /accessory give <player> <accessory>", NamedTextColor.RED));
                    return true;
                }
                Player target = Bukkit.getPlayerExact(args[1]);
                if (target == null) {
                    sender.sendMessage(Component.text("Player not found.", NamedTextColor.RED));
                    return true;
                }
                AccessoryType type;
                try {
                    type = AccessoryType.valueOf(args[2].toUpperCase(Locale.ROOT));
                } catch (IllegalArgumentException e) {
                    sender.sendMessage(Component.text("Unknown accessory. Valid: " + names(), NamedTextColor.RED));
                    return true;
                }
                target.getInventory().addItem(type.createItem()).values()
                        .forEach(left -> target.getWorld().dropItemNaturally(target.getLocation(), left));
                sender.sendMessage(Component.text("Given ", NamedTextColor.GREEN)
                        .append(Component.text(type.getDisplayName(), NamedTextColor.LIGHT_PURPLE))
                        .append(Component.text(" to " + target.getName() + " (quest reward).", NamedTextColor.GREEN)));
            }
            case "info" -> {
                Player player = requirePlayer(sender);
                if (player == null) return true;
                AccessoryType t = manager.getEquipped(player);
                if (t == null) {
                    player.sendMessage(Component.text("No accessory equipped.", NamedTextColor.YELLOW));
                } else {
                    player.sendMessage(Component.text("Equipped: ", NamedTextColor.GREEN)
                            .append(Component.text(t.getDisplayName(), NamedTextColor.LIGHT_PURPLE)));
                }
            }
            default -> sender.sendMessage(Component.text("Subcommands: equip, unequip, info, give", NamedTextColor.RED));
        }
        return true;
    }

    private Player requirePlayer(CommandSender sender) {
        if (sender instanceof Player p) return p;
        sender.sendMessage(Component.text("Players only.", NamedTextColor.RED));
        return null;
    }

    private String names() {
        StringBuilder sb = new StringBuilder();
        for (AccessoryType t : AccessoryType.values()) {
            if (!sb.isEmpty()) sb.append(", ");
            sb.append(t.name().toLowerCase(Locale.ROOT));
        }
        return sb.toString();
    }

    @Override
    public java.util.List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {
        if (args.length == 1) {
            return java.util.List.of("equip", "unequip", "info", "give").stream()
                    .filter(s -> s.startsWith(args[0].toLowerCase(Locale.ROOT))).toList();
        }
        if (args.length == 2 && args[0].equalsIgnoreCase("give")) {
            return null; // player names
        }
        if (args.length == 3 && args[0].equalsIgnoreCase("give")) {
            return names().isEmpty() ? java.util.List.of() : java.util.List.of(names().split(", "));
        }
        return java.util.List.of();
    }
}
