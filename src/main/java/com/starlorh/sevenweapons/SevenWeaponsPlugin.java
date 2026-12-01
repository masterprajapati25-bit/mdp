package com.starlorh.sevenweapons;

import org.bukkit.*;
import org.bukkit.command.*;
import org.bukkit.entity.Player;
import org.bukkit.event.*;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.event.player.PlayerRespawnEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.block.BlockPlaceEvent;
import org.bukkit.block.Skull;
import org.bukkit.BanList;
import org.bukkit.inventory.meta.SkullMeta;
import org.bukkit.inventory.*;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.potion.*;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.util.Vector;
import java.util.*;

public class SevenWeaponsPlugin extends JavaPlugin implements Listener, CommandExecutor {
    private NamespacedKey weaponKey, ownerKey, livesKey, eliminatedHeadKey;
    private boolean started = false;
    private final Map<UUID,Integer> deathCounts = new HashMap<>();
    private final String[] names = {"Dragon Sword","Azure Scythe","Calamity Blade","Crystal Frostblade","Gloomsteel Katana","Crimson Lance","Moonlight"};
    private final Material[] materials = {Material.NETHERITE_SWORD,Material.NETHERITE_AXE,Material.DIAMOND_SWORD,Material.IRON_SWORD,Material.NETHERITE_SWORD,Material.TRIDENT,Material.DIAMOND_SWORD};

