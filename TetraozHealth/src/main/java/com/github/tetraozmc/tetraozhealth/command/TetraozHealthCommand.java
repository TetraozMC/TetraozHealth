package com.github.tetraozmc.tetraozhealth.command;

import com.github.tetraozmc.tetraozhealth.diseases.BrokenLeg;
import com.github.tetraozmc.tetraozhealth.diseases.GlitchDisease;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.entity.Player;
import revxrsal.commands.annotation.Command;
import revxrsal.commands.annotation.Subcommand;
import revxrsal.commands.bukkit.actor.BukkitCommandActor;
import revxrsal.commands.bukkit.annotation.CommandPermission;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

@Command("tetraozhealth")
@CommandPermission("tetraozhealth.command")
public class TetraozHealthCommand {

    private final Random random = new Random();

    @Subcommand("give-broken-leg-temp")
    @CommandPermission("tetraozhealth.command")
    public void f(BukkitCommandActor actor) {
        actor.requirePlayer().getInventory().addItem(new BrokenLeg().createCustomItem());
    }

    @Subcommand("start-glitch-infection")
    @CommandPermission("tetraozhealth.command")
    public void meow(BukkitCommandActor actor) {
        Bukkit.broadcastMessage(ChatColor.RED + "[Health] " + ChatColor.WHITE + "Let the fun begin!");

        List<? extends Player> players = new ArrayList<>(Bukkit.getOnlinePlayers());
        Player victim = players.get(random.nextInt(players.size()));

        actor.requirePlayer().sendMessage(
                ChatColor.RED + "[Health] " + ChatColor.WHITE + "Gave the disease to " + ChatColor.YELLOW + victim.getName() + "!"
        );
        new GlitchDisease().onDiseaseStart(victim);
    }
}
