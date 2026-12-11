package com.orichalcumarmor.registry;

import com.orichalcumarmor.OrichalcumMod;
import com.orichalcumarmor.entity.ClarentBeamEntity;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public class ModEntities {
    public static final DeferredRegister<EntityType<?>> ENTITY_TYPES =
            DeferredRegister.create(Registries.ENTITY_TYPE, OrichalcumMod.MOD_ID);

    public static final DeferredHolder<EntityType<?>, EntityType<ClarentBeamEntity>> CLARENT_BEAM =
            ENTITY_TYPES.register("clarent_beam", () ->
                    EntityType.Builder.<ClarentBeamEntity>of(ClarentBeamEntity::new, MobCategory.MISC)
                            .sized(0.5F, 0.5F)
                            .clientTrackingRange(128)
                            .updateInterval(1)
                            .fireImmune()
                            .noSummon()
                            .build("clarent_beam"));
}