    @Override public void onEnable() {
        weaponKey=new NamespacedKey(this,"weapon_id"); ownerKey=new NamespacedKey(this,"weapon_owner"); livesKey=new NamespacedKey(this,"weapon_lives"); eliminatedHeadKey=new NamespacedKey(this,"eliminated_player_uuid");
        getServer().getPluginManager().registerEvents(this,this);
        Objects.requireNonNull(getCommand("smpstart")).setExecutor(this);
        Objects.requireNonNull(getCommand("weaponsgui")).setExecutor(this);
        Objects.requireNonNull(getCommand("mw")).setExecutor(this);
        saveDefaultConfig(); started=getConfig().getBoolean("smp-started",false);
        getLogger().info("STARLORH 7 Weapons SMP enabled.");
    }
    @Override public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if(command.getName().equalsIgnoreCase("smpstart")) {
            if(started) { sender.sendMessage(ChatColor.RED+"The SMP has already started. It can only start once."); return true; }
            if(!sender.hasPermission("sevenweapons.admin")) { sender.sendMessage(ChatColor.RED+"No permission."); return true; }
            started=true; getConfig().set("smp-started",true); saveConfig();
            for(Player p:Bukkit.getOnlinePlayers()) setupPlayer(p,true);
            sender.sendMessage(ChatColor.GREEN+"SMP started! Everyone now has 3 hearts and their weapon set."); return true;
        }
        if(command.getName().equalsIgnoreCase("weaponsgui")) { if(sender instanceof Player p) openWeaponsGui(p); return true; }
        if(command.getName().equalsIgnoreCase("mw")) {
            if(!sender.hasPermission("sevenweapons.admin")) { sender.sendMessage(ChatColor.RED+"No permission."); return true; }
            if(args.length>0 && args[0].equalsIgnoreCase("giveall")) {
                if(!(sender instanceof Player p)) { sender.sendMessage("Run this command in-game."); return true; }
                for(int i=0;i<7;i++) p.getInventory().addItem(createWeapon(i,p.getUniqueId(),3));
                p.sendMessage(ChatColor.GREEN+"You received all 7 MasterWeapons."); return true;
            }
            sender.sendMessage(ChatColor.GOLD+"/mw giveall  - receive all 7 weapons"); sender.sendMessage(ChatColor.GOLD+"/weaponsgui  - view weapons"); return true;
        }
        return true;
    }
    @EventHandler public void onJoin(PlayerJoinEvent e) { if(started) Bukkit.getScheduler().runTask(this,()->setupPlayer(e.getPlayer(),false)); }
    private void setupPlayer(Player p, boolean giveSet) {
        p.setMaxHealth(6.0); if(p.getHealth()>6.0) p.setHealth(6.0);
        if(giveSet) for(int i=0;i<7;i++) p.getInventory().addItem(createWeapon(i,p.getUniqueId(),3));
    }
    private ItemStack createWeapon(int id, UUID owner, int lives) {
        ItemStack item=new ItemStack(materials[id]); ItemMeta meta=item.getItemMeta();
        meta.setDisplayName(ChatColor.LIGHT_PURPLE+ChatColor.BOLD+names[id]);
        meta.setLore(List.of(ChatColor.GRAY+"STARLORH Custom Weapon",ChatColor.AQUA+"Lives: "+lives+"/3",ChatColor.YELLOW+"Special Weapon"));
        meta.getPersistentDataContainer().set(weaponKey,PersistentDataType.INTEGER,id);
        meta.getPersistentDataContainer().set(ownerKey,PersistentDataType.STRING,owner.toString());
        meta.getPersistentDataContainer().set(livesKey,PersistentDataType.INTEGER,lives);
        int level=id==6?45:10;
        addUnsafe(meta,Enchantment.SHARPNESS,level); addUnsafe(meta,Enchantment.MENDING,level); addUnsafe(meta,Enchantment.FIRE_ASPECT,level);
        addUnsafe(meta,Enchantment.KNOCKBACK,level); addUnsafe(meta,Enchantment.UNBREAKING,level);
        if(materials[id]==Material.BOW || materials[id]==Material.CROSSBOW) addUnsafe(meta,Enchantment.POWER,level); else addUnsafe(meta,Enchantment.POWER,level);
        item.setItemMeta(meta); return item;
    }
    private void addUnsafe(ItemMeta meta, Enchantment ench, int lvl) { meta.addEnchant(ench,lvl,true); }
    private Integer getWeaponId(ItemStack item) { if(item==null||!item.hasItemMeta()) return null; return item.getItemMeta().getPersistentDataContainer().get(weaponKey,PersistentDataType.INTEGER); }
    private int lives(ItemStack item) { return item.getItemMeta().getPersistentDataContainer().getOrDefault(livesKey,PersistentDataType.INTEGER,3); }
    private UUID owner(ItemStack item) { try { return UUID.fromString(item.getItemMeta().getPersistentDataContainer().get(ownerKey,PersistentDataType.STRING)); } catch(Exception ex){return null;} }
    private ItemStack updateLives(ItemStack old, int remaining) { Integer id=getWeaponId(old); UUID own=owner(old); if(id==null||own==null)return old; return createWeapon(id,own,remaining); }
    @EventHandler public void onDeath(PlayerDeathEvent e) {
        if(!started) return; Player p=e.getEntity(); int deaths=deathCounts.merge(p.getUniqueId(),1,Integer::sum);
        List<ItemStack> saved=new ArrayList<>();
        for(ItemStack item:p.getInventory().getContents()) if(getWeaponId(item)!=null) saved.add(item.clone());
        e.getDrops().removeIf(item->getWeaponId(item)!=null); // weapons never drop on ordinary death
        if(deaths>=3) {
            p.sendMessage(ChatColor.RED+"Your weapon set has expired after 3 deaths. You are eliminated."); saved.clear();
            Bukkit.getBanList(BanList.Type.NAME).addBan(p.getName(), "MasterWeapons SMP elimination (3 deaths)", null, "MasterWeapons");
            ItemStack head=new ItemStack(Material.PLAYER_HEAD); SkullMeta sm=(SkullMeta)head.getItemMeta();
            sm.setOwningPlayer(p); sm.setDisplayName(ChatColor.DARK_PURPLE+"Revival Head: "+p.getName());
            sm.getPersistentDataContainer().set(eliminatedHeadKey,PersistentDataType.STRING,p.getUniqueId().toString()); head.setItemMeta(sm);
            p.getWorld().dropItemNaturally(p.getLocation(),head);
        }
        else { List<ItemStack> updated=new ArrayList<>(); for(ItemStack w:saved) updated.add(updateLives(w,3-deaths)); saved=updated; }
        List<ItemStack> respawnCopy=new ArrayList<>(saved); Bukkit.getScheduler().runTask(this,()->weaponRespawns.put(p.getUniqueId(),respawnCopy));
    }
    private final Map<UUID,List<ItemStack>> weaponRespawns=new HashMap<>();
    @EventHandler public void onRevivalHeadPlace(BlockPlaceEvent e) {
        ItemStack used=e.getItemInHand(); if(!(used.getItemMeta() instanceof SkullMeta meta)) return;
        String id=meta.getPersistentDataContainer().get(eliminatedHeadKey,PersistentDataType.STRING); if(id==null)return;
        UUID target; try { target=UUID.fromString(id); } catch(IllegalArgumentException ex){return;}
        Skull state=(Skull)e.getBlockPlaced().getState(); state.setOwningPlayer(meta.getOwningPlayer()); state.update();
        OfflinePlayer op=Bukkit.getOfflinePlayer(target);
        if(op.getName()!=null) Bukkit.getBanList(BanList.Type.NAME).pardon(op.getName());
        deathCounts.remove(target); getConfig().set("revived."+target.toString(),true); saveConfig();
        e.getPlayer().sendMessage(ChatColor.GREEN+"Revival head placed! "+(op.getName()==null?"Player":op.getName())+" is unbanned and can rejoin.");
    }
    @EventHandler public void onRespawn(PlayerRespawnEvent e) { if(!started)return; Bukkit.getScheduler().runTaskLater(this,()->{ Player p=e.getPlayer(); p.setMaxHealth(6.0); p.setHealth(6.0); List<ItemStack> set=weaponRespawns.remove(p.getUniqueId()); if(set!=null) for(ItemStack w:set) p.getInventory().addItem(w); },1L); }
    @EventHandler public void onTickEffects(org.bukkit.event.player.PlayerItemHeldEvent e) { applyHeldEffects(e.getPlayer(),e.getPlayer().getInventory().getItem(e.getNewSlot())); }
    private void applyHeldEffects(Player p, ItemStack item) { Integer id=getWeaponId(item); if(id==null)return; if(id==6) { p.addPotionEffect(new PotionEffect(PotionEffectType.STRENGTH,80,4,true,true,true)); p.addPotionEffect(new PotionEffect(PotionEffectType.JUMP_BOOST,80,9,true,true,true)); p.addPotionEffect(new PotionEffect(PotionEffectType.SPEED,80,2,true,true,true)); p.addPotionEffect(new PotionEffect(PotionEffectType.RESISTANCE,80,1,true,true,true)); } else { p.addPotionEffect(new PotionEffect(PotionEffectType.STRENGTH,80,4,true,true,true)); p.addPotionEffect(new PotionEffect(PotionEffectType.JUMP_BOOST,80,9,true,true,true)); } }
    private void openWeaponsGui(Player p) { Inventory inv=Bukkit.createInventory(null,27,ChatColor.DARK_PURPLE+"STARLORH Weapons"); for(int i=0;i<7;i++) inv.setItem(10+i,createWeapon(i,p.getUniqueId(),3)); p.openInventory(inv); }
}
