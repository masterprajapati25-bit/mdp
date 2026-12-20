package com.starlorh.marvelfusion;

import org.bukkit.*;
import org.bukkit.entity.ArmorStand;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.Plugin;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.NamespacedKey;

final class ArmorStandMarker {
    private ArmorStandMarker() {}
    static void spawn(Plugin plugin, Location location, String id) {
        location.getWorld().spawn(location, ArmorStand.class, stand -> {
            stand.setInvisible(true);
            stand.setMarker(true);
            stand.setGravity(false);
            stand.setInvulnerable(true);
            stand.setCustomName(ChatColor.GOLD + id.toUpperCase() + " POWERBALL");
            stand.setCustomNameVisible(true);
            Material mat = switch (id) {
                case "thunder" -> Material.YELLOW_DYE;
                case "mystic" -> Material.PURPLE_DYE;
                case "gamma" -> Material.LIME_DYE;
                case "chaos" -> Material.RED_DYE;
                default -> Material.BLUE_DYE;
            };
            stand.getEquipment().setHelmet(new ItemStack(mat));
            stand.getPersistentDataContainer().set(new NamespacedKey(plugin, "ritual_powerball"), PersistentDataType.STRING, id);
        });
    }
}
