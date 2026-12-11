package com.orichalcumarmor;

import com.orichalcumarmor.network.SanctifyEnchantPayload;
import com.orichalcumarmor.registry.ModArmorMaterials;
import com.orichalcumarmor.registry.ModBlocks;
import com.orichalcumarmor.registry.ModCreativeTabs;
import com.orichalcumarmor.registry.ModEntities;
import com.orichalcumarmor.registry.ModItems;
import com.orichalcumarmor.registry.ModMenus;
import com.orichalcumarmor.registry.ModRecipeSerializers;
import com.orichalcumarmor.registry.ModSounds;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;

@Mod(OrichalcumMod.MOD_ID)
public class OrichalcumMod {
    public static final String MOD_ID = "orichalcumarmor";

    public OrichalcumMod(IEventBus modEventBus, ModContainer modContainer) {
        ModArmorMaterials.ARMOR_MATERIALS.register(modEventBus);
        ModBlocks.BLOCKS.register(modEventBus);
        ModItems.ITEMS.register(modEventBus);
        ModEntities.ENTITY_TYPES.register(modEventBus);
        ModSounds.SOUND_EVENTS.register(modEventBus);
        ModMenus.MENUS.register(modEventBus);
        ModRecipeSerializers.RECIPE_SERIALIZERS.register(modEventBus);
        ModCreativeTabs.CREATIVE_MODE_TABS.register(modEventBus);

        modContainer.registerConfig(ModConfig.Type.SERVER, OrichalcumConfig.SPEC);
        modEventBus.addListener(OrichalcumMod::registerPayloads);
    }

    private static void registerPayloads(final RegisterPayloadHandlersEvent event) {
        final PayloadRegistrar registrar = event.registrar("1");
        registrar.playToServer(
                SanctifyEnchantPayload.TYPE,
                SanctifyEnchantPayload.STREAM_CODEC,
                SanctifyEnchantPayload::handle
        );
    }
}
