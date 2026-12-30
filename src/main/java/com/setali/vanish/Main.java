
package com.setali.vanish;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerRespawnEvent;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;

public class Main extends JavaPlugin implements Listener {

    private String owner;
    private boolean enabled;

    @Override
    public void onEnable() {
        saveDefaultConfig();

        owner = getConfig().getString("owner", "SETALI_555");
        enabled = getConfig().getBoolean("enabled", true);

        Bukkit.getPluginManager().registerEvents(this, this);

        if (enabled) {
            Player player = Bukkit.getPlayerExact(owner);
            if (player != null) {
                applyVanish(player);
            }
        }

        getLogger().info("SetaLi Vanish v1.0 enabled!");
        getLogger().info("Owner: " + owner);
    }

    private boolean isOwner(Player player) {
        return player.getName().equalsIgnoreCase(owner);
    }

    private void applyVanish(Player player) {
        player.addPotionEffect(new PotionEffect(
            PotionEffectType.INVISIBILITY,
            Integer.MAX_VALUE,
            0,
            false,
            false,
            false
        ));
    }

    private void removeVanish(Player player) {
        player.removePotionEffect(PotionEffectType.INVISIBILITY);
    }

    @EventHandler
    public void onJoin(PlayerJoinEvent event) {
        Player player = event.getPlayer();

        if (enabled && isOwner(player)) {
            applyVanish(player);
        }
    }

    @EventHandler
    public void onRespawn(PlayerRespawnEvent event) {
        Player player = event.getPlayer();

        if (enabled && isOwner(player)) {
            Bukkit.getScheduler().runTaskLater(this, () -> {
                if (player.isOnline()) {
                    applyVanish(player);
                }
            }, 1L);
        }
    }

    @EventHandler
    public void onDeath(PlayerDeathEvent event) {
        Player killer = event.getEntity().getKiller();

        if (killer != null && isOwner(killer)) {
            event.deathMessage(null);
        }
    }

    @Override
    public boolean onCommand(
        CommandSender sender,
        Command command,
        String label,
        String[] args
    ) {
        if (!(sender instanceof Player player)) {
            sender.sendMessage("Players only!");
            return true;
        }

        if (!isOwner(player)) {
            player.sendMessage(
                ChatColor.RED + "You are not the owner!"
            );
            return true;
        }

        if (args.length != 1) {
            player.sendMessage(
                ChatColor.YELLOW + "Use: /vanish <on|off>"
            );
            return true;
        }

        if (args[0].equalsIgnoreCase("on")) {
            enabled = true;
            getConfig().set("enabled", true);
            saveConfig();

            applyVanish(player);

            player.sendMessage(
                ChatColor.GREEN + "SetaLi Vanish ENABLED!"
            );
            return true;
        }

        if (args[0].equalsIgnoreCase("off")) {
            enabled = false;
            getConfig().set("enabled", false);
            saveConfig();

            removeVanish(player);

            player.sendMessage(
                ChatColor.RED + "SetaLi Vanish DISABLED!"
            );
            return true;
        }

        player.sendMessage(
            ChatColor.YELLOW + "Use: /vanish <on|off>"
        );

        return true;
    }

    @Override
    public void onDisable() {
        Player player = Bukkit.getPlayerExact(owner);

        if (player != null) {
            removeVanish(player);
        }

        getLogger().info("SetaLi Vanish disabled!");
    }
}
