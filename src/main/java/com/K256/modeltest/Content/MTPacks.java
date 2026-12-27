// SPDX-FileCopyrightText: 2026 K256
// SPDX-License-Identifier: MPL-2.0

package com.K256.modeltest.Content;

import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.PackType;
import net.minecraft.server.packs.repository.Pack;
import net.minecraft.server.packs.repository.PackSource;

import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.event.AddPackFindersEvent;

public class MTPacks {

    public static void register(IEventBus modEventBus) {
        modEventBus.addListener(MTPacks::onAddPackFinders);
    }

    private static void onAddPackFinders(AddPackFindersEvent event) {
        event.addPackFinders(
            ResourceLocation.fromNamespaceAndPath("model_test", "resourcepacks/model_test_bogeys"),
            PackType.CLIENT_RESOURCES,
            Component.literal("Model Test: Bogeys"),
            PackSource.BUILT_IN,
            false,
            Pack.Position.TOP
        );
        //event.addPackFinders(
        //    ResourceLocation.fromNamespaceAndPath("model_test", "resourcepacks/pack2"),
        //    PackType.CLIENT_RESOURCES,
        //    Component.literal("Pack 2"),
        //    PackSource.BUILT_IN,
        //    true,
        //    Pack.Position.TOP
        //);
    }
}
