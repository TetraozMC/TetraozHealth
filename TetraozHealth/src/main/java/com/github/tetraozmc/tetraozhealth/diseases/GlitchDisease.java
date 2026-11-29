package com.github.tetraozmc.tetraozhealth.diseases;

import com.github.tetraozmc.tetraozhealth.TetraozHealth;
import com.github.tetraozmc.tetraozhealth.diseases.Disease;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerInteractEntityEvent;
import org.bukkit.event.player.PlayerMoveEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.inventory.ItemStack;
import org.bukkit.persistence.PersistentDataType;

import java.util.ArrayList;
import java.util.List;

public class GlitchDisease implements Disease, Listener {

    private final NamespacedKey diseaseKey = new NamespacedKey(TetraozHealth.getInstance(), "has_secret_disease_1");
    private final NamespacedKey glitchCureKey = new NamespacedKey(TetraozHealth.getInstance(), "glitch_cure");

    @Override
    public void onDiseaseStart(Player player) {
        player.sendMessage(ChatColor.RED + "[Health] " + ChatColor.WHITE + "Something feels wrong..");
        player.getPersistentDataContainer().set(diseaseKey, PersistentDataType.BOOLEAN, true);
    }

    public ItemStack createCustomItem() {
        ItemStack itemStack = new ItemStack(Material.IRON_INGOT);
        ItemMeta meta = itemStack.getItemMeta();
        meta.setDisplayName(ChatColor.GOLD + "Glitch Disease");
        meta.getPersistentDataContainer().set(glitchCureKey, PersistentDataType.BOOLEAN, true);
        itemStack.setItemMeta(meta);
        return itemStack;
    }

    @EventHandler(ignoreCancelled = true)
    public void onGiveCure(PlayerInteractEntityEvent event) {
        if (!(event.getRightClicked() instanceof Player)) return;
        Player patient = (Player) event.getRightClicked();
        if (!isVictim(patient)) return;

        ItemStack wrap;
        switch (event.getHand()) {
            case HAND:
                wrap = event.getPlayer().getInventory().getItemInMainHand();
                break;
            case OFF_HAND:
                wrap = event.getPlayer().getInventory().getItemInOffHand();
                break;
            default:
                return;
        }

        if (!isGlitchCure(wrap)) return;

        event.setCancelled(true);
        onCure(patient);

        if (wrap.getAmount() == 1) {
            switch (event.getHand()) {
                case HAND:
                    event.getPlayer().getInventory().setItemInMainHand(null);
                    break;
                case OFF_HAND:
                    event.getPlayer().getInventory().setItemInOffHand(null);
                    break;
                default:
                    return;
            }
        } else {
            wrap.setAmount(wrap.getAmount() - 1);
        }

        event.getPlayer().sendMessage(
                ChatColor.GREEN + "[Health] " + ChatColor.WHITE + "You treated " + patient.getName() + "'s glitch."
        );
    }

    private boolean isGlitchCure(ItemStack item) {
        if (item.getType() != Material.IRON_INGOT) return false;
        ItemMeta meta = item.getItemMeta();
        return meta != null && meta.getPersistentDataContainer().has(glitchCureKey, PersistentDataType.BOOLEAN);
    }

    /*
     * there is no way this will cause problems, but if it does blame mia
     */
    @EventHandler
    public void infectMorePlayers(PlayerMoveEvent event) {
        if (!isVictim(event.getPlayer())) return;
        double chance = 0.005;
        if (Math.random() < chance) {
            for (Player p : getNearbyPlayers(event.getPlayer(), 5.0)) {
                onDiseaseStart(p);
            }
        }
    }

    @EventHandler
    public void onVictimMove(PlayerMoveEvent event) {
        if (!isVictim(event.getPlayer())) return;
        double chance = 0.05;
        if (Math.random() < chance) {
            event.setCancelled(true);
            event.getPlayer().teleport(event.getPlayer().getLocation());
        }
    }

    public boolean isVictim(Player player) {
        Boolean value = player.getPersistentDataContainer().get(diseaseKey, PersistentDataType.BOOLEAN);
        return Boolean.FALSE.equals(value);
    }

    private List<Player> getNearbyPlayers(Player player, double radius) {
        List<Player> result = new ArrayList<>();
        for (var entity : player.getNearbyEntities(radius, radius, radius)) {
            if (entity instanceof Player) {
                result.add((Player) entity);
            }
        }
        return result;
    }

    @Override
    public void onCure(Player player) {
        player.getPersistentDataContainer().remove(diseaseKey);
        player.sendMessage(ChatColor.GREEN + "[Health] " + ChatColor.WHITE + "Your glitch has been treated.");
    }
}

