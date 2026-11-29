package com.github.tetraozmc.tetraozhealth.diseases;

import org.bukkit.entity.Player;

/**
 * A disease. Do I really need to make documentation for it outside of that?
 */
public interface Disease {

    /**
     * When someone first receives a disease, this is triggered
     */
    void onDiseaseStart(Player player);

    /**
     * When someone gets cured
     */
    void onCure(Player player);
}
