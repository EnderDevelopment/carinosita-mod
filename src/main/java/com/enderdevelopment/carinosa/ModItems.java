package com.enderdevelopment.carinosa;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.Item;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Registers all items of the Carinosa mod.
 */
public final class ModItems {
    private static final Logger LOGGER = LoggerFactory.getLogger(ModItems.class);

    public static final Item LOVING_HEART = new LovingHeartItem(
            new Item.Properties().stacksTo(16).rarity(net.minecraft.world.item.Rarity.RARE)
    );

    public static final Item CARINO_SCEPTER = new CarinoScepterItem(
            new Item.Properties().stacksTo(1).durability(120).rarity(net.minecraft.world.item.Rarity.EPIC)
    );

    private ModItems() {
    }

    public static void register() {
        CarinosaMod.register(BuiltInRegistries.ITEM, "loving_heart", LOVING_HEART);
        CarinosaMod.register(BuiltInRegistries.ITEM, "carino_scepter", CARINO_SCEPTER);
        LOGGER.info("Registered Carinosa items");
    }
}
