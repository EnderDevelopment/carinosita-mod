package com.enderdevelopment.carinosa;

import net.fabricmc.api.ModInitializer;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Main entrypoint for the Carinosa mod.
 */
public class CarinosaMod implements ModInitializer {
    public static final String MOD_ID = "carinosa";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    @Override
    public void onInitialize() {
        ModItems.register();
        LOGGER.info("Carinosa mod initialized - spread the love!");
    }

    public static Identifier id(String path) {
        return Identifier.fromNamespaceAndPath(MOD_ID, path);
    }

    @SuppressWarnings("UnusedReturnValue")
    static <T> T register(Registry<? super T> registry, String name, T value) {
        return Registry.register(registry, id(name), value);
    }
}
