package com.orichalcumarmor.network;

import com.orichalcumarmor.OrichalcumMod;
import com.orichalcumarmor.menu.SanctifiedEnchantingMenu;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public record SanctifyEnchantPayload(int action) implements CustomPacketPayload {
    public static final int ACTION_LOOTING_X = 0;
    public static final int ACTION_FORTUNE_X = 1;

    public static final Type<SanctifyEnchantPayload> TYPE = new Type<>(
            ResourceLocation.fromNamespaceAndPath(OrichalcumMod.MOD_ID, "sanctify_enchant")
    );

    public static final StreamCodec<ByteBuf, SanctifyEnchantPayload> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.VAR_INT,
            SanctifyEnchantPayload::action,
            SanctifyEnchantPayload::new
    );

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handle(SanctifyEnchantPayload payload, IPayloadContext context) {
        context.enqueueWork(() -> {
            if (context.player() instanceof ServerPlayer serverPlayer
                    && serverPlayer.containerMenu instanceof SanctifiedEnchantingMenu menu) {
                menu.applySacredEnchant(serverPlayer, payload.action());
            }
        });
    }
}
