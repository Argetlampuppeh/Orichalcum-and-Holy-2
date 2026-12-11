package com.orichalcumarmor.registry;

import com.orichalcumarmor.OrichalcumMod;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public class ModSounds {
    public static final DeferredRegister<SoundEvent> SOUND_EVENTS =
            DeferredRegister.create(Registries.SOUND_EVENT, OrichalcumMod.MOD_ID);

    public static final DeferredHolder<SoundEvent, SoundEvent> CLARENT_BLOOD_ARTHUR =
            SOUND_EVENTS.register("clarent_blood_arthur", () ->
                    SoundEvent.createVariableRangeEvent(
                            ResourceLocation.fromNamespaceAndPath(OrichalcumMod.MOD_ID, "clarent_blood_arthur")));
}
