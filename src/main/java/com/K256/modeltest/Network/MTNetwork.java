// SPDX-FileCopyrightText: 2026 Lycoris
// SPDX-FileCopyrightText: 2026 K256
// SPDX-License-Identifier: MIT
// Adapted from Loconautics https://github.com/Creators-of-Locomotion/Create-Loconautics

package com.K256.modeltest.Network;

import com.K256.modeltest.ModelTest;
import com.K256.modeltest.Network.Packets.VariantSwitchPacket;
import com.K256.modeltest.Network.Packets.VariantSyncPacket;

import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;

@EventBusSubscriber(modid = ModelTest.ID)
public class MTNetwork {
    
    private MTNetwork() {
    }

    @SubscribeEvent
    public static void register(RegisterPayloadHandlersEvent event) {
        PayloadRegistrar r = event.registrar(String.valueOf(ModelTest.NETWORK_VERSION));

        r.playToServer(VariantSwitchPacket.TYPE,
                VariantSwitchPacket.STREAM_CODEC,
                VariantSwitchPacket::handle);
        r.playToClient(VariantSyncPacket.TYPE,
                VariantSyncPacket.STREAM_CODEC,
                VariantSyncPacket::handle);
    }
}
