package com.starlorh.marvelfusion;

import org.bukkit.*;
import org.bukkit.block.Block;
import org.bukkit.command.*;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.event.*;
import org.bukkit.event.block.Action;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.*;
import org.bukkit.inventory.meta.*;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.util.Vector;

import java.io.File;
import java.util.*;

public final class MarvelFusionPlugin extends JavaPlugin implements Listener, CommandExecutor {
    private NamespacedKey itemKey, powerKey, thunderKey;
    private final Map<UUID, Long> thunderCooldown = new HashMap<>();
    private final Set<String> knownPowers = Set.of("thunder", "mystic", "gamma", "chaos", "warrior");

    @Override public void onEnable() {
        saveDefaultConfig();
        itemKey = new NamespacedKey(this, "fusion_item");
        powerKey = new NamespacedKey(this, "powerball");
        thunderKey = new NamespacedKey(this, "thunder_level");
        getServer().getPluginManager().registerEvents(this, this);
        Objects.requireNonNull(getCommand("fusion")).setExecutor(this);
        Objects.requireNonNull(getCommand("heart")).setExecutor(this);
        getLogger().info("MarvelFusionSMP 1.2.0 enabled. Check README for implemented scope.");
    }

    private ItemStack powerball(String id) {
        Material material = switch (id) {
            case "thunder" -> Material.YELLOW_DYE;
            case "mystic" -> Material.PURPLE_DYE;
            case "gamma" -> Material.LIME_DYE;
            case "chaos" -> Material.RED_DYE;
            default -> Material.BLUE_DYE;
        };
        ItemStack item = new ItemStack(material);
        ItemMeta meta = item.getItemMeta();
        String label = id.substring(0,1).toUpperCase(Locale.ROOT)+id.substring(1);
        meta.setDisplayName(ChatColor.GOLD + label + " Powerball");
        meta.setLore(List.of(ChatColor.DARK_GRAY + "Marvel Fusion SMP", ChatColor.YELLOW + "Ritual item"));
        meta.getPersistentDataContainer().set(itemKey, PersistentDataType.STRING, "powerball");
        meta.getPersistentDataContainer().set(powerKey, PersistentDataType.STRING, id);
        item.setItemMeta(meta);
        return item;
    }

    private boolean isPowerball(ItemStack item, String id) {
        if (item == null || !item.hasItemMeta()) return false;
        return id.equals(item.getItemMeta().getPersistentDataContainer().get(powerKey, PersistentDataType.STRING));
    }

    private ItemStack thunderBook(int level) {
        ItemStack book = new ItemStack(Material.ENCHANTED_BOOK);
        EnchantmentStorageMeta meta = (EnchantmentStorageMeta) book.getItemMeta();
        meta.setDisplayName(ChatColor.GOLD + "Thunder " + level);
        meta.setLore(List.of(ChatColor.GRAY + "Vanilla lightning on hit", ChatColor.DARK_GRAY + "Works in clear weather"));
        meta.getPersistentDataContainer().set(thunderKey, PersistentDataType.INTEGER, level);
        book.setItemMeta(meta);
        return book;
    }

