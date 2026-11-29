package com.github.tetraozmc.tetraozhealth.diseases;

import com.github.tetraozmc.tetraozhealth.TetraozHealth;
import com.github.tetraozmc.tetraozhealth.diseases.Disease;
import io.papermc.paper.event.player.AsyncChatEvent;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerInteractEntityEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.inventory.ItemStack;
import org.bukkit.persistence.PersistentDataType;

public class SecretDisease2 implements Disease, Listener {

    private final NamespacedKey diseaseKey = new NamespacedKey(TetraozHealth.getInstance(), "has_secret_disease_2");
    private final NamespacedKey cureKey = new NamespacedKey(TetraozHealth.getInstance(), "disease_2_cure");
    private final NamespacedKey chatKey = new NamespacedKey(TetraozHealth.getInstance(), "sd2_chat");

    @Override
    public void onDiseaseStart(Player player) {
        player.sendMessage(ChatColor.RED + "[Health] " + ChatColor.WHITE + "Your voice starts to run out..");
        player.getPersistentDataContainer().set(diseaseKey, PersistentDataType.BOOLEAN, true);
    }

    @Override
    public void onCure(Player player) {
        player.getPersistentDataContainer().remove(diseaseKey);
        player.sendMessage(ChatColor.GREEN + "[Health] " + ChatColor.WHITE + "Your mute has been treated.");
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

        if (!isCure(wrap)) return;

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
                ChatColor.GREEN + "[Health] " + ChatColor.WHITE + "You treated " + patient.getName() + "'s mute."
        );
    }

    public boolean isVictim(Player player) {
        Boolean value = player.getPersistentDataContainer().get(diseaseKey, PersistentDataType.BOOLEAN);
        return Boolean.FALSE.equals(value);
    }

    private boolean isCure(ItemStack item) {
        if (item.getType() != Material.IRON_INGOT) return false;
        ItemMeta meta = item.getItemMeta();
        return meta != null && meta.getPersistentDataContainer().has(cureKey, PersistentDataType.BOOLEAN);
    }

    @EventHandler(priority = EventPriority.HIGH)
    public void infectChat(AsyncChatEvent e) {
        Double c = e.getPlayer().getPersistentDataContainer().get(chatKey, PersistentDataType.DOUBLE);
        double next = (c == null) ? 1.0 : c + 1.0;
        e.getPlayer().getPersistentDataContainer().set(chatKey, PersistentDataType.DOUBLE, next);

        Double current = e.getPlayer().getPersistentDataContainer().get(chatKey, PersistentDataType.DOUBLE);
        if (current != null && current == 5.0) {
            onDiseaseStart(e.getPlayer());
        }
    }

    @EventHandler(priority = EventPriority.HIGHEST)
    public void chatEvent(AsyncChatEvent e) {
        e.getPlayer().sendMessage("They can't hear you...");
        e.setCancelled(true);
    }
}