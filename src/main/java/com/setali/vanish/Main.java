
package com.setali.vanish;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;

import java.util.UUID;

public class Main extends JavaPlugin implements Listener {

    private static final String OWNER = "SETALI_555";
    private UUID ownerUUID;

    @Override
    public void onEnable() {
        Bukkit.getPluginManager().registerEvents(this, this);

        getLogger().info("SetaLi Vanish enabled!");

        Bukkit.getScheduler().runTaskTimer(this, () -> {
            Player owner = Bukkit.getPlayerExact(OWNER);

            if (owner != null && owner.isOnline()) {
                owner.addPotionEffect(new PotionEffect(
                    PotionEffectType.INVISIBILITY,
                    120,
                    0,
                    false,
                    false,
                    false
                ));

                for (Player player : Bukkit.getOnlinePlayers()) {
                    if (!player.equals(owner)) {
                        owner.hidePlayer(this, player);
                    }
                }
            }
        }, 1L, 100L);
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

        if (!player.getName().equalsIgnoreCase(OWNER)) {
            player.sendMessage(ChatColor.RED + "No permission!");
            return true;
        }

        if (args.length == 0) {
            player.sendMessage(ChatColor.YELLOW + "Use /vanish on or /vanish off");
            return true;
        }

        if (args[0].equalsIgnoreCase("on")) {
            player.addPotionEffect(new PotionEffect(
                PotionEffectType.INVISIBILITY,
                Integer.MAX_VALUE,
                0,
                false,
                false,
                false
            ));

            for (Player target : Bukkit.getOnlinePlayers()) {
                if (!target.equals(player)) {
                    player.hidePlayer(this, target);
                }
            }

            player.sendMessage(ChatColor.GREEN + "Vanish enabled!");
            return true;
        }

        if (args[0].equalsIgnoreCase("off")) {
            player.removePotionEffect(PotionEffectType.INVISIBILITY);

            for (Player target : Bukkit.getOnlinePlayers()) {
                player.showPlayer(this, target);
            }

            player.sendMessage(ChatColor.RED + "Vanish disabled!");
            return true;
        }

        return true;
    }

    @EventHandler
    public void onDeath(PlayerDeathEvent event) {
        event.deathMessage(null);
    }
}
