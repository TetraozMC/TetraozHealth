package com.github.tetraozmc.tetraozhealth.diseases;

import com.github.tetraozmc.tetraozhealth.TetraozHealth;
import com.github.tetraozmc.tetraozhealth.diseases.Disease;
import org.bukkit.ChatColor;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.event.player.PlayerInteractEntityEvent;
import org.bukkit.event.player.PlayerMoveEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;

import java.util.Random;

public class BrokenLeg implements Disease, Listener {

    private static final float BREAK_LEG_FALL_DISTANCE = 20.0f;
    private static final double WALK_DAMAGE_CHANCE = 0.008;
    private static final double WALK_DAMAGE = 1.0;

    private final NamespacedKey diseaseKey = new NamespacedKey(TetraozHealth.getInstance(), "has_broken_leg");
    private final NamespacedKey legWrapKey = new NamespacedKey(TetraozHealth.getInstance(), "leg_wrap");
    private final Random random = new Random();

    public ItemStack createCustomItem() {
        ItemStack itemStack = new ItemStack(Material.STICK);
        ItemMeta meta = itemStack.getItemMeta();
        meta.setDisplayName(ChatColor.GOLD + "Leg Wrap");
        meta.getPersistentDataContainer().set(legWrapKey, PersistentDataType.BOOLEAN, true);
        itemStack.setItemMeta(meta);
        return itemStack;
    }

    @Override
    public void onDiseaseStart(Player player) {
        if (hasBrokenLeg(player)) return;
        player.getPersistentDataContainer().set(diseaseKey, PersistentDataType.BOOLEAN, true);
        player.sendMessage(ChatColor.RED + "[Health] " + ChatColor.WHITE + "Your leg is broken!");
    }

    @Override
    public void onCure(Player player) {
        if (!hasBrokenLeg(player)) return;
        player.getPersistentDataContainer().remove(diseaseKey);
        player.sendMessage(ChatColor.GREEN + "[Health] " + ChatColor.WHITE + "Your broken leg has been treated.");
    }

    @EventHandler(ignoreCancelled = true)
    public void onGiveCure(PlayerInteractEntityEvent event) {
        if (!(event.getRightClicked() instanceof Player)) return;
        Player patient = (Player) event.getRightClicked();
        if (!hasBrokenLeg(patient)) return;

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

        if (!isLegWrap(wrap)) return;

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
                ChatColor.GREEN + "[Health] " + ChatColor.WHITE + "You treated " + patient.getName() + "'s broken leg."
        );
    }

    @EventHandler(ignoreCancelled = true)
    public void onFallTooMuch(EntityDamageEvent event) {
        if (!(event.getEntity() instanceof Player)) return;
        Player player = (Player) event.getEntity();
        if (event.getCause() != EntityDamageEvent.DamageCause.FALL) return;
        if (hasBrokenLeg(player)) return;
        if (player.getFallDistance() > BREAK_LEG_FALL_DISTANCE) {
            onDiseaseStart(player);
        }
    }

    @EventHandler(ignoreCancelled = true)
    public void onWalkWhileBroken(PlayerMoveEvent event) {
        if (!hasBrokenLeg(event.getPlayer())) return;

        Location from = event.getFrom();
        Location to = event.getTo();
        if (to == null) return;
        if (from.getBlockX() == to.getBlockX()
                && from.getBlockY() == to.getBlockY()
                && from.getBlockZ() == to.getBlockZ()) return;

        if (random.nextDouble() < WALK_DAMAGE_CHANCE) {
            event.getPlayer().damage(WALK_DAMAGE);
        }
    }

    private boolean hasBrokenLeg(Player player) {
        return player.getPersistentDataContainer().has(diseaseKey, PersistentDataType.BOOLEAN);
    }

    private boolean isLegWrap(ItemStack item) {
        if (item.getType() != Material.STICK) return false;
        ItemMeta meta = item.getItemMeta();
        return meta != null && meta.getPersistentDataContainer().has(legWrapKey, PersistentDataType.BOOLEAN);
    }
}
