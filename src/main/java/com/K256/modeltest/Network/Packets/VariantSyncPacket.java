// SPDX-FileCopyrightText: 2026 Lycoris
// SPDX-FileCopyrightText: 2026 K256
// SPDX-License-Identifier: MIT
// Adapted from Loconautics https://github.com/Creators-of-Locomotion/Create-Loconautics

package com.K256.modeltest.Network.Packets;

import com.K256.modeltest.ModelTest;
import com.K256.modeltest.Content.Variants.VariantRegistry;
import com.K256.modeltest.Content.Variants.Data.VariantFamily;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.neoforged.neoforge.network.handling.IPayloadContext;

import java.util.List;

public record VariantSyncPacket(List<VariantFamily> families) implements CustomPacketPayload {

    public static final CustomPacketPayload.Type<VariantSyncPacket> TYPE =
            new CustomPacketPayload.Type<>(ModelTest.asResource("variant_family_sync"));

    public static final StreamCodec<RegistryFriendlyByteBuf, VariantSyncPacket> STREAM_CODEC =
            StreamCodec.of(
                    (buf, packet) -> VariantFamily.write(buf, packet.families()),
                    buf -> new VariantSyncPacket(VariantFamily.read(buf))
            );

    @Override
    public CustomPacketPayload.Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    // never onlyin, a dedicated server strips the method and the playtoclient registration then cannot resolve it
    public static void handle(VariantSyncPacket packet, IPayloadContext context) {
        context.enqueueWork(() -> VariantRegistry.rebuild(packet.families()));
    }
}
