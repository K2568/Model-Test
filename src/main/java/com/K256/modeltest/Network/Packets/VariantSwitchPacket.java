// SPDX-FileCopyrightText: 2026 Lycoris
// SPDX-FileCopyrightText: 2026 K256
// SPDX-License-Identifier: MIT
// Adapted from Loconautics https://github.com/Creators-of-Locomotion/Create-Loconautics

package com.K256.modeltest.Network.Packets;

import com.K256.modeltest.ModelTest;
import com.K256.modeltest.Content.Variants.VariantRegistry;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;

import net.neoforged.neoforge.network.handling.IPayloadContext;

public record VariantSwitchPacket(InteractionHand hand, ResourceLocation blockId, int trim)
        implements CustomPacketPayload {

    public static final CustomPacketPayload.Type<VariantSwitchPacket> TYPE =
            new CustomPacketPayload.Type<>(ModelTest.asResource("block_variant_apply"));

    private static final StreamCodec<io.netty.buffer.ByteBuf, InteractionHand> HAND_CODEC =
            ByteBufCodecs.VAR_INT.map(i -> InteractionHand.values()[i], InteractionHand::ordinal);

    public static final StreamCodec<RegistryFriendlyByteBuf, VariantSwitchPacket> STREAM_CODEC =
            StreamCodec.composite(
                    HAND_CODEC,                    VariantSwitchPacket::hand,
                    ResourceLocation.STREAM_CODEC, VariantSwitchPacket::blockId,
                    ByteBufCodecs.VAR_INT,         VariantSwitchPacket::trim,
                    VariantSwitchPacket::new
            );

    @Override
    public CustomPacketPayload.Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handle(VariantSwitchPacket packet, IPayloadContext context) {
        if (!(context.player() instanceof ServerPlayer player)) return;
        context.enqueueWork(() -> {
            ItemStack held = player.getItemInHand(packet.hand());
            if (held.isEmpty()) return;

            Block current = Block.byItem(held.getItem());
            if (!VariantRegistry.isKnownVariant(current)) return;

            Block chosen = BuiltInRegistries.BLOCK.getOptional(packet.blockId()).orElse(null);
            if (chosen == null || !VariantRegistry.isKnownVariant(chosen)) return;
            if (VariantRegistry.locate(current).family() != VariantRegistry.locate(chosen).family()) return;

            Item chosenItem = chosen.asItem();
            if (chosenItem == Items.AIR) return;

            VariantRegistry.Location where = VariantRegistry.locate(chosen);
            VariantRegistry.VariantType type = VariantRegistry.family(where.family()).get(where.type());
            int trim = type.hasState() ? packet.trim() : 0;
            if (trim < 0 || trim > 0 && trim >= type.materialNames().size()) return;

            ItemStack result = type.stack(chosen, trim);
            result.setCount(held.getCount());
            if (ItemStack.isSameItemSameComponents(result, held)) return;

            player.setItemInHand(packet.hand(), result);
        });
    }
}
