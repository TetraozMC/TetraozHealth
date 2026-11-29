package com.github.tetraozmc.tetraozhealth;

import com.github.tetraozmc.tetraozhealth.command.TetraozHealthCommand;
import com.github.tetraozmc.tetraozhealth.diseases.BrokenLeg;
import com.github.tetraozmc.tetraozhealth.diseases.GlitchDisease;
import com.github.tetraozmc.tetraozhealth.diseases.SecretDisease2;
import org.bukkit.plugin.java.JavaPlugin;
import revxrsal.commands.Lamp;
import revxrsal.commands.bukkit.BukkitLamp;
import revxrsal.commands.bukkit.actor.BukkitCommandActor;

public class TetraozHealth extends JavaPlugin {

    private static TetraozHealth instance;

    public static TetraozHealth getInstance() {
        return instance;
    }

    @Override
    public void onEnable() {
        instance = this;

        Lamp<BukkitCommandActor> lamp = BukkitLamp.builder(this).build();
        lamp.register(new TetraozHealthCommand());

        getServer().getPluginManager().registerEvents(new BrokenLeg(), this);
        getServer().getPluginManager().registerEvents(new GlitchDisease(), this);
        getServer().getPluginManager().registerEvents(new SecretDisease2(), this);
    }

    @Override
    public void onDisable() {
        // Plugin shutdown logic
    }
}