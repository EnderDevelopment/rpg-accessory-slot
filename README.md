# RPG Accessory - Custom Accessory Slot Minecraft Plugin

RPG Accessory is a Minecraft plugin for Paper 1.21 servers that adds a dedicated RPG accessory slot to every player, giving server owners a clean way to hand out passive-effect trinkets as quest rewards. It includes six unique accessories - Ring of Vitality, Amulet of Swiftness, Charm of the Miner, Phoenix Feather, Berserker Totem, and Ring of Fortune - that only grant their passive effects while equipped in the custom accessory GUI, and they cannot be crafted, making them ideal exclusive rewards for quests and dungeons.

## Install

1. Build the plugin with Maven (`mvn package`) or use the provided JAR. The result is `plugin.jar`.
2. Copy `plugin.jar` into your server's `plugins` folder.
3. Restart the server. The plugin registers the `/accessory` command (alias `/acc`) automatically.
4. Requirements: a Paper (or compatible) server running Minecraft 1.21 or newer, Java 21. No additional dependencies or configuration files are needed.

## Use

For players:

1. Type `/accessory` (or `/acc`, or use the 'C' hotkey if bound on your client) to open the 1-slot Accessory GUI showing the currently equipped accessory in the center slot.
2. Hold an accessory item in your main hand and right-click it, or run `/accessory equip`, to equip it. Only one accessory can be equipped at a time.
3. Click the accessory in the GUI, or run `/accessory unequip`, to unequip it. The item is returned to your inventory.
4. Run `/accessory info` to see which accessory is currently equipped.

For server owners:

1. Grant quest rewards with `/accessory give <player> <accessory>` (permission `rpgaccessory.give`, default: op). Valid accessory names: `vitality`, `swiftness`, `miner`, `phoenix`, `berserker`, `fortune`.
2. The six accessories work as follows:
   - Ring of Vitality: +4 max health (2 extra hearts) via an attribute modifier.
   - Amulet of Swiftness: +20% movement speed via an attribute modifier.
   - Charm of the Miner: permanent Haste II while equipped, re-applied automatically by a periodic task.
   - Phoenix Feather: cancels one lethal hit, saving the player at low health with Regeneration II and Fire Resistance, then burns away (consumed on use, 3-minute intended cooldown design; equipping a new feather re-enables the save).
   - Berserker Totem: +3 attack damage while the player is at or below 50% health.
   - Ring of Fortune: Luck II (luck attribute +2) while equipped.
3. Equipped state is stored per player in persistent data, so effects survive relogs: effects are cleared and re-applied on join and quit, and all modifiers are removed cleanly on unequip or server shutdown.

---

More Minecraft plugin projects by EnderDevelopment: https://github.com/EnderDevelopment

Project page: https://dash.enderdevelopment.com/community/d9365ea0-b28e-4ab4-aec7-918924aa42b3?utm_source=github&utm_medium=readme&utm_campaign=auto_publish&utm_content=d9365ea0-b28e-4ab4-aec7-918924aa42b3