    @Override public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (command.getName().equalsIgnoreCase("fusion")) {
            if (args.length == 0) { sender.sendMessage(ChatColor.GOLD + "Marvel Fusion: /fusion powerballs <player> | /fusion book thunder 255"); return true; }
            if (args[0].equalsIgnoreCase("powerballs") && args.length >= 2 && sender.hasPermission("marvelfusion.admin")) {
                Player target = Bukkit.getPlayerExact(args[1]);
                if (target == null) { sender.sendMessage(ChatColor.RED+"Player must be online."); return true; }
                for (String p : knownPowers) target.getInventory().addItem(powerball(p));
                sender.sendMessage(ChatColor.GREEN+"Gave five Powerballs to "+target.getName()); return true;
            }
            if (args[0].equalsIgnoreCase("book") && args.length >= 3 && args[1].equalsIgnoreCase("thunder")) {
                if (!(sender instanceof Player player) || !sender.hasPermission("marvelfusion.admin")) return true;
                int level;
                try { level = Integer.parseInt(args[2]); } catch (NumberFormatException ex) { sender.sendMessage(ChatColor.RED+"Level must be a number."); return true; }
                if (level != 255) { sender.sendMessage(ChatColor.RED+"This build supports the requested Thunder 255 book."); return true; }
                player.getInventory().addItem(thunderBook(level));
                sender.sendMessage(ChatColor.GOLD+"Thunder 255 book added."); return true;
            }
            sender.sendMessage(ChatColor.RED+"Usage: /fusion powerballs <player> or /fusion book thunder 255"); return true;
        }
        if (command.getName().equalsIgnoreCase("heart")) {
            if (args.length >= 3 && args[0].equalsIgnoreCase("create") && args[1].equalsIgnoreCase("world")) {
                if (!sender.hasPermission("marvelfusion.admin")) return true;
                String worldName = args[2].replaceAll("[^A-Za-z0-9_\\-]", "");
                if (worldName.isBlank()) { sender.sendMessage(ChatColor.RED+"Invalid world name."); return true; }
                World world = Bukkit.getWorld(worldName);
                if (world == null) world = new WorldCreator(worldName).environment(World.Environment.NORMAL).createWorld();
                if (world == null) { sender.sendMessage(ChatColor.RED+"World creation failed."); return true; }
                getConfig().set("dimension.world-name", worldName); saveConfig();
                sender.sendMessage(ChatColor.GREEN+"Created/loaded Heart world: "+worldName);
                if (getConfig().getBoolean("dimension.teleport-online-players-on-create", true)) {
                    final World destination = world;
                    for (Player p : Bukkit.getOnlinePlayers()) p.teleport(destination.getSpawnLocation());
                    sender.sendMessage(ChatColor.YELLOW+"Teleported all online players.");
                }
                return true;
            }
            sender.sendMessage(ChatColor.GOLD+"Usage: /heart create world <name>"); return true;
        }
        return true;
    }

    @EventHandler public void onAnvilPrepare(org.bukkit.event.inventory.PrepareAnvilEvent event) {
        ItemStack first = event.getInventory().getItem(0);
        ItemStack second = event.getInventory().getItem(1);
        if (first == null || second == null || !second.hasItemMeta()) return;
        Integer level = second.getItemMeta().getPersistentDataContainer().get(thunderKey, PersistentDataType.INTEGER);
        if (level == null || level != 255) return;
        ItemStack result = first.clone();
        ItemMeta meta = result.getItemMeta();
        meta.getPersistentDataContainer().set(thunderKey, PersistentDataType.INTEGER, 255);
        List<String> lore = meta.hasLore() ? new ArrayList<>(meta.getLore()) : new ArrayList<>();
        lore.add(ChatColor.GOLD + "Thunder 255");
        meta.setLore(lore);
        result.setItemMeta(meta);
        event.setResult(result);
    }

    @EventHandler public void onHit(EntityDamageByEntityEvent event) {
        if (!(event.getDamager() instanceof Player player)) return;
        ItemStack weapon = player.getInventory().getItemInMainHand();
        if (!weapon.hasItemMeta()) return;
        Integer level = weapon.getItemMeta().getPersistentDataContainer().get(thunderKey, PersistentDataType.INTEGER);
        if (level == null || level != 255) return;
        long now = System.currentTimeMillis();
        long last = thunderCooldown.getOrDefault(player.getUniqueId(), 0L);
        if (now - last < 500) return;
        thunderCooldown.put(player.getUniqueId(), now);
        Entity target = event.getEntity();
        target.getWorld().strikeLightning(target.getLocation());
    }

    @EventHandler public void onPowerballUse(PlayerInteractEvent event) {
        if (event.getAction() != Action.RIGHT_CLICK_BLOCK || event.getClickedBlock() == null) return;
        ItemStack hand = event.getItem();
        if (hand == null || !hand.hasItemMeta()) return;
        String id = hand.getItemMeta().getPersistentDataContainer().get(powerKey, PersistentDataType.STRING);
        if (id == null) return;
        Block clicked = event.getClickedBlock();
        // Powerballs are ritual tokens: right-click a beacon to place its display marker,
        // or right-click the central diamond block with Warrior Powerball.
        if (clicked.getType() != Material.BEACON && !(clicked.getType() == Material.DIAMOND_BLOCK && id.equals("warrior"))) return;
        event.setCancelled(true);
        Location markerLoc = clicked.getLocation().add(0.5, 1.15, 0.5);
        ArmorStandMarker.spawn(this, markerLoc, id);
        if (hand.getAmount() <= 1) event.getPlayer().getInventory().setItemInMainHand(null); else hand.setAmount(hand.getAmount()-1);
        event.getPlayer().sendMessage(ChatColor.GOLD + id.toUpperCase(Locale.ROOT) + " Powerball placed on ritual altar.");
    }
}
