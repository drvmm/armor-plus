package fr.drvm.armorplus.look;

import net.minecraft.SharedConstants;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.component.DataComponentInitializers;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.data.registries.VanillaRegistries;
import net.minecraft.server.Bootstrap;

/** Registres du jeu, chargés une seule fois et sans serveur. */
public final class MinecraftRegistries {

    public static final HolderLookup.Provider ALL;

    static {
        SharedConstants.tryDetectVersion();
        Bootstrap.bootStrap();
        ALL = VanillaRegistries.createWorldLookup();
        // Sans cela, aucun ItemStack ne peut être créé.
        BuiltInRegistries.DATA_COMPONENT_INITIALIZERS.build(ALL)
            .forEach(DataComponentInitializers.PendingComponents::apply);
    }

    private MinecraftRegistries() {
    }
}
